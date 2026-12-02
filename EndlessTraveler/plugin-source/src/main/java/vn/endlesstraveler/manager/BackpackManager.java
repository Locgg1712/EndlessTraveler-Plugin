package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.Base64;
import java.util.UUID;
import java.util.function.Function;

public class BackpackManager implements Listener {
    public static class BackpackHolder implements InventoryHolder {
        private final UUID ownerUuid;
        private Inventory inventory;

        public BackpackHolder(UUID ownerUuid) {
            this.ownerUuid = ownerUuid;
        }

        public UUID getOwnerUuid() { return ownerUuid; }
        public void setInventory(Inventory inventory) { this.inventory = inventory; }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }

    public static final int DEFAULT_ROWS = 1;
    public static final int MAX_ROWS = 6;

    private final EndlessTravelerPlugin plugin;

    public BackpackManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public int getUnlockedRows(PlayerProfile profile) {
        int rows = Math.max(DEFAULT_ROWS, Math.min(MAX_ROWS, profile.getBackpackRows()));
        int highestSlot = getHighestOccupiedSlot(profile);
        if (highestSlot >= 0) {
            int requiredRows = Math.min(MAX_ROWS, (highestSlot / 9) + 1);
            if (requiredRows > rows) {
                rows = requiredRows;
                profile.setBackpackRows(rows);
            }
        }
        return rows;
    }

    public int getCapacitySlots(PlayerProfile profile) {
        return getUnlockedRows(profile) * 9;
    }

    private int getHighestOccupiedSlot(PlayerProfile profile) {
        String raw = profile.getBackpackData();
        if (raw == null || raw.isEmpty()) return -1;
        try {
            ItemStack[] items = ItemStack.deserializeItemsFromBytes(Base64.getDecoder().decode(raw));
            for (int i = items.length - 1; i >= 0; i--) {
                if (items[i] != null && items[i].getType() != Material.AIR) {
                    return i;
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    public void open(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int rows = getUnlockedRows(profile);
        int size = rows * 9;
        BackpackHolder holder = new BackpackHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, size,
                plugin.getMessages().parse("<gold><bold>🎒 Ba Lô Lữ Khách (" + size + " Ô)</bold></gold>"));
        holder.setInventory(inv);

        String raw = profile.getBackpackData();
        if (raw != null && !raw.isEmpty()) {
            try {
                byte[] bytes = Base64.getDecoder().decode(raw);
                ItemStack[] items = ItemStack.deserializeItemsFromBytes(bytes);
                for (int i = 0; i < Math.min(inv.getSize(), items.length); i++) {
                    inv.setItem(i, items[i]);
                }
            } catch (Throwable e) {
                plugin.getLogger().warning("Không thể đọc dữ liệu Ba Lô của " + player.getName() + ": " + e.getMessage());
            }
        }
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 0.9f, 1.15f);
        player.openInventory(inv);
    }

    public boolean tryExpandOrOpen(Player player, ItemStack item) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int currentRows = getUnlockedRows(profile);
        if (currentRows >= MAX_ROWS) {
            plugin.getMessages().send(player, "backpack-max-size", java.util.Map.of("max", String.valueOf(MAX_ROWS * 9)));
            open(player);
            return false;
        }
        int newRows = currentRows + 1;
        profile.setBackpackRows(newRows);
        if (item != null && item.getAmount() > 0) {
            item.setAmount(item.getAmount() - 1);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.85f, 1.35f);
        plugin.getMessages().send(player, "backpack-expanded", java.util.Map.of(
                "rows", String.valueOf(newRows),
                "slots", String.valueOf(newRows * 9),
                "max", String.valueOf(MAX_ROWS * 9)
        ));
        open(player);
        return true;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof BackpackHolder holder)) return;
        if (!(event.getPlayer() instanceof Player player)) return;

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(holder.getOwnerUuid(), player.getName());
        try {
            byte[] bytes = ItemStack.serializeItemsAsBytes(event.getInventory().getContents());
            profile.setBackpackData(Base64.getEncoder().encodeToString(bytes));
        } catch (Throwable e) {
            plugin.getLogger().warning("Không thể lưu Ba Lô của " + player.getName() + ": " + e.getMessage());
        }
    }

    public int countUsedSlots(PlayerProfile profile) {
        String raw = profile.getBackpackData();
        if (raw == null || raw.isEmpty()) return 0;
        try {
            ItemStack[] items = ItemStack.deserializeItemsFromBytes(Base64.getDecoder().decode(raw));
            int used = 0;
            for (ItemStack it : items) {
                if (it != null && it.getType() != Material.AIR) used++;
            }
            return used;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public boolean mutateBackpackContents(PlayerProfile profile, Function<ItemStack[], Boolean> mutator) {
        if (profile == null || mutator == null) return false;
        String raw = profile.getBackpackData();
        if (raw == null || raw.isEmpty()) return false;
        try {
            ItemStack[] items = ItemStack.deserializeItemsFromBytes(Base64.getDecoder().decode(raw));
            boolean modified = Boolean.TRUE.equals(mutator.apply(items));
            if (modified) {
                byte[] bytes = ItemStack.serializeItemsAsBytes(items);
                profile.setBackpackData(Base64.getEncoder().encodeToString(bytes));
            }
            return modified;
        } catch (Throwable e) {
            plugin.getLogger().warning("Không thể cập nhật dữ liệu Ba Lô của " + profile.getPlayerName() + ": " + e.getMessage());
            return false;
        }
    }
}
