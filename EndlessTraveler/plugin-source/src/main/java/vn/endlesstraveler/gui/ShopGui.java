package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.ShopItem;

import java.util.ArrayList;
import java.util.List;

public class ShopGui {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        open(plugin, player, 0);
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, int page) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        List<ShopItem> all = new ArrayList<>(plugin.getShopManager().getShopItems());
        int pageSize = SLOTS.length;
        int totalPages = Math.max(1, (int) Math.ceil(all.size() / (double) pageSize));
        int safePage = Math.max(0, Math.min(totalPages - 1, page));

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<gold><bold>🪙 Vô Tận Lữ Quán</bold></gold> <gray>(Trang " + (safePage + 1) + "/" + totalPages + ")</gray>");
        menu.fillBorder(plugin, Material.YELLOW_STAINED_GLASS_PANE);

        String vaultBal = plugin.getVaultHook().isAvailable()
                ? plugin.getVaultHook().format(plugin.getVaultHook().getBalance(player))
                : "0";
        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.SUNFLOWER,
                "<gold><bold>Ví Của Bạn</bold></gold>",
                List.of(
                        "<gray>Tiền Vault: <yellow>" + vaultBal + "</yellow>",
                        "<gray>Xu Lữ Khách: <gold>" + profile.getCoins() + " Xu</gold>"
                ), true), null);

        int start = safePage * pageSize;
        for (int i = 0; i < pageSize && (start + i) < all.size(); i++) {
            ShopItem item = all.get(start + i);
            List<String> lore = new ArrayList<>();
            if (item.buyable() && (item.vaultPrice() > 0 || item.coinsPrice() > 0)) {
                lore.add("<gray>Số lượng mỗi lần mua: <white>" + item.amount() + "x</white>");
                if (item.vaultPrice() > 0) {
                    lore.add("<gray>Giá Tiền Vault: <yellow>" + plugin.getVaultHook().format(item.vaultPrice()) + "</yellow>");
                }
                if (item.coinsPrice() > 0) {
                    lore.add("<gray>Giá Xu Lữ Khách: <gold>" + item.coinsPrice() + " Xu</gold>");
                }
            } else {
                lore.add("<dark_gray>Chỉ thu mua (không mở bán)</dark_gray>");
            }
            if (item.sellVault() > 0) {
                lore.add("<gray>Bán lại (1x): <green>" + plugin.getVaultHook().format(item.sellVault()) + "</green>");
            }
            lore.add("");
            if (item.buyable() && (item.vaultPrice() > 0 || item.coinsPrice() > 0)) {
                lore.add("<green>▸ Chuột trái: Mua</green>");
            }
            if (item.sellVault() > 0) {
                lore.add("<aqua>▸ Chuột phải: Bán 1x</aqua>");
            }

            ItemStack icon = plugin.getOraxenHook().createGuiIcon(item.itemId(), item.iconMaterial());
            menu.setItem(SLOTS[i], MenuHolder.makeIcon(plugin, icon,
                    "<gold>" + plugin.getOraxenHook().friendlyName(item.itemId()) + "</gold>",
                    lore, false), (p, click) -> {
                if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                    plugin.getShopManager().sell(p, item);
                } else {
                    plugin.getShopManager().buy(p, item);
                }
                open(plugin, p, safePage);
            });
        }

        if (safePage > 0) {
            menu.setItem(48, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<yellow>◀ Trang Trước</yellow>", List.of(), false), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, safePage - 1);
            });
        }
        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));
        if (safePage < totalPages - 1) {
            menu.setItem(50, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<yellow>Trang Sau ▶</yellow>", List.of(), false), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, safePage + 1);
            });
        }

        player.openInventory(menu.getInventory());
    }
}
