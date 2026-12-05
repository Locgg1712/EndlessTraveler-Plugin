package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.WaystoneManager;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.List;

public class WaystoneGui {
    private static final int[] PAGE_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
    private static final int PER_PAGE = PAGE_SLOTS.length; // 21 slots/page -> 2 pages cover all 30 waystones cleanly

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        open(plugin, player, 0);
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, int requestedPage) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        List<WaystoneManager.WaystoneEntry> entries = plugin.getWaystoneManager().getWaystones(profile);
        int maxSlots = plugin.getWaystoneManager().getMaxWaystones(profile);

        int totalPages = Math.max(1, (int) Math.ceil(WaystoneManager.MAX_WAYSTONES / (double) PER_PAGE));
        int page = Math.max(0, Math.min(totalPages - 1, requestedPage));

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<aqua><bold>🗿 Đá Dịch Chuyển (" + maxSlots + "/" + WaystoneManager.MAX_WAYSTONES
                        + " Ô · Trang " + (page + 1) + "/" + totalPages + ")</bold></aqua>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.LODESTONE,
                "<gold><bold>Lưu Tọa Độ Hiện Tại</bold></gold>",
                List.of(
                        "<gray>Đã lưu: <aqua>" + entries.size() + "</aqua>/<yellow>" + maxSlots + "</yellow> <dark_gray>(Tối đa " + WaystoneManager.MAX_WAYSTONES + ")</dark_gray>",
                        "<gray>Chi phí dịch chuyển: <aqua>20 Mana</aqua> (Hồi 15s)",
                        maxSlots < WaystoneManager.MAX_WAYSTONES
                                ? "<gray>Mở rộng: <aqua>Dùng thêm Cuộn Đá Dịch Chuyển (+2 ô)</aqua>"
                                : "<green>✔ Đã mở khóa toàn bộ " + WaystoneManager.MAX_WAYSTONES + " ô!",
                        "",
                        "<green>▸ Chuột trái: Lưu nhanh (tên tự động)</green>",
                        "<yellow>▸ Shift + Chuột trái: Lưu & đặt tên tùy ý</yellow>",
                        "<dark_gray>Lệnh nhanh: /et ws save <tên> | /et ws rename <số> <tên></dark_gray>"
                ), true), (p, click) -> {
            if (click == ClickType.SHIFT_LEFT || click == ClickType.SHIFT_RIGHT) {
                plugin.getWaystoneManager().promptSaveWithName(p);
            } else {
                plugin.getWaystoneManager().saveCurrentLocation(p);
                open(plugin, p, page);
            }
        });

        int startIdx = page * PER_PAGE;
        for (int local = 0; local < PER_PAGE; local++) {
            int i = startIdx + local;
            if (i >= WaystoneManager.MAX_WAYSTONES) break;
            int guiSlot = PAGE_SLOTS[local];

            if (i < entries.size()) {
                WaystoneManager.WaystoneEntry e = entries.get(i);
                int displayIndex = i + 1;
                menu.setItem(guiSlot, MenuHolder.makeIcon(plugin, Material.ENDER_PEARL,
                        "<aqua><bold>#" + displayIndex + " · " + e.name() + "</bold></aqua>",
                        List.of(
                                "<gray>Thế giới: <white>" + e.world() + "</white>",
                                "<gray>Tọa độ: <yellow>" + (int) e.x() + ", " + (int) e.y() + ", " + (int) e.z() + "</yellow>",
                                "",
                                "<green>▸ Chuột trái: Dịch chuyển (20 Mana)</green>",
                                "<yellow>▸ Shift + Chuột trái: Đổi tên điểm này</yellow>",
                                "<red>▸ Chuột phải: Xóa điểm này</red>"
                        ), true), (p, click) -> {
                    if (click == ClickType.SHIFT_LEFT || click == ClickType.MIDDLE) {
                        plugin.getWaystoneManager().promptRename(p, e.name());
                    } else if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                        plugin.getWaystoneManager().deleteWaystone(p, e.name());
                        open(plugin, p, page);
                    } else {
                        p.closeInventory();
                        plugin.getWaystoneManager().teleport(p, e);
                    }
                });
            } else if (i < maxSlots) {
                menu.setItem(guiSlot, MenuHolder.makeIcon(plugin, Material.LIGHT_GRAY_STAINED_GLASS_PANE,
                        "<gray>Ô Waystone Trống #" + (i + 1) + "</gray>",
                        List.of("<gray>Click vào Đá Lodestone phía trên để lưu."), false), null);
            } else {
                menu.setItem(guiSlot, MenuHolder.makeIcon(plugin, Material.RED_STAINED_GLASS_PANE,
                        "<dark_gray>🔒 Ô Waystone Bị Khóa #" + (i + 1) + "</dark_gray>",
                        List.of(
                                "<gray>Cần dùng thêm <aqua>Cuộn Đá Dịch Chuyển</aqua>",
                                "<gray>tại <yellow>/et shop</yellow> (Chuột phải cuộn để mở +2 ô)."
                        ), false), null);
            }
        }

        if (page > 0) {
            menu.setItem(45, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<aqua>◀ Trang Trước (" + page + "/" + totalPages + ")</aqua>", List.of(), false),
                    (p, c) -> open(plugin, p, page - 1));
        }
        if (page + 1 < totalPages) {
            menu.setItem(53, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<aqua>Trang Sau (" + (page + 2) + "/" + totalPages + ") ▶</aqua>", List.of(), false),
                    (p, c) -> open(plugin, p, page + 1));
        }

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
