package vn.endlesstraveler.listener;

import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockCookEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prevents custom EndlessTraveler (et_*) items from being consumed as vanilla
 * crafting, smelting, brewing, composting, anvil sacrifice, smithing, or
 * villager trade ingredients.
 */
public class CustomItemProtectionListener implements Listener {
    private static final Set<String> ALLOWED_NAMESPACES = Set.of("oraxen", "endlesstraveler");
    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Long> hintCooldowns = new ConcurrentHashMap<>();

    public CustomItemProtectionListener(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public static boolean isCustomEtId(String id) {
        return id != null && id.toLowerCase(Locale.ROOT).startsWith("et_");
    }

    public boolean isEtItem(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        return isCustomEtId(plugin.getOraxenHook().getCustomItemId(stack));
    }

    private boolean isAllowedRecipe(Recipe recipe) {
        if (!(recipe instanceof Keyed keyed)) return false;
        String ns = keyed.getKey().getNamespace();
        if (!ALLOWED_NAMESPACES.contains(ns)) return false;
        // Allow Oraxen recipes and registered EndlessTraveler custom-ingredient recipes
        return true;
    }

    private void notifyBlocked(Player player) {
        if (player == null) return;
        long now = System.currentTimeMillis();
        Long prev = hintCooldowns.get(player.getUniqueId());
        if (prev == null || now - prev >= 2500L) {
            hintCooldowns.put(player.getUniqueId(), now);
            plugin.getMessages().send(player, "craft-blocked-custom");
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe instanceof Keyed keyed && "endlesstraveler".equals(keyed.getKey().getNamespace())) {
            if (plugin.getRecipeManager() != null && plugin.getRecipeManager().isCustomIngredientRecipe(keyed.getKey())) {
                return;
            }
        }
        if (isAllowedRecipe(recipe) && !(recipe instanceof Keyed k && "endlesstraveler".equals(k.getKey().getNamespace()))) {
            return;
        }
        for (ItemStack s : event.getInventory().getMatrix()) {
            if (isEtItem(s)) {
                event.getInventory().setResult(null);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCraftItem(CraftItemEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe instanceof Keyed keyed) {
            String ns = keyed.getKey().getNamespace();
            if ("oraxen".equals(ns)) return;
            if ("endlesstraveler".equals(ns) && plugin.getRecipeManager() != null
                    && plugin.getRecipeManager().isCustomIngredientRecipe(keyed.getKey())) {
                return;
            }
        }
        for (ItemStack s : event.getInventory().getMatrix()) {
            if (isEtItem(s)) {
                event.setCancelled(true);
                if (event.getWhoClicked() instanceof Player p) notifyBlocked(p);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnaceStartSmelt(FurnaceStartSmeltEvent event) {
        if (isEtItem(event.getSource())) {
            event.setTotalCookTime(Integer.MAX_VALUE);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnaceSmelt(FurnaceSmeltEvent event) {
        if (isEtItem(event.getSource())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFurnaceBurn(FurnaceBurnEvent event) {
        if (isEtItem(event.getFuel())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockCook(BlockCookEvent event) {
        if (isEtItem(event.getSource())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        SmithingInventory inv = event.getInventory();
        for (int i = 0; i < 3; i++) {
            if (isEtItem(inv.getItem(i))) {
                event.setResult(null);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getItem(0);
        ItemStack second = inv.getItem(1);
        // Never allow et_* item as anvil sacrifice/material in slot 1 (blocks repair/combine exploit)
        if (isEtItem(second)) {
            event.setResult(null);
            return;
        }
        if (isEtItem(first) && second != null && !second.getType().isAir()) {
            String firstId = plugin.getOraxenHook().getCustomItemId(first);
            // Only custom equipable items (weapons, shields, crowns/hats, fishing rods) may be enchanted/repaired in Anvil
            if (!CustomEnchantListener.isEnchantableEquipment(firstId, first.getType())) {
                event.setResult(null);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
        GrindstoneInventory inv = event.getInventory();
        ItemStack top = inv.getItem(0);
        ItemStack bot = inv.getItem(1);
        boolean hasTop = top != null && !top.getType().isAir();
        boolean hasBot = bot != null && !bot.getType().isAir();

        // Block 2-item Grindstone combine whenever either slot is an et_* item (prevents destroying custom gear)
        if (hasTop && hasBot && (isEtItem(top) || isEtItem(bot))) {
            event.setResult(null);
            return;
        }

        // Single et_* item: allow disenchanting enchantable equipment cleanly (including PAPER crowns & BLAZE_ROD staff)
        ItemStack single = hasTop ? top : (hasBot ? bot : null);
        if (single != null && isEtItem(single)) {
            String id = plugin.getOraxenHook().getCustomItemId(single);
            if (!CustomEnchantListener.isEnchantableEquipment(id, single.getType())) {
                event.setResult(null);
                return;
            }
            boolean hasRemovable = single.getEnchantments().keySet().stream().anyMatch(e -> !e.isCursed());
            if (!hasRemovable) {
                event.setResult(null);
                return;
            }
            if (event.getResult() == null || event.getResult().getType().isAir()) {
                ItemStack stripped = single.clone();
                for (Enchantment ench : new ArrayList<>(stripped.getEnchantments().keySet())) {
                    if (!ench.isCursed()) {
                        stripped.removeEnchantment(ench);
                    }
                }
                ItemMeta sm = stripped.getItemMeta();
                if (sm instanceof Repairable rep) {
                    rep.setRepairCost(0);
                    stripped.setItemMeta(sm);
                }
                event.setResult(stripped);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        BrewerInventory inv = event.getContents();
        for (ItemStack item : inv.getContents()) {
            if (isEtItem(item)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTradeSelect(TradeSelectEvent event) {
        if (!(event.getWhoClicked() instanceof Player p)) return;
        MerchantInventory inv = event.getInventory();
        if (isEtItem(inv.getItem(0)) || isEtItem(inv.getItem(1))) {
            event.setCancelled(true);
            notifyBlocked(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockedInventoryClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top instanceof MerchantInventory || top instanceof BrewerInventory || top instanceof FurnaceInventory
                || top instanceof StonecutterInventory || top instanceof CartographyInventory || top instanceof LoomInventory) {
            boolean clickingTop = event.getClickedInventory() != null && event.getClickedInventory().equals(top);
            boolean shiftFromBottom = event.isShiftClick() && event.getClickedInventory() != null
                    && !event.getClickedInventory().equals(top) && isEtItem(event.getCurrentItem());
            ItemStack cursor = event.getCursor();
            ItemStack hotbar = (event.getClick() == ClickType.NUMBER_KEY && event.getWhoClicked() instanceof Player pl)
                    ? pl.getInventory().getItem(event.getHotbarButton())
                    : null;

            if (shiftFromBottom || (clickingTop && (isEtItem(cursor) || isEtItem(hotbar) || isEtItem(event.getCurrentItem())))) {
                // Allow removing an already-present item? Better: if top slot already has something, let player take it out, only block placing et_* into top
                if (clickingTop && !isEtItem(cursor) && !isEtItem(hotbar) && event.getAction() != InventoryAction.SWAP_WITH_CURSOR) {
                    return;
                }
                event.setCancelled(true);
                if (event.getWhoClicked() instanceof Player p) notifyBlocked(p);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockedInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top instanceof MerchantInventory || top instanceof BrewerInventory || top instanceof FurnaceInventory
                || top instanceof StonecutterInventory || top instanceof CartographyInventory || top instanceof LoomInventory) {
            if (!isEtItem(event.getOldCursor())) return;
            int topSize = top.getSize();
            for (int slot : event.getRawSlots()) {
                if (slot < topSize) {
                    event.setCancelled(true);
                    if (event.getWhoClicked() instanceof Player p) notifyBlocked(p);
                    return;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHopperMove(InventoryMoveItemEvent event) {
        Inventory dest = event.getDestination();
        if ((dest instanceof FurnaceInventory || dest instanceof BrewerInventory) && isEtItem(event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onWorldBlockInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (block == null) return;
        if (plugin.getCookingStationManager() != null && plugin.getCookingStationManager().isStationBlock(block)) {
            return;
        }
        Material type = block.getType();
        if (type != Material.COMPOSTER && type != Material.CAMPFIRE && type != Material.SOUL_CAMPFIRE) return;
        if (isEtItem(event.getItem())) {
            event.setCancelled(true);
            notifyBlocked(event.getPlayer());
        }
    }
}
