package vn.endlesstraveler.model;

import org.bukkit.Material;

import java.util.List;

public enum OriginType {
    HUMAN(
            "Nhân Loại (Human)",
            "<white><bold>🧑 Nhân Loại (Human)</bold></white>",
            Material.PLAYER_HEAD,
            List.of(
                    "+10% Kinh nghiệm (XP) nhận được từ mọi nguồn",
                    "+1 Xu Lữ Khách thưởng thêm khi hoàn thành Nhiệm Vụ",
                    "Tiềm Năng Song Hệ: Ngọc Đổi Nguyên Tố đầu tiên mở khóa ngẫu nhiên Hệ thứ 2!",
                    "Từ Ngọc thứ 2 trở đi: chọn quay ngẫu nhiên Hệ 1, Hệ 2 hoặc cả 2 Hệ",
                    "Hưởng nội tại & ưu thế khắc chế tốt nhất từ cả 2 Hệ, không điểm yếu môi trường"
            ),
            List.of("Không có kỹ năng chủ động (Shift+F)"),
            "Tiềm Năng Song Hệ (Nội Tại)",
            "Ngọc 1: ngẫu nhiên Hệ 2 · Từ Ngọc 2: chọn quay ngẫu nhiên 1 trong 2 hoặc cả 2 Hệ",
            0, 0
    ),
    AVIAN(
            "Điểu Nhân (Avian)",
            "<aqua><bold>🕊 Điểu Nhân (Avian)</bold></aqua>",
            Material.FEATHER,
            List.of(
                    "Rơi Chậm (Slow Falling) tự động khi rơi (giữ Shift để rơi nhanh)",
                    "+12% Tốc độ di chuyển",
                    "Ngủ ở độ cao Y ≥ 86 để hồi đầy HP & Mana"
            ),
            List.of(
                    "-1 Tim (18 HP tối đa)",
                    "Ăn chay: ăn thịt sẽ bị Đói (Hunger)"
            ),
            "Vỗ Cánh Lên Trời",
            "Đạp gió phóng vút lên không trung (miễn sát thương rơi)",
            20, 8
    ),
    BLAZEBORN(
            "Hỏa Tộc (Blazeborn)",
            "<gold><bold>🔥 Hỏa Tộc (Blazeborn)</bold></gold>",
            Material.BLAZE_ROD,
            List.of(
                    "Miễn nhiễm Lửa, Dung Nham & hiệu ứng Kháng Lửa vĩnh viễn",
                    "+20% Sát thương khi đang cháy hoặc ở Địa Ngục (Nether)"
            ),
            List.of("Bị bỏng nước: Mất máu khi ngâm nước hoặc dầm mưa"),
            "Bùng Nổ Hỏa Ngục",
            "Thiêu đốt toàn bộ kẻ địch trong bán kính 5 block (10 ST)",
            35, 10
    ),
    ENDERIAN(
            "Dị Nhân Ender (Enderian)",
            "<light_purple><bold>🔮 Dị Nhân Ender (Enderian)</bold></light_purple>",
            Material.ENDER_PEARL,
            List.of(
                    "+1 Tim (22 HP tối đa)",
                    "+1.0 Tầm đánh & Tầm đặt/đào block"
            ),
            List.of("Kỵ nước: Bị sát thương khi chạm nước hoặc gặp mưa"),
            "Dịch Chuyển Ngọc Ender",
            "Ném Ngọc Ender miễn phí (không tốn ngọc, không mất máu)",
            25, 9
    ),
    MERLING(
            "Thủy Nhân (Merling)",
            "<blue><bold>🌊 Thủy Nhân (Merling)</bold></blue>",
            Material.PRISMARINE_SHARD,
            List.of(
                    "Thở dưới nước vĩnh viễn + Bơi siêu nhanh + Nhìn đêm dưới nước",
                    "+15% Sát thương khi ở dưới nước hoặc trời mưa"
            ),
            List.of("Yếu ớt nơi khô nóng: Bị Chậm I khi ở Nether hoặc Sa Mạc"),
            "Thủy Triều Xung Kích",
            "Lướt sóng mạnh về phía trước và hất văng kẻ địch",
            25, 8
    ),
    FELINE(
            "Miêu Tộc (Feline)",
            "<yellow><bold>🐱 Miêu Tộc (Feline)</bold></yellow>",
            Material.STRING,
            List.of(
                    "Miễn nhiễm hoàn toàn sát thương rơi (Fall Damage)",
                    "Nhảy Cao khi chạy nhanh + Nhìn đêm trong bóng tối",
                    "Creeper e sợ và không chủ động tấn công"
            ),
            List.of("-1 Tim (18 HP tối đa)"),
            "Vồ Mồi Linh Hoạt",
            "Nhảy vồ về phía trước kèm Tăng Tốc II (4s)",
            20, 7
    ),
    ARACHNID(
            "Nhện Nhân (Arachnid)",
            "<dark_red><bold>🕷 Nhện Nhân (Arachnid)</bold></dark_red>",
            Material.COBWEB,
            List.of(
                    "Leo tường thẳng đứng (nhìn lên + áp sát vách tường hoặc giữ Shift)",
                    "25% tỷ lệ trói chân kẻ địch khi đánh trúng (Chậm II)"
            ),
            List.of(
                    "-2 Tim (16 HP tối đa)",
                    "Ăn thịt: Chỉ hấp thụ tốt các món thịt/cá (đồ thực vật gây Đói)"
            ),
            "Bắn Tơ Độc",
            "Bắn lưới tơ trói Chậm IV & Độc I mục tiêu phía trước",
            25, 9
    ),
    SHULK(
            "Giáp Tộc Shulk (Shulk)",
            "<dark_purple><bold>🛡 Giáp Tộc (Shulk)</bold></dark_purple>",
            Material.SHULKER_SHELL,
            List.of(
                    "+6 Giáp (Armor) & +30% Kháng đẩy lùi tự nhiên",
                    "Đào nhanh (Haste I) vĩnh viễn"
            ),
            List.of("-10% Tốc độ di chuyển cơ bản"),
            "Khiên Giáp Tuyệt Đối",
            "Kích hoạt Kháng Cự II & Hấp Thụ II trong 6 giây",
            30, 14
    ),
    PHANTOM(
            "Bóng Ma (Phantom)",
            "<dark_aqua><bold>👻 Bóng Ma (Phantom)</bold></dark_aqua>",
            Material.PHANTOM_MEMBRANE,
            List.of(
                    "Chế độ Hồn Ma giúp tàng hình, đi lén khỏi quái & miễn rơi",
                    "Tốc độ linh hoạt trong đêm tối"
            ),
            List.of(
                    "-2 Tim (16 HP tối đa)",
                    "Cháy dưới ánh nắng ban ngày nếu không đội mũ/vương miện"
            ),
            "Hồn Ma Thoát Xác",
            "Tàng hình + Tăng Tốc II + Né Skeleton/Zombie trong 7 giây",
            30, 12
    );

    private final String displayName;
    private final String coloredName;
    private final Material icon;
    private final List<String> powers;
    private final List<String> weaknesses;
    private final String activeName;
    private final String activeDesc;
    private final int activeManaCost;
    private final int activeCooldownSec;

    OriginType(String displayName, String coloredName, Material icon,
               List<String> powers, List<String> weaknesses,
               String activeName, String activeDesc, int activeManaCost, int activeCooldownSec) {
        this.displayName = displayName;
        this.coloredName = coloredName;
        this.icon = icon;
        this.powers = powers;
        this.weaknesses = weaknesses;
        this.activeName = activeName;
        this.activeDesc = activeDesc;
        this.activeManaCost = activeManaCost;
        this.activeCooldownSec = activeCooldownSec;
    }

    public String displayName() { return displayName; }
    public String coloredName() { return coloredName; }
    public Material icon() { return icon; }
    public List<String> powers() { return powers; }
    public List<String> weaknesses() { return weaknesses; }
    public String activeName() { return activeName; }
    public String activeDesc() { return activeDesc; }
    public int activeManaCost() { return activeManaCost; }
    public int activeCooldownSec() { return activeCooldownSec; }

    public static OriginType fromString(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
