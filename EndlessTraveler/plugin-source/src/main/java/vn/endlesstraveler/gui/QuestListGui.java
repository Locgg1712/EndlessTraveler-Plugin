package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.Quest;
import vn.endlesstraveler.model.QuestType;

import java.util.ArrayList;
import java.util.List;

public class QuestListGui {
    public static void open(EndlessTravelerPlugin plugin, Player player, Chapter chapter) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        MenuHolder menu = new MenuHolder(plugin, 54, chapter.title());
        menu.fillBorder(plugin, Material.BLUE_STAINED_GLASS_PANE);

        List<String> story = new ArrayList<>();
        story.add(chapter.subtitle());
        if (chapter.storyLore() != null && !chapter.storyLore().isEmpty()) {
            story.add("");
            story.addAll(chapter.storyLore());
        }
        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.ENCHANTED_BOOK,
                "<gold><bold>📜 Cốt Truyện Chương</bold></gold>", story, true), null);

        int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };
        List<Quest> quests = chapter.quests();

        for (int i = 0; i < quests.size() && i < slots.length; i++) {
            Quest q = quests.get(i);
            boolean unlocked = plugin.getQuestManager().isQuestUnlocked(profile, q);
            boolean claimed = profile.getClaimedQuests().contains(q.id());
            boolean completed = profile.getCompletedQuests().contains(q.id());
            int prog = profile.getQuestProgress().getOrDefault(q.id(), 0);
            if (q.type() == QuestType.COLLECT_ITEM && !completed) {
                prog = Math.min(q.amount(), plugin.getQuestManager().countMatchingItems(player, q.target()));
            } else if (q.type() == QuestType.REACH_LEVEL && !completed) {
                prog = Math.min(q.amount(), player.getLevel());
            }

            List<String> lore = new ArrayList<>(q.description());
            lore.add("");
            lore.add("<gray>Tiến độ: <aqua>" + prog + "</aqua>/<green>" + q.amount() + "</green>");
            lore.add("<gray>Phần thưởng:");
            if (q.rewardVault() > 0) lore.add("  <yellow>• +" + (int) q.rewardVault() + " Tiền Vault</yellow>");
            if (q.rewardCoins() > 0) lore.add("  <gold>• +" + q.rewardCoins() + " Xu Lữ Khách</gold>");
            if (q.rewardXp() > 0) lore.add("  <green>• +" + q.rewardXp() + " Kinh Nghiệm</green>");
            for (String item : q.rewardItems()) {
                String[] parts = item.split(":");
                String id = parts[0].trim();
                String amt = parts.length > 1 ? parts[1].trim() : "1";
                lore.add("  <aqua>• " + amt + "x " + plugin.getOraxenHook().friendlyName(id) + "</aqua>");
            }
            if (plugin.getRecipeManager() != null) {
                for (String recItemId : plugin.getRecipeManager().getUnlockedItemIdsForQuest(q.id())) {
                    lore.add("  <gold>• 🔨 Mở khóa công thức: <yellow>" + plugin.getOraxenHook().friendlyName(recItemId) + "</yellow>");
                }
            }
            if (!q.unlockTitle().isEmpty()) {
                lore.add("  <light_purple>• Danh hiệu: " + q.unlockTitle());
            }
            lore.add("");
            if (!unlocked) {
                lore.add("<red>🔒 Đang khóa — Hoàn thành nhiệm vụ trước đó!</red>");
            } else if (claimed) {
                lore.add("<green>✔ Đã nhận thưởng</green>");
            } else if (completed) {
                lore.add("<gold><bold>★ Click để NHẬN THƯỞNG!</bold></gold>");
            } else if (q.type() == QuestType.COLLECT_ITEM || q.type() == QuestType.REACH_LEVEL) {
                lore.add("<yellow>▸ Click để kiểm tra & nộp nhiệm vụ</yellow>");
            } else {
                lore.add("<gray>Đang thực hiện...</gray>");
            }

            ItemStack iconStack;
            if (!unlocked) {
                iconStack = new ItemStack(Material.IRON_BARS);
            } else if (claimed) {
                iconStack = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
            } else if (q.iconOraxenId() != null && !q.iconOraxenId().isEmpty()) {
                iconStack = plugin.getOraxenHook().createGuiIcon(q.iconOraxenId(), q.icon());
            } else {
                iconStack = new ItemStack(q.icon());
            }

            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, iconStack, q.title(), lore, unlocked && completed && !claimed), (p, c) -> {
                plugin.getQuestManager().tryTurnInOrClaim(p, q);
                open(plugin, p, chapter);
            });
        }

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Danh Sách Chương</yellow>", List.of(), false),
                (p, c) -> ChapterListGui.open(plugin, p, chapter.branch()));

        player.openInventory(menu.getInventory());
    }
}
