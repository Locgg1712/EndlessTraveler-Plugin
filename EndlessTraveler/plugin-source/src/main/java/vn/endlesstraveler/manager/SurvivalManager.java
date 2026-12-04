package vn.endlesstraveler.manager;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;
import vn.endlesstraveler.util.InventoryUtil;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class SurvivalManager {
    public record IngredientReq(String itemId, int amount) {}

    public record CookRecipe(
            String id,
            String resultItemId,
            String displayName,
            List<String> effectLore,
            Material fallbackIcon,
            List<IngredientReq> ingredients
    ) {}

    private final EndlessTravelerPlugin plugin;
    private final List<CookRecipe> recipes = new ArrayList<>();
    private final Map<UUID, Integer> fishStreak = new HashMap<>();
    private final Map<UUID, Long> lastFishMs = new HashMap<>();

    public SurvivalManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        registerRecipes();
    }

    public void cleanup(UUID uuid) {
        fishStreak.remove(uuid);
        lastFishMs.remove(uuid);
        if (plugin.getFishingManager() != null) plugin.getFishingManager().cleanup(uuid);
        if (plugin.getCookingManager() != null) plugin.getCookingManager().cleanup(uuid);
    }

    public static double computeRareChanceBonus(int streak, boolean storming, int luckLevel) {
        double bonus = 0.0;
        if (streak >= 8) bonus += 0.30;
        else if (streak >= 5) bonus += 0.20;
        else if (streak >= 3) bonus += 0.10;
        if (storming) bonus += 0.15;
        if (luckLevel > 0) bonus += 0.05 * luckLevel;
        return Math.min(0.60, bonus);
    }

    private void registerRecipes() {
        recipes.add(new CookRecipe(
                "stew_traveler", "et_stew_traveler",
                "<gold><bold>Món Hầm Lữ Khách</bold></gold>",
                List.of("<green>• Hồi phục I (5 phút) + No lâu"),
                Material.RABBIT_STEW,
                List.of(new IngredientReq("CARROT", 2), new IngredientReq("POTATO", 2), new IngredientReq("COOKED_BEEF", 1))
        ));
        recipes.add(new CookRecipe(
                "honey_cake", "et_honey_cake",
                "<yellow><bold>Bánh Mật Ngọt</bold></yellow>",
                List.of("<yellow>• Tốc Độ I (6 phút) + Dùng nâng cấp Pet!"),
                Material.PUMPKIN_PIE,
                List.of(new IngredientReq("WHEAT", 3), new IngredientReq("SUGAR", 2), new IngredientReq("HONEY_BOTTLE", 1))
        ));
        recipes.add(new CookRecipe(
                "dish_herb_soup", "et_dish_herb_soup",
                "<green><bold>Canh Thảo Dược Sinh Mệnh</bold></green>",
                List.of("<green>• Hồi phục II (8 phút) + +3.0 Mana/giây"),
                Material.MUSHROOM_STEW,
                List.of(new IngredientReq("et_herb_vital", 2), new IngredientReq("BROWN_MUSHROOM", 2), new IngredientReq("BOWL", 1))
        ));
        recipes.add(new CookRecipe(
                "dish_star_feast", "et_dish_star_feast",
                "<aqua><bold>Yến Tiệc Cá Ánh Sao</bold></aqua>",
                List.of("<aqua>• Tốc Độ II + Hấp Thụ II + +5.0 Mana/giây (10 phút)"),
                Material.COOKED_SALMON,
                List.of(new IngredientReq("et_star_fish", 1), new IngredientReq("et_herb_vital", 1), new IngredientReq("BREAD", 1))
        ));
        recipes.add(new CookRecipe(
                "dish_dragon_steak", "et_dish_dragon_steak",
                "<red><bold>Bít Tết Long Hỏa</bold></red>",
                List.of("<red>• Sức Mạnh II + Kháng Lửa + Sinh Lực (10 phút)"),
                Material.COOKED_BEEF,
                List.of(new IngredientReq("COOKED_BEEF", 2), new IngredientReq("BLAZE_POWDER", 1), new IngredientReq("et_herb_vital", 2))
        ));
    }

    public List<CookRecipe> getRecipes() {
        return recipes;
    }

    public void handleFish(PlayerFishEvent event) {
        if (plugin.getFishingManager() != null) {
            plugin.getFishingManager().handleFish(event);
            return;
        }
        Player player = event.getPlayer();
        if (event.getState() == PlayerFishEvent.State.FISHING) {
            int streak = fishStreak.getOrDefault(player.getUniqueId(), 0);
            if (player.getWorld().hasStorm() || streak >= 3) {
                FishHook hook = event.getHook();
                int newMin = Math.max(20, (int) Math.round(hook.getMinWaitTime() * 0.80));
                int newMax = Math.max(newMin, (int) Math.round(hook.getMaxWaitTime() * 0.80));
                hook.setMinWaitTime(newMin);
                hook.setMaxWaitTime(newMax);
            }
            return;
        }
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        plugin.getQuestManager().handleProgress(player, QuestType.FISH_COUNT, "ANY", 1);

        long now = System.currentTimeMillis();
        long prev = lastFishMs.getOrDefault(player.getUniqueId(), 0L);
        int streak = (now - prev <= 90_000L) ? fishStreak.getOrDefault(player.getUniqueId(), 0) + 1 : 1;
        fishStreak.put(player.getUniqueId(), streak);
        lastFishMs.put(player.getUniqueId(), now);

        ItemStack rod = getActiveRod(player);
        int luckLevel = rod != null ? rod.getEnchantmentLevel(Enchantment.LUCK_OF_THE_SEA) : 0;
        boolean storming = player.getWorld().hasStorm();
        long time = player.getWorld().getTime();
        boolean isNight = time >= 13000L && time <= 23000L;
        boolean deepOrRealm = isDeepOrSpecialRealm(player);

        double bonusMult = 1.0 + computeRareChanceBonus(streak, storming, luckLevel);
        double starChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-star-chance", 0.22) * bonusMult;
        double carpChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-carp-chance", 0.15) * bonusMult * (isNight ? 1.50 : 1.0);
        double chestChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-chest-chance", 0.08) * bonusMult;
        if (!deepOrRealm) {
            chestChance = (streak >= 6) ? chestChance * 0.50 : 0.0;
        }

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        double manaGain = streak >= 5 ? 10.0 : 5.0;
        if (streak >= 5) {
            player.giveExp(15);
        }

        double roll = ThreadLocalRandom.current().nextDouble();
        if (roll < chestChance) {
            ItemStack chest = plugin.getOraxenHook().createItem("et_abyss_chest", 1);
            if (chest != null) {
                giveItemStack(player, chest);
                manaGain = 25.0;
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.3f);
                player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.0, 0), 18, 0.4, 0.4, 0.4, 0.08);
                plugin.getMessages().send(player, "fish-legendary", Map.of(
                        "item", plugin.getOraxenHook().friendlyName("et_abyss_chest")
                ));
            }
        } else if (roll < chestChance + carpChance) {
            ItemStack carp = plugin.getOraxenHook().createItem("et_twilight_carp", 1);
            if (carp != null) {
                double kg = ThreadLocalRandom.current().nextDouble(3.5, 12.0);
                applyFishCatchLore(carp, kg, "<light_purple>Sử Thi</light_purple>");
                giveItemStack(player, carp);
                manaGain = 15.0;
                double vaultBonus = 40.0;
                if (plugin.getVaultHook().isAvailable()) {
                    plugin.getVaultHook().deposit(player, vaultBonus);
                }
                String vStr = plugin.getVaultHook().isAvailable() ? plugin.getVaultHook().format(vaultBonus) : "40 Vault";
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.35f);
                player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1.0, 0), 14, 0.4, 0.3, 0.4, 0.03);
                plugin.getMessages().send(player, "fish-epic", Map.of(
                        "item", String.format(Locale.US, "%s (%.1f kg)", plugin.getOraxenHook().friendlyName("et_twilight_carp"), kg),
                        "vault", vStr
                ));
            }
        } else if (roll < chestChance + carpChance + starChance) {
            ItemStack starFish = plugin.getOraxenHook().createItem("et_star_fish", 1);
            if (starFish != null) {
                double kg = ThreadLocalRandom.current().nextDouble(1.2, 5.8);
                applyFishCatchLore(starFish, kg, "<aqua>Hiếm</aqua>");
                giveItemStack(player, starFish);
                manaGain = 10.0;
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.4f);
                player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1.0, 0), 10, 0.3, 0.3, 0.3, 0.02);
                plugin.getMessages().send(player, "fish-bonus", Map.of(
                        "item", String.format(Locale.US, "%s (%.1f kg)", plugin.getOraxenHook().friendlyName("et_star_fish"), kg)
                ));
            }
        } else {
            double extraRoll = ThreadLocalRandom.current().nextDouble();
            if (extraRoll < 0.10) {
                giveItem(player, "et_herb_vital", 1);
            } else if (extraRoll < 0.18) {
                profile.addCoins(1);
            }
        }

        profile.setMana(profile.getMana() + manaGain);
        profile.markDirty();
        int bonusPct = (int) Math.round((bonusMult - 1.0) * 100);
        player.sendActionBar(plugin.getMessages().parse(
                "<aqua>🎣 Chuỗi câu: <gold>×" + streak + "</gold> <gray>(+" + bonusPct + "% tỉ lệ"
                        + (isNight ? " · Đêm ×1.5" : "") + (storming ? " · Mưa" : "") + ")</gray> <aqua>+" + (int) manaGain + " Mana</aqua>"
        ));
    }

    private ItemStack getActiveRod(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        if (main.getType() == Material.FISHING_ROD) return main;
        ItemStack off = player.getInventory().getItemInOffHand();
        return off.getType() == Material.FISHING_ROD ? off : null;
    }

    private void applyFishCatchLore(ItemStack stack, double weightKg, String rarityTag) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;
        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gray>• Phẩm chất: " + rarityTag));
        lore.add(plugin.getMessages().parse(String.format(Locale.US, "<gray>• Trọng lượng: <yellow>%.1f kg</yellow>", weightKg)));
        meta.lore(lore);
        stack.setItemMeta(meta);
    }

    private void giveItemStack(Player player, ItemStack item) {
        InventoryUtil.giveOrDrop(plugin, player, item);
    }

    private boolean isDeepOrSpecialRealm(Player player) {
        World w = player.getWorld();
        if (w.getEnvironment() != World.Environment.NORMAL) return true;
        if (w.getName().toLowerCase(Locale.ROOT).contains("twilight")) return true;
        String biome = player.getLocation().getBlock().getBiome().getKey().getKey().toLowerCase(Locale.ROOT);
        return biome.contains("ocean") || biome.contains("deep") || player.getLocation().getY() < 55;
    }

    public void handleBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;
        Block block = event.getBlock();
        Material mat = block.getType();
        String name = mat.name();
        boolean isHerbSource = mat == Material.SHORT_GRASS || mat == Material.TALL_GRASS
                || mat == Material.FERN || mat == Material.LARGE_FERN
                || name.endsWith("_LEAVES") || mat == Material.DANDELION || mat == Material.POPPY
                || mat == Material.CORNFLOWER || mat == Material.AZURE_BLUET;
        if (!isHerbSource) return;

        double chance = plugin.getConfigManager().getConfig().getDouble("survival.herb-drop-chance", 0.08);
        if (ThreadLocalRandom.current().nextDouble() < chance) {
            ItemStack herb = plugin.getOraxenHook().createItem("et_herb_vital", 1);
            if (herb != null) {
                block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.3, 0.5), herb);
                block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.5, 0.5), 6, 0.2, 0.2, 0.2, 0.01);
            }
        }
    }

    public void handleConsume(PlayerItemConsumeEvent event) {
        if (plugin.getCookingManager() != null) {
            plugin.getCookingManager().handleConsume(event);
            return;
        }
        Player player = event.getPlayer();
        String id = plugin.getOraxenHook().getItemId(event.getItem());
        plugin.getQuestManager().handleProgress(player, QuestType.CONSUME_ITEM, id, 1);

        if (id == null) return;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        double durMult = plugin.getCrownManager() != null && plugin.getCrownManager().hasChefHat(player) ? 1.5 : 1.0;
        switch (id) {
            case "et_stew_traveler" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, (int) Math.round(20 * 300 * durMult), 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, (int) Math.round(20 * 20 * durMult), 0));
            }
            case "et_honey_cake" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, (int) Math.round(20 * 360 * durMult), 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, (int) Math.round(20 * 120 * durMult), 0));
            }
            case "et_dish_herb_soup" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, (int) Math.round(20 * 480 * durMult), 1));
                profile.setFoodManaBuff(3.0, Math.round(480_000L * durMult));
            }
            case "et_dish_star_feast" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, (int) Math.round(20 * 600 * durMult), 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, (int) Math.round(20 * 600 * durMult), 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, (int) Math.round(20 * 600 * durMult), 0));
                profile.setFoodManaBuff(5.0, Math.round(600_000L * durMult));
            }
            case "et_dish_dragon_steak" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, (int) Math.round(20 * 600 * durMult), 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, (int) Math.round(20 * 600 * durMult), 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.HEALTH_BOOST, (int) Math.round(20 * 600 * durMult), 0));
            }
            default -> {}
        }
    }

    public boolean tryCook(Player player, CookRecipe recipe) {
        for (IngredientReq req : recipe.ingredients()) {
            if (plugin.getQuestManager().countMatchingItems(player, req.itemId()) < req.amount()) {
                plugin.getMessages().send(player, "cook-missing-ingredients", Map.of(
                        "item", plugin.getOraxenHook().friendlyName(req.itemId()),
                        "amount", String.valueOf(req.amount())
                ));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return false;
            }
        }
        for (IngredientReq req : recipe.ingredients()) {
            consumeMatching(player, req.itemId(), req.amount());
        }
        ItemStack dish = plugin.getOraxenHook().createItem(recipe.resultItemId(), 1);
        if (dish != null) {
            InventoryUtil.giveOrDrop(plugin, player, dish);
        }
        plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName()).addCoins(1);
        player.playSound(player.getLocation(), Sound.BLOCK_CAMPFIRE_CRACKLE, 1.0f, 1.2f);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.3f);
        plugin.getMessages().send(player, "cook-success", Map.of("dish", recipe.displayName() + " <gold>(+1 Xu)</gold>"));
        plugin.getQuestManager().handleProgress(player, QuestType.COOK_DISH, recipe.resultItemId(), 1);
        return true;
    }

    public boolean openAbyssChest(Player player) {
        if (InventoryUtil.countFreeSlots(player) < 2) {
            plugin.getMessages().send(player, "inventory-full-need-slots", Map.of("needed", "2"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int coins = rnd.nextInt(2, 6);
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        profile.addCoins(coins);

        List<String> lootPool = List.of("et_upgrade_stone", "et_mana_elixir", "et_star_fish", "et_boss_map");
        String picked = lootPool.get(rnd.nextInt(lootPool.size()));
        int amt = rnd.nextInt(1, 3);
        giveItem(player, picked, amt);

        String extra = "";
        if (rnd.nextDouble() < 0.25) {
            List<String> accPool = List.of("et_ring_mana", "et_ring_power", "et_amulet_vitality", "et_amulet_wind", "et_belt_lantern");
            String acc = accPool.get(rnd.nextInt(accPool.size()));
            giveItem(player, acc, 1);
            extra = " + " + plugin.getOraxenHook().friendlyName(acc);
        }

        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.1f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.2, 0), 20, 0.5, 0.5, 0.5, 0.1);
        plugin.getMessages().send(player, "chest-opened", Map.of(
                "coins", String.valueOf(coins),
                "loot", amt + "x " + plugin.getOraxenHook().friendlyName(picked) + extra
        ));
        return true;
    }

    public void redeemCoin(Player player, ItemStack stack) {
        int amount = player.isSneaking() ? stack.getAmount() : 1;
        stack.setAmount(stack.getAmount() - amount);
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        profile.addCoins(amount);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.4f);
        plugin.getMessages().send(player, "coin-redeemed", Map.of(
                "amount", String.valueOf(amount),
                "total", String.valueOf(profile.getCoins())
        ));
    }

    private void giveItem(Player player, String id, int amt) {
        ItemStack stack = plugin.getOraxenHook().createItem(id, amt);
        if (stack != null) {
            InventoryUtil.giveOrDrop(plugin, player, stack);
        }
    }

    private void consumeMatching(Player player, String targetId, int amountToConsume) {
        int remaining = amountToConsume;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (plugin.getOraxenHook().matchesId(item, targetId)) {
                int take = Math.min(remaining, item.getAmount());
                item.setAmount(item.getAmount() - take);
                if (item.getAmount() <= 0) {
                    player.getInventory().setItem(i, null);
                }
                remaining -= take;
            }
        }
    }
}
