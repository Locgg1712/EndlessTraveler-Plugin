package vn.endlesstraveler.manager;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class CookingManager {

    public enum StationType {
        COOKING_POT("Nồi Nấu"),
        GRILL("Vỉ Nướng"),
        CUTTING_BOARD("Thớt Sơ Chế");

        private final String displayName;
        StationType(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }

        public static StationType fromString(String s) {
            if (s == null) return COOKING_POT;
            return switch (s.toUpperCase(Locale.ROOT)) {
                case "GRILL" -> GRILL;
                case "CUTTING_BOARD" -> CUTTING_BOARD;
                default -> COOKING_POT;
            };
        }
    }

    public enum HeatLevel {
        NONE(0, "<gray>Không có nhiệt</gray>"),
        LOW(1, "<yellow>Lửa Nhỏ</yellow>"),
        MEDIUM(2, "<gold>Lửa Vừa</gold>"),
        HIGH(3, "<red>Lửa Cao</red>");

        private final int rank;
        private final String displayName;
        HeatLevel(int rank, String displayName) { this.rank = rank; this.displayName = displayName; }
        public int rank() { return rank; }
        public String displayName() { return displayName; }

        public static HeatLevel fromString(String s) {
            if (s == null) return NONE;
            return switch (s.toUpperCase(Locale.ROOT)) {
                case "LOW" -> LOW;
                case "MEDIUM" -> MEDIUM;
                case "HIGH" -> HIGH;
                default -> NONE;
            };
        }
    }

    public record CookingRecipe(
            String id,
            String resultItemId,
            int resultAmount,
            String displayName,
            StationType station,
            int requiredLevel,
            boolean needsWater,
            HeatLevel heat,
            int minTime,
            int idealTime,
            int maxTime,
            int stirCount,
            int cookingXp,
            String buffId,
            String harvestContainer,
            List<String> ingredients,
            String hint
    ) {}

    public record QualityTierSpec(
            String id,
            double minScore,
            String displayName,
            String color,
            double buffPowerMultiplier,
            double buffDurationMultiplier,
            int foodBonus,
            double xpMultiplier
    ) {}

    public record PotionSpec(PotionEffectType type, int amplifier, int durationSeconds) {}

    public record FoodBuffSpec(
            String id,
            String group,
            String displayName,
            int durationSeconds,
            List<PotionSpec> potions,
            double manaRegenBonus,
            double fishingLuckBonus,
            double elementalResistPct
    ) {}

    public record ActiveFoodBuff(
            String group,
            String buffId,
            String qualityId,
            double powerMult,
            long expiresAt
    ) {}

    public record CookingInput(
            String itemId,
            double qualityScoreBonus,
            boolean spoiled
    ) {}

    public record QualityEvaluation(
            double score,
            QualityTierSpec tier,
            boolean orderExact,
            boolean heatExact,
            boolean timeInWindow,
            boolean actionsExact
    ) {}

    public static class PlayerCookingStats {
        public int cookingLevel = 1;
        public int cookingXp = 0;
        public int totalCooked = 0;
        public int legendaryDishes = 0;
        public Map<String, Integer> dailyRecipeCounts = new LinkedHashMap<>();
        public long dailyResetDay = 0L;
    }

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey keyFoodQuality;
    private final NamespacedKey keyFoodBuffId;
    private final NamespacedKey keyFoodRecipeId;
    private final NamespacedKey keyIngredientQuality;

    private final Map<String, Set<String>> ingredientTags = new LinkedHashMap<>();
    private final Set<String> spoiledItems = new HashSet<>();
    private final Map<String, StationType> stationItems = new LinkedHashMap<>();
    private String knifeItemId = "et_cooking_tool_knife";
    private String ladleItemId = "et_cooking_tool_ladle";

    private final Map<String, CookingRecipe> recipesById = new LinkedHashMap<>();
    private final Map<String, CookingRecipe> recipesByResult = new LinkedHashMap<>();
    private final List<QualityTierSpec> qualityTiers = new ArrayList<>();
    private final Map<String, QualityTierSpec> qualityById = new LinkedHashMap<>();
    private final Map<String, FoodBuffSpec> buffsById = new LinkedHashMap<>();

    // Level & scoring settings
    private int maxCookingLevel = 20;
    private int baseXp = 80;
    private int stepXp = 55;
    private int quadXp = 12;
    private int fullXpCooks = 3;
    private int halfXpCooks = 6;
    private int lowXpCooks = 10;

    private double scoreBase = 52.0;
    private double scoreHeatExact = 12.0;
    private double scoreHeatOff1 = -14.0;
    private double scoreHeatOff2 = -30.0;
    private double scoreTimeIdeal = 14.0;
    private double scoreTimeAccept = 5.0;
    private double scoreTimeUnder = -22.0;
    private double scoreTimeOver = -25.0;
    private double scoreOrderCorrect = 10.0;
    private double scoreOrderWrong = -8.0;
    private double scoreActionExact = 12.0;
    private double scoreActionMissEach = -12.0;
    private double scoreLevelPerAbove = 2.0;
    private double scoreLevelMax = 12.0;
    private double scoreLevelBelow = -10.0;
    private double scoreChefHat = 5.0;
    private double scoreSpoiledPenalty = -25.0;
    private double scoreVariance = 4.0;

    private int maxBuffDurationSeconds = 900;
    private double chefHatDurationMult = 1.5;

    private final Map<UUID, PlayerCookingStats> statsCache = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, ActiveFoodBuff>> activeBuffsCache = new ConcurrentHashMap<>();
    private final Map<UUID, Set<String>> unlockedRecipesCache = new ConcurrentHashMap<>();

    public CookingManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.keyFoodQuality = new NamespacedKey(plugin, "et_food_quality");
        this.keyFoodBuffId = new NamespacedKey(plugin, "et_food_buff_id");
        this.keyFoodRecipeId = new NamespacedKey(plugin, "et_food_recipe_id");
        this.keyIngredientQuality = new NamespacedKey(plugin, "et_ingredient_quality");
        reload();
    }

    public synchronized void reload() {
        ingredientTags.clear();
        spoiledItems.clear();
        stationItems.clear();
        recipesById.clear();
        recipesByResult.clear();
        qualityTiers.clear();
        qualityById.clear();
        buffsById.clear();

        loadIngredients(plugin.getConfigManager().getCookingIngredients());
        loadQuality(plugin.getConfigManager().getCookingQuality());
        loadBuffs(plugin.getConfigManager().getCookingBuffs());
        loadRecipes(plugin.getConfigManager().getCookingRecipes());

        plugin.getLogger().info("[Cooking] Đã nạp " + recipesById.size() + " công thức nấu ăn, "
                + buffsById.size() + " buff ẩm thực, " + qualityTiers.size() + " bậc chất lượng.");
    }

    private void loadIngredients(YamlConfiguration cfg) {
        if (cfg == null) return;
        ConfigurationSection sec = cfg.getConfigurationSection("ingredients");
        if (sec != null) {
            for (String key : sec.getKeys(false)) {
                Set<String> tags = new LinkedHashSet<>();
                for (String t : sec.getStringList(key)) {
                    tags.add(t.toLowerCase(Locale.ROOT));
                }
                ingredientTags.put(key.toLowerCase(Locale.ROOT), tags);
            }
        }
        for (String s : cfg.getStringList("spoiled-items")) {
            spoiledItems.add(s.toLowerCase(Locale.ROOT));
        }
        ConfigurationSection stSec = cfg.getConfigurationSection("stations");
        if (stSec != null) {
            for (String itemId : stSec.getKeys(false)) {
                stationItems.put(itemId.toLowerCase(Locale.ROOT), StationType.fromString(stSec.getString(itemId)));
            }
        }
        knifeItemId = cfg.getString("tools.knife", "et_cooking_tool_knife").toLowerCase(Locale.ROOT);
        ladleItemId = cfg.getString("tools.ladle", "et_cooking_tool_ladle").toLowerCase(Locale.ROOT);
    }

    private void loadQuality(YamlConfiguration cfg) {
        if (cfg == null) return;
        maxCookingLevel = cfg.getInt("levels.max-level", 20);
        baseXp = cfg.getInt("levels.base-xp", 80);
        stepXp = cfg.getInt("levels.step-xp", 55);
        quadXp = cfg.getInt("levels.quad-xp", 12);
        fullXpCooks = cfg.getInt("levels.daily-diminishing-returns.full-xp-cooks", 3);
        halfXpCooks = cfg.getInt("levels.daily-diminishing-returns.half-xp-cooks", 6);
        lowXpCooks = cfg.getInt("levels.daily-diminishing-returns.low-xp-cooks", 10);

        scoreBase = cfg.getDouble("scoring.base-score", 52.0);
        scoreHeatExact = cfg.getDouble("scoring.heat-exact-bonus", 12.0);
        scoreHeatOff1 = cfg.getDouble("scoring.heat-off-by-one-penalty", -14.0);
        scoreHeatOff2 = cfg.getDouble("scoring.heat-off-by-two-penalty", -30.0);
        scoreTimeIdeal = cfg.getDouble("scoring.time-ideal-bonus", 14.0);
        scoreTimeAccept = cfg.getDouble("scoring.time-acceptable-bonus", 5.0);
        scoreTimeUnder = cfg.getDouble("scoring.time-under-penalty", -22.0);
        scoreTimeOver = cfg.getDouble("scoring.time-over-penalty", -25.0);
        scoreOrderCorrect = cfg.getDouble("scoring.order-correct-bonus", 10.0);
        scoreOrderWrong = cfg.getDouble("scoring.order-wrong-penalty", -8.0);
        scoreActionExact = cfg.getDouble("scoring.action-exact-bonus", 12.0);
        scoreActionMissEach = cfg.getDouble("scoring.action-missing-penalty-each", -12.0);
        scoreLevelPerAbove = cfg.getDouble("scoring.level-bonus-per-above", 2.0);
        scoreLevelMax = cfg.getDouble("scoring.max-level-bonus", 12.0);
        scoreLevelBelow = cfg.getDouble("scoring.level-below-penalty", -10.0);
        scoreChefHat = cfg.getDouble("scoring.chef-hat-score-bonus", 5.0);
        scoreSpoiledPenalty = cfg.getDouble("scoring.spoiled-ingredient-penalty", -25.0);
        scoreVariance = cfg.getDouble("scoring.random-variance", 4.0);

        ConfigurationSection tSec = cfg.getConfigurationSection("tiers");
        if (tSec != null) {
            for (String key : tSec.getKeys(false)) {
                ConfigurationSection s = tSec.getConfigurationSection(key);
                if (s == null) continue;
                String id = key.toUpperCase(Locale.ROOT);
                QualityTierSpec tier = new QualityTierSpec(
                        id,
                        s.getDouble("min-score", 0.0),
                        s.getString("display-name", id),
                        s.getString("color", "<white>"),
                        s.getDouble("buff-power-multiplier", 1.0),
                        s.getDouble("buff-duration-multiplier", 1.0),
                        s.getInt("food-bonus", 0),
                        s.getDouble("xp-multiplier", 1.0)
                );
                qualityTiers.add(tier);
                qualityById.put(id, tier);
            }
            qualityTiers.sort(Comparator.comparingDouble(QualityTierSpec::minScore).reversed());
        }
    }

    private void loadBuffs(YamlConfiguration cfg) {
        if (cfg == null) return;
        maxBuffDurationSeconds = cfg.getInt("settings.max-duration-seconds", 900);
        chefHatDurationMult = cfg.getDouble("settings.chef-hat-duration-multiplier", 1.5);
        ConfigurationSection bSec = cfg.getConfigurationSection("buffs");
        if (bSec == null) return;
        for (String id : bSec.getKeys(false)) {
            ConfigurationSection s = bSec.getConfigurationSection(id);
            if (s == null) continue;
            List<PotionSpec> potions = new ArrayList<>();
            for (String raw : s.getStringList("potions")) {
                String[] parts = raw.split(":");
                if (parts.length >= 3) {
                    PotionEffectType pet = PotionEffectType.getByName(parts[0].trim().toUpperCase(Locale.ROOT));
                    if (pet != null) {
                        int amp = parseInt(parts[1].trim(), 0);
                        int dur = parseInt(parts[2].trim(), 300);
                        potions.add(new PotionSpec(pet, Math.max(0, amp), Math.max(10, dur)));
                    }
                }
            }
            buffsById.put(id.toLowerCase(Locale.ROOT), new FoodBuffSpec(
                    id.toLowerCase(Locale.ROOT),
                    s.getString("group", "SURVIVAL").toUpperCase(Locale.ROOT),
                    s.getString("display-name", id),
                    s.getInt("duration-seconds", 300),
                    Collections.unmodifiableList(potions),
                    s.getDouble("mana-regen-bonus", 0.0),
                    s.getDouble("fishing-luck-bonus", 0.0),
                    s.getDouble("elemental-resist-pct", 0.0)
            ));
        }
    }

    private void loadRecipes(YamlConfiguration cfg) {
        if (cfg == null) return;
        ConfigurationSection rSec = cfg.getConfigurationSection("recipes");
        if (rSec == null) return;
        for (String id : rSec.getKeys(false)) {
            ConfigurationSection s = rSec.getConfigurationSection(id);
            if (s == null) continue;
            List<String> ings = s.getStringList("ingredients").stream().map(String::trim).toList();
            String resId = s.getString("result-item-id", id).toLowerCase(Locale.ROOT);
            CookingRecipe recipe = new CookingRecipe(
                    id.toLowerCase(Locale.ROOT),
                    resId,
                    Math.max(1, s.getInt("result-amount", 1)),
                    s.getString("display-name", id),
                    StationType.fromString(s.getString("station", "COOKING_POT")),
                    Math.max(1, s.getInt("required-level", 1)),
                    s.getBoolean("needs-water", false),
                    HeatLevel.fromString(s.getString("heat", "MEDIUM")),
                    Math.max(0, s.getInt("min-time", 20)),
                    Math.max(0, s.getInt("ideal-time", 35)),
                    Math.max(0, s.getInt("max-time", 55)),
                    Math.max(0, s.getInt("stir-count", 1)),
                    Math.max(1, s.getInt("cooking-xp", 20)),
                    s.getString("buff-id", "").toLowerCase(Locale.ROOT),
                    s.getString("harvest-container", "").toUpperCase(Locale.ROOT),
                    ings,
                    s.getString("hint", "")
            );
            recipesById.put(recipe.id(), recipe);
            recipesByResult.put(resId, recipe);
        }
    }

    // =========================================================================
    // Ingredient Tag Matching & Recipe Lookup
    // =========================================================================

    public Set<String> getTagsForItemId(String itemId) {
        if (itemId == null) return Set.of();
        String low = itemId.toLowerCase(Locale.ROOT);
        Set<String> out = new LinkedHashSet<>();
        Set<String> configured = ingredientTags.get(low);
        if (configured != null) out.addAll(configured);

        if (plugin.getFishingManager() != null) {
            FishingManager.FishSpec fish = plugin.getFishingManager().getFish(low);
            if (fish != null) {
                out.addAll(fish.cookingTags());
            }
        }
        return out;
    }

    public boolean matchesIngredientReq(String itemId, String req) {
        if (itemId == null || req == null) return false;
        if (req.toLowerCase(Locale.ROOT).startsWith("tag:")) {
            String[] allowedTags = req.substring(4).toLowerCase(Locale.ROOT).split("\\|");
            Set<String> itemTags = getTagsForItemId(itemId);
            for (String allowed : allowedTags) {
                if (itemTags.contains(allowed.trim())) {
                    return true;
                }
            }
            return false;
        }
        return itemId.equalsIgnoreCase(req);
    }

    public boolean isSpoiledItem(String itemId) {
        return itemId != null && spoiledItems.contains(itemId.toLowerCase(Locale.ROOT));
    }

    public double extractIngredientQualityBonus(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return 0.0;
        if (plugin.getFishingManager() != null) {
            double fishBonus = plugin.getFishingManager().getFishCookingScoreBonus(stack);
            if (Math.abs(fishBonus) > 0.001) return fishBonus;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            Double stored = meta.getPersistentDataContainer().get(keyIngredientQuality, PersistentDataType.DOUBLE);
            if (stored != null) return stored;
        }
        return 0.0;
    }

    public void tagPreppedIngredientQuality(ItemStack stack, double qualityBonus) {
        if (stack == null || Math.abs(qualityBonus) < 0.01) return;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(keyIngredientQuality, PersistentDataType.DOUBLE, qualityBonus);
        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        String label = qualityBonus >= 15.0 ? "<gold>Hoàn Hảo</gold>"
                : qualityBonus >= 10.0 ? "<aqua>Xuất Sắc</aqua>"
                : qualityBonus >= 4.0 ? "<green>Tốt</green>"
                : "<gray>Kém</gray>";
        lore.add(plugin.getMessages().parse("<gray>• Phẩm chất sơ chế: " + label));
        meta.lore(lore);
        stack.setItemMeta(meta);
    }

    /**
     * Finds a recipe matching the station & unordered multiset of provided ingredients.
     * Order accuracy is scored separately in QualityEvaluation.
     */
    public CookingRecipe matchRecipe(StationType station, List<CookingInput> inputs) {
        if (inputs == null || inputs.isEmpty()) return null;
        for (CookingRecipe recipe : recipesById.values()) {
            if (recipe.station() != station) continue;
            if (recipe.ingredients().size() != inputs.size()) continue;
            if (matchesMultiset(inputs, recipe.ingredients())) {
                return recipe;
            }
        }
        return null;
    }

    private boolean matchesMultiset(List<CookingInput> inputs, List<String> reqs) {
        boolean[] used = new boolean[inputs.size()];
        return backtrackMatch(inputs, reqs, 0, used);
    }

    private boolean backtrackMatch(List<CookingInput> inputs, List<String> reqs, int reqIdx, boolean[] used) {
        if (reqIdx >= reqs.size()) return true;
        String req = reqs.get(reqIdx);
        for (int i = 0; i < inputs.size(); i++) {
            if (!used[i] && matchesIngredientReq(inputs.get(i).itemId(), req)) {
                used[i] = true;
                if (backtrackMatch(inputs, reqs, reqIdx + 1, used)) return true;
                used[i] = false;
            }
        }
        return false;
    }

    public boolean isOrderExact(List<CookingInput> inputs, List<String> reqs) {
        if (inputs.size() != reqs.size()) return false;
        for (int i = 0; i < reqs.size(); i++) {
            if (!matchesIngredientReq(inputs.get(i).itemId(), reqs.get(i))) {
                return false;
            }
        }
        return true;
    }

    // =========================================================================
    // Multi-Factor Quality Scoring & Cooking Level XP (Unit-Testable)
    // =========================================================================

    public QualityEvaluation evaluateQuality(CookingRecipe recipe, List<CookingInput> inputs,
                                             HeatLevel actualHeat, int elapsedSeconds, int actualStirs,
                                             int cookingLevel, boolean hasChefHat, Random rnd) {
        double score = scoreBase;

        // 1. Heat accuracy
        int heatDiff = Math.abs(actualHeat.rank() - recipe.heat().rank());
        boolean heatExact = (heatDiff == 0);
        if (recipe.station() != StationType.CUTTING_BOARD) {
            if (heatDiff == 0) score += scoreHeatExact;
            else if (heatDiff == 1) score += scoreHeatOff1;
            else score += scoreHeatOff2;
        }

        // 2. Time accuracy
        boolean timeOk = true;
        if (recipe.station() != StationType.CUTTING_BOARD && recipe.maxTime() > 0) {
            int idealWindow = Math.max(4, (recipe.maxTime() - recipe.minTime()) / 5);
            if (elapsedSeconds < recipe.minTime()) {
                timeOk = false;
                score += scoreTimeUnder;
            } else if (elapsedSeconds > recipe.maxTime()) {
                timeOk = false;
                double overRatio = Math.min(2.0, (double) (elapsedSeconds - recipe.maxTime()) / Math.max(10, recipe.maxTime() - recipe.minTime()));
                score += scoreTimeOver * (1.0 + overRatio * 0.6);
            } else if (Math.abs(elapsedSeconds - recipe.idealTime()) <= idealWindow) {
                score += scoreTimeIdeal;
            } else {
                score += scoreTimeAccept;
            }
        }

        // 3. Ingredient order accuracy
        boolean orderExact = isOrderExact(inputs, recipe.ingredients());
        score += orderExact ? scoreOrderCorrect : scoreOrderWrong;

        // 4. Stir / Flip action accuracy
        int stirDiff = Math.abs(actualStirs - recipe.stirCount());
        boolean actionsExact = (stirDiff == 0);
        if (stirDiff == 0) {
            score += scoreActionExact;
        } else {
            score += scoreActionMissEach * stirDiff;
        }

        // 5. Ingredient quality & spoiled penalty
        double ingBonusSum = 0.0;
        int ingCount = 0;
        for (CookingInput in : inputs) {
            if (in.spoiled()) {
                score += scoreSpoiledPenalty;
            }
            if (Math.abs(in.qualityScoreBonus()) > 0.01) {
                ingBonusSum += in.qualityScoreBonus();
                ingCount++;
            }
        }
        if (ingCount > 0) {
            score += Math.max(-18.0, Math.min(20.0, ingBonusSum / ingCount));
        }

        // 6. Cooking Level bonus/penalty (capped so level alone cannot guarantee Legendary)
        int lvlDiff = cookingLevel - recipe.requiredLevel();
        if (lvlDiff >= 0) {
            score += Math.min(scoreLevelMax, lvlDiff * scoreLevelPerAbove);
        } else {
            score += lvlDiff * Math.abs(scoreLevelBelow);
        }

        // 7. Chef Hat synergy
        if (hasChefHat) {
            score += scoreChefHat;
        }

        // 8. Small natural variance
        if (rnd != null && scoreVariance > 0.0) {
            score += (rnd.nextDouble() * 2.0 - 1.0) * scoreVariance;
        }

        // Hard clamp: if massively overcooked (> maxTime * 1.45), force BURNT
        if (recipe.station() != StationType.CUTTING_BOARD && recipe.maxTime() > 0
                && elapsedSeconds > (int) Math.round(recipe.maxTime() * 1.45)) {
            score = Math.min(score, 15.0);
        }

        QualityTierSpec tier = resolveQualityTier(score);
        // Legendary requires either level >= required + 2 OR excellent/pristine ingredient + exact technique
        if ("LEGENDARY".equals(tier.id()) && (!heatExact || !timeOk || !actionsExact)) {
            tier = qualityById.getOrDefault("EXCELLENT", tier);
        }
        return new QualityEvaluation(Math.round(score * 10.0) / 10.0, tier, orderExact, heatExact, timeOk, actionsExact);
    }

    public QualityTierSpec resolveQualityTier(double score) {
        for (QualityTierSpec tier : qualityTiers) {
            if (score >= tier.minScore()) {
                return tier;
            }
        }
        return qualityById.getOrDefault("BURNT",
                new QualityTierSpec("BURNT", -999, "<dark_gray>Cháy Khét</dark_gray>", "<dark_gray>", 0.0, 0.0, 0, 0.25));
    }

    public int getXpForNextLevel(int currentLevel) {
        int l = Math.max(1, currentLevel);
        return baseXp + (l - 1) * stepXp + (l - 1) * (l - 1) * quadXp;
    }

    public double computeDiminishingReturnsMultiplier(int priorTodayCount) {
        if (priorTodayCount < fullXpCooks) return 1.0;
        if (priorTodayCount < halfXpCooks) return 0.5;
        if (priorTodayCount < lowXpCooks) return 0.2;
        return 0.0;
    }

    public static int computeCookCoinReward(String qualityId, boolean isPrepStation) {
        if (isPrepStation) return 1;
        return switch (qualityId == null ? "NORMAL" : qualityId.toUpperCase(Locale.ROOT)) {
            case "BURNT" -> 0;
            case "LEGENDARY" -> 5;
            case "EXCELLENT" -> 3;
            case "GOOD" -> 2;
            default -> 1;
        };
    }

    public int awardCookingXp(Player player, CookingRecipe recipe, QualityTierSpec quality) {
        PlayerCookingStats stats = getStats(player.getUniqueId());
        long today = LocalDate.now().toEpochDay();
        if (stats.dailyResetDay != today) {
            stats.dailyResetDay = today;
            stats.dailyRecipeCounts.clear();
        }
        int priorCount = stats.dailyRecipeCounts.getOrDefault(recipe.id(), 0);
        double drMult = computeDiminishingReturnsMultiplier(priorCount);
        stats.dailyRecipeCounts.put(recipe.id(), priorCount + 1);
        stats.totalCooked++;
        if ("LEGENDARY".equals(quality.id())) {
            stats.legendaryDishes++;
        }

        int gained = (int) Math.round(recipe.cookingXp() * quality.xpMultiplier() * drMult);
        if (gained > 0 && stats.cookingLevel < maxCookingLevel) {
            stats.cookingXp += gained;
            int oldLevel = stats.cookingLevel;
            while (stats.cookingLevel < maxCookingLevel) {
                int need = getXpForNextLevel(stats.cookingLevel);
                if (stats.cookingXp >= need) {
                    stats.cookingXp -= need;
                    stats.cookingLevel++;
                } else {
                    break;
                }
            }
            if (stats.cookingLevel > oldLevel) {
                int levelUpCoins = (stats.cookingLevel - oldLevel) * 3;
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                profile.addCoins(levelUpCoins);
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.25f);
                plugin.getMessages().sendRaw(player,
                        "<gold><bold>🍲 LÊN CẤP ĐẦU BẾP!</bold></gold> <green>Cooking Level <yellow>"
                                + oldLevel + " → " + stats.cookingLevel + "</yellow></green> <gold>(+" + levelUpCoins + " Xu)</gold>!");
                // Notify newly unlocked recipes in Cookbook
                List<String> newlyUnlocked = new ArrayList<>();
                for (CookingRecipe r : recipesById.values()) {
                    if (r.requiredLevel() > oldLevel && r.requiredLevel() <= stats.cookingLevel) {
                        newlyUnlocked.add(r.displayName());
                    }
                }
                if (!newlyUnlocked.isEmpty()) {
                    plugin.getMessages().sendRaw(player,
                            "<aqua>📖 Sổ Tay Nấu Ăn (/et cook) mở khóa công thức mới: " + String.join("<gray>, </gray>", newlyUnlocked));
                }
            }
        }
        recordRecipeUnlock(player.getUniqueId(), recipe.id());
        saveStatsAsync(player.getUniqueId(), stats);
        return gained;
    }

    // =========================================================================
    // Dish Item Creation & Food Buff Consumption
    // =========================================================================

    public ItemStack createCookedDishItem(CookingRecipe recipe, QualityTierSpec quality) {
        ItemStack stack = plugin.getOraxenHook().createItem(recipe.resultItemId(), recipe.resultAmount());
        if (stack == null) return null;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(keyFoodQuality, PersistentDataType.STRING, quality.id());
        pdc.set(keyFoodRecipeId, PersistentDataType.STRING, recipe.id());
        if (!recipe.buffId().isEmpty()) {
            pdc.set(keyFoodBuffId, PersistentDataType.STRING, recipe.buffId());
        }

        meta.displayName(plugin.getMessages().parse(recipe.displayName() + " <dark_gray>[</dark_gray>" + quality.displayName() + "<dark_gray>]</dark_gray>"));

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gray>Phẩm chất chế biến: " + quality.displayName()));
        FoodBuffSpec buff = recipe.buffId().isEmpty() ? null : buffsById.get(recipe.buffId());
        if (buff != null) {
            if ("BURNT".equals(quality.id())) {
                lore.add(plugin.getMessages().parse("<dark_gray>• Món bị cháy khét — hồi rất ít đói, không có buff.</dark_gray>"));
            } else {
                int effDur = Math.min(maxBuffDurationSeconds, (int) Math.round(buff.durationSeconds() * quality.buffDurationMultiplier()));
                lore.add(plugin.getMessages().parse("<yellow>• Nhóm Buff: <aqua>" + formatBuffGroup(buff.group()) + "</aqua> <gray>(" + formatDuration(effDur) + ")</gray>"));
                lore.add(plugin.getMessages().parse("<green>• Hiệu ứng: <white>" + buff.displayName() + "</white>"));
                if (buff.manaRegenBonus() > 0) {
                    double effMana = Math.round(buff.manaRegenBonus() * quality.buffPowerMultiplier() * 10.0) / 10.0;
                    lore.add(plugin.getMessages().parse("<aqua>• +" + effMana + " Mana/giây</aqua>"));
                }
                if (buff.fishingLuckBonus() > 0) {
                    int pct = (int) Math.round(buff.fishingLuckBonus() * quality.buffPowerMultiplier() * 100);
                    lore.add(plugin.getMessages().parse("<aqua>• +" + pct + "% May Mắn Câu Cá</aqua>"));
                }
                if (buff.elementalResistPct() > 0) {
                    int pct = (int) Math.round(buff.elementalResistPct() * quality.buffPowerMultiplier() * 100);
                    lore.add(plugin.getMessages().parse("<light_purple>• +" + pct + "% Kháng Sát Thương Nguyên Tố</light_purple>"));
                }
            }
        }
        lore.add(plugin.getMessages().parse("<dark_gray>Món ăn EndlessTraveler · Không cộng dồn cùng nhóm Buff</dark_gray>"));
        meta.lore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

    public void handleConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        String id = plugin.getOraxenHook().getItemId(item);
        plugin.getQuestManager().handleProgress(player, QuestType.CONSUME_ITEM, id, 1);
        if (id == null) return;

        ItemMeta meta = item.getItemMeta();
        String qualityId = "NORMAL";
        String buffId = null;
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            String q = pdc.get(keyFoodQuality, PersistentDataType.STRING);
            if (q != null && qualityById.containsKey(q.toUpperCase(Locale.ROOT))) {
                qualityId = q.toUpperCase(Locale.ROOT);
            }
            buffId = pdc.get(keyFoodBuffId, PersistentDataType.STRING);
        }
        if (buffId == null || buffId.isEmpty()) {
            CookingRecipe r = recipesByResult.get(id.toLowerCase(Locale.ROOT));
            if (r != null && !r.buffId().isEmpty()) {
                buffId = r.buffId();
            }
        }
        if (buffId == null || buffId.isEmpty()) return;

        FoodBuffSpec buff = buffsById.get(buffId.toLowerCase(Locale.ROOT));
        if (buff == null) return;

        QualityTierSpec qTier = qualityById.getOrDefault(qualityId,
                new QualityTierSpec("NORMAL", 45, "<white>Thường</white>", "<white>", 1.0, 1.0, 1, 1.0));

        if ("BURNT".equals(qTier.id()) || qTier.buffDurationMultiplier() <= 0.0) {
            // Never poison or harm player for burnt food (per spec 4.6)
            plugin.getMessages().sendRaw(player, "<gray>Món ăn hơi khét nên không mang lại hiệu ứng buff.");
            return;
        }

        double chefMult = (plugin.getCrownManager() != null && plugin.getCrownManager().hasChefHat(player))
                ? chefHatDurationMult : 1.0;
        int effDurSec = Math.min(maxBuffDurationSeconds,
                (int) Math.round(buff.durationSeconds() * qTier.buffDurationMultiplier() * chefMult));
        double powerMult = qTier.buffPowerMultiplier();

        if (qTier.foodBonus() > 0) {
            player.setFoodLevel(Math.min(20, player.getFoodLevel() + qTier.foodBonus()));
            player.setSaturation(Math.min(player.getFoodLevel(), player.getSaturation() + qTier.foodBonus() * 0.6f));
        }

        applyBuffEffects(player, buff, qTier, powerMult, effDurSec);

        // Save active buff by group (replaces previous buff in SAME group; different groups stack safely!)
        long expiresAt = System.currentTimeMillis() + effDurSec * 1000L;
        ActiveFoodBuff active = new ActiveFoodBuff(buff.group(), buff.id(), qTier.id(), powerMult, expiresAt);
        getActiveBuffs(player.getUniqueId()).put(buff.group(), active);
        saveFoodBuffAsync(player.getUniqueId(), active);

        plugin.getMessages().sendRaw(player,
                "<green>🍽 Đã kích hoạt buff <gold>" + buff.displayName() + "</gold> <dark_gray>["
                        + formatBuffGroup(buff.group()) + " · " + formatDuration(effDurSec) + "]</dark_gray>!");
    }

    private void applyBuffEffects(Player player, FoodBuffSpec buff, QualityTierSpec qTier, double powerMult, int effDurSec) {
        // Apply potions with RPG-safe caps (never exceed amp +1 over base even on Legendary)
        int ampBonus = "LEGENDARY".equals(qTier.id()) ? 1 : 0;
        for (PotionSpec ps : buff.potions()) {
            int durSec = Math.min(effDurSec, (int) Math.round(ps.durationSeconds() * qTier.buffDurationMultiplier()));
            int amp = Math.min(2, ps.amplifier() + (ps.type() == PotionEffectType.STRENGTH || ps.type() == PotionEffectType.RESISTANCE ? 0 : ampBonus));
            player.addPotionEffect(new PotionEffect(ps.type(), durSec * 20, amp, true, true, true));
        }
        // Sync legacy food mana buff field on PlayerProfile for ProgressGui / SpellManager compatibility
        if (buff.manaRegenBonus() > 0.0) {
            PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
            double cappedMana = Math.min(8.0, buff.manaRegenBonus() * powerMult);
            profile.setFoodManaBuff(cappedMana, effDurSec * 1000L);
        }
    }

    public void restoreBuffsOnJoin(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, ActiveFoodBuff> buffs = getActiveBuffs(uuid);
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, ActiveFoodBuff>> it = buffs.entrySet().iterator();
        while (it.hasNext()) {
            ActiveFoodBuff ab = it.next().getValue();
            if (ab.expiresAt() <= now) {
                it.remove();
                deleteFoodBuffAsync(uuid, ab.group());
                continue;
            }
            FoodBuffSpec spec = buffsById.get(ab.buffId());
            QualityTierSpec q = qualityById.get(ab.qualityId());
            if (spec != null && q != null) {
                int remainSec = (int) Math.max(1L, (ab.expiresAt() - now) / 1000L);
                applyBuffEffects(player, spec, q, ab.powerMult(), remainSec);
            }
        }
    }

    public double getActiveFoodManaBonus(UUID uuid) {
        long now = System.currentTimeMillis();
        double total = 0.0;
        for (ActiveFoodBuff ab : getActiveBuffs(uuid).values()) {
            if (ab.expiresAt() <= now) continue;
            FoodBuffSpec spec = buffsById.get(ab.buffId());
            if (spec != null && spec.manaRegenBonus() > 0) {
                total = Math.max(total, spec.manaRegenBonus() * ab.powerMult());
            }
        }
        return Math.min(8.0, total);
    }

    public double getActiveFishingLuckBonus(UUID uuid) {
        long now = System.currentTimeMillis();
        double best = 0.0;
        for (ActiveFoodBuff ab : getActiveBuffs(uuid).values()) {
            if (ab.expiresAt() <= now) continue;
            FoodBuffSpec spec = buffsById.get(ab.buffId());
            if (spec != null && spec.fishingLuckBonus() > 0) {
                best = Math.max(best, spec.fishingLuckBonus() * ab.powerMult());
            }
        }
        return Math.min(0.25, best);
    }

    public double getActiveElementalResistPct(UUID uuid) {
        long now = System.currentTimeMillis();
        double best = 0.0;
        for (ActiveFoodBuff ab : getActiveBuffs(uuid).values()) {
            if (ab.expiresAt() <= now) continue;
            FoodBuffSpec spec = buffsById.get(ab.buffId());
            if (spec != null && spec.elementalResistPct() > 0) {
                best = Math.max(best, spec.elementalResistPct() * ab.powerMult());
            }
        }
        return Math.min(0.15, best); // hard cap 15% elemental resist from food
    }

    // =========================================================================
    // SQLite Persistence
    // =========================================================================

    public PlayerCookingStats getStats(UUID uuid) {
        return statsCache.computeIfAbsent(uuid, this::loadStatsFromDb);
    }

    public Map<String, ActiveFoodBuff> getActiveBuffs(UUID uuid) {
        return activeBuffsCache.computeIfAbsent(uuid, this::loadBuffsFromDb);
    }

    public Set<String> getUnlockedRecipeIds(UUID uuid) {
        return unlockedRecipesCache.computeIfAbsent(uuid, this::loadUnlockedRecipesFromDb);
    }

    public boolean isRecipeUnlockedForPlayer(UUID uuid, CookingRecipe recipe) {
        PlayerCookingStats stats = getStats(uuid);
        return stats.cookingLevel >= recipe.requiredLevel() || getUnlockedRecipeIds(uuid).contains(recipe.id());
    }

    private void recordRecipeUnlock(UUID uuid, String recipeId) {
        Set<String> set = getUnlockedRecipeIds(uuid);
        if (set.add(recipeId)) {
            long now = System.currentTimeMillis();
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                Connection conn = plugin.getDatabaseManager().getConnection();
                if (conn == null) return;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT OR IGNORE INTO player_recipe_unlocks (uuid, recipe_id, unlocked_at) VALUES (?, ?, ?)")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, recipeId);
                    ps.setLong(3, now);
                    ps.executeUpdate();
                } catch (SQLException ignored) {
                }
            });
        }
    }

    private PlayerCookingStats loadStatsFromDb(UUID uuid) {
        PlayerCookingStats stats = new PlayerCookingStats();
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return stats;
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM player_cooking_stats WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.cookingLevel = Math.max(1, rs.getInt("cooking_level"));
                    stats.cookingXp = Math.max(0, rs.getInt("cooking_xp"));
                    stats.totalCooked = Math.max(0, rs.getInt("total_cooked"));
                    stats.legendaryDishes = Math.max(0, rs.getInt("legendary_dishes"));
                    stats.dailyResetDay = rs.getLong("daily_reset_day");
                    String raw = rs.getString("daily_recipe_counts");
                    if (raw != null && !raw.isEmpty()) {
                        for (String line : raw.split("\n")) {
                            int idx = line.lastIndexOf('=');
                            if (idx > 0) {
                                stats.dailyRecipeCounts.put(line.substring(0, idx), parseInt(line.substring(idx + 1), 0));
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[Cooking] Lỗi đọc stats: " + e.getMessage());
        }
        return stats;
    }

    private void saveStatsAsync(UUID uuid, PlayerCookingStats stats) {
        int lvl = stats.cookingLevel, xp = stats.cookingXp, tc = stats.totalCooked, leg = stats.legendaryDishes;
        long day = stats.dailyResetDay;
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : stats.dailyRecipeCounts.entrySet()) {
            if (!sb.isEmpty()) sb.append('\n');
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        String dailyStr = sb.toString();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Connection conn = plugin.getDatabaseManager().getConnection();
            if (conn == null) return;
            String sql = """
                INSERT INTO player_cooking_stats (uuid, cooking_level, cooking_xp, total_cooked, legendary_dishes, daily_recipe_counts, daily_reset_day)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(uuid) DO UPDATE SET
                    cooking_level = excluded.cooking_level,
                    cooking_xp = excluded.cooking_xp,
                    total_cooked = excluded.total_cooked,
                    legendary_dishes = excluded.legendary_dishes,
                    daily_recipe_counts = excluded.daily_recipe_counts,
                    daily_reset_day = excluded.daily_reset_day
                """;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, uuid.toString());
                ps.setInt(2, lvl);
                ps.setInt(3, xp);
                ps.setInt(4, tc);
                ps.setInt(5, leg);
                ps.setString(6, dailyStr);
                ps.setLong(7, day);
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("[Cooking] Lỗi lưu stats: " + e.getMessage());
            }
        });
    }

    private Map<String, ActiveFoodBuff> loadBuffsFromDb(UUID uuid) {
        Map<String, ActiveFoodBuff> map = new ConcurrentHashMap<>();
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return map;
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM player_food_buffs WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String grp = rs.getString("buff_group");
                    map.put(grp, new ActiveFoodBuff(
                            grp,
                            rs.getString("buff_id"),
                            rs.getString("quality"),
                            rs.getDouble("power_mult"),
                            rs.getLong("expires_at")
                    ));
                }
            }
        } catch (SQLException ignored) {
        }
        return map;
    }

    private void saveFoodBuffAsync(UUID uuid, ActiveFoodBuff buff) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Connection conn = plugin.getDatabaseManager().getConnection();
            if (conn == null) return;
            String sql = """
                INSERT INTO player_food_buffs (uuid, buff_group, buff_id, quality, power_mult, expires_at)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(uuid, buff_group) DO UPDATE SET
                    buff_id = excluded.buff_id,
                    quality = excluded.quality,
                    power_mult = excluded.power_mult,
                    expires_at = excluded.expires_at
                """;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, uuid.toString());
                ps.setString(2, buff.group());
                ps.setString(3, buff.buffId());
                ps.setString(4, buff.qualityId());
                ps.setDouble(5, buff.powerMult());
                ps.setLong(6, buff.expiresAt());
                ps.executeUpdate();
            } catch (SQLException ignored) {
            }
        });
    }

    private void deleteFoodBuffAsync(UUID uuid, String group) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Connection conn = plugin.getDatabaseManager().getConnection();
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM player_food_buffs WHERE uuid = ? AND buff_group = ?")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, group);
                ps.executeUpdate();
            } catch (SQLException ignored) {
            }
        });
    }

    private Set<String> loadUnlockedRecipesFromDb(UUID uuid) {
        Set<String> set = ConcurrentHashMap.newKeySet();
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return set;
        try (PreparedStatement ps = conn.prepareStatement("SELECT recipe_id FROM player_recipe_unlocks WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    set.add(rs.getString("recipe_id"));
                }
            }
        } catch (SQLException ignored) {
        }
        return set;
    }

    public void cleanup(UUID uuid) {
        statsCache.remove(uuid);
        activeBuffsCache.remove(uuid);
        unlockedRecipesCache.remove(uuid);
    }

    // =========================================================================
    // Getters & Formatting Helpers
    // =========================================================================

    public StationType getStationTypeForItem(String itemId) {
        return itemId == null ? null : stationItems.get(itemId.toLowerCase(Locale.ROOT));
    }

    public String getStationItemId(StationType type) {
        for (Map.Entry<String, StationType> e : stationItems.entrySet()) {
            if (e.getValue() == type) return e.getKey();
        }
        return switch (type) {
            case GRILL -> "et_station_grill";
            case CUTTING_BOARD -> "et_station_cutting_board";
            default -> "et_station_cooking_pot";
        };
    }

    public boolean isKnife(String itemId) { return itemId != null && itemId.equalsIgnoreCase(knifeItemId); }
    public boolean isLadle(String itemId) { return itemId != null && itemId.equalsIgnoreCase(ladleItemId); }
    public String getKnifeItemId() { return knifeItemId; }
    public String getLadleItemId() { return ladleItemId; }

    public Collection<CookingRecipe> getAllRecipes() { return Collections.unmodifiableCollection(recipesById.values()); }
    public CookingRecipe getRecipe(String id) { return id == null ? null : recipesById.get(id.toLowerCase(Locale.ROOT)); }
    public CookingRecipe getRecipeByResult(String resId) { return resId == null ? null : recipesByResult.get(resId.toLowerCase(Locale.ROOT)); }
    public Map<String, FoodBuffSpec> getAllBuffs() { return Collections.unmodifiableMap(buffsById); }
    public FoodBuffSpec getBuff(String id) { return id == null ? null : buffsById.get(id.toLowerCase(Locale.ROOT)); }
    public QualityTierSpec getQuality(String id) { return id == null ? null : qualityById.get(id.toUpperCase(Locale.ROOT)); }
    public int getMaxCookingLevel() { return maxCookingLevel; }

    public String formatIngredientRequirement(String req) {
        if (req == null) return "";
        if (req.toLowerCase(Locale.ROOT).startsWith("tag:")) {
            String tag = req.substring(4).toLowerCase(Locale.ROOT);
            if (tag.contains("|")) return "Cá Bất Kỳ";
            return switch (tag) {
                case "fish_river" -> "Cá Sông Bất Kỳ";
                case "fish_ocean" -> "Cá Đại Dương Bất Kỳ";
                case "fish_swamp" -> "Cá Đầm Lầy Bất Kỳ";
                case "fish_cave" -> "Cá Hang Động Bất Kỳ";
                case "fish_nether" -> "Cá Địa Ngục Bất Kỳ";
                case "fish_end" -> "Cá The End Bất Kỳ";
                case "fish_legendary" -> "Cá Huyền Thoại Bất Kỳ";
                case "fish_rare" -> "Cá Hiếm Bất Kỳ";
                case "fish_common" -> "Cá Phổ Thông Bất Kỳ";
                default -> tag;
            };
        }
        return plugin.getOraxenHook().friendlyName(req);
    }

    public static String formatBuffGroup(String group) {
        if (group == null) return "Sinh Tồn";
        return switch (group.toUpperCase(Locale.ROOT)) {
            case "SURVIVAL" -> "Sinh Tồn";
            case "MANA" -> "Ma Lực";
            case "COMBAT" -> "Chiến Đấu";
            case "MOBILITY" -> "Linh Hoạt";
            case "EXPLORATION" -> "Khám Phá";
            case "ELEMENTAL_RES" -> "Kháng Nguyên Tố";
            default -> group;
        };
    }

    public static String formatDuration(int seconds) {
        int min = seconds / 60;
        int sec = seconds % 60;
        return sec == 0 ? (min + " phút") : (min + "p" + sec + "s");
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
