package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.WaystoneManager;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.List;

public class WaystoneGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        List<WaystoneManager.WaystoneEntry> entries = plugin.getWaystoneManager().getWaystones(profile);
        int maxSlots = plugin.getWaystoneManager().getMaxWaystones(profile);

        MenuHolder menu = new MenuHolder(plugin, 45, "<aqua><bold>🗿 Đá Dịch Chuyển (" + maxSlots + " Ô)</bold></aqua>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.LODESTONE,
                "<gold><bold>Lưu Tọa Độ Hiện Tại</bold></gold>",
                List.of(
                        "<gray>Đã lưu: <aqua>" + entries.size() + "</aqua>/<yellow>" + maxSlots + "</yellow> <dark_gray>(Tối đa " + WaystoneManager.MAX_WAYSTONES + ")</dark_gray>",
                        "<gray>Chi phí dịch chuyển: <aqua>20 Mana</aqua> (Hồi 15s)",
                        maxSlots < WaystoneManager.MAX_WAYSTONES
                                ? "<gray>Mở rộng: <aqua>Dùng thêm Cuộn Đá Dịch Chuyển (+2 ô)</aqua>"
                                : "<green>✔ Đã mở khóa toàn bộ 12 ô!",
                        "",
                        "<green>▸ Chuột trái: Lưu nhanh (tên tự động)</green>",
                        "<yellow>▸ Shift + Chuột trái: Lưu & đặt tên tùy ý</yellow>",
                        "<dark_gray>Lệnh nhanh: /et ws save <tên> | /et ws rename <số> <tên></dark_gray>"
                ), true), (p, click) -> {
            if (click == ClickType.SHIFT_LEFT || click == ClickType.SHIFT_RIGHT) {
                plugin.getWaystoneManager().promptSaveWithName(p);
            } else {
                plugin.getWaystoneManager().saveCurrentLocation(p);
                open(plugin, p);
            }
        });

        int[] slots = {10, 11, 12, 13, 14, 15, 19, 20, 21, 22, 23, 24};
        for (int i = 0; i < slots.length; i++) {
            if (i < entries.size()) {
                WaystoneManager.WaystoneEntry e = entries.get(i);
                int displayIndex = i + 1;
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.ENDER_PEARL,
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
                        open(plugin, p);
                    } else {
                        p.closeInventory();
                        plugin.getWaystoneManager().teleport(p, e);
                    }
                });
            } else if (i < maxSlots) {
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.LIGHT_GRAY_STAINED_GLASS_PANE,
                        "<gray>Ô Waystone Trống #" + (i + 1) + "</gray>",
                        List.of("<gray>Click vào Đá Lodestone phía trên để lưu."), false), null);
            } else {
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.RED_STAINED_GLASS_PANE,
                        "<dark_gray>🔒 Ô Waystone Bị Khóa #" + (i + 1) + "</dark_gray>",
                        List.of(
                                "<gray>Cần dùng thêm <aqua>Cuộn Đá Dịch Chuyển</aqua>",
                                "<gray>tại <yellow>/et shop</yellow> (Chuột phải cuộn để mở +2 ô)."
                        ), false), null);
            }
        }

        menu.setItem(40, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
