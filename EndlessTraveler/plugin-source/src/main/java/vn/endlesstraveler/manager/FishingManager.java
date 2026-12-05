package vn.endlesstraveler.manager;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;
import vn.endlesstraveler.util.InventoryUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class FishingManager {

    public record RaritySpec(
            String id,
            String displayName,
            String color,
            double weight,
            double valueMultiplier,
            int expReward,
            double manaReward,
            double maxEffectiveShare
    ) {}

    public record FishQualitySpec(
            String id,
            String displayName,
            double weight,
            double valueMultiplier,
            double cookingScoreBonus
    ) {}

    public record FishSpec(
            String id,
            String itemId,
            String displayName,
            String description,
            String rarity,
            String category,
            double weight,
            List<String> worlds,
            List<String> biomes,
            int minY,
            int maxY,
            String time,
            String weather,
            double nightMultiplier,
            double rainMultiplier,
            String fishingType,
            double minWeight,
            double maxWeight,
            double baseValue,
            double vaultBonus,
            List<String> cookingTags
    ) {}

    public record RodSpec(
            String id,
            String displayName,
            int tier,
            double rarityWeightBonus,
            double biteSpeedBonus,
            double sizeBonus,
            double qualityBonus,
            String biomeSpecialty,
            double specialtyWeightMult,
            boolean lavaFishing,
            int maxUpgradeLevel,
            String unlockHint
    ) {}

    public record RodBranchSpec(
            String id,
            String displayName,
            String description,
            double rarityPerLevel,
            double sizePerLevel,
            double qualityPerLevel,
            double bitePerLevel,
            double specialtyPerLevel
    ) {}

    public record EffectiveRodStats(
            RodSpec base,
            String branch,
            int upgradeLevel,
            double rarityWeightBonus,
            double biteSpeedBonus,
            double sizeBonus,
            double qualityBonus,
            double specialtyWeightMult
    ) {}

    public record BaitSpec(
            String id,
            String displayName,
            String description,
            double biteSpeedBonus,
            double sizeBonus,
            double qualityBonus,
            Map<String, Double> rarityMultipliers,
            Map<String, Double> categoryMultipliers,
            double nightBonus
    ) {}

    public record FishingContext(
            String worldEnvironment,
            String worldName,
            String biomeKey,
            int y,
            boolean isNight,
            boolean isRaining,
            boolean isLava,
            int streak,
            int luckOfTheSeaLevel,
            double foodFishingLuckBonus,
            EffectiveRodStats rod,
            BaitSpec bait
    ) {}

    public record CodexEntry(
            String speciesId,
            long firstCaughtAt,
            int totalCaught,
            double largestWeight,
            String bestQuality
    ) {}

    public static class PlayerFishingStats {
        public int totalCaught;
        public int bestStreak;
        public double largestWeight;
        public String largestSpecies = "";
        public double totalSoldVault;
        public int legendaryCaught;
    }

    private static final List<String> QUALITY_ORDER = List.of("POOR", "NORMAL", "FINE", "EXCELLENT", "PRISTINE");
    private static final List<String> RARITY_ORDER = List.of("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY");

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey keySpecies;
    private final NamespacedKey keyRarity;
    private final NamespacedKey keyWeight;
    private final NamespacedKey keyQuality;
    private final NamespacedKey keyCaughtValid;
    private final NamespacedKey keyCatcherUuid;
    private final NamespacedKey keyCatcherName;
    private final NamespacedKey keyCaughtAt;
    private final NamespacedKey keyIsRecord;
    private final NamespacedKey keyRodBranch;
    private final NamespacedKey keyRodLevel;

    private final Map<String, RaritySpec> rarities = new LinkedHashMap<>();
    private final Map<String, FishQualitySpec> qualities = new LinkedHashMap<>();
    private final Map<String, FishSpec> fishById = new LinkedHashMap<>();
    private final Map<String, RodSpec> rodsById = new LinkedHashMap<>();
    private final Map<String, RodBranchSpec> branchesById = new LinkedHashMap<>();
    private final Map<String, BaitSpec> baitsById = new LinkedHashMap<>();

    private double customFishBaseChance = 0.62;
    private double customFishMaxChance = 0.92;
    private long streakTimeoutMs = 90_000L;
    private double maxBiteSpeedReduction = 0.35;
    private double maxSizeBonus = 0.45;
    private double maxQualityBonus = 0.50;
    private double upgradeBaseVault = 250.0;
    private double upgradeVaultPerLevel = 200.0;
    private double upgradeResetVault = 150.0;
    private int upgradeRareFishFromLevel = 3;

    private final Map<UUID, Integer> fishStreak = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastFishMs = new ConcurrentHashMap<>();
    private final Map<UUID, PlayerFishingStats> statsCache = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, CodexEntry>> codexCache = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> lavaFishingTasks = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> lavaBiteReady = new ConcurrentHashMap<>();

    public FishingManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.keySpecies = new NamespacedKey(plugin, "et_fish_species");
        this.keyRarity = new NamespacedKey(plugin, "et_fish_rarity");
        this.keyWeight = new NamespacedKey(plugin, "et_fish_weight");
        this.keyQuality = new NamespacedKey(plugin, "et_fish_quality");
        this.keyCaughtValid = new NamespacedKey(plugin, "et_fish_caught_valid");
        this.keyCatcherUuid = new NamespacedKey(plugin, "et_fish_catcher_uuid");
        this.keyCatcherName = new NamespacedKey(plugin, "et_fish_catcher_name");
        this.keyCaughtAt = new NamespacedKey(plugin, "et_fish_caught_at");
        this.keyIsRecord = new NamespacedKey(plugin, "et_fish_is_record");
        this.keyRodBranch = new NamespacedKey(plugin, "et_rod_branch");
        this.keyRodLevel = new NamespacedKey(plugin, "et_rod_level");
        reload();
    }

    public synchronized void reload() {
        rarities.clear();
        qualities.clear();
        fishById.clear();
        rodsById.clear();
        branchesById.clear();
        baitsById.clear();

        loadRarities(plugin.getConfigManager().getFishingRarities());
        loadRods(plugin.getConfigManager().getFishingRods());
        loadBaits(plugin.getConfigManager().getFishingBaits());
        loadFish(plugin.getConfigManager().getFishingFish());

        plugin.getLogger().info("[Fishing] Đã nạp " + fishById.size() + " loài cá, "
                + rodsById.size() + " cần câu, " + baitsById.size() + " loại mồi.");
    }

    private void loadRarities(YamlConfiguration cfg) {
        if (cfg == null) return;
        ConfigurationSection rSec = cfg.getConfigurationSection("rarities");
        if (rSec != null) {
            for (String key : rSec.getKeys(false)) {
                ConfigurationSection s = rSec.getConfigurationSection(key);
                if (s == null) continue;
                String id = key.toUpperCase(Locale.ROOT);
                rarities.put(id, new RaritySpec(
                        id,
                        s.getString("display-name", id),
                        s.getString("color", "<white>"),
                        Math.max(0.1, s.getDouble("weight", 10.0)),
                        Math.max(0.1, s.getDouble("value-multiplier", 1.0)),
                        Math.max(0, s.getInt("exp-reward", 5)),
                        Math.max(0.0, s.getDouble("mana-reward", 5.0)),
                        Math.max(0.02, Math.min(1.0, s.getDouble("max-effective-share", 1.0)))
                ));
            }
        }
        ConfigurationSection qSec = cfg.getConfigurationSection("qualities");
        if (qSec != null) {
            for (String key : qSec.getKeys(false)) {
                ConfigurationSection s = qSec.getConfigurationSection(key);
                if (s == null) continue;
                String id = key.toUpperCase(Locale.ROOT);
                qualities.put(id, new FishQualitySpec(
                        id,
                        s.getString("display-name", id),
                        Math.max(0.1, s.getDouble("weight", 10.0)),
                        Math.max(0.1, s.getDouble("value-multiplier", 1.0)),
                        s.getDouble("cooking-score-bonus", 0.0)
                ));
            }
        }
    }

    private void loadRods(YamlConfiguration cfg) {
        if (cfg == null) return;
        ConfigurationSection rSec = cfg.getConfigurationSection("rods");
        if (rSec != null) {
            for (String id : rSec.getKeys(false)) {
                ConfigurationSection s = rSec.getConfigurationSection(id);
                if (s == null) continue;
                rodsById.put(id.toLowerCase(Locale.ROOT), new RodSpec(
                        id.toLowerCase(Locale.ROOT),
                        s.getString("display-name", id),
                        s.getInt("tier", 1),
                        s.getDouble("rarity-weight-bonus", 0.0),
                        s.getDouble("bite-speed-bonus", 0.0),
                        s.getDouble("size-bonus", 0.0),
                        s.getDouble("quality-bonus", 0.0),
                        s.getString("biome-specialty", "").toUpperCase(Locale.ROOT),
                        s.getDouble("specialty-weight-mult", 1.0),
                        s.getBoolean("lava-fishing", false),
                        Math.max(0, s.getInt("max-upgrade-level", 5)),
                        s.getString("unlock-hint", "")
                ));
            }
        }
        ConfigurationSection bSec = cfg.getConfigurationSection("upgrade-branches");
        if (bSec != null) {
            for (String key : bSec.getKeys(false)) {
                ConfigurationSection s = bSec.getConfigurationSection(key);
                if (s == null) continue;
                String id = key.toUpperCase(Locale.ROOT);
                branchesById.put(id, new RodBranchSpec(
                        id,
                        s.getString("display-name", id),
                        s.getString("description", ""),
                        s.getDouble("rarity-per-level", 0.0),
                        s.getDouble("size-per-level", 0.0),
                        s.getDouble("quality-per-level", 0.0),
                        s.getDouble("bite-per-level", 0.0),
                        s.getDouble("specialty-per-level", 0.0)
                ));
            }
        }
        upgradeBaseVault = cfg.getDouble("upgrade-costs.base-vault", 250.0);
        upgradeVaultPerLevel = cfg.getDouble("upgrade-costs.vault-per-level", 200.0);
        upgradeResetVault = cfg.getDouble("upgrade-costs.reset-vault", 150.0);
        upgradeRareFishFromLevel = cfg.getInt("upgrade-costs.require-rare-fish-from-level", 3);
    }

    private void loadBaits(YamlConfiguration cfg) {
        if (cfg == null) return;
        ConfigurationSection sec = cfg.getConfigurationSection("baits");
        if (sec == null) return;
        for (String id : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(id);
            if (s == null) continue;
            Map<String, Double> rMults = new LinkedHashMap<>();
            ConfigurationSection rm = s.getConfigurationSection("rarity-multipliers");
            if (rm != null) {
                for (String rk : rm.getKeys(false)) {
                    rMults.put(rk.toUpperCase(Locale.ROOT), rm.getDouble(rk, 1.0));
                }
            }
            Map<String, Double> cMults = new LinkedHashMap<>();
            ConfigurationSection cm = s.getConfigurationSection("category-multipliers");
            if (cm != null) {
                for (String ck : cm.getKeys(false)) {
                    cMults.put(ck.toUpperCase(Locale.ROOT), cm.getDouble(ck, 1.0));
                }
            }
            baitsById.put(id.toLowerCase(Locale.ROOT), new BaitSpec(
                    id.toLowerCase(Locale.ROOT),
                    s.getString("display-name", id),
                    s.getString("description", ""),
                    s.getDouble("bite-speed-bonus", 0.0),
                    s.getDouble("size-bonus", 0.0),
                    s.getDouble("quality-bonus", 0.0),
                    Collections.unmodifiableMap(rMults),
                    Collections.unmodifiableMap(cMults),
                    s.getDouble("night-bonus", 1.0)
            ));
        }
    }

    private void loadFish(YamlConfiguration cfg) {
        if (cfg == null) return;
        customFishBaseChance = cfg.getDouble("settings.custom-fish-base-chance", 0.62);
        customFishMaxChance = cfg.getDouble("settings.custom-fish-max-chance", 0.92);
        streakTimeoutMs = cfg.getLong("settings.streak-timeout-ms", 90_000L);
        maxBiteSpeedReduction = cfg.getDouble("settings.max-bite-speed-reduction", 0.35);
        maxSizeBonus = cfg.getDouble("settings.max-size-bonus", 0.45);
        maxQualityBonus = cfg.getDouble("settings.max-quality-bonus", 0.50);

        ConfigurationSection sec = cfg.getConfigurationSection("fish");
        if (sec == null) return;
        for (String id : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(id);
            if (s == null) continue;
            List<String> worlds = s.getStringList("worlds").stream().map(w -> w.toUpperCase(Locale.ROOT)).toList();
            List<String> biomes = s.getStringList("biomes").stream().map(b -> b.toLowerCase(Locale.ROOT)).toList();
            List<String> tags = s.getStringList("cooking-tags").stream().map(t -> t.toLowerCase(Locale.ROOT)).toList();
            String key = id.toLowerCase(Locale.ROOT);
            fishById.put(key, new FishSpec(
                    key,
                    s.getString("item-id", key).toLowerCase(Locale.ROOT),
                    s.getString("display-name", key),
                    s.getString("description", ""),
                    s.getString("rarity", "COMMON").toUpperCase(Locale.ROOT),
                    s.getString("category", "RIVER").toUpperCase(Locale.ROOT),
                    Math.max(0.1, s.getDouble("weight", 10.0)),
                    worlds,
                    biomes,
                    s.getInt("min-y", -128),
                    s.getInt("max-y", 320),
                    s.getString("time", "ANY").toUpperCase(Locale.ROOT),
                    s.getString("weather", "ANY").toUpperCase(Locale.ROOT),
                    Math.max(0.1, s.getDouble("night-multiplier", 1.0)),
                    Math.max(0.1, s.getDouble("rain-multiplier", 1.0)),
                    s.getString("fishing-type", "WATER").toUpperCase(Locale.ROOT),
                    Math.max(0.1, s.getDouble("min-weight", 0.5)),
                    Math.max(0.2, s.getDouble("max-weight", 5.0)),
                    Math.max(1.0, s.getDouble("base-value", 25.0)),
                    Math.max(0.0, s.getDouble("vault-bonus", 0.0)),
                    tags
            ));
        }
    }

    // =========================================================================
    // Fishing Event Handling
    // =========================================================================

    public void handleFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        ItemStack rodItem = getActiveRod(player);
        EffectiveRodStats rodStats = resolveRodStats(rodItem);
        BaitSpec previewBait = findActiveBait(player, false);

        if (event.getState() == PlayerFishEvent.State.FISHING) {
            cancelLavaTask(uuid);
            int streak = fishStreak.getOrDefault(uuid, 0);
            double reduction = 0.0;
            if (player.getWorld().hasStorm() || streak >= 3) {
                reduction += 0.20;
            }
            if (rodStats != null) {
                reduction += rodStats.biteSpeedBonus();
            }
            if (previewBait != null) {
                reduction += previewBait.biteSpeedBonus();
            }
            reduction = Math.min(maxBiteSpeedReduction, Math.max(0.0, reduction));
            if (reduction > 0.001) {
                FishHook hook = event.getHook();
                double factor = 1.0 - reduction;
                int newMin = Math.max(20, (int) Math.round(hook.getMinWaitTime() * factor));
                int newMax = Math.max(newMin, (int) Math.round(hook.getMaxWaitTime() * factor));
                hook.setMinWaitTime(newMin);
                hook.setMaxWaitTime(newMax);
            }

            // Support Nether lava fishing when holding a lava-fishing rod
            if (rodStats != null && rodStats.base().lavaFishing()
                    && player.getWorld().getEnvironment() == World.Environment.NETHER) {
                scheduleLavaFishingCheck(player, event.getHook(), rodStats, previewBait);
            }
            return;
        }

        if (event.getState() == PlayerFishEvent.State.REEL_IN) {
            if (Boolean.TRUE.equals(lavaBiteReady.remove(uuid))) {
                cancelLavaTask(uuid);
                processCatch(player, rodItem, rodStats, true, null);
                return;
            }
            cancelLavaTask(uuid);
            return;
        }

        if (event.getState() == PlayerFishEvent.State.FAILED_ATTEMPT
                || event.getState() == PlayerFishEvent.State.IN_GROUND) {
            cancelLavaTask(uuid);
            return;
        }

        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        cancelLavaTask(uuid);
        processCatch(player, rodItem, rodStats, false, event.getCaught());
    }

    private void scheduleLavaFishingCheck(Player player, FishHook hook, EffectiveRodStats rodStats, BaitSpec bait) {
        UUID uuid = player.getUniqueId();
        int baseTicks = ThreadLocalRandom.current().nextInt(90, 190);
        double speedRed = Math.min(maxBiteSpeedReduction, rodStats.biteSpeedBonus() + (bait != null ? bait.biteSpeedBonus() : 0.0));
        int waitTicks = Math.max(40, (int) Math.round(baseTicks * (1.0 - speedRed)));
        final int[] elapsed = {0};
        final boolean[] inLava = {false};

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || !hook.isValid() || hook.isDead()) {
                cancelLavaTask(uuid);
                return;
            }
            Location loc = hook.getLocation();
            Material below = loc.getBlock().getType();
            Material below1 = loc.clone().subtract(0, 0.4, 0).getBlock().getType();
            if (below == Material.LAVA || below1 == Material.LAVA) {
                hook.setFireTicks(0);
                inLava[0] = true;
                elapsed[0] += 10;
                if (elapsed[0] % 20 == 0) {
                    loc.getWorld().spawnParticle(Particle.LAVA, loc.clone().add(0, 0.25, 0), 3, 0.2, 0.1, 0.2, 0.01);
                }
                if (elapsed[0] >= waitTicks && !Boolean.TRUE.equals(lavaBiteReady.get(uuid))) {
                    lavaBiteReady.put(uuid, true);
                    loc.getWorld().spawnParticle(Particle.FLAME, loc.clone().add(0, 0.3, 0), 14, 0.3, 0.2, 0.3, 0.04);
                    player.playSound(player.getLocation(), Sound.BLOCK_LAVA_POP, 1.0f, 1.5f);
                    player.sendActionBar(plugin.getMessages().parse(
                            "<gold><bold>🔥 CÁ DUNG NHAM CẮN CÂU! Kéo cần ngay!</bold></gold>"));
                } else if (elapsed[0] >= waitTicks + 50) {
                    lavaBiteReady.remove(uuid);
                    elapsed[0] = 0;
                    player.sendActionBar(plugin.getMessages().parse("<red>Cá dung nham đã vuột mất...</red>"));
                }
            } else if (inLava[0]) {
                cancelLavaTask(uuid);
            }
        }, 10L, 10L);
        lavaFishingTasks.put(uuid, task);
    }

    private void cancelLavaTask(UUID uuid) {
        lavaBiteReady.remove(uuid);
        BukkitTask prev = lavaFishingTasks.remove(uuid);
        if (prev != null) prev.cancel();
    }

    private void deliverCatchItem(Player player, ItemStack reward, Entity caughtEntity) {
        if (reward == null || reward.getType().isAir()) return;
        if (caughtEntity instanceof org.bukkit.entity.Item itemEntity) {
            itemEntity.setItemStack(reward);
        } else {
            InventoryUtil.giveOrDrop(plugin, player, reward);
        }
    }

    private void processCatch(Player player, ItemStack rodItem, EffectiveRodStats rodStats, boolean isLava, Entity caughtEntity) {
        UUID uuid = player.getUniqueId();
        plugin.getQuestManager().handleProgress(player, QuestType.FISH_COUNT, "ANY", 1);

        long now = System.currentTimeMillis();
        long prev = lastFishMs.getOrDefault(uuid, 0L);
        int streak = (now - prev <= streakTimeoutMs) ? fishStreak.getOrDefault(uuid, 0) + 1 : 1;
        fishStreak.put(uuid, streak);
        lastFishMs.put(uuid, now);

        int luckLevel = rodItem != null ? rodItem.getEnchantmentLevel(Enchantment.LUCK_OF_THE_SEA) : 0;
        boolean storming = player.getWorld().hasStorm();
        long time = player.getWorld().getTime();
        boolean isNight = time >= 13000L && time <= 23000L;
        double foodLuck = plugin.getCookingManager() != null
                ? plugin.getCookingManager().getActiveFishingLuckBonus(uuid) : 0.0;

        BaitSpec usedBait = findActiveBait(player, true);

        FishingContext ctx = new FishingContext(
                player.getWorld().getEnvironment().name(),
                player.getWorld().getName(),
                player.getLocation().getBlock().getBiome().getKey().getKey().toLowerCase(Locale.ROOT),
                player.getLocation().getBlockY(),
                isNight,
                storming,
                isLava,
                streak,
                luckLevel,
                foodLuck,
                rodStats,
                usedBait
        );

        double rareBonus = SurvivalManager.computeRareChanceBonus(streak, storming, luckLevel);
        double bonusMult = 1.0 + rareBonus;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(uuid, player.getName());
        double manaGain = streak >= 5 ? 10.0 : 5.0;
        if (streak >= 5) {
            player.giveExp(15);
        }

        // 1. Check Abyssal Treasure Chest (preserves v2.2.1 treasure mechanic)
        boolean deepOrRealm = isDeepOrSpecialRealm(player);
        double chestChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-chest-chance", 0.08) * bonusMult;
        if (!deepOrRealm) {
            chestChance = (streak >= 6) ? chestChance * 0.50 : 0.0;
        }
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        if (!isLava && rnd.nextDouble() < chestChance) {
            ItemStack chest = plugin.getOraxenHook().createItem("et_abyss_chest", 1);
            if (chest != null) {
                deliverCatchItem(player, chest, caughtEntity);
                manaGain = 25.0;
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.3f);
                player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.0, 0), 18, 0.4, 0.4, 0.4, 0.08);
                plugin.getMessages().send(player, "fish-legendary", Map.of(
                        "item", plugin.getOraxenHook().friendlyName("et_abyss_chest")
                ));
                finishCatch(player, profile, manaGain, streak, bonusMult, isNight, storming, usedBait);
                return;
            }
        }

        // 2. Roll Custom RPG Fish (100% replaces the vanilla caught item so players receive exactly 1 fish!)
        List<FishSpec> validPool = filterValidFish(ctx, fishById.values());
        if (!validPool.isEmpty()) {
            FishSpec caught = selectWeightedSpecies(validPool, rarities, ctx, rnd);
            if (caught != null) {
                double sizeBonus = Math.min(maxSizeBonus,
                        (rodStats != null ? rodStats.sizeBonus() : 0.0)
                                + (usedBait != null ? usedBait.sizeBonus() : 0.0)
                                + Math.min(0.10, streak * 0.01));
                double qualityBonus = Math.min(maxQualityBonus,
                        (rodStats != null ? rodStats.qualityBonus() : 0.0)
                                + (usedBait != null ? usedBait.qualityBonus() : 0.0)
                                + Math.min(0.08, luckLevel * 0.025)
                                + foodLuck * 0.5);

                double weightKg = rollFishWeightKg(caught, sizeBonus, rnd);
                FishQualitySpec quality = rollFishQuality(qualities, qualityBonus, rnd);
                RaritySpec rSpec = rarities.getOrDefault(caught.rarity(),
                        new RaritySpec("COMMON", "<white>Phổ Thông</white>", "<white>", 55, 1.0, 4, 5.0, 1.0));

                CodexEntry prevEntry = getCodex(uuid).get(caught.id());
                boolean isRecord = prevEntry == null || weightKg > prevEntry.largestWeight();

                ItemStack fishItem = createFishItem(caught, weightKg, quality, true,
                        uuid, player.getName(), now, isRecord);
                if (fishItem != null) {
                    deliverCatchItem(player, fishItem, caughtEntity);
                }

                // Record Codex & Stats (legitimate catch only!)
                boolean isNewDiscovery = recordValidCatch(uuid, caught, weightKg, quality.id(), streak);

                if (plugin.getCookingManager() != null) {
                    plugin.getCookingManager().checkHiddenRecipeDiscoveries(
                            player,
                            new CookingManager.DiscoveryCheckContext(
                                    caught.id(),
                                    caught.rarity(),
                                    quality.id(),
                                    ctx.worldEnvironment(),
                                    ctx.biomeKey(),
                                    isNight,
                                    storming
                            )
                    );
                }

                manaGain = Math.max(manaGain, rSpec.manaReward());
                if (rSpec.expReward() > 0) {
                    player.giveExp(rSpec.expReward());
                }
                if (caught.vaultBonus() > 0 && plugin.getVaultHook().isAvailable()) {
                    plugin.getVaultHook().deposit(player, caught.vaultBonus());
                }
                int coinReward = computeCatchCoinReward(rSpec.id(), quality.id(), isNewDiscovery);
                if (coinReward > 0) {
                    profile.addCoins(coinReward);
                }

                notifyFishCatch(player, caught, rSpec, quality, weightKg, isNewDiscovery, coinReward);
                finishCatch(player, profile, manaGain, streak, bonusMult, isNight, storming, usedBait);
                return;
            }
        }

        // 3. Vanilla fallback bonus (guarantees +1 Xu on every catch + 10% herb bonus)
        if (rnd.nextDouble() < 0.10) {
            ItemStack herb = plugin.getOraxenHook().createItem("et_herb_vital", 1);
            if (herb != null) InventoryUtil.giveOrDrop(plugin, player, herb);
        }
        profile.addCoins(1);
        plugin.getMessages().sendRaw(player, "<aqua>🎣 Câu cá thành công: <gold>+1 Xu</gold>");
        finishCatch(player, profile, manaGain, streak, bonusMult, isNight, storming, usedBait);
    }

    public static int computeCatchCoinReward(String rarityId, String qualityId, boolean isNewDiscovery) {
        int base = switch (rarityId == null ? "COMMON" : rarityId.toUpperCase(Locale.ROOT)) {
            case "LEGENDARY" -> 5;
            case "EPIC" -> 3;
            case "RARE" -> 2;
            default -> 1;
        };
        if ("PERFECT".equalsIgnoreCase(qualityId)) {
            base += 1;
        }
        if (isNewDiscovery) {
            base += 2;
        }
        return base;
    }

    private void notifyFishCatch(Player player, FishSpec fish, RaritySpec rarity, FishQualitySpec quality,
                                 double weightKg, boolean isNewDiscovery, int coinReward) {
        String coinSuffix = coinReward > 0 ? " <gold>(+" + coinReward + " Xu)</gold>" : "";
        String formatted = String.format(Locale.US, "%s%s</%s> <yellow>(%.2f kg · %s)</yellow>%s",
                rarity.color(), fish.displayName(), stripTagName(rarity.color()), weightKg, quality.displayName(), coinSuffix);
        switch (rarity.id()) {
            case "LEGENDARY" -> {
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
                player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.0, 0), 22, 0.5, 0.4, 0.5, 0.08);
                plugin.getMessages().send(player, "fish-legendary", Map.of("item", formatted));
            }
            case "EPIC" -> {
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.35f);
                player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1.0, 0), 14, 0.4, 0.3, 0.4, 0.03);
                String vStr = fish.vaultBonus() > 0 && plugin.getVaultHook().isAvailable()
                        ? plugin.getVaultHook().format(fish.vaultBonus())
                        : "0 Vault";
                plugin.getMessages().send(player, "fish-epic", Map.of("item", formatted, "vault", vStr));
            }
            case "RARE" -> {
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.85f, 1.4f);
                player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1.0, 0), 10, 0.3, 0.3, 0.3, 0.02);
                plugin.getMessages().send(player, "fish-bonus", Map.of("item", formatted));
            }
            default -> {
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 1.25f);
                plugin.getMessages().sendRaw(player, "<aqua>🎣 Đã câu được: " + formatted);
            }
        }
        if (isNewDiscovery) {
            int discovered = getCodex(player.getUniqueId()).size();
            plugin.getMessages().sendRaw(player,
                    "<gold>📖 [Fish Codex] Phát hiện loài cá mới: " + rarity.color() + fish.displayName()
                            + "</" + stripTagName(rarity.color()) + "> <gray>(" + discovered + "/" + fishById.size() + ")</gray>");
        }
    }

    private void finishCatch(Player player, PlayerProfile profile, double manaGain, int streak,
                             double bonusMult, boolean isNight, boolean storming, BaitSpec usedBait) {
        profile.setMana(profile.getMana() + manaGain);
        profile.markDirty();
        int bonusPct = (int) Math.round((bonusMult - 1.0) * 100);
        String baitNote = usedBait != null ? " · Mồi" : "";
        player.sendActionBar(plugin.getMessages().parse(
                "<aqua>🎣 Chuỗi câu: <gold>×" + streak + "</gold> <gray>(+" + bonusPct + "% tỉ lệ"
                        + (isNight ? " · Đêm" : "") + (storming ? " · Mưa" : "") + baitNote + ")</gray> <aqua>+" + (int) manaGain + " Mana</aqua>"
        ));
    }

    // =========================================================================
    // Pure Algorithmic Methods (Unit-Testable)
    // =========================================================================

    public static List<FishSpec> filterValidFish(FishingContext ctx, Collection<FishSpec> allFish) {
        List<FishSpec> valid = new ArrayList<>();
        for (FishSpec fish : allFish) {
            if (matchesConditions(fish, ctx)) {
                valid.add(fish);
            }
        }
        return valid;
    }

    public static boolean matchesConditions(FishSpec fish, FishingContext ctx) {
        // 1. World / Dimension check
        if (!fish.worlds().isEmpty()) {
            boolean worldOk = false;
            for (String w : fish.worlds()) {
                if (w.equalsIgnoreCase("ANY")
                        || w.equalsIgnoreCase(ctx.worldEnvironment())
                        || w.equalsIgnoreCase(ctx.worldName())) {
                    worldOk = true;
                    break;
                }
            }
            if (!worldOk) return false;
        }
        // 2. Biome check
        if (!fish.biomes().isEmpty()) {
            String bKey = ctx.biomeKey() == null ? "" : ctx.biomeKey().toLowerCase(Locale.ROOT);
            boolean biomeOk = false;
            for (String allowed : fish.biomes()) {
                if (bKey.contains(allowed)) {
                    biomeOk = true;
                    break;
                }
            }
            if (!biomeOk) return false;
        }
        // 3. Y-depth check (Cave fish etc.)
        if (ctx.y() < fish.minY() || ctx.y() > fish.maxY()) {
            return false;
        }
        // 4. Time check
        if ("NIGHT".equalsIgnoreCase(fish.time()) && !ctx.isNight()) return false;
        if ("DAY".equalsIgnoreCase(fish.time()) && ctx.isNight()) return false;
        // 5. Weather check
        if ("RAIN".equalsIgnoreCase(fish.weather()) && !ctx.isRaining()) return false;
        if ("CLEAR".equalsIgnoreCase(fish.weather()) && ctx.isRaining()) return false;
        // 6. Fishing type check (WATER / LAVA / LAVA_OR_WATER)
        if (ctx.isLava()) {
            if (!"LAVA".equalsIgnoreCase(fish.fishingType()) && !"LAVA_OR_WATER".equalsIgnoreCase(fish.fishingType())) {
                return false;
            }
            if (ctx.rod() == null || !ctx.rod().base().lavaFishing()) {
                return false;
            }
        } else {
            if ("LAVA".equalsIgnoreCase(fish.fishingType())) {
                return false;
            }
        }
        return true;
    }

    public static double computeEffectiveWeight(FishSpec fish, RaritySpec rarity, FishingContext ctx) {
        double base = fish.weight() * (rarity != null ? rarity.weight() : 10.0) / 10.0;

        // Condition multipliers (e.g., Night x1.5 for Twilight Carp, Rain x1.8 for Rainy Bass)
        double condMult = 1.0;
        if (ctx.isNight() && fish.nightMultiplier() != 1.0) {
            condMult *= fish.nightMultiplier();
        }
        if (ctx.isRaining() && fish.rainMultiplier() != 1.0) {
            condMult *= fish.rainMultiplier();
        }

        // Streak + Rain + Luck of the Sea + Food luck -> scales non-COMMON weights smoothly
        double rareBonus = SurvivalManager.computeRareChanceBonus(ctx.streak(), ctx.isRaining(), ctx.luckOfTheSeaLevel())
                + Math.max(0.0, ctx.foodFishingLuckBonus());
        boolean isHigherRarity = !"COMMON".equalsIgnoreCase(fish.rarity());
        if (isHigherRarity) {
            double tierScale = switch (fish.rarity()) {
                case "UNCOMMON" -> 0.35;
                case "RARE" -> 0.70;
                case "EPIC" -> 0.90;
                case "LEGENDARY" -> 0.75; // controlled growth + hard share cap
                default -> 0.0;
            };
            condMult *= (1.0 + rareBonus * tierScale);
        }

        // Rod multiplier
        double rodMult = 1.0;
        if (ctx.rod() != null) {
            if (isHigherRarity && ctx.rod().rarityWeightBonus() > 0.0) {
                double rScale = "UNCOMMON".equalsIgnoreCase(fish.rarity()) ? 0.5 : 1.0;
                rodMult *= (1.0 + ctx.rod().rarityWeightBonus() * rScale);
            }
            String spec = ctx.rod().base().biomeSpecialty();
            if (!spec.isEmpty()) {
                boolean matchSpec = spec.equalsIgnoreCase(fish.category())
                        || ("NIGHT".equalsIgnoreCase(spec) && (ctx.isNight() || fish.nightMultiplier() > 1.0 || "NIGHT".equalsIgnoreCase(fish.time())));
                if (matchSpec) {
                    rodMult *= ctx.rod().specialtyWeightMult();
                }
            }
        }

        // Bait multiplier
        double baitMult = 1.0;
        if (ctx.bait() != null) {
            baitMult *= ctx.bait().rarityMultipliers().getOrDefault(fish.rarity(), 1.0);
            baitMult *= ctx.bait().categoryMultipliers().getOrDefault(fish.category(), 1.0);
            if (ctx.isNight() && ctx.bait().nightBonus() > 1.0 && ("NIGHT".equalsIgnoreCase(fish.time()) || fish.nightMultiplier() > 1.0)) {
                baitMult *= ctx.bait().nightBonus();
            }
        }

        return Math.max(0.01, base * condMult * rodMult * baitMult);
    }

    public static FishSpec selectWeightedSpecies(List<FishSpec> validPool, Map<String, RaritySpec> rarities,
                                                 FishingContext ctx, Random rnd) {
        if (validPool == null || validPool.isEmpty()) return null;

        Map<FishSpec, Double> rawWeights = new LinkedHashMap<>();
        Map<String, Double> raritySums = new HashMap<>();
        double totalWeight = 0.0;

        for (FishSpec fish : validPool) {
            RaritySpec r = rarities.get(fish.rarity());
            double w = computeEffectiveWeight(fish, r, ctx);
            rawWeights.put(fish, w);
            raritySums.merge(fish.rarity(), w, Double::sum);
            totalWeight += w;
        }
        if (totalWeight <= 0.0) return validPool.get(0);

        // Enforce maxEffectiveShare caps (e.g. Legendary <= 12% of total pool when non-legendary fish exist)
        if (raritySums.size() > 1) {
            for (Map.Entry<String, Double> e : raritySums.entrySet()) {
                RaritySpec r = rarities.get(e.getKey());
                if (r == null || r.maxEffectiveShare() >= 0.999) continue;
                double otherTotal = totalWeight - e.getValue();
                if (otherTotal <= 0.0) continue;
                double maxAllowed = (r.maxEffectiveShare() / (1.0 - r.maxEffectiveShare())) * otherTotal;
                if (e.getValue() > maxAllowed) {
                    double scale = maxAllowed / e.getValue();
                    for (Map.Entry<FishSpec, Double> fw : rawWeights.entrySet()) {
                        if (fw.getKey().rarity().equals(e.getKey())) {
                            fw.setValue(fw.getValue() * scale);
                        }
                    }
                    totalWeight = otherTotal + maxAllowed;
                }
            }
        }

        double roll = rnd.nextDouble() * totalWeight;
        double acc = 0.0;
        FishSpec last = null;
        for (Map.Entry<FishSpec, Double> e : rawWeights.entrySet()) {
            last = e.getKey();
            acc += e.getValue();
            if (roll <= acc) {
                return e.getKey();
            }
        }
        return last;
    }

    /**
     * Bell-shaped weight distribution favoring medium fish; trophy sizes are rare.
     */
    public static double rollFishWeightKg(FishSpec fish, double sizeBonus, Random rnd) {
        double u = (rnd.nextDouble() + rnd.nextDouble() + rnd.nextDouble()) / 3.0; // triangular/bell 0..1
        double shifted = Math.min(1.0, Math.max(0.0, u + Math.max(0.0, sizeBonus) * 0.35));
        double kg = fish.minWeight() + shifted * (fish.maxWeight() - fish.minWeight());
        return Math.round(kg * 100.0) / 100.0;
    }

    public static FishQualitySpec rollFishQuality(Map<String, FishQualitySpec> qualities, double qualityBonus, Random rnd) {
        if (qualities == null || qualities.isEmpty()) {
            return new FishQualitySpec("NORMAL", "<white>Thường</white>", 48.0, 1.0, 0.0);
        }
        double total = 0.0;
        Map<FishQualitySpec, Double> weighted = new LinkedHashMap<>();
        for (FishQualitySpec q : qualities.values()) {
            double mult = switch (q.id()) {
                case "POOR" -> Math.max(0.35, 1.0 - qualityBonus * 0.9);
                case "NORMAL" -> Math.max(0.55, 1.0 - qualityBonus * 0.4);
                case "FINE" -> 1.0 + qualityBonus * 0.6;
                case "EXCELLENT" -> 1.0 + qualityBonus * 1.1;
                case "PRISTINE" -> 1.0 + qualityBonus * 1.4;
                default -> 1.0;
            };
            double w = Math.max(0.1, q.weight() * mult);
            weighted.put(q, w);
            total += w;
        }
        double roll = rnd.nextDouble() * total;
        double acc = 0.0;
        FishQualitySpec last = null;
        for (Map.Entry<FishQualitySpec, Double> e : weighted.entrySet()) {
            last = e.getKey();
            acc += e.getValue();
            if (roll <= acc) return e.getKey();
        }
        return last;
    }

    public static double computeFishSellValue(FishSpec fish, double weightKg, FishQualitySpec quality) {
        double midWeight = (fish.minWeight() + fish.maxWeight()) / 2.0;
        double weightFactor = midWeight > 0.0 ? Math.max(0.65, Math.min(1.85, weightKg / midWeight)) : 1.0;
        double qMult = quality != null ? quality.valueMultiplier() : 1.0;
        return Math.round(fish.baseValue() * weightFactor * qMult * 10.0) / 10.0;
    }

    public static EffectiveRodStats computeRodEffectiveStats(RodSpec base, RodBranchSpec branchSpec, int level) {
        int clampedLevel = Math.max(0, Math.min(base.maxUpgradeLevel(), level));
        double rarity = base.rarityWeightBonus() + (branchSpec != null ? branchSpec.rarityPerLevel() * clampedLevel : 0.0);
        double bite = Math.min(0.35, base.biteSpeedBonus() + (branchSpec != null ? branchSpec.bitePerLevel() * clampedLevel : 0.0));
        double size = base.sizeBonus() + (branchSpec != null ? branchSpec.sizePerLevel() * clampedLevel : 0.0);
        double quality = base.qualityBonus() + (branchSpec != null ? branchSpec.qualityPerLevel() * clampedLevel : 0.0);
        double specMult = base.specialtyWeightMult() + (branchSpec != null ? branchSpec.specialtyPerLevel() * clampedLevel : 0.0);
        return new EffectiveRodStats(
                base,
                branchSpec != null ? branchSpec.id() : "",
                clampedLevel,
                rarity,
                bite,
                size,
                quality,
                specMult
        );
    }

    // =========================================================================
    // Item Creation, PDC & Rod Upgrades
    // =========================================================================

    public ItemStack createFishItem(FishSpec fish, double weightKg, FishQualitySpec quality, boolean caughtValid) {
        return createFishItem(fish, weightKg, quality, caughtValid, null, "", 0L, false);
    }

    public ItemStack createFishItem(FishSpec fish, double weightKg, FishQualitySpec quality, boolean caughtValid,
                                    UUID catcherUuid, String catcherName, long caughtAt, boolean isRecord) {
        ItemStack stack = plugin.getOraxenHook().createItem(fish.itemId(), 1);
        if (stack == null) return null;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;

        RaritySpec rSpec = rarities.get(fish.rarity());
        String rDisp = rSpec != null ? rSpec.displayName() : fish.rarity();
        String qDisp = quality != null ? quality.displayName() : "<white>Thường</white>";
        double value = computeFishSellValue(fish, weightKg, quality);

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(keySpecies, PersistentDataType.STRING, fish.id());
        pdc.set(keyRarity, PersistentDataType.STRING, fish.rarity());
        pdc.set(keyWeight, PersistentDataType.DOUBLE, weightKg);
        pdc.set(keyQuality, PersistentDataType.STRING, quality != null ? quality.id() : "NORMAL");
        pdc.set(keyCaughtValid, PersistentDataType.BYTE, (byte) (caughtValid ? 1 : 0));
        if (catcherUuid != null) {
            pdc.set(keyCatcherUuid, PersistentDataType.STRING, catcherUuid.toString());
        }
        if (catcherName != null && !catcherName.isBlank()) {
            pdc.set(keyCatcherName, PersistentDataType.STRING, catcherName);
        }
        if (caughtAt > 0L) {
            pdc.set(keyCaughtAt, PersistentDataType.LONG, caughtAt);
        }
        pdc.set(keyIsRecord, PersistentDataType.BYTE, (byte) (isRecord ? 1 : 0));

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gray>" + fish.description() + "</gray>"));
        lore.add(plugin.getMessages().parse(""));
        lore.add(plugin.getMessages().parse("<gray>• Độ hiếm: " + rDisp));
        lore.add(plugin.getMessages().parse("<gray>• Phẩm chất: " + qDisp));
        lore.add(plugin.getMessages().parse(String.format(Locale.US, "<gray>• Trọng lượng: <yellow>%.2f kg</yellow>", weightKg)));
        if (catcherName != null && !catcherName.isBlank()) {
            lore.add(plugin.getMessages().parse("<gray>• Người câu: <aqua>" + catcherName + "</aqua>"
                    + (isRecord ? " <gold>★ Kỷ Lục</gold>" : "")));
        }
        lore.add(plugin.getMessages().parse(String.format(Locale.US, "<gray>• Giá thu mua dự kiến: <gold>%.0f Vault</gold>", value)));
        lore.add(plugin.getMessages().parse("<dark_gray>Dùng để nấu ăn, bán tại /et fish hoặc trưng bày Trophy</dark_gray>"));
        meta.lore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

    public void applyRodLore(ItemStack stack, String rodId) {
        if (stack == null || rodId == null) return;
        RodSpec spec = rodsById.get(rodId.toLowerCase(Locale.ROOT));
        if (spec == null) return;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;

        EffectiveRodStats eff = resolveRodStats(stack, spec);
        meta.displayName(plugin.getMessages().parse(spec.displayName()
                + (eff.upgradeLevel() > 0 ? " <yellow>+" + eff.upgradeLevel() + "</yellow>" : "")));

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gray>Cần Câu RPG · Bậc <gold>T" + spec.tier() + "</gold></gray>"));
        lore.add(plugin.getMessages().parse(""));
        lore.add(plugin.getMessages().parse("<gold>✦ Chỉ Số Thực Tế:</gold>"));
        lore.add(plugin.getMessages().parse("<aqua>• Trọng số cá hiếm: <white>+" + Math.round(eff.rarityWeightBonus() * 100) + "%</white></aqua>"));
        lore.add(plugin.getMessages().parse("<green>• Tốc độ cắn câu: <white>+" + Math.round(eff.biteSpeedBonus() * 100) + "%</white> <dark_gray>(trần 35%)</dark_gray></green>"));
        lore.add(plugin.getMessages().parse("<yellow>• Hệ số kích thước: <white>+" + Math.round(eff.sizeBonus() * 100) + "%</white></yellow>"));
        lore.add(plugin.getMessages().parse("<light_purple>• Hệ số phẩm chất: <white>+" + Math.round(eff.qualityBonus() * 100) + "%</white></light_purple>"));
        if (!spec.biomeSpecialty().isEmpty()) {
            lore.add(plugin.getMessages().parse("<aqua>• Chuyên môn <white>" + formatCategoryName(spec.biomeSpecialty())
                    + "</white>: <gold>×" + String.format(Locale.US, "%.2f", eff.specialtyWeightMult()) + " trọng số</gold></aqua>"));
        }
        if (spec.lavaFishing()) {
            lore.add(plugin.getMessages().parse("<red>• 🔥 Chịu Nhiệt: Có thể câu cá trong Dung Nham Nether!</red>"));
        }
        lore.add(plugin.getMessages().parse(""));
        if (eff.upgradeLevel() > 0 && !eff.branch().isEmpty()) {
            RodBranchSpec b = branchesById.get(eff.branch());
            lore.add(plugin.getMessages().parse("<yellow>✦ Nâng Cấp: " + (b != null ? b.displayName() : eff.branch())
                    + " <white>(" + eff.upgradeLevel() + "/" + spec.maxUpgradeLevel() + ")</white></yellow>"));
        } else {
            lore.add(plugin.getMessages().parse("<gray>Nâng cấp nhánh tại <yellow>/et fish rod</yellow> (0/" + spec.maxUpgradeLevel() + ")</gray>"));
        }
        meta.lore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        stack.setItemMeta(meta);
    }

    public boolean isCustomRod(String itemId) {
        return itemId != null && rodsById.containsKey(itemId.toLowerCase(Locale.ROOT));
    }

    public boolean isBait(String itemId) {
        return itemId != null && baitsById.containsKey(itemId.toLowerCase(Locale.ROOT));
    }

    public EffectiveRodStats resolveRodStats(ItemStack rodItem) {
        if (rodItem == null || rodItem.getType() != Material.FISHING_ROD) return null;
        String id = plugin.getOraxenHook().getCustomItemId(rodItem);
        if (id == null) return null;
        RodSpec base = rodsById.get(id.toLowerCase(Locale.ROOT));
        if (base == null) return null;
        return resolveRodStats(rodItem, base);
    }

    private EffectiveRodStats resolveRodStats(ItemStack rodItem, RodSpec base) {
        ItemMeta meta = rodItem.getItemMeta();
        String branch = "";
        int level = 0;
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            branch = pdc.getOrDefault(keyRodBranch, PersistentDataType.STRING, "");
            level = pdc.getOrDefault(keyRodLevel, PersistentDataType.INTEGER, 0);
        }
        RodBranchSpec branchSpec = branch.isEmpty() ? null : branchesById.get(branch.toUpperCase(Locale.ROOT));
        return computeRodEffectiveStats(base, branchSpec, level);
    }

    public boolean upgradeHeldRod(Player player, String branchId) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        EffectiveRodStats eff = resolveRodStats(hand);
        if (eff == null) {
            plugin.getMessages().sendRaw(player, "<red>Hãy cầm Cần Câu EndlessTraveler trên tay chính để nâng cấp!");
            return false;
        }
        RodBranchSpec branch = branchesById.get(branchId.toUpperCase(Locale.ROOT));
        if (branch == null) return false;

        if (!eff.branch().isEmpty() && !eff.branch().equalsIgnoreCase(branch.id())) {
            plugin.getMessages().sendRaw(player, "<red>Cần câu này đã theo nhánh khác! Hãy Reset nhánh trước nếu muốn đổi.");
            return false;
        }
        int nextLevel = eff.upgradeLevel() + 1;
        if (nextLevel > eff.base().maxUpgradeLevel()) {
            plugin.getMessages().sendRaw(player, "<gold>Cần câu đã đạt cấp nâng cấp tối đa!");
            return false;
        }
        double cost = getUpgradeVaultCost(nextLevel);
        if (!plugin.getVaultHook().isAvailable() || !plugin.getVaultHook().has(player, cost)) {
            plugin.getMessages().send(player, "shop-not-enough-money", Map.of("price",
                    plugin.getVaultHook().isAvailable() ? plugin.getVaultHook().format(cost) : (cost + " Vault")));
            return false;
        }

        int rareFishSlot = -1;
        if (nextLevel >= upgradeRareFishFromLevel) {
            rareFishSlot = findRareOrEpicFishSlot(player);
            if (rareFishSlot < 0) {
                plugin.getMessages().sendRaw(player, "<red>Nâng cấp cấp " + nextLevel + " cần thêm <aqua>1x Cá Hiếm/Sử Thi</aqua> trong túi đồ!");
                return false;
            }
        }

        plugin.getVaultHook().withdraw(player, cost);
        if (rareFishSlot >= 0) {
            ItemStack f = player.getInventory().getItem(rareFishSlot);
            if (f != null) {
                f.setAmount(f.getAmount() - 1);
                if (f.getAmount() <= 0) player.getInventory().setItem(rareFishSlot, null);
            }
        }

        ItemMeta meta = hand.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(keyRodBranch, PersistentDataType.STRING, branch.id());
            meta.getPersistentDataContainer().set(keyRodLevel, PersistentDataType.INTEGER, nextLevel);
            hand.setItemMeta(meta);
        }
        applyRodLore(hand, eff.base().id());
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.35f);
        plugin.getMessages().sendRaw(player, "<green>★ Nâng cấp cần câu thành công lên <gold>+" + nextLevel + "</gold> (" + branch.displayName() + ")!");
        return true;
    }

    public boolean resetHeldRodBranch(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        EffectiveRodStats eff = resolveRodStats(hand);
        if (eff == null || eff.upgradeLevel() <= 0) {
            plugin.getMessages().sendRaw(player, "<yellow>Cần câu hiện chưa có nhánh nâng cấp để reset.");
            return false;
        }
        if (plugin.getVaultHook().isAvailable()) {
            if (!plugin.getVaultHook().has(player, upgradeResetVault)) {
                plugin.getMessages().send(player, "shop-not-enough-money",
                        Map.of("price", plugin.getVaultHook().format(upgradeResetVault)));
                return false;
            }
            plugin.getVaultHook().withdraw(player, upgradeResetVault);
        }
        ItemMeta meta = hand.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().remove(keyRodBranch);
            meta.getPersistentDataContainer().set(keyRodLevel, PersistentDataType.INTEGER, 0);
            hand.setItemMeta(meta);
        }
        applyRodLore(hand, eff.base().id());
        player.playSound(player.getLocation(), Sound.BLOCK_GRINDSTONE_USE, 0.9f, 1.2f);
        plugin.getMessages().sendRaw(player, "<yellow>Đã reset nhánh nâng cấp của cần câu về +0.");
        return true;
    }

    public double getUpgradeVaultCost(int nextLevel) {
        return upgradeBaseVault + (Math.max(1, nextLevel) - 1) * upgradeVaultPerLevel;
    }

    public double getUpgradeResetVault() {
        return upgradeResetVault;
    }

    public int getUpgradeRareFishFromLevel() {
        return upgradeRareFishFromLevel;
    }

    private int findRareOrEpicFishSlot(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack st = contents[i];
            if (st == null || st.getType() == Material.AIR) continue;
            FishSpec fish = getFishSpecFromItem(st);
            if (fish != null && ("RARE".equals(fish.rarity()) || "EPIC".equals(fish.rarity()))) {
                return i;
            }
        }
        return -1;
    }

    // =========================================================================
    // Dynamic Fish Selling (Atomic anti-dupe)
    // =========================================================================

    public double sellAllCaughtFish(Player player) {
        if (!plugin.getVaultHook().isAvailable()) {
            plugin.getMessages().send(player, "shop-not-sellable");
            return 0.0;
        }
        ItemStack[] contents = player.getInventory().getContents();
        int count = 0;
        double totalVault = 0.0;

        for (int i = 0; i < contents.length; i++) {
            ItemStack st = contents[i];
            if (st == null || st.getType() == Material.AIR) continue;
            FishSpec fish = getFishSpecFromItem(st);
            if (fish == null) continue;
            double unitPrice = getItemSellPrice(st, fish);
            int amt = st.getAmount();
            // Atomic remove before paying
            player.getInventory().setItem(i, null);
            count += amt;
            totalVault += unitPrice * amt;
        }

        if (count <= 0) {
            plugin.getMessages().sendRaw(player, "<yellow>Bạn không có loài cá EndlessTraveler nào trong túi để bán!");
            return 0.0;
        }

        totalVault = Math.round(totalVault * 10.0) / 10.0;
        plugin.getVaultHook().deposit(player, totalVault);
        PlayerFishingStats stats = getStats(player.getUniqueId());
        stats.totalSoldVault += totalVault;
        saveStatsAsync(player.getUniqueId(), stats);

        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.15f);
        plugin.getMessages().sendRaw(player, "<green>✔ Đã bán <yellow>" + count + " con cá</yellow> thu về <gold>"
                + plugin.getVaultHook().format(totalVault) + "</gold>!");
        return totalVault;
    }

    public double getItemSellPrice(ItemStack stack, FishSpec fish) {
        double weight = getFishWeightKg(stack, (fish.minWeight() + fish.maxWeight()) / 2.0);
        FishQualitySpec q = getFishQualitySpec(stack);
        return computeFishSellValue(fish, weight, q);
    }

    // =========================================================================
    // Fish Item PDC Readers (used by Cooking & Shop)
    // =========================================================================

    public FishSpec getFishSpecFromItem(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return null;
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            String sp = meta.getPersistentDataContainer().get(keySpecies, PersistentDataType.STRING);
            if (sp != null && fishById.containsKey(sp.toLowerCase(Locale.ROOT))) {
                return fishById.get(sp.toLowerCase(Locale.ROOT));
            }
        }
        String customId = plugin.getOraxenHook().getCustomItemId(stack);
        if (customId != null) {
            return fishById.get(customId.toLowerCase(Locale.ROOT));
        }
        return null;
    }

    public double getFishWeightKg(ItemStack stack, double fallback) {
        if (stack == null) return fallback;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return fallback;
        Double w = meta.getPersistentDataContainer().get(keyWeight, PersistentDataType.DOUBLE);
        return w != null && w > 0.0 ? w : fallback;
    }

    public String getFishQualityId(ItemStack stack) {
        if (stack == null) return "NORMAL";
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return "NORMAL";
        String q = meta.getPersistentDataContainer().get(keyQuality, PersistentDataType.STRING);
        return q != null && qualities.containsKey(q.toUpperCase(Locale.ROOT)) ? q.toUpperCase(Locale.ROOT) : "NORMAL";
    }

    public FishQualitySpec getFishQualitySpec(ItemStack stack) {
        String id = getFishQualityId(stack);
        return qualities.getOrDefault(id, new FishQualitySpec("NORMAL", "<white>Thường</white>", 48.0, 1.0, 0.0));
    }

    public double getFishCookingScoreBonus(ItemStack stack) {
        if (getFishSpecFromItem(stack) == null) return 0.0;
        return getFishQualitySpec(stack).cookingScoreBonus();
    }

    public String getFishRarityId(ItemStack stack, FishSpec fallback) {
        if (stack != null && stack.getItemMeta() != null) {
            String r = stack.getItemMeta().getPersistentDataContainer().get(keyRarity, PersistentDataType.STRING);
            if (r != null && !r.isBlank()) return r.toUpperCase(Locale.ROOT);
        }
        return fallback != null ? fallback.rarity() : "COMMON";
    }

    public UUID getFishCatcherUuid(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return null;
        String raw = stack.getItemMeta().getPersistentDataContainer().get(keyCatcherUuid, PersistentDataType.STRING);
        if (raw == null || raw.isBlank()) return null;
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public String getFishCatcherName(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return "";
        String n = stack.getItemMeta().getPersistentDataContainer().get(keyCatcherName, PersistentDataType.STRING);
        return n != null ? n : "";
    }

    public long getFishCaughtAt(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return 0L;
        Long t = stack.getItemMeta().getPersistentDataContainer().get(keyCaughtAt, PersistentDataType.LONG);
        return t != null ? Math.max(0L, t) : 0L;
    }

    public boolean isFishCaughtValid(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return false;
        Byte b = stack.getItemMeta().getPersistentDataContainer().get(keyCaughtValid, PersistentDataType.BYTE);
        return b != null && b == 1;
    }

    public boolean isFishPersonalRecord(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) return false;
        Byte b = stack.getItemMeta().getPersistentDataContainer().get(keyIsRecord, PersistentDataType.BYTE);
        return b != null && b == 1;
    }

    public static int rarityRank(String rarityId) {
        if (rarityId == null || rarityId.isBlank()) return 0;
        int idx = RARITY_ORDER.indexOf(rarityId.toUpperCase(Locale.ROOT));
        return Math.max(0, idx);
    }

    public static int qualityRank(String qualityId) {
        if (qualityId == null || qualityId.isBlank()) return 1;
        int idx = QUALITY_ORDER.indexOf(qualityId.toUpperCase(Locale.ROOT));
        return idx >= 0 ? idx : 1;
    }

    // =========================================================================
    // Helpers: Active Rod, Bait, Realm Check
    // =========================================================================

    private ItemStack getActiveRod(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        if (main.getType() == Material.FISHING_ROD) return main;
        ItemStack off = player.getInventory().getItemInOffHand();
        return off.getType() == Material.FISHING_ROD ? off : null;
    }

    private BaitSpec findActiveBait(Player player, boolean consume) {
        // Priority 1: off-hand
        ItemStack off = player.getInventory().getItemInOffHand();
        if (off != null && off.getType() != Material.AIR) {
            String offId = plugin.getOraxenHook().getCustomItemId(off);
            if (offId != null && baitsById.containsKey(offId.toLowerCase(Locale.ROOT))) {
                BaitSpec spec = baitsById.get(offId.toLowerCase(Locale.ROOT));
                if (consume) {
                    off.setAmount(off.getAmount() - 1);
                    if (off.getAmount() <= 0) player.getInventory().setItemInOffHand(null);
                }
                return spec;
            }
        }
        // Priority 2: main inventory
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack st = contents[i];
            if (st == null || st.getType() == Material.AIR) continue;
            String cid = plugin.getOraxenHook().getCustomItemId(st);
            if (cid != null && baitsById.containsKey(cid.toLowerCase(Locale.ROOT))) {
                BaitSpec spec = baitsById.get(cid.toLowerCase(Locale.ROOT));
                if (consume) {
                    st.setAmount(st.getAmount() - 1);
                    if (st.getAmount() <= 0) player.getInventory().setItem(i, null);
                }
                return spec;
            }
        }
        return null;
    }

    private boolean isDeepOrSpecialRealm(Player player) {
        World w = player.getWorld();
        if (w.getEnvironment() != World.Environment.NORMAL) return true;
        if (w.getName().toLowerCase(Locale.ROOT).contains("twilight")) return true;
        String biome = player.getLocation().getBlock().getBiome().getKey().getKey().toLowerCase(Locale.ROOT);
        return biome.contains("ocean") || biome.contains("deep") || player.getLocation().getY() < 55;
    }

    // =========================================================================
    // SQLite Codex & Stats Persistence
    // =========================================================================

    public PlayerFishingStats getStats(UUID uuid) {
        return statsCache.computeIfAbsent(uuid, this::loadStatsFromDb);
    }

    public Map<String, CodexEntry> getCodex(UUID uuid) {
        return codexCache.computeIfAbsent(uuid, this::loadCodexFromDb);
    }

    private boolean recordValidCatch(UUID uuid, FishSpec fish, double weightKg, String qualityId, int streak) {
        PlayerFishingStats stats = getStats(uuid);
        stats.totalCaught++;
        if (streak > stats.bestStreak) stats.bestStreak = streak;
        if (weightKg > stats.largestWeight) {
            stats.largestWeight = weightKg;
            stats.largestSpecies = fish.id();
        }
        if ("LEGENDARY".equalsIgnoreCase(fish.rarity())) {
            stats.legendaryCaught++;
        }
        saveStatsAsync(uuid, stats);

        Map<String, CodexEntry> codex = getCodex(uuid);
        CodexEntry existing = codex.get(fish.id());
        boolean isNew = (existing == null);
        long firstAt = isNew ? System.currentTimeMillis() : existing.firstCaughtAt();
        int total = isNew ? 1 : existing.totalCaught() + 1;
        double largest = isNew ? weightKg : Math.max(existing.largestWeight(), weightKg);
        String bestQ = isNew ? qualityId : betterQuality(existing.bestQuality(), qualityId);

        CodexEntry updated = new CodexEntry(fish.id(), firstAt, total, largest, bestQ);
        codex.put(fish.id(), updated);
        saveCodexEntryAsync(uuid, updated);
        return isNew;
    }

    private static String betterQuality(String a, String b) {
        int ia = QUALITY_ORDER.indexOf(a == null ? "NORMAL" : a.toUpperCase(Locale.ROOT));
        int ib = QUALITY_ORDER.indexOf(b == null ? "NORMAL" : b.toUpperCase(Locale.ROOT));
        return ib > ia ? b : a;
    }

    private PlayerFishingStats loadStatsFromDb(UUID uuid) {
        PlayerFishingStats stats = new PlayerFishingStats();
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return stats;
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM player_fishing_stats WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.totalCaught = rs.getInt("total_caught");
                    stats.bestStreak = rs.getInt("best_streak");
                    stats.largestWeight = rs.getDouble("largest_weight");
                    stats.largestSpecies = rs.getString("largest_species");
                    stats.totalSoldVault = rs.getDouble("total_sold_vault");
                    stats.legendaryCaught = rs.getInt("legendary_caught");
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[Fishing] Lỗi đọc stats: " + e.getMessage());
        }
        return stats;
    }

    private Map<String, CodexEntry> loadCodexFromDb(UUID uuid) {
        Map<String, CodexEntry> map = new ConcurrentHashMap<>();
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return map;
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM player_fish_codex WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String sp = rs.getString("species_id");
                    map.put(sp, new CodexEntry(
                            sp,
                            rs.getLong("first_caught_at"),
                            rs.getInt("total_caught"),
                            rs.getDouble("largest_weight"),
                            rs.getString("best_quality")
                    ));
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[Fishing] Lỗi đọc codex: " + e.getMessage());
        }
        return map;
    }

    private void saveStatsAsync(UUID uuid, PlayerFishingStats stats) {
        int tc = stats.totalCaught, bs = stats.bestStreak, lc = stats.legendaryCaught;
        double lw = stats.largestWeight, tsv = stats.totalSoldVault;
        String ls = stats.largestSpecies == null ? "" : stats.largestSpecies;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> saveStatsSync(uuid, tc, bs, lw, ls, tsv, lc));
    }

    private synchronized void saveStatsSync(UUID uuid, int tc, int bs, double lw, String ls, double tsv, int lc) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;
        String sql = """
            INSERT INTO player_fishing_stats (uuid, total_caught, best_streak, largest_weight, largest_species, total_sold_vault, legendary_caught)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                total_caught = excluded.total_caught,
                best_streak = excluded.best_streak,
                largest_weight = excluded.largest_weight,
                largest_species = excluded.largest_species,
                total_sold_vault = excluded.total_sold_vault,
                legendary_caught = excluded.legendary_caught
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setInt(2, tc);
            ps.setInt(3, bs);
            ps.setDouble(4, lw);
            ps.setString(5, ls);
            ps.setDouble(6, tsv);
            ps.setInt(7, lc);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("[Fishing] Lỗi lưu stats: " + e.getMessage());
        }
    }

    private void saveCodexEntryAsync(UUID uuid, CodexEntry entry) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> saveCodexEntrySync(uuid, entry));
    }

    private synchronized void saveCodexEntrySync(UUID uuid, CodexEntry entry) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;
        String sql = """
            INSERT INTO player_fish_codex (uuid, species_id, first_caught_at, total_caught, largest_weight, best_quality)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(uuid, species_id) DO UPDATE SET
                total_caught = excluded.total_caught,
                largest_weight = excluded.largest_weight,
                best_quality = excluded.best_quality
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, entry.speciesId());
            ps.setLong(3, entry.firstCaughtAt());
            ps.setInt(4, entry.totalCaught());
            ps.setDouble(5, entry.largestWeight());
            ps.setString(6, entry.bestQuality());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("[Fishing] Lỗi lưu codex: " + e.getMessage());
        }
    }

    public void cleanup(UUID uuid) {
        cancelLavaTask(uuid);
        fishStreak.remove(uuid);
        lastFishMs.remove(uuid);
        statsCache.remove(uuid);
        codexCache.remove(uuid);
    }

    public void shutdown() {
        for (UUID uuid : new ArrayList<>(lavaFishingTasks.keySet())) {
            cancelLavaTask(uuid);
        }
    }

    // =========================================================================
    // Getters & Formatting Helpers
    // =========================================================================

    public Map<String, FishSpec> getAllFish() { return Collections.unmodifiableMap(fishById); }
    public FishSpec getFish(String id) { return id == null ? null : fishById.get(id.toLowerCase(Locale.ROOT)); }
    public Map<String, RaritySpec> getAllRarities() { return Collections.unmodifiableMap(rarities); }
    public RaritySpec getRarity(String id) { return id == null ? null : rarities.get(id.toUpperCase(Locale.ROOT)); }
    public Map<String, FishQualitySpec> getAllQualities() { return Collections.unmodifiableMap(qualities); }
    public Map<String, RodSpec> getAllRods() { return Collections.unmodifiableMap(rodsById); }
    public RodSpec getRod(String id) { return id == null ? null : rodsById.get(id.toLowerCase(Locale.ROOT)); }
    public Map<String, RodBranchSpec> getAllBranches() { return Collections.unmodifiableMap(branchesById); }
    public Map<String, BaitSpec> getAllBaits() { return Collections.unmodifiableMap(baitsById); }
    public List<String> getRarityOrder() { return RARITY_ORDER; }

    public static String formatCategoryName(String cat) {
        if (cat == null) return "Tất Cả";
        return switch (cat.toUpperCase(Locale.ROOT)) {
            case "RIVER" -> "Sông Suối";
            case "OCEAN" -> "Đại Dương";
            case "SWAMP" -> "Đầm Lầy";
            case "CAVE" -> "Hang Động";
            case "NETHER" -> "Địa Ngục";
            case "END" -> "The End";
            case "SPECIAL" -> "Đặc Biệt";
            case "NIGHT" -> "Ban Đêm";
            default -> "Tất Cả";
        };
    }

    private static String stripTagName(String openTag) {
        if (openTag == null) return "white";
        String s = openTag.replace("<", "").replace(">", "").trim();
        int colon = s.indexOf(':');
        return colon > 0 ? s.substring(0, colon) : (s.isEmpty() ? "white" : s);
    }
}
