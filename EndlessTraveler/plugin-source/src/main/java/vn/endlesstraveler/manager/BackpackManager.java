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

    private final EndlessTravelerPlugin plugin;

    public BackpackManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        BackpackHolder holder = new BackpackHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 27,
                plugin.getMessages().parse("<gold><bold>🎒 Ba Lô Vô Tận Lữ Khách</bold></gold>"));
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
