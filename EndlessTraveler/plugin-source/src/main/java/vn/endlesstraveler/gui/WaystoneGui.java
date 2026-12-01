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

        MenuHolder menu = new MenuHolder(plugin, 36, "<aqua><bold>🗿 Đá Dịch Chuyển (Waystones)</bold></aqua>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.LODESTONE,
                "<gold><bold>Lưu Tọa Độ Hiện Tại</bold></gold>",
                List.of(
                        "<gray>Đã lưu: <aqua>" + entries.size() + "</aqua>/<yellow>" + WaystoneManager.MAX_WAYSTONES + "</yellow>",
                        "<gray>Chi phí dịch chuyển: <aqua>20 Mana</aqua> (Hồi 15s)",
                        "",
                        "<green>▸ Click để lưu vị trí đang đứng!"
                ), true), (p, c) -> {
            plugin.getWaystoneManager().saveCurrentLocation(p);
            open(plugin, p);
        });

        int[] slots = {10, 11, 12, 14, 15, 16};
        for (int i = 0; i < slots.length; i++) {
            if (i < entries.size()) {
                WaystoneManager.WaystoneEntry e = entries.get(i);
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.ENDER_PEARL,
                        "<aqua><bold>" + e.name() + "</bold></aqua>",
                        List.of(
                                "<gray>Thế giới: <white>" + e.world() + "</white>",
                                "<gray>Tọa độ: <yellow>" + (int) e.x() + ", " + (int) e.y() + ", " + (int) e.z() + "</yellow>",
                                "",
                                "<green>▸ Chuột trái: Dịch chuyển (20 Mana)</green>",
                                "<red>▸ Chuột phải: Xóa điểm này</red>"
                        ), true), (p, click) -> {
                    if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
                        plugin.getWaystoneManager().deleteWaystone(p, e.name());
                        open(plugin, p);
                    } else {
                        p.closeInventory();
                        plugin.getWaystoneManager().teleport(p, e);
                    }
                });
            } else {
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.GRAY_STAINED_GLASS_PANE,
                        "<dark_gray>Ô Waystone Trống #" + (i + 1) + "</dark_gray>",
                        List.of("<gray>Click vào Đá Lodestone phía trên để lưu."), false), null);
            }
        }

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
