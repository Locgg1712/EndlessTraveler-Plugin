package vn.endlesstraveler.util;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class InventoryUtil {
    private InventoryUtil() {}

    public static int countFreeSlots(Player player) {
        if (player == null) return 0;
        int free = 0;
        for (ItemStack slot : player.getInventory().getStorageContents()) {
            if (slot == null || slot.getType() == Material.AIR) {
                free++;
            }
        }
        return free;
    }

    public static boolean canFit(Player player, List<ItemStack> items) {
        return missingSlots(player, items) == 0;
    }

    public static int missingSlots(Player player, List<ItemStack> items) {
        if (player == null || items == null || items.isEmpty()) return 0;
        ItemStack[] raw = player.getInventory().getStorageContents();
        ItemStack[] sim = new ItemStack[raw.length];
        for (int i = 0; i < raw.length; i++) {
            sim[i] = raw[i] != null && raw[i].getType() != Material.AIR ? raw[i].clone() : null;
        }

        int extraSlots = 0;
        for (ItemStack src : items) {
            if (src == null || src.getType() == Material.AIR || src.getAmount() <= 0) continue;
            int remaining = src.getAmount();
            int maxStack = Math.max(1, src.getMaxStackSize());

            // First top up existing similar stacks
            for (int i = 0; i < sim.length && remaining > 0; i++) {
                ItemStack existing = sim[i];
                if (existing != null && existing.isSimilar(src) && existing.getAmount() < maxStack) {
                    int add = Math.min(remaining, maxStack - existing.getAmount());
                    existing.setAmount(existing.getAmount() + add);
                    remaining -= add;
                }
            }

            // Then fill empty slots in storage
            for (int i = 0; i < sim.length && remaining > 0; i++) {
                if (sim[i] == null) {
                    int put = Math.min(remaining, maxStack);
                    ItemStack placed = src.clone();
                    placed.setAmount(put);
                    sim[i] = placed;
                    remaining -= put;
                }
            }

            if (remaining > 0) {
                extraSlots += (int) Math.ceil(remaining / (double) maxStack);
            }
        }
        return extraSlots;
    }

    public static boolean giveOrDrop(EndlessTravelerPlugin plugin, Player player, ItemStack stack) {
        if (player == null || stack == null || stack.getType() == Material.AIR || stack.getAmount() <= 0) {
            return true;
        }
        int maxStack = Math.max(1, stack.getMaxStackSize());
        int remaining = stack.getAmount();
        List<ItemStack> chunks = new ArrayList<>();
        while (remaining > 0) {
            int take = Math.min(remaining, maxStack);
            ItemStack chunk = stack.clone();
            chunk.setAmount(take);
            chunks.add(chunk);
            remaining -= take;
        }

        int droppedCount = 0;
        for (ItemStack chunk : chunks) {
            Map<Integer, ItemStack> left = player.getInventory().addItem(chunk);
            for (ItemStack drop : left.values()) {
                if (drop == null || drop.getType() == Material.AIR || drop.getAmount() <= 0) continue;
                droppedCount += drop.getAmount();
                Item droppedEntity = player.getWorld().dropItem(player.getLocation(), drop);
                droppedEntity.setPickupDelay(10);
                droppedEntity.setOwner(player.getUniqueId());
            }
        }

        if (droppedCount > 0 && plugin != null) {
            String itemId = plugin.getOraxenHook().getItemId(stack);
            String friendly = plugin.getOraxenHook().friendlyName(itemId != null ? itemId : stack.getType().name());
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.9f, 0.7f);
            plugin.getMessages().send(player, "inventory-full-dropped", Map.of(
                    "amount", String.valueOf(droppedCount),
                    "item", friendly
            ));
            return false;
        }
        return true;
    }

    public static void giveOrDropAll(EndlessTravelerPlugin plugin, Player player, ItemStack... stacks) {
        if (stacks == null) return;
        for (ItemStack st : Arrays.asList(stacks)) {
            giveOrDrop(plugin, player, st);
        }
    }
}
