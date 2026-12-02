package vn.endlesstraveler.manager;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.ItemMeta;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.MenuHolder;
import vn.endlesstraveler.hook.OraxenHook;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;

/**
 * Automatically recalls retired legacy weapons AND legacy Summon Stones (et_summon_*)
 * on player join (inventory, armor, offhand, ender chest, and 27-slot backpack) as well as
 * when opening world storage containers or picking up items, compensating players fairly.
 */
public class RetiredItemRecallManager implements Listener {
    public record RecalledRecord(String itemId, int amount, int enhanceLevel, boolean summonStone) {}

    private final EndlessTravelerPlugin plugin;

    public RetiredItemRecallManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public static boolean isSummonStone(String itemId) {
        return itemId != null && itemId.toLowerCase(Locale.ROOT).startsWith("et_summon_");
    }

    public boolean isEnabled() {
        return plugin.getConfigManager().getConfig().getBoolean("retired-item-recall.enabled", true);
    }

    public boolean isSummonStoneRecallEnabled() {
        return plugin.getConfigManager().getConfig().getBoolean("retired-item-recall.recall-summon-stones", true);
    }

    /**
     * Scans player inventory, cursor, ender chest, and EndlessTraveler backpack.
     * Naturally idempotent: recalled stacks are removed immediately so repeat calls do nothing.
     */
    public int recallForPlayer(Player player, PlayerProfile profile) {
        if (player == null || !isEnabled()) return 0;

        List<RecalledRecord> recalled = new ArrayList<>();
        scanInventory(player.getInventory(), recalled);

        ItemStack cursor = player.getItemOnCursor();
        if (cursor != null && cursor.getType() != Material.AIR) {
            RecalledRecord direct = tryExtractRetired(cursor);
            if (direct != null) {
                recalled.add(direct);
                player.setItemOnCursor(null);
            } else if (sanitizeNestedContainers(cursor, recalled)) {
                player.setItemOnCursor(cursor);
            }
        }

        scanInventory(player.getEnderChest(), recalled);

        if (profile != null) {
            plugin.getBackpackManager().mutateBackpackContents(profile, contents -> scanItemArray(contents, recalled));
        }

        if (!recalled.isEmpty()) {
            compensateAndNotify(player, recalled);
        }
        return recalled.stream().mapToInt(RecalledRecord::amount).sum();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!isEnabled()) return;
        if (!(event.getPlayer() instanceof Player player)) return;

        Inventory top = event.getInventory();
        if (top.getHolder() instanceof MenuHolder || top.getHolder() instanceof BackpackManager.BackpackHolder) {
            return;
        }
        InventoryType type = top.getType();
        if (type == InventoryType.CRAFTING || type == InventoryType.PLAYER || type == InventoryType.CREATIVE) {
            return;
        }

        List<RecalledRecord> recalled = new ArrayList<>();
        scanInventory(top, recalled);
        if (!recalled.isEmpty()) {
            compensateAndNotify(player, recalled);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!isEnabled()) return;
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack stack = event.getItem().getItemStack();
        if (stack.getType() == Material.AIR) return;

        List<RecalledRecord> recalled = new ArrayList<>();
        RecalledRecord direct = tryExtractRetired(stack);
        if (direct != null) {
            recalled.add(direct);
            event.setCancelled(true);
            event.getItem().remove();
        } else if (sanitizeNestedContainers(stack, recalled)) {
            event.getItem().setItemStack(stack);
        }

