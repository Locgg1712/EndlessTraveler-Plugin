package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.storage.DatabaseManager;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardGui {
    public static void open(EndlessTravelerPlugin plugin, Player player, String category) {
        String cat = category == null ? "BOSSES" : category.toUpperCase();
        String title = switch (cat) {
            case "QUESTS" -> "<gold><bold>📊 Bảng Xếp Hạng: Nhiệm Vụ</bold></gold>";
            case "COINS" -> "<gold><bold>📊 Bảng Xếp Hạng: Xu Lữ Khách</bold></gold>";
            default -> "<gold><bold>📊 Bảng Xếp Hạng: Săn Boss</bold></gold>";
        };

        MenuHolder menu = new MenuHolder(plugin, 45, title);
        menu.fillBorder(plugin, Material.GOLD_BLOCK);

        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.DIAMOND_SWORD,
                "<red><bold>Top Săn Boss</bold></red>",
                List.of("<yellow>▸ Click để xem"), cat.equals("BOSSES")), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, "BOSSES");
        });
        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.WRITABLE_BOOK,
                "<green><bold>Top Nhiệm Vụ</bold></green>",
                List.of("<yellow>▸ Click để xem"), cat.equals("QUESTS")), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, "QUESTS");
        });
        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>Top Xu Lữ Khách</bold></gold>",
                List.of("<yellow>▸ Click để xem"), cat.equals("COINS")), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, "COINS");
        });

        List<DatabaseManager.LeaderboardEntry> entries = switch (cat) {
            case "QUESTS" -> plugin.getDatabaseManager().getTopQuests(7);
            case "COINS" -> plugin.getDatabaseManager().getTopCoins(7);
            default -> plugin.getDatabaseManager().getTopBosses(7);
        };

        String unit = switch (cat) {
            case "QUESTS" -> "nhiệm vụ";
            case "COINS" -> "Xu";
            default -> "Boss";
        };

        int[] slots = {28, 29, 30, 31, 32, 33, 34};
        for (int i = 0; i < slots.length; i++) {
            if (i < entries.size()) {
                DatabaseManager.LeaderboardEntry e = entries.get(i);
                Material mat = i == 0 ? Material.NETHER_STAR : (i <= 2 ? Material.GOLD_INGOT : Material.PAPER);
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, mat,
                        "<gold>#" + (i + 1) + " " + e.playerName() + "</gold>",
                        List.of("<aqua>Thành tích: <white>" + e.value() + " " + unit + "</white>"), i == 0), null);
            } else {
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.GRAY_STAINED_GLASS_PANE,
                        "<dark_gray>#" + (i + 1) + " Trống</dark_gray>", new ArrayList<>(), false), null);
            }
        }

        menu.setItem(40, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
