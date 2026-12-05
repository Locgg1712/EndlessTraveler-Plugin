package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.FarmingManager;
import vn.endlesstraveler.manager.FarmingManager.*;

import java.util.*;

/**
 * Giao diện Sổ Tay Nông Trại (/et farm) + Bảng Điều Khiển Máy Tưới & Thùng Ủ Phân.
 */
public class FarmGui {

    public static void openOverview(EndlessTravelerPlugin plugin, Player player) {
        FarmingManager fm = plugin.getFarmingManager();
        FarmingStats st = fm.getStats(player.getUniqueId());
        int needXp = FarmingManager.computeXpForNextLevel(st.farmingLevel);
        int planted = fm.countPlayerCrops(player.getUniqueId());
        int ready = fm.countReadyPlayerCrops(player.getUniqueId());
        int machines = fm.countPlayerMachines(player.getUniqueId());

        MenuHolder menu = new MenuHolder(plugin, 27, "<green><bold>🌾 Nông Trại Vô Tận Lữ Khách</bold></green>");
        menu.fillBorder(plugin, Material.GREEN_STAINED_GLASS_PANE);

        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.IRON_HOE,
                "<gold><bold>✦ Hồ Sơ Nông Dân</bold></gold>",
                List.of(
                        "<gray>• Cấp Nông Nghiệp: <yellow>Lv." + st.farmingLevel + "/" + fm.getMaxLevel() + "</yellow>",
                        "<gray>• Kinh Nghiệm (XP): <aqua>" + st.farmingXp + "/" + needXp + "</aqua>",
                        "<gray>• Tổng nông sản đã thu hoạch: <green>" + st.totalHarvested + "</green>",
                        "<gray>• Cây đang trồng: <white>" + planted + "</white> <gray>(Sẵn sàng hái: <gold>" + ready + "</gold>)</gray>",
                        "<gray>• Máy nông trại đang đặt: <aqua>" + machines + "</aqua>"
                ), true), null);

        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.BOOK,
                "<aqua><bold>📖 Sổ Tay Giống Cây (10 Loài)</bold></aqua>",
                List.of(
                        "<gray>Xem điều kiện trồng, cấp Farming yêu cầu,",
                        "<gray>nhu cầu nước, regrow & công dụng nấu ăn.",
                        "",
                        "<yellow>▸ Bấm để mở Sổ Tay Giống Cây</yellow>"
                ), false), (p, click) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            openCropBook(plugin, p);
        });

        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.PAPER,
                "<yellow><bold>💧 Hướng Dẫn Canh Tác & Máy Tưới</bold></yellow>",
                List.of(
                        "<gray>Hướng dẫn trồng cây 3D qua 5 giai đoạn,",
                        "<gray>tưới nước, bón phân, thùng ủ & máy tưới.",
                        "",
                        "<yellow>▸ Bấm để xem chi tiết</yellow>"
                ), false), (p, click) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            openGuide(plugin, p);
        });

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.EMERALD,
                "<gold><bold>🪙 Mua Hạt Giống & Máy Tưới (/et shop)</bold></gold>",
                List.of("<gray>Mở cửa hàng Lữ Quán để mua hạt giống & phân bón."),
                false), (p, click) -> ShopGui.open(plugin, p, "FOOD", 0));

        player.openInventory(menu.getInventory());
    }

    public static void openCropBook(EndlessTravelerPlugin plugin, Player player) {
        FarmingManager fm = plugin.getFarmingManager();
        FarmingStats st = fm.getStats(player.getUniqueId());

        MenuHolder menu = new MenuHolder(plugin, 54, "<green><bold>📖 Sổ Tay Giống Cây (10 Loài 3D)</bold></green>");
        menu.fillBorder(plugin, Material.LIME_STAINED_GLASS_PANE);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 20, 22, 24};
        List<CropSpec> list = new ArrayList<>(fm.getAllCrops().values());
        for (int i = 0; i < list.size() && i < slots.length; i++) {
            CropSpec spec = list.get(i);
            boolean unlocked = st.farmingLevel >= spec.requiredLevel();
            ItemStack icon = plugin.getOraxenHook().createGuiIcon(spec.produceItemId(), Material.WHEAT);
            List<String> lore = new ArrayList<>();
            lore.add(unlocked
                    ? "<green>✔ Đã mở khóa (Lv." + spec.requiredLevel() + ")</green>"
                    : "<red>🔒 Yêu cầu Farming Lv." + spec.requiredLevel() + "</red>");
            lore.add("<gray>• Thời gian phát triển: <yellow>" + (spec.baseGrowthSeconds() / 60) + " phút</yellow> (5 giai đoạn 3D)");
            lore.add("<gray>• Nhu cầu nước: <aqua>" + waterLabel(spec.waterGroup()) + "</aqua>");
            if (spec.nightOnly()) lore.add("<light_purple>• Đặc biệt: Ưu tiên phát triển ban đêm</light_purple>");
            if (spec.regrowMaxHarvests() > 0) {
                lore.add("<green>• Thu hoạch lại: tối đa " + spec.regrowMaxHarvests() + " lần (hồi về GĐ " + spec.regrowStage() + ")</green>");
            }
            lore.add("<gray>• Sản lượng: <white>" + spec.minYield() + "–" + spec.maxYield() + "</white> · XP: <aqua>+" + spec.xpReward() + "</aqua>");
            lore.add(String.format(Locale.US, "<gray>• Giá trị gốc: <gold>%.0f Vault</gold>", spec.baseValue()));
            if (!spec.cookingTags().isEmpty()) {
                lore.add("<dark_gray>• Tags nấu ăn: " + String.join(", ", spec.cookingTags()) + "</dark_gray>");
            }
            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, icon,
                    (unlocked ? "<green>" : "<gray>") + "<bold>" + spec.displayName() + "</bold>",
                    lore, spec.requiredLevel() >= 8), null);
        }

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại</yellow>",
                List.of("<gray>Về trang tổng quan Nông Trại."), false), (p, click) -> openOverview(plugin, p));
        player.openInventory(menu.getInventory());
    }

    public static void openGuide(EndlessTravelerPlugin plugin, Player player) {
        MenuHolder menu = new MenuHolder(plugin, 27, "<yellow><bold>📜 Cẩm Nang Canh Tác 3D</bold></yellow>");
        menu.fillBorder(plugin, Material.YELLOW_STAINED_GLASS_PANE);

        menu.setItem(10, MenuHolder.makeIcon(plugin, Material.FARMLAND, "<green><bold>1. Gieo Hạt & Đất Trồng</bold></green>",
                List.of(
                        "<gray>• Cây thường trồng trên <yellow>Đất Cày (Farmland)</yellow>.",
                        "<gray>• Riêng <light_purple>Sen Mộ Quang</light_purple> trồng thẳng trên <aqua>Nước (Water)</aqua>.",
                        "<gray>• Cây lớn tự động qua 5 giai đoạn 3D <white>Stage 0 → 4</white>."
                ), false), null);
        menu.setItem(12, MenuHolder.makeIcon(plugin, Material.WATER_BUCKET, "<aqua><bold>2. Tưới Nước & Máy Tưới</bold></aqua>",
                List.of(
                        "<gray>• Cầm Xô Nước/Bình Nước chuột phải cây để tưới.",
                        "<gray>• Hoặc đặt <gold>Máy Tưới (Cấp I–IV)</gold> & nạp nước,",
                        "<gray>  máy tự tưới cho cây trong bán kính 2–5 block mỗi 30s!"
                ), false), null);
        menu.setItem(14, MenuHolder.makeIcon(plugin, Material.BONE_MEAL, "<gold><bold>3. Phân Bón & Ủ Phân</bold></gold>",
                List.of(
                        "<gray>• Bón phân giúp tăng <green>+20%..+45% tốc độ lớn</green>",
                        "<gray>  và tăng mạnh tỉ lệ ra phẩm chất <aqua>EXCELLENT / PERFECT</aqua>.",
                        "<gray>• Dùng <green>Thùng Ủ Phân</green> để tái chế nông sản thành phân!"
                ), false), null);
        menu.setItem(16, MenuHolder.makeIcon(plugin, Material.GOLDEN_APPLE, "<light_purple><bold>4. Phẩm Chất & Nấu Ăn</bold></light_purple>",
                List.of(
                        "<gray>• 5 bậc Grade: Kém → Bình Thường → Tươi Tốt → Cao Cấp → Hoàn Hảo.",
                        "<gray>• Nông sản dùng làm nguyên liệu cho hệ thống <gold>/et cook</gold>!"
                ), false), null);

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại</yellow>",
                List.of(), false), (p, click) -> openOverview(plugin, p));
        player.openInventory(menu.getInventory());
    }

    public static void openSprinklerGui(EndlessTravelerPlugin plugin, Player player, String machineId) {
        FarmingManager fm = plugin.getFarmingManager();
        FarmMachine m = fm.getMachine(machineId);
        if (m == null) {
            player.closeInventory();
            return;
        }
        SprinklerSpec sp = fm.getAllSprinklers().get(m.machineType);
        if (sp == null) return;

        int inRange = fm.countManagedCropsForSprinkler(m);
        String status = !m.enabled ? "<red>DISABLED (Đang Tắt)</red>"
                : (m.storedWater <= 0 ? "<yellow>NO_WATER (Cần nạp nước)</yellow>" : "<green>ACTIVE (Đang hoạt động)</green>");

        MenuHolder menu = new MenuHolder(plugin, 27, "<aqua><bold>💧 " + sp.displayName() + "</bold></aqua>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.WATER_BUCKET,
                "<aqua><bold>Thông Số Máy Tưới</bold></aqua>",
                List.of(
                        "<gray>• Cấp máy: <yellow>Tier " + sp.tier() + "</yellow>",
                        "<gray>• Bán kính tưới: <aqua>" + sp.radius() + " block</aqua> (vuông " + (sp.radius() * 2 + 1) + "×" + (sp.radius() * 2 + 1) + ")",
                        "<gray>• Số cây trong phạm vi: <white>" + inRange + "</white>",
                        "<gray>• Lượng nước: <aqua>" + m.storedWater + " / " + sp.maxWater() + "</aqua>",
                        "<gray>• Trạng thái: " + status
                ), false), null);

        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.POTION,
                "<green><bold>+ Nạp 25 Nước Từ Xô Nước</bold></green>",
                List.of("<gray>Tiêu hao 1 Xô Nước trong túi để nạp thêm 25 nước."),
                false), (p, click) -> fm.refillSprinklerFromGui(p, m));

        menu.setItem(14, MenuHolder.makeIcon(plugin, m.enabled ? Material.LIME_DYE : Material.GRAY_DYE,
                "<yellow><bold>Bật / Tắt Máy</bold></yellow>",
                List.of("<gray>Hiện tại: " + (m.enabled ? "<green>ĐANG BẬT</green>" : "<red>ĐANG TẮT</red>")),
                false), (p, click) -> fm.toggleSprinklerFromGui(p, m));

        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.HOPPER,
                "<red><bold>Tháo & Thu Hồi Máy</bold></red>",
                List.of("<gray>Trả thiết bị nguyên vẹn về túi đồ."),
                false), (p, click) -> fm.pickupMachine(p, m));

        player.openInventory(menu.getInventory());
    }

    public static void openCompostGui(EndlessTravelerPlugin plugin, Player player, String machineId) {
        FarmingManager fm = plugin.getFarmingManager();
        FarmMachine m = fm.getMachine(machineId);
        CompostSpec cs = fm.getCompostSpec();
        if (m == null || cs == null) {
            player.closeInventory();
            return;
        }

        MenuHolder menu = new MenuHolder(plugin, 27, "<green><bold>♻ " + cs.displayName() + "</bold></green>");
        menu.fillBorder(plugin, Material.GREEN_STAINED_GLASS_PANE);

        List<String> info = new ArrayList<>();
        info.add("<gray>• Nguyên liệu hữu cơ: <white>" + m.compostCount + " / " + cs.inputNeeded() + "</white>");
        if (!m.compostReadyItem.isEmpty()) {
            info.add("<green>✔ Đã ủ xong: <gold>2x " + plugin.getOraxenHook().friendlyName(m.compostReadyItem) + "</gold>!</green>");
        } else if (m.compostCount >= cs.inputNeeded()) {
            long rem = Math.max(0L, (cs.processSeconds() * 1000L - (System.currentTimeMillis() - m.compostStartAt)) / 1000L);
            info.add("<yellow>⏳ Đang phân hủy hữu cơ... còn " + rem + " giây</yellow>");
        } else {
            info.add("<gray>• Cần thêm <yellow>" + (cs.inputNeeded() - m.compostCount) + "</yellow> nguyên liệu hữu cơ nữa.");
        }

        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.COMPOSTER, "<green><bold>Trạng Thái Ủ Phân</bold></green>", info, false), null);
        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.WHEAT_SEEDS,
                "<yellow><bold>+ Nạp 1 Nguyên Liệu Hữu Cơ</bold></yellow>",
                List.of("<gray>Nạp hạt giống, cà rốt, khoai tây, táo, lá sồi... từ túi."),
                false), (p, click) -> fm.depositCompostFromGui(p, m, false));
        menu.setItem(14, MenuHolder.makeIcon(plugin, Material.HOPPER_MINECART,
                "<aqua><bold>+ Nạp Đầy Thùng Ủ</bold></aqua>",
                List.of("<gray>Tự nạp tối đa số nguyên liệu còn thiếu cho mẻ ủ này."),
                false), (p, click) -> fm.depositCompostFromGui(p, m, true));
        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.BONE_MEAL,
                "<gold><bold>Nhận Phân Bón Thành Phẩm</bold></gold>",
                List.of("<gray>Thu nhận 2x Phân Hữu Cơ hoặc Phân Dinh Dưỡng."),
                !m.compostReadyItem.isEmpty()), (p, click) -> fm.collectCompostFromGui(p, m));
        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.BARRIER,
                "<red><bold>Tháo Thùng Ủ Phân</bold></red>",
                List.of("<gray>Thu hồi thùng ủ phân về túi đồ."),
                false), (p, click) -> fm.pickupMachine(p, m));

        player.openInventory(menu.getInventory());
    }

    private static String waterLabel(String group) {
        return switch (group) {
            case "LOW_WATER" -> "Ít nước (LOW_WATER)";
            case "HIGH_WATER" -> "Nhiều nước (HIGH_WATER)";
            case "AQUATIC" -> "Thủy sinh trên Nước (AQUATIC)";
            default -> "Trung bình (NORMAL_WATER)";
        };
    }
}