        if (!recalled.isEmpty()) {
            compensateAndNotify(player, recalled);
        }
    }

    private boolean scanInventory(Inventory inv, List<RecalledRecord> recalled) {
        if (inv == null) return false;
        boolean modified = false;
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack == null || stack.getType() == Material.AIR) continue;
            RecalledRecord direct = tryExtractRetired(stack);
            if (direct != null) {
                recalled.add(direct);
                inv.setItem(i, null);
                modified = true;
            } else if (sanitizeNestedContainers(stack, recalled)) {
                inv.setItem(i, stack);
                modified = true;
            }
        }
        return modified;
    }

    private boolean scanItemArray(ItemStack[] items, List<RecalledRecord> recalled) {
        if (items == null) return false;
        boolean modified = false;
        for (int i = 0; i < items.length; i++) {
            ItemStack stack = items[i];
            if (stack == null || stack.getType() == Material.AIR) continue;
            RecalledRecord direct = tryExtractRetired(stack);
            if (direct != null) {
                recalled.add(direct);
                items[i] = null;
                modified = true;
            } else if (sanitizeNestedContainers(stack, recalled)) {
                modified = true;
            }
        }
        return modified;
    }

    private RecalledRecord tryExtractRetired(ItemStack stack) {
        String id = plugin.getOraxenHook().getCustomItemId(stack);
        if (id == null) return null;
        String low = id.toLowerCase(Locale.ROOT);
        if (CombatManager.isRetiredWeapon(low)) {
            int lvl = plugin.getForgeManager().getEnhanceLevel(stack);
            return new RecalledRecord(low, Math.max(1, stack.getAmount()), lvl, false);
        }
        if (isSummonStoneRecallEnabled() && isSummonStone(low)) {
            return new RecalledRecord(low, Math.max(1, stack.getAmount()), 0, true);
        }
        return null;
    }

    private boolean sanitizeNestedContainers(ItemStack stack, List<RecalledRecord> recalled) {
        if (stack == null || stack.getType() == Material.AIR || !stack.hasItemMeta()) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta instanceof BlockStateMeta bsm && bsm.getBlockState() instanceof ShulkerBox shulker) {
            if (scanInventory(shulker.getInventory(), recalled)) {
                bsm.setBlockState(shulker);
                stack.setItemMeta(bsm);
                return true;
            }
        } else if (meta instanceof BundleMeta bundle) {
            List<ItemStack> kept = new ArrayList<>();
            boolean changed = false;
            for (ItemStack inner : bundle.getItems()) {
                if (inner == null || inner.getType() == Material.AIR) continue;
                RecalledRecord direct = tryExtractRetired(inner);
                if (direct != null) {
                    recalled.add(direct);
                    changed = true;
                } else {
                    if (sanitizeNestedContainers(inner, recalled)) {
                        changed = true;
                    }
                    kept.add(inner);
                }
            }
            if (changed) {
                bundle.setItems(kept);
                stack.setItemMeta(bundle);
                return true;
            }
        }
        return false;
    }

    private void compensateAndNotify(Player player, List<RecalledRecord> recalled) {
        var cfg = plugin.getConfigManager().getConfig();
        int baseStones = Math.max(0, cfg.getInt("retired-item-recall.compensate-upgrade-stones", 3));
        double baseVault = Math.max(0.0, cfg.getDouble("retired-item-recall.compensate-vault", 500.0));
        int mapsPerStone = Math.max(0, cfg.getInt("retired-item-recall.summon-stone-compensate-maps", 1));
        double stoneVault = Math.max(0.0, cfg.getDouble("retired-item-recall.summon-stone-compensate-vault", 150.0));

        int weaponCount = 0;
        int totalUpgradeStones = 0;
        double weaponVault = 0.0;
        Set<String> weaponNames = new LinkedHashSet<>();

        int summonCount = 0;
        int totalMaps = 0;
        double summonVault = 0.0;
        Set<String> summonNames = new LinkedHashSet<>();

        for (RecalledRecord rec : recalled) {
            if (rec.summonStone()) {
                summonCount += rec.amount();
                totalMaps += mapsPerStone * rec.amount();
                summonVault += stoneVault * rec.amount();
                summonNames.add(OraxenHook.resolveFriendlyName(rec.itemId()));
            } else {
                weaponCount += rec.amount();
                totalUpgradeStones += (baseStones + rec.enhanceLevel()) * rec.amount();
                weaponVault += baseVault * rec.amount();
                weaponNames.add(OraxenHook.resolveFriendlyName(rec.itemId()));
            }
        }

        if (weaponCount > 0) {
            giveStackChunked(player, "et_upgrade_stone", totalUpgradeStones);
            if (weaponVault > 0.0 && plugin.getVaultHook().isAvailable()) {
                plugin.getVaultHook().deposit(player, weaponVault);
            }
            String summary = String.join(", ", weaponNames);
            String vaultStr = formatVault(weaponVault);
            plugin.getMessages().send(player, "retired-items-recalled", Map.of(
                    "count", String.valueOf(weaponCount),
                    "items", summary,
                    "stones", String.valueOf(totalUpgradeStones),
                    "vault", vaultStr
            ));
            plugin.getLogger().info("[Recall] Thu hồi " + weaponCount + " vũ khí cũ (" + summary + ") của "
                    + player.getName() + ", bồi hoàn " + totalUpgradeStones + " Đá Tinh Luyện & " + vaultStr);
        }

        if (summonCount > 0) {
            giveStackChunked(player, "et_boss_map", totalMaps);
            if (summonVault > 0.0 && plugin.getVaultHook().isAvailable()) {
                plugin.getVaultHook().deposit(player, summonVault);
            }
            String summary = String.join(", ", summonNames);
            String vaultStr = formatVault(summonVault);
            plugin.getMessages().send(player, "summon-stones-recalled", Map.of(
                    "count", String.valueOf(summonCount),
                    "items", summary,
                    "maps", String.valueOf(totalMaps),
                    "vault", vaultStr
            ));
            plugin.getLogger().info("[Recall] Thu hồi " + summonCount + " Đá Triệu Hồi cũ (" + summary + ") của "
                    + player.getName() + ", đổi sang " + totalMaps + " Bản Đồ Thủ Lĩnh & " + vaultStr);
        }

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.9f, 1.25f);
    }

    private void giveStackChunked(Player player, String itemId, int totalAmount) {
        int rem = totalAmount;
        while (rem > 0) {
            int give = Math.min(64, rem);
            ItemStack stack = plugin.getOraxenHook().createItem(itemId, give);
            if (stack != null) {
                Map<Integer, ItemStack> left = player.getInventory().addItem(stack);
                for (ItemStack drop : left.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
            rem -= give;
        }
    }

    private String formatVault(double amount) {
        return plugin.getVaultHook().isAvailable()
                ? plugin.getVaultHook().format(amount)
                : ((long) amount + " Vault");
    }
}
