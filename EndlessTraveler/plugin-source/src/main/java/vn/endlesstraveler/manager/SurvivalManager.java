package vn.endlesstraveler.manager;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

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

    public SurvivalManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        registerRecipes();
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
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        Player player = event.getPlayer();
        plugin.getQuestManager().handleProgress(player, QuestType.FISH_COUNT, "ANY", 1);

        double starChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-star-chance", 0.22);
        double carpChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-carp-chance", 0.15);
        double chestChance = plugin.getConfigManager().getConfig().getDouble("survival.fish-chest-chance", 0.08);

        double roll = ThreadLocalRandom.current().nextDouble();
        String bonusId = null;
        if (roll < chestChance && (isDeepOrSpecialRealm(player))) {
            bonusId = "et_abyss_chest";
        } else if (roll < chestChance + carpChance) {
            bonusId = "et_twilight_carp";
        } else if (roll < chestChance + carpChance + starChance) {
            bonusId = "et_star_fish";
        }

        if (bonusId != null) {
            ItemStack item = plugin.getOraxenHook().createItem(bonusId, 1);
            if (item != null) {
                Map<Integer, ItemStack> left = player.getInventory().addItem(item);
                for (ItemStack drop : left.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.4f);
                plugin.getMessages().send(player, "fish-bonus", Map.of("item", plugin.getOraxenHook().friendlyName(bonusId)));
            }
        }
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
        Player player = event.getPlayer();
        String id = plugin.getOraxenHook().getItemId(event.getItem());
        plugin.getQuestManager().handleProgress(player, QuestType.CONSUME_ITEM, id, 1);

        if (id == null) return;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        switch (id) {
            case "et_stew_traveler" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 300, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 20 * 20, 0));
            }
            case "et_honey_cake" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 360, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 120, 0));
            }
            case "et_dish_herb_soup" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 480, 1));
                profile.setFoodManaBuff(3.0, 480_000L);
            }
            case "et_dish_star_feast" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 600, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 600, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 20 * 600, 0));
                profile.setFoodManaBuff(5.0, 600_000L);
            }
            case "et_dish_dragon_steak" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 600, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20 * 600, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.HEALTH_BOOST, 20 * 600, 0));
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
            Map<Integer, ItemStack> left = player.getInventory().addItem(dish);
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        player.playSound(player.getLocation(), Sound.BLOCK_CAMPFIRE_CRACKLE, 1.0f, 1.2f);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.3f);
        plugin.getMessages().send(player, "cook-success", Map.of("dish", recipe.displayName()));
        plugin.getQuestManager().handleProgress(player, QuestType.COOK_DISH, recipe.resultItemId(), 1);
        return true;
    }

    public boolean openAbyssChest(Player player) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int coins = rnd.nextInt(2, 6);
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        profile.addCoins(coins);

        List<String> lootPool = List.of("et_upgrade_stone", "et_mana_elixir", "et_star_fish");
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
            Map<Integer, ItemStack> left = player.getInventory().addItem(stack);
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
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
