package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.FarmingManager.FarmingStats;
import vn.endlesstraveler.manager.RanchingManager;
import vn.endlesstraveler.manager.RanchingManager.*;

import java.util.*;

/**
 * Giao diện Sổ Tay Chăn Nuôi (/et ranch) + Bảng Điều Khiển Máng Thức Ăn & Máng Nước 3D.
 */
public class RanchGui {

    public static void openOverview(EndlessTravelerPlugin plugin, Player player) {
        RanchingManager rm = plugin.getRanchingManager();
        FarmingStats st = plugin.getFarmingManager().getStats(player.getUniqueId());
        int needXp = RanchingManager.computeXpForNextLevel(st.ranchingLevel);
        int animals = rm.countOwnerAnimals(player.getUniqueId());
        int totalAnimals = rm.countTotalAnimals();
        int stations = rm.countOwnerStations(player.getUniqueId());

        MenuHolder menu = new MenuHolder(plugin, 27, "<gold><bold>🐄 Trang Trại Chăn Nuôi</bold></gold>");
        menu.fillBorder(plugin, Material.ORANGE_STAINED_GLASS_PANE);

        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.WHEAT,
                "<gold><bold>✦ Hồ Sơ Chăn Nuôi</bold></gold>",
                List.of(
                        "<gray>• Cấp Chăn Nuôi: <yellow>Lv." + st.ranchingLevel + "/" + rm.getMaxLevel() + "</yellow>",
                        "<gray>• Kinh Nghiệm (XP): <aqua>" + st.ranchingXp + "/" + needXp + "</aqua>",
                        "<gray>• Vật nuôi bạn đăng ký: <white>" + animals + "/" + rm.getMaxAnimalsPerOwner() + "</white> <dark_gray>(Toàn server: " + totalAnimals + ")</dark_gray>",
                        "<gray>• Máng ăn & máng nước bạn đặt: <aqua>" + stations + "</aqua>",
                        "<gray>• Cooldown sinh sản: <yellow>" + rm.getBreedingCooldownMinutes() + " phút</yellow>",
                        "<green>• Chế độ Mở Chung: ai cũng có thể chăm sóc & thu hoạch!</green>"
                ), true), null);

        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.BOOK,
                "<aqua><bold>📖 Sổ Tay Vật Nuôi (5 Loài)</bold></aqua>",
                List.of(
                        "<gray>Xem danh sách Bò, Cừu, Lợn, Gà, Thỏ,",
                        "<gray>thức ăn phù hợp và sản phẩm thu được.",
                        "",
                        "<yellow>▸ Bấm để mở Sổ Tay Vật Nuôi</yellow>"
                ), false), (p, click) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            openAnimalBook(plugin, p);
        });

        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.EMERALD,
                "<green><bold>🪙 Mua Sổ Đăng Ký & Máng 3D</bold></green>",
                List.of("<gray>Mở cửa hàng Lữ Quán để mua Sổ & Máng 3D."),
                false), (p, click) -> ShopGui.open(plugin, p, "UTILITY", 0));

        player.openInventory(menu.getInventory());
    }

    public static void openAnimalBook(EndlessTravelerPlugin plugin, Player player) {
        RanchingManager rm = plugin.getRanchingManager();
        Map<EntityType, Integer> sharedCount = rm.countAllAnimalsByType();

        MenuHolder menu = new MenuHolder(plugin, 27, "<gold><bold>📖 Sổ Tay Vật Nuôi Hỗ Trợ</bold></gold>");
        menu.fillBorder(plugin, Material.YELLOW_STAINED_GLASS_PANE);

        int[] slots = {11, 12, 13, 14, 15};
        List<AnimalSpec> specs = new ArrayList<>(rm.getAllAnimalSpecs().values());
        for (int i = 0; i < specs.size() && i < slots.length; i++) {
            AnimalSpec sp = specs.get(i);
            Material icon = switch (sp.type()) {
                case COW -> Material.BEEF;
                case SHEEP -> Material.WHITE_WOOL;
                case PIG -> Material.PORKCHOP;
                case CHICKEN -> Material.EGG;
                case RABBIT -> Material.RABBIT_FOOT;
                default -> Material.LEATHER;
            };
            String feeds = String.join(", ", sp.feeds().stream().map(Enum::name).toList());
            String prod = sp.produceItemId().isEmpty()
                    ? "<gray>Thu thịt/nguyên liệu & sinh sản</gray>"
                    : "<green>" + plugin.getOraxenHook().friendlyName(sp.produceItemId()) + "</green>";
            int count = sharedCount.getOrDefault(sp.type(), 0);
            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, icon,
                    "<gold><bold>" + sp.displayName() + "</bold></gold>",
                    List.of(
                            "<gray>• Đang nuôi trong trang trại: <white>" + count + "</white> con",
                            "<gray>• Thức ăn hợp lệ: <yellow>" + feeds + "</yellow>",
                            "<gray>• Sản phẩm chăm sóc: " + prod,
                            "<gray>• XP: <aqua>+" + sp.xpCare() + " chăm sóc / +" + sp.xpBreed() + " sinh sản</aqua>"
                    ), count > 0), null);
        }

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại</yellow>",
                List.of(), false), (p, click) -> openOverview(plugin, p));
        player.openInventory(menu.getInventory());
    }

    public static void openFeederGui(EndlessTravelerPlugin plugin, Player player, String stationId) {
        RanchingManager rm = plugin.getRanchingManager();
        RanchStation st = rm.getStation(stationId);
        if (st == null) {
            player.closeInventory();
            return;
        }
        RanchStationSpec spec = rm.getAllStationSpecs().get(st.stationType);
        if (spec == null) return;

        MenuHolder menu = new MenuHolder(plugin, 27, "<yellow><bold>🌾 " + spec.displayName() + "</bold></yellow>");
        menu.fillBorder(plugin, Material.ORANGE_STAINED_GLASS_PANE);

        String status = !st.enabled ? "<red>DISABLED (Đang Tắt)</red>"
                : (st.storedAmount <= 0 ? "<yellow>EMPTY (Hết thức ăn)</yellow>" : "<green>ACTIVE (Đang phân phối)</green>");
        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.HAY_BLOCK,
                "<gold><bold>Trạng Thái Máng Thức Ăn</bold></gold>",
                List.of(
                        "<gray>• Cấp máng: <yellow>Tier " + spec.tier() + "</yellow>",
                        "<gray>• Phạm vi: <aqua>" + spec.radius() + " block</aqua>",
                        "<gray>• Thức ăn còn lại: <white>" + st.storedAmount + " / " + spec.maxCapacity() + "</white>",
                        "<gray>• Loại gần nhất: <yellow>" + (st.storedFoodType.isEmpty() ? "Chưa có" : st.storedFoodType) + "</yellow>",
                        "<gray>• Trạng thái: " + status
                ), false), null);

        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.WHEAT,
                "<green><bold>+ Nạp 1 Thức Ăn</bold></green>",
                List.of("<gray>Nạp Lúa mì, Cà rốt, Khoai tây hoặc Hạt giống từ túi."),
                false), (p, click) -> rm.depositFeedFromGui(p, st, false));

        menu.setItem(14, MenuHolder.makeIcon(plugin, Material.CHEST,
                "<aqua><bold>+ Nạp Đầy Máng Thức Ăn</bold></aqua>",
                List.of("<gray>Tự nạp tối đa số thức ăn hợp lệ đang có trong túi."),
                false), (p, click) -> rm.depositFeedFromGui(p, st, true));

        menu.setItem(15, MenuHolder.makeIcon(plugin, st.enabled ? Material.LIME_DYE : Material.GRAY_DYE,
                "<yellow><bold>Bật / Tắt Máng</bold></yellow>",
                List.of("<gray>Hiện tại: " + (st.enabled ? "<green>ĐANG BẬT</green>" : "<red>ĐANG TẮT</red>")),
                false), (p, click) -> rm.toggleStationFromGui(p, st));

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.BARRIER,
                "<red><bold>Tháo & Thu Hồi Máng</bold></red>",
                List.of("<gray>Trả máng thức ăn về túi đồ."),
                false), (p, click) -> rm.pickupStation(p, st));

        player.openInventory(menu.getInventory());
    }

    public static void openWaterTroughGui(EndlessTravelerPlugin plugin, Player player, String stationId) {
        RanchingManager rm = plugin.getRanchingManager();
        RanchStation st = rm.getStation(stationId);
        if (st == null) {
            player.closeInventory();
            return;
        }
        RanchStationSpec spec = rm.getAllStationSpecs().get(st.stationType);
        if (spec == null) return;

        MenuHolder menu = new MenuHolder(plugin, 27, "<aqua><bold>💧 " + spec.displayName() + "</bold></aqua>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        String status = !st.enabled ? "<red>DISABLED (Đang Tắt)</red>"
                : (st.storedAmount <= 0 ? "<yellow>EMPTY (Cần nạp nước)</yellow>" : "<green>ACTIVE (Đang cấp nước)</green>");
        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.CAULDRON,
                "<aqua><bold>Trạng Thái Máng Nước</bold></aqua>",
                List.of(
                        "<gray>• Phạm vi: <aqua>" + spec.radius() + " block</aqua>",
                        "<gray>• Lượng nước: <aqua>" + st.storedAmount + " / " + spec.maxCapacity() + "</aqua>",
                        "<gray>• Trạng thái: " + status
                ), false), null);

        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.WATER_BUCKET,
                "<green><bold>+ Nạp 25 Nước Từ Xô Nước</bold></green>",
                List.of("<gray>Tiêu hao 1 Xô Nước trong túi để nạp vào máng."),
                false), (p, click) -> rm.refillWaterTroughFromGui(p, st));

        menu.setItem(14, MenuHolder.makeIcon(plugin, st.enabled ? Material.LIME_DYE : Material.GRAY_DYE,
                "<yellow><bold>Bật / Tắt Máng Nước</bold></yellow>",
                List.of("<gray>Hiện tại: " + (st.enabled ? "<green>ĐANG BẬT</green>" : "<red>ĐANG TẮT</red>")),
                false), (p, click) -> rm.toggleStationFromGui(p, st));

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.BARRIER,
                "<red><bold>Tháo & Thu Hồi Máng Nước</bold></red>",
                List.of("<gray>Thu hồi máng nước về túi đồ."),
                false), (p, click) -> rm.pickupStation(p, st));

        player.openInventory(menu.getInventory());
    }
}
