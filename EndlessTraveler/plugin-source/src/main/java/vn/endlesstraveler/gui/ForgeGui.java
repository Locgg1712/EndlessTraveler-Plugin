package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.ForgeManager;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class ForgeGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        ForgeManager forge = plugin.getForgeManager();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        int chapterCap = ForgeManager.getMaxEnhanceForProfile(profile);

        MenuHolder menu = new MenuHolder(plugin, 36, "<gold><bold>⚒ Lò Rèn Lữ Khách</bold></gold>");
        menu.fillBorder(plugin, Material.ORANGE_STAINED_GLASS_PANE);

        ItemStack hand = player.getInventory().getItemInMainHand();
        boolean valid = forge.isEnhanceable(hand);
        int curLvl = valid ? forge.getEnhanceLevel(hand) : 0;

        if (!valid) {
            menu.setItem(13, MenuHolder.makeIcon(plugin, Material.BARRIER,
                    "<red><bold>Hãy cầm Vũ Khí hoặc Sách Phép trên tay chính!</bold></red>",
                    List.of("<gray>Hỗ trợ Kiếm, Rìu, Đinh Ba, Cung & vũ khí/sách phép EndlessTraveler.",
                            "<yellow>Giới hạn cường hóa hiện tại theo Chương: <gold>+" + chapterCap + "</gold>"), false), null);
        } else {
            menu.setItem(11, hand.clone(), null);
            if (curLvl >= ForgeManager.MAX_LEVEL) {
                menu.setItem(15, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                        "<gold><bold>Đã Đạt Cấp Tối Đa (+10)!</bold></gold>",
                        List.of("<green>Trang bị này đã đạt đỉnh phong cường hóa (+40% ST & Phép)."), true), null);
            } else if (curLvl >= chapterCap) {
                menu.setItem(15, MenuHolder.makeIcon(plugin, Material.IRON_BARS,
                        "<red><bold>🔒 Đạt Trần Chương (+" + chapterCap + ")</bold></red>",
                        List.of(
                                "<gray>Cấp hiện tại: <yellow>+" + curLvl + "</yellow>",
                                "<gray>Giới hạn hiện tại (" + plugin.getQuestManager().getHighestUnlockedChapterTitle(profile) + "<gray>): <gold>+" + chapterCap + "</gold>",
                                "<gray>Mốc mở khóa: Ch I (+2) · Ch II (+3) · Ch III (+5) · Ch IV (+7) · Ch V (+10)",
                                "",
                                "<red>Hãy mở khóa Chương tiếp theo để rèn cao hơn!</red>"
                        ), false), null);
            } else {
                int stones = forge.getStoneCost(curLvl);
                double vault = forge.getVaultCost(curLvl);
                int coins = forge.getCoinsCost(curLvl);
                int chance = forge.getSuccessChancePercent(curLvl);
                int hasStones = plugin.getQuestManager().countMatchingItems(player, "et_upgrade_stone");

                List<String> lore = new ArrayList<>();
                lore.add("<gray>Cấp hiện tại: <yellow>+" + curLvl + "</yellow> ▸ <green>+" + (curLvl + 1) + "</green> <dark_gray>(Trần chương: +" + chapterCap + ")</dark_gray>");
                lore.add("<gray>Hiệu lực sau khi rèn: <aqua>+" + forge.getBonusDamagePercent(curLvl + 1) + "% ST & Phép</aqua>");
                lore.add("<gray>Tỉ lệ thành công: <aqua>" + chance + "%</aqua> <dark_gray>(Thất bại mất đá, đồ an toàn)</dark_gray>");
                lore.add("");
                lore.add("<gray>Chi phí:");
                lore.add("  <light_purple>• Đá Tinh Luyện: " + (hasStones >= stones ? "<green>" : "<red>") + hasStones + "/" + stones + "</light_purple>");
                lore.add("  <yellow>• Tiền Vault: " + (int) vault + "</yellow>");
                if (coins > 0) {
                    lore.add("  <gold>• Xu Lữ Khách: " + profile.getCoins() + "/" + coins + "</gold>");
                }
                lore.add("");
                lore.add("<gold><bold>▸ Click để Cường Hóa!</bold></gold>");

                menu.setItem(15, MenuHolder.makeIcon(plugin, Material.ANVIL,
                        "<gold><bold>Cường Hóa Lên +" + (curLvl + 1) + "</bold></gold>", lore, true), (p, c) -> {
                    forge.attemptEnhance(p);
                    open(plugin, p);
                });
            }
        }

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
