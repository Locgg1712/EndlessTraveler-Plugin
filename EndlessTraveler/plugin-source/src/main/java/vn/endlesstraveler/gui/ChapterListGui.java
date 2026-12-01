package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class ChapterListGui {
    public static void open(EndlessTravelerPlugin plugin, Player player, String branch) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        List<Chapter> list = plugin.getQuestManager().getChaptersByBranch(branch);

        String branchName = switch (branch.toUpperCase()) {
            case "COMBAT" -> "<red><bold>Chiến Đấu Phiên</bold></red>";
            case "LEISURE" -> "<aqua><bold>Lưu Thủy Chi Âm</bold></aqua>";
            default -> "<green><bold>Tuyến Chính: Cốt Truyện</bold></green>";
        };

        MenuHolder menu = new MenuHolder(plugin, 45, branchName);
        menu.fillBorder(plugin, Material.GRAY_STAINED_GLASS_PANE);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
        for (int i = 0; i < list.size() && i < slots.length; i++) {
            Chapter ch = list.get(i);
            boolean unlocked = plugin.getQuestManager().isChapterUnlocked(profile, ch);
            boolean done = plugin.getQuestManager().isChapterCompleted(profile, ch);
            long claimed = ch.quests().stream().filter(q -> profile.getClaimedQuests().contains(q.id())).count();

            List<String> lore = new ArrayList<>();
            lore.add(ch.subtitle());
            if (ch.storyLore() != null && !ch.storyLore().isEmpty()) {
                lore.add("");
                lore.addAll(ch.storyLore());
            }
            lore.add("");
            lore.add("<gray>Tiến độ: <aqua>" + claimed + "</aqua>/<green>" + ch.quests().size() + "</green>");
            if (!unlocked) {
                lore.add("<red>🔒 Đang khóa - Hãy hoàn thành chương trước!</red>");
            } else if (done) {
                lore.add("<green>✔ Đã hoàn thành toàn bộ chương!</green>");
                lore.add("<yellow>▸ Click để xem lại nhiệm vụ</yellow>");
            } else {
                lore.add("<yellow>▸ Click để mở danh sách nhiệm vụ</yellow>");
            }

            Material mat = unlocked ? ch.icon() : Material.BARRIER;
            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, mat, ch.title(), lore, done), (p, c) -> {
                if (!unlocked) {
                    plugin.getMessages().send(p, "chapter-locked");
                    p.playSound(p.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.8f, 1.0f);
                    return;
                }
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                QuestListGui.open(plugin, p, ch);
            });
        }

        menu.setItem(40, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
