package vn.endlesstraveler.listener;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.MainMenuGui;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;
import vn.endlesstraveler.util.InventoryUtil;

import java.util.*;

public class PlayerActivityListener implements Listener {
    private static final Set<Material> NON_UI_INTERACTABLES = EnumSet.of(
            Material.REDSTONE_ORE,
            Material.DEEPSLATE_REDSTONE_ORE,
            Material.MOVING_PISTON,
            Material.TNT,
            Material.PUMPKIN
    );

    private static final Set<Material> EXPLICIT_UI_INTERACTABLES = EnumSet.of(
            Material.CHEST, Material.TRAPPED_CHEST, Material.ENDER_CHEST, Material.BARREL,
            Material.CRAFTING_TABLE, Material.CRAFTER,
            Material.FURNACE, Material.BLAST_FURNACE, Material.SMOKER,
            Material.ANVIL, Material.CHIPPED_ANVIL, Material.DAMAGED_ANVIL,
            Material.SMITHING_TABLE, Material.ENCHANTING_TABLE, Material.BREWING_STAND,
            Material.GRINDSTONE, Material.LOOM, Material.CARTOGRAPHY_TABLE, Material.STONECUTTER,
            Material.HOPPER, Material.DISPENSER, Material.DROPPER,
            Material.LECTERN, Material.BEACON, Material.BELL, Material.JUKEBOX,
            Material.COMPOSTER, Material.CAMPFIRE, Material.SOUL_CAMPFIRE,
            Material.CHISELED_BOOKSHELF, Material.DECORATED_POT,
            Material.RESPAWN_ANCHOR, Material.LODESTONE,
            Material.NOTE_BLOCK, Material.REPEATER, Material.COMPARATOR,
            Material.DAYLIGHT_DETECTOR, Material.LEVER, Material.CAKE,
            Material.SHULKER_BOX
    );

    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Long> lastEntityInteractMs = new HashMap<>();

