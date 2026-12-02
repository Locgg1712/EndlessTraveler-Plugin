package vn.endlesstraveler.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class MenuHolder implements InventoryHolder {
    @FunctionalInterface
    public interface BottomSlotClickHandler {
        void onClick(Player player, int slot, ItemStack clickedItem);
    }

    private final Inventory inventory;
    private final Map<Integer, BiConsumer<Player, ClickType>> actions = new HashMap<>();
    private BiConsumer<Player, ItemStack> bottomClickHandler;
    private BottomSlotClickHandler bottomSlotClickHandler;

    public MenuHolder(EndlessTravelerPlugin plugin, int size, String titleMiniMessage) {
        this.inventory = Bukkit.createInventory(this, size, plugin.getMessages().parse(titleMiniMessage));
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void setItem(int slot, ItemStack stack, BiConsumer<Player, ClickType> action) {
        inventory.setItem(slot, stack);
        if (action != null) {
            actions.put(slot, action);
        }
    }

    public void setBottomClickHandler(BiConsumer<Player, ItemStack> handler) {
        this.bottomClickHandler = handler;
    }

    public void setBottomSlotClickHandler(BottomSlotClickHandler handler) {
        this.bottomSlotClickHandler = handler;
    }

    public void handleClick(int slot, Player player, ClickType clickType) {
        BiConsumer<Player, ClickType> action = actions.get(slot);
        if (action != null) {
            action.accept(player, clickType);
        }
    }

    public void handleBottomClick(Player player, ItemStack clickedItem) {
        handleBottomClick(player, -1, clickedItem);
    }

    public void handleBottomClick(Player player, int slot, ItemStack clickedItem) {
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if (bottomSlotClickHandler != null) {
            bottomSlotClickHandler.onClick(player, slot, clickedItem);
        } else if (bottomClickHandler != null) {
            bottomClickHandler.accept(player, clickedItem);
        }
    }

    public void fillBorder(EndlessTravelerPlugin plugin, Material glassMat) {
        ItemStack pane = makeIcon(plugin, glassMat, "<dark_gray> </dark_gray>", List.of(), false);
        int size = inventory.getSize();
        for (int i = 0; i < size; i++) {
            int row = i / 9;
            int col = i % 9;
            if (row == 0 || row == (size / 9) - 1 || col == 0 || col == 8) {
                if (inventory.getItem(i) == null) {
                    inventory.setItem(i, pane);
                }
            }
        }
    }

    public static ItemStack makeIcon(EndlessTravelerPlugin plugin, Material mat, String name, List<String> lore, boolean glow) {
        return makeIcon(plugin, new ItemStack(mat), name, lore, glow);
    }

    public static ItemStack makeIcon(EndlessTravelerPlugin plugin, ItemStack baseStack, String name, List<String> lore, boolean glow) {
        ItemStack stack = baseStack != null ? baseStack.clone() : new ItemStack(Material.PAPER);
        stack.setAmount(1);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.getMessages().parse(name));
            if (lore != null && !lore.isEmpty()) {
                meta.lore(plugin.getMessages().parseList(lore));
            } else {
                meta.lore(null);
            }
            if (glow) {
                meta.setEnchantmentGlintOverride(true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
