package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.Achievement;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AchievementGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        MenuHolder menu = new MenuHolder(plugin, 45, "<yellow><bold>🏆 Huân Chương & Danh Hiệu</bold></yellow>");
        menu.fillBorder(plugin, Material.ORANGE_STAINED_GLASS_PANE);

        // Top row: Achievements
        int[] achSlots = {10, 11, 12, 13, 14, 15, 16};
        List<Achievement> list = plugin.getAchievementManager().getAchievements();
        for (int i = 0; i < list.size() && i < achSlots.length; i++) {
            Achievement ach = list.get(i);
            boolean unlocked = profile.getUnlockedTitles().contains(ach.unlockTitle());
            List<String> lore = List.of(
                    "<gray>" + ach.description(),
                    "<gray>Danh hiệu thưởng: " + ach.unlockTitle(),
                    "",
                    unlocked ? "<green>✔ Đã đạt được!</green>" : "<red>Chưa mở khóa</red>"
            );
            menu.setItem(achSlots[i], MenuHolder.makeIcon(plugin,
                    unlocked ? Material.NETHER_STAR : Material.GRAY_DYE,
                    ach.title(), lore, unlocked), null);
        }

        // Bottom row: Equipable unlocked titles
        int[] titleSlots = {28, 29, 30, 31, 32, 33, 34};
        List<String> titles = new ArrayList<>(profile.getUnlockedTitles());
        for (int i = 0; i < titles.size() && i < titleSlots.length; i++) {
            String title = titles.get(i);
            boolean active = title.equals(profile.getActiveTitle());
            menu.setItem(titleSlots[i], MenuHolder.makeIcon(plugin,
                    active ? Material.NAME_TAG : Material.PAPER,
                    title,
                    List.of(active ? "<green>✔ Đang trang bị</green>" : "<yellow>▸ Click để trang bị danh hiệu này</yellow>"),
                    active), (p, c) -> {
                profile.setActiveTitle(title);
                plugin.getMessages().send(p, "title-equipped", Map.of("title", title));
                p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.3f);
                open(plugin, p);
            });
        }

        menu.setItem(40, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