    public PlayerActivityListener(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public static boolean isInteractiveBlock(Material mat) {
        if (mat == null || NON_UI_INTERACTABLES.contains(mat)) return false;
        if (EXPLICIT_UI_INTERACTABLES.contains(mat)) return true;
        String name = mat.name();
        if (name.endsWith("_SHULKER_BOX") || name.endsWith("_DOOR") || name.endsWith("_TRAPDOOR")
                || name.endsWith("_FENCE_GATE") || name.endsWith("_BUTTON")
                || name.endsWith("_BED") || name.endsWith("_SIGN")) {
            return true;
        }
        return Bukkit.getServer() != null && mat.isInteractable();
    }

    private static boolean isInteractiveEntity(Entity entity) {
        return entity instanceof Villager
                || entity instanceof WanderingTrader
                || entity instanceof InventoryHolder
                || entity instanceof ItemFrame
                || entity instanceof ArmorStand
                || entity instanceof Interaction
                || entity instanceof Allay
                || entity instanceof Tameable
                || entity instanceof AbstractHorse;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getCombatManager().clearDead(player.getUniqueId());
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        plugin.getQuestManager().syncCompletedBossQuests(player, profile);
        if (plugin.getRetiredItemRecallManager() != null) {
            plugin.getRetiredItemRecallManager().recallForPlayer(player, profile);
        }
        plugin.getElementManager().ensureAssigned(player, profile, true);
        plugin.getElementManager().applyPassiveStats(player, profile);
        plugin.getOriginManager().applyOriginStats(player, profile);
        plugin.getCrownManager().applyCrownStats(player);
        plugin.getAccessoryManager().applyStats(player, profile);
        if (plugin.getDatapackRelicManager() != null) {
            plugin.getDatapackRelicManager().refreshPlayerRelics(player, profile);
        }
        if (plugin.getCookingManager() != null) {
            plugin.getCookingManager().restoreBuffsOnJoin(player);
        }

        if (!player.hasPlayedBefore() && plugin.getConfigManager().getConfig().getBoolean("plugin.give-handbook-on-first-join", true)) {
            String bookId = plugin.getConfigManager().getConfig().getString("plugin.handbook-item-id", "et_handbook");
            ItemStack book = plugin.getOraxenHook().createItem(bookId, 1);
            if (book != null) {
                InventoryUtil.giveOrDrop(plugin, player, book);
                plugin.getMessages().send(player, "handbook-received");
            }
        }
        if (!player.hasPlayedBefore() && plugin.getConfigManager().getConfig().getBoolean("plugin.give-guide-on-first-join", true)) {
            vn.endlesstraveler.gui.GuideBookGui.giveIfNotOwned(plugin, player);
        }
        plugin.getQuestManager().handleProgress(player, QuestType.REACH_LEVEL, "LEVEL", player.getLevel());
        if (plugin.getRecipeManager() != null) {
            plugin.getRecipeManager().syncUnlockedRecipes(player, profile);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            if (plugin.getRetiredItemRecallManager() != null) {
                plugin.getRetiredItemRecallManager().recallForPlayer(player, profile);
            }
            if (plugin.getCrownManager() != null) {
                plugin.getCrownManager().refreshInventoryCrownLore(player);
            }
            if (plugin.getCombatManager() != null) {
                plugin.getCombatManager().refreshInventoryWeaponLore(player);
            }
            if (plugin.getMarketManager() != null) {
                plugin.getMarketManager().payoutPendingEarnings(player);
            }
            if (plugin.getRecipeManager() != null) {
                plugin.getRecipeManager().syncUnlockedRecipes(player, profile);
            }
            plugin.getCompanionManager().spawnOrRespawn(player, profile);
            plugin.getSpellManager().sendManaActionBar(player, profile);
        }, 10L);

        if (profile.getOriginType().isEmpty()) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && profile.getOriginType().isEmpty()) {
                    vn.endlesstraveler.gui.OriginGui.openPicker(plugin, player, false);
                }
            }, 25L);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        lastEntityInteractMs.remove(player.getUniqueId());
        plugin.getAccessoryManager().clearLight(player);
        if (plugin.getDatapackRelicManager() != null) {
            plugin.getDatapackRelicManager().cleanup(player);
        }
        plugin.getCompanionManager().dismiss(player, false);
        plugin.getCombatManager().cleanup(player.getUniqueId());
        plugin.getCrownManager().cleanup(player.getUniqueId());
        plugin.getOriginManager().cleanup(player.getUniqueId());
        plugin.getElementManager().cleanup(player.getUniqueId());
        plugin.getRegionTitleManager().cleanup(player.getUniqueId());
        plugin.getSpellManager().cleanup(player.getUniqueId());
        plugin.getWaystoneManager().cleanup(player.getUniqueId());
        plugin.getSurvivalManager().cleanup(player.getUniqueId());
        plugin.getDatabaseManager().unload(player.getUniqueId());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        plugin.getAccessoryManager().clearLight(player);
        if (plugin.getDatapackRelicManager() != null) {
            plugin.getDatapackRelicManager().cleanup(player);
        }
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && !player.isDead() && player.getHealth() > 0.0) {
                plugin.getElementManager().applyPassiveStats(player, profile);
                plugin.getOriginManager().applyOriginStats(player, profile);
                plugin.getCrownManager().applyCrownStats(player);
                plugin.getAccessoryManager().applyStats(player, profile);
        if (plugin.getDatapackRelicManager() != null) {
            plugin.getDatapackRelicManager().refreshPlayerRelics(player, profile);
        }
                plugin.getCompanionManager().spawnOrRespawn(player, profile);
            }
        }, 5L);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getKeepInventory()) return;

        var cfg = plugin.getConfigManager().getConfig();
        Set<String> soulbound = new HashSet<>();
        for (String id : cfg.getStringList("plugin.soulbound-items")) {
            if (id != null && !id.isBlank()) {
                soulbound.add(id.trim().toLowerCase(Locale.ROOT));
            }
        }
        if (cfg.getBoolean("plugin.keep-handbook-on-death", true)) {
            String handbookId = cfg.getString("plugin.handbook-item-id", "et_handbook");
            if (handbookId != null && !handbookId.isBlank()) {
                soulbound.add(handbookId.trim().toLowerCase(Locale.ROOT));
            }
        }
        if (soulbound.isEmpty()) return;

        Iterator<ItemStack> it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemStack drop = it.next();
            if (drop == null || drop.getType() == Material.AIR) continue;
            String itemId = plugin.getOraxenHook().getItemId(drop);
            if (itemId != null && soulbound.contains(itemId.toLowerCase(Locale.ROOT))) {
                it.remove();
                event.getItemsToKeep().add(drop);
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && !player.isDead() && player.getHealth() > 0.0) {
                plugin.getElementManager().applyPassiveStats(player, profile);
                plugin.getOriginManager().applyOriginStats(player, profile);
                plugin.getCrownManager().applyCrownStats(player);
                plugin.getAccessoryManager().applyStats(player, profile);
        if (plugin.getDatapackRelicManager() != null) {
            plugin.getDatapackRelicManager().refreshPlayerRelics(player, profile);
        }
                plugin.getCompanionManager().spawnOrRespawn(player, profile);
            }
        }, 5L);
    }

    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        if (event.getAmount() <= 0) return;
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        double mult = plugin.getAccessoryManager().getXpMultiplier(profile)
                * plugin.getOriginManager().getXpMultiplier(profile)
                * plugin.getCrownManager().getXpMultiplier(player);
        if (mult > 1.001) {
            event.setAmount((int) Math.round(event.getAmount() * mult));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        boolean isStation = plugin.getCookingStationManager() != null
                && plugin.getCookingStationManager().isStationInteraction(event.getRightClicked());
        boolean isTrophy = plugin.getFishTrophyManager() != null
                && plugin.getFishTrophyManager().isTrophyInteraction(event.getRightClicked());
        boolean isFeast = plugin.getFeastDisplayManager() != null
                && plugin.getFeastDisplayManager().isFeastInteraction(event.getRightClicked());
        if (isStation || isTrophy || isFeast || (!event.isCancelled() && !player.isSneaking() && isInteractiveEntity(event.getRightClicked()))) {
            lastEntityInteractMs.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        boolean isStation = plugin.getCookingStationManager() != null
                && plugin.getCookingStationManager().isStationInteraction(event.getRightClicked());
        boolean isTrophy = plugin.getFishTrophyManager() != null
                && plugin.getFishTrophyManager().isTrophyInteraction(event.getRightClicked());
        boolean isFeast = plugin.getFeastDisplayManager() != null
                && plugin.getFeastDisplayManager().isFeastInteraction(event.getRightClicked());
        if (isStation || isTrophy || isFeast || (!event.isCancelled() && !player.isSneaking() && isInteractiveEntity(event.getRightClicked()))) {
            lastEntityInteractMs.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (action == Action.RIGHT_CLICK_BLOCK) {
            Block clicked = event.getClickedBlock();
            if (clicked != null && plugin.getCookingStationManager() != null
                    && plugin.getCookingStationManager().isStationBlock(clicked)) {
                return;
            }
            if (clicked != null && plugin.getFishTrophyManager() != null
                    && plugin.getFishTrophyManager().isTrophyBlock(clicked)) {
                return;
            }
            if (clicked != null && plugin.getFeastDisplayManager() != null
                    && plugin.getFeastDisplayManager().isFeastBlock(clicked)) {
                return;
            }
            if (!player.isSneaking() && clicked != null && isInteractiveBlock(clicked.getType())) {
                return;
            }
        }
        if (System.currentTimeMillis() - lastEntityInteractMs.getOrDefault(player.getUniqueId(), 0L) <= 150L) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null || item.getType() == Material.AIR) return;

        String itemId = plugin.getOraxenHook().getItemId(item);
        if (itemId == null) return;

        String handbookId = plugin.getConfigManager().getConfig().getString("plugin.handbook-item-id", "et_handbook");
        if (itemId.equalsIgnoreCase(handbookId)) {
            event.setCancelled(true);
            MainMenuGui.open(plugin, player);
            return;
        }

        if (itemId.equalsIgnoreCase("et_boss_map")) {
            event.setCancelled(true);
            plugin.getDungeonBossManager().handleBossMapUse(player, item, player.isSneaking());
            return;
        }

        if (itemId.equalsIgnoreCase("et_backpack")) {
            event.setCancelled(true);
            plugin.getBackpackManager().tryExpandOrOpen(player, item);
            return;
        }

        if (itemId.equalsIgnoreCase("et_waystone_scroll")) {
            event.setCancelled(true);
            plugin.getWaystoneManager().tryExpandOrOpen(player, item);
            return;
        }

        if (itemId.equalsIgnoreCase("et_orb_rebirth")) {
            event.setCancelled(true);
            vn.endlesstraveler.gui.RebirthGui.open(plugin, player);
            return;
        }

        if (itemId.equalsIgnoreCase("et_coin")) {
            event.setCancelled(true);
            plugin.getSurvivalManager().redeemCoin(player, item);
            return;
        }

        if (itemId.equalsIgnoreCase("et_abyss_chest")) {
            event.setCancelled(true);
            if (plugin.getSurvivalManager().openAbyssChest(player)) {
                item.setAmount(item.getAmount() - 1);
            }
            return;
        }

        String elixirId = plugin.getConfigManager().getConfig().getString("mana.elixir-item-id", "et_mana_elixir");
        if (itemId.equalsIgnoreCase(elixirId)) {
            event.setCancelled(true);
            if (plugin.getSpellManager().tryUseManaElixir(player)) {
                item.setAmount(item.getAmount() - 1);
            }
            return;
        }

        if (plugin.getSpellManager().isSpellbook(itemId)) {
            event.setCancelled(true);
            if (player.isSneaking()) {
                plugin.getSpellManager().cycleSpellbook(player, item, itemId);
            } else {
                plugin.getSpellManager().castSpellbook(player, item, itemId);
            }
            return;
        }

        BossVisualSpec summonBoss = plugin.getBossVisualManager().getBySummonItem(itemId);
        if (summonBoss != null) {
            event.setCancelled(true);
            if (plugin.getRetiredItemRecallManager() != null
                    && plugin.getRetiredItemRecallManager().isEnabled()
                    && plugin.getRetiredItemRecallManager().isSummonStoneRecallEnabled()) {
                PlayerProfile prof = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                plugin.getRetiredItemRecallManager().recallForPlayer(player, prof);
                return;
            }
            if (plugin.getSpellManager().trySummonBoss(player, summonBoss)) {
                item.setAmount(item.getAmount() - 1);
            }
            return;
        }

        if (plugin.getCrownManager().isCrown(itemId)) {
            event.setCancelled(true);
            plugin.getCrownManager().equipFromHand(player, item);
            return;
        }

        if (plugin.getAccessoryManager().getSpec(itemId) != null) {
            event.setCancelled(true);
            plugin.getAccessoryManager().equipFromInventory(player, item);
            return;
        }

        plugin.getSpellManager().tryCastWeaponSpell(player, item, itemId);
    }

    @EventHandler
    public void onEntityKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;
        plugin.getQuestManager().handleProgress(killer, QuestType.KILL_MOB, event.getEntityType().name(), 1);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        plugin.getSurvivalManager().handleBlockBreak(event);
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (event.isCancelled()) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack result = event.getRecipe().getResult();
        String id = plugin.getOraxenHook().getItemId(result);
        int amount = result.getAmount();
        if (event.isShiftClick() && event.getInventory() instanceof CraftingInventory craftInv) {
            int maxCrafts = Integer.MAX_VALUE;
            for (ItemStack ing : craftInv.getMatrix()) {
                if (ing != null && ing.getType() != Material.AIR) {
                    maxCrafts = Math.min(maxCrafts, ing.getAmount());
                }
            }
            if (maxCrafts != Integer.MAX_VALUE && maxCrafts > 0) {
                amount = result.getAmount() * maxCrafts;
            }
        }
        plugin.getQuestManager().handleProgress(player, QuestType.CRAFT_ITEM, id, amount);
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        plugin.getSurvivalManager().handleFish(event);
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        plugin.getSurvivalManager().handleConsume(event);
    }

    @EventHandler
    public void onLevelUp(PlayerLevelChangeEvent event) {
        plugin.getQuestManager().handleProgress(event.getPlayer(), QuestType.REACH_LEVEL, "LEVEL", event.getNewLevel());
    }
}
