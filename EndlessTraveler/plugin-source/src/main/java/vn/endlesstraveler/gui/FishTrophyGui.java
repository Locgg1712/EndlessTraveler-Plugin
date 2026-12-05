package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.FishTrophyManager;
import vn.endlesstraveler.manager.FishTrophyManager.StandType;
import vn.endlesstraveler.manager.FishTrophyManager.TrophyContent;
import vn.endlesstraveler.manager.FishTrophyManager.TrophyStand;
import vn.endlesstraveler.manager.FishingManager;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * GUI Bộ Sưu Tập Giá Trưng Bày Cá (/et fish trophy).
 */
public class FishTrophyGui {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        FishTrophyManager tm = plugin.getFishTrophyManager();
        FishingManager fm = plugin.getFishingManager();
        List<TrophyStand> owned = tm.getStandsByOwner(player.getUniqueId());

        int displayedCount = 0;
        double heaviest = 0.0;
        for (TrophyStand st : owned) {
            if (st.content != null) {
                displayedCount++;
                heaviest = Math.max(heaviest, st.content.weightKg());
            }
        }

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<gold><bold>🏆 Bộ Sưu Tập Trưng Bày Cá</bold></gold> <dark_gray>(" + displayedCount + "/" + owned.size() + ")</dark_gray>");
        menu.fillBorder(plugin, Material.YELLOW_STAINED_GLASS_PANE);

        // Slot 4: Summary card
        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                "<gold><bold>✦ Hồ Sơ Trưng Bày Của Bạn</bold></gold>",
                List.of(
                        "<gray>• Giá trưng bày đã đặt: <yellow>" + owned.size() + "</yellow>",
                        "<gray>• Cá đang trưng bày: <aqua>" + displayedCount + "</aqua>",
                        String.format(Locale.US, "<gray>• Cá trưng bày nặng nhất: <gold>%.2f kg</gold>", heaviest),
                        "",
                        "<yellow>Cách dùng:</yellow>",
                        "<gray>1. Chế tạo hoặc mua <gold>Giá Đặt Sàn / Khung Treo Tường</gold> tại /et shop.</gray>",
                        "<gray>2. Đặt xuống đất/tường rồi cầm cá câu được <yellow>Chuột Phải</yellow> để trưng bày.</gray>",
                        "<gray>3. Giữ nguyên cân nặng, phẩm chất & nhãn Kỷ Lục!</gray>"
                ), true), null);

        int[] innerSlots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        owned.sort(Comparator.comparing((TrophyStand st) -> st.content == null)
                .thenComparing(st -> st.content != null ? -st.content.weightKg() : 0.0));

        if (owned.isEmpty()) {
            menu.setItem(22, MenuHolder.makeIcon(plugin, Material.OAK_SIGN,
                    "<yellow><bold>Chưa Có Giá Trưng Bày Nào</bold></yellow>",
                    List.of(
                            "<gray>Bạn chưa đặt Giá Trưng Bày Cá nào trong thế giới.",
                            "<aqua>▸ Mua tại <yellow>/et shop</yellow> hoặc ghép bằng gỗ sồi + vàng ở Bàn Chế Tạo!</aqua>"
                    ), false), null);
        } else {
            for (int i = 0; i < owned.size() && i < innerSlots.length; i++) {
                TrophyStand st = owned.get(i);
                TrophyContent c = st.content;
                List<String> lore = new ArrayList<>();
                lore.add("<gray>• Loại giá: <gold>" + st.type.displayName() + "</gold>");
                lore.add("<gray>• Vị trí: <white>" + st.worldName + " (" + st.x + ", " + st.y + ", " + st.z + ")</white>");
                lore.add("<gray>• Mã giá: <dark_gray>" + st.standId + "</dark_gray>");
                lore.add("");

                if (c != null) {
                    FishingManager.FishSpec fish = fm.getFish(c.fishId());
                    FishingManager.RaritySpec rSpec = fm.getRarity(c.rarityId());
                    FishingManager.FishQualitySpec qSpec = fm.getAllQualities().get(c.qualityId());
                    String fName = fish != null ? fish.displayName() : plugin.getOraxenHook().friendlyName(c.fishId());
                    lore.add("<aqua>• Cá trưng bày: <bold>" + fName + "</bold>" + (c.isRecord() ? " <gold>★ Kỷ Lục</gold>" : ""));
                    lore.add(String.format(Locale.US, "<yellow>• Cân nặng: <white>%.2f kg</white>", c.weightKg()));
                    if (rSpec != null) lore.add("<gray>• Độ hiếm: " + rSpec.displayName());
                    if (qSpec != null) lore.add("<gray>• Phẩm chất: " + qSpec.displayName());
                    if (!c.catcherName().isBlank()) lore.add("<gray>• Người câu: <white>" + c.catcherName() + "</white>");
                    if (c.caughtAt() > 0L) lore.add("<dark_gray>• Ngày câu: " + DATE_FMT.format(Instant.ofEpochMilli(c.caughtAt())) + "</dark_gray>");
                    ItemStack icon = plugin.getOraxenHook().createGuiIcon(c.fishId(), Material.COD);
                    menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, icon,
                            (rSpec != null ? rSpec.color() : "<aqua>") + "<bold>" + fName + "</bold>",
                            lore, c.isRecord()), null);
                } else {
                    lore.add("<dark_gray>Giá đang trống — cầm cá chuột phải vào giá để trưng bày.</dark_gray>");
                    Material mat = st.type == StandType.WALL ? Material.OAK_SIGN : Material.OAK_SLAB;
                    ItemStack icon = plugin.getOraxenHook().createGuiIcon(tm.getStandItemId(st.type), mat);
                    menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, icon,
                            "<gray>" + st.type.displayName() + " <dark_gray>(Trống)</dark_gray>",
                            lore, false), null);
                }
            }
        }

        menu.setItem(48, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>🛒 Mua Giá Trưng Bày</bold></gold>",
                List.of("<gray>Mở cửa hàng mua Giá Đặt Sàn & Khung Treo Tường."), false),
                (p, c) -> ShopGui.open(plugin, p, 0));

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Fish Codex</yellow>", List.of(), false),
                (p, c) -> {
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                    FishCodexGui.open(plugin, p);
                });

        player.openInventory(menu.getInventory());
    }
}
