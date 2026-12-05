package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.ForgeManager;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ForgeGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        int heldSlot = player.getInventory().getHeldItemSlot();
        ItemStack held = player.getInventory().getItem(heldSlot);
        int initialSlot = plugin.getForgeManager().isEnhanceable(held) ? heldSlot : -1;
        open(plugin, player, initialSlot);
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, int selectedSlot) {
        ForgeManager forge = plugin.getForgeManager();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        int chapterCap = ForgeManager.getMaxEnhanceForProfile(profile);

        MenuHolder menu = new MenuHolder(plugin, 36, "<gold><bold>⚒ Lò Rèn Lữ Khách</bold></gold>");
        menu.fillBorder(plugin, Material.ORANGE_STAINED_GLASS_PANE);

        boolean validSlot = selectedSlot >= 0 && selectedSlot < player.getInventory().getSize();
        ItemStack target = validSlot ? player.getInventory().getItem(selectedSlot) : null;
        boolean valid = forge.isEnhanceable(target);
        int curLvl = valid ? forge.getEnhanceLevel(target) : 0;

        if (!valid) {
            menu.setItem(11, MenuHolder.makeIcon(plugin, Material.LIGHT_GRAY_STAINED_GLASS_PANE,
                    "<yellow><bold>⬇ Ô Đặt Trang Bị Vào Đe</bold></yellow>",
                    List.of(
                            "<gray>Click trực tiếp vào <aqua>Vũ Khí</aqua> hoặc <light_purple>Sách Phép</light_purple>",
                            "<gray>trong túi đồ bên dưới để đặt vào đe cường hóa!",
                            "<dark_gray>(Không cần phải cầm sẵn trên tay chính)"
                    ), false), null);
            menu.setItem(13, MenuHolder.makeIcon(plugin, Material.ORANGE_STAINED_GLASS_PANE,
                    "<gray>Chọn trang bị bên dưới ▸", List.of(), false), null);
            menu.setItem(15, MenuHolder.makeIcon(plugin, Material.ANVIL,
                    "<gold><bold>⚒ Chọn Đồ Để Rèn</bold></gold>",
                    List.of(
                            "<gray>Hỗ trợ Kiếm, Rìu, Đinh Ba, Cung & vũ khí/sách phép EndlessTraveler.",
                            "<light_purple>Sách Phép & Quyền Trượng còn tăng Giảm Hồi Chiêu (-3%/cấp)!",
                            "<yellow>Giới hạn cường hóa hiện tại theo Chương: <gold>+" + chapterCap + "</gold>"
                    ), false), null);
        } else {
            boolean isMagic = ForgeManager.isMagicItem(plugin.getOraxenHook().getItemId(target));
            menu.setItem(11, target.clone(), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 0.9f);
                open(plugin, p, -1);
            });
            menu.setItem(13, MenuHolder.makeIcon(plugin, Material.BLAZE_POWDER,
                    "<gold>⚒ Đã đặt vào đe</gold>",
                    List.of(
                            "<gray>Trang bị ở ô túi đồ #<yellow>" + (selectedSlot + 1) + "</yellow>",
                            "<gray>Click vào ô trang bị bên trái để bỏ chọn,",
                            "<gray>hoặc click món khác trong túi đồ để đổi."
                    ), false), null);
            if (curLvl >= ForgeManager.MAX_LEVEL) {
                String maxLine = isMagic
                        ? "<green>Trang bị phép đã đạt đỉnh phong (+40% ST & Phép | -30% Hồi Chiêu)."
                        : "<green>Trang bị này đã đạt đỉnh phong cường hóa (+40% ST & Phép).";
                List<String> maxLore = new ArrayList<>();
                maxLore.add(maxLine);
                double baseDmg = forge.resolveBaseAttackDamage(target);
                if (baseDmg > 0.0) {
                    maxLore.add(String.format(Locale.US,
                            "<red>✦ Sát Thương Thực: <white>%.1f → <gold>%.1f ST</gold></white> <gray>(+40%%)</gray></red>",
                            baseDmg, baseDmg * forge.getDamageMultiplier(curLvl)));
                }
                menu.setItem(15, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                        "<gold><bold>Đã Đạt Cấp Tối Đa (+10)!</bold></gold>",
                        maxLore, true), null);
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
                if (isMagic) {
                    lore.add("<gray>Hiệu lực sau khi rèn: <aqua>+" + forge.getBonusDamagePercent(curLvl + 1)
                            + "% ST & Phép</aqua> <light_purple>| -" + ForgeManager.getBonusCooldownReductionPercent(curLvl + 1)
                            + "% Hồi Chiêu</light_purple>");
                } else {
                    lore.add("<gray>Hiệu lực sau khi rèn: <aqua>+" + forge.getBonusDamagePercent(curLvl + 1) + "% ST & Phép</aqua>");
                }
                double baseDmg = forge.resolveBaseAttackDamage(target);
                if (baseDmg > 0.0) {
                    double curDmg = baseDmg * forge.getDamageMultiplier(curLvl);
                    double nextDmg = baseDmg * forge.getDamageMultiplier(curLvl + 1);
                    lore.add(String.format(Locale.US,
                            "<red>Sát Thương Thực: <white>%.1f</white> ▸ <gold>%.1f ST</gold> <dark_gray>(Gốc: %.1f)</dark_gray></red>",
                            curDmg, nextDmg, baseDmg));
                }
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

                final int chosenSlot = selectedSlot;
                menu.setItem(15, MenuHolder.makeIcon(plugin, Material.ANVIL,
                        "<gold><bold>Cường Hóa Lên +" + (curLvl + 1) + "</bold></gold>", lore, true), (p, c) -> {
                    forge.attemptEnhance(p, chosenSlot);
                    open(plugin, p, chosenSlot);
                });
            }
        }

        menu.setBottomSlotClickHandler((p, slot, clicked) -> {
            if (!forge.isEnhanceable(clicked)) {
                plugin.getMessages().send(p, "forge-invalid-item");
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return;
            }
            p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_PLACE, 0.7f, 1.3f);
            open(plugin, p, slot);
        });

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
