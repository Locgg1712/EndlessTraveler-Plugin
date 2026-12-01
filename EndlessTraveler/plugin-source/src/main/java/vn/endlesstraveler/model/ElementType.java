package vn.endlesstraveler.model;

import org.bukkit.Material;
import org.bukkit.Particle;

import java.util.concurrent.ThreadLocalRandom;

public enum ElementType {
    FIRE("Hỏa", "<red><bold>🔥 Hỏa (Fire)</bold></red>", Material.BLAZE_POWDER, Particle.FLAME,
            "+6% sát thương lên mục tiêu đang cháy"),
    WATER("Thủy", "<aqua><bold>💧 Thủy (Water)</bold></aqua>", Material.HEART_OF_THE_SEA, Particle.SPLASH,
            "+1.2 hồi Mana/giây khi ở dưới nước hoặc trời mưa"),
    EARTH("Thổ", "<gold><bold>🌍 Thổ (Earth)</bold></gold>", Material.MOSS_BLOCK, Particle.CRIT,
            "+2 Giáp (Armor) vĩnh viễn"),
    WIND("Phong", "<green><bold>🌪 Phong (Wind)</bold></green>", Material.FEATHER, Particle.CLOUD,
            "+6% Tốc độ di chuyển"),
    DARKNESS("Bóng Tối", "<dark_purple><bold>🌑 Bóng Tối (Darkness)</bold></dark_purple>", Material.CRYING_OBSIDIAN, Particle.PORTAL,
            "+10% sát thương trong bóng tối (Ánh sáng <= 7)"),
    NONE("Vô Hệ", "<gray>Vô Hệ (None)</gray>", Material.GRAY_DYE, Particle.ASH,
            "Chưa thức tỉnh nguyên tố (nhận 120% ST nguyên tố)");

    private static final ElementType[] PLAYABLE = {FIRE, WATER, EARTH, WIND, DARKNESS};

    private final String plainName;
    private final String coloredName;
    private final Material icon;
    private final Particle particle;
    private final String passiveSummary;

    ElementType(String plainName, String coloredName, Material icon, Particle particle, String passiveSummary) {
        this.plainName = plainName;
        this.coloredName = coloredName;
        this.icon = icon;
        this.particle = particle;
        this.passiveSummary = passiveSummary;
    }

    public String plainName() { return plainName; }
    public String coloredName() { return coloredName; }
    public Material icon() { return icon; }
    public Particle particle() { return particle; }
    public String passiveSummary() { return passiveSummary; }

    public boolean isPlayable() {
        return this != NONE;
    }

    public static ElementType[] playableValues() {
        return PLAYABLE;
    }

    public static ElementType randomPlayable() {
        return PLAYABLE[ThreadLocalRandom.current().nextInt(PLAYABLE.length)];
    }

    public static ElementType fromString(String raw) {
        if (raw == null || raw.isBlank()) return NONE;
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return NONE;
        }
    }

    /**
     * Exact MU Online Elemental Pentagram Matrix:
     * Attacker -> Defender multiplier (0.80 ~ 1.20).
     */
    public double damageMultiplierAgainst(ElementType defender) {
        if (this == NONE) return 1.0;
        if (defender == null || defender == NONE) return 1.20;
        return switch (this) {
            case FIRE -> switch (defender) {
                case WATER -> 0.80;
                case EARTH, WIND -> 0.90;
                case DARKNESS -> 1.20;
                default -> 1.00;
            };
            case WATER -> switch (defender) {
                case FIRE -> 1.20;
                case EARTH, WIND -> 0.80;
                case DARKNESS -> 1.10;
                default -> 1.00;
            };
            case EARTH -> switch (defender) {
                case FIRE -> 1.10;
                case WATER -> 1.20;
                case WIND -> 0.80;
                case DARKNESS -> 0.90;
                default -> 1.00;
            };
            case WIND -> switch (defender) {
                case FIRE -> 0.90;
                case WATER -> 1.10;
                case EARTH -> 1.20;
                case DARKNESS -> 0.80;
                default -> 1.00;
            };
            case DARKNESS -> switch (defender) {
                case FIRE -> 0.80;
                case WATER -> 0.90;
                case EARTH, WIND -> 1.10;
                default -> 1.00;
            };
            default -> 1.00;
        };
    }

    public String strongAgainstText() {
        return switch (this) {
            case FIRE -> "<dark_purple>Bóng Tối (120%)</dark_purple>";
            case WATER -> "<red>Hỏa (120%)</red>, <dark_purple>Bóng Tối (110%)</dark_purple>";
            case EARTH -> "<aqua>Thủy (120%)</aqua>, <red>Hỏa (110%)</red>";
            case WIND -> "<gold>Thổ (120%)</gold>, <aqua>Thủy (110%)</aqua>";
            case DARKNESS -> "<gold>Thổ (110%)</gold>, <green>Phong (110%)</green>";
            default -> "<gray>Không có</gray>";
        };
    }

    public String weakAgainstText() {
        return switch (this) {
            case FIRE -> "<aqua>Thủy (80%)</aqua>";
            case WATER -> "<gold>Thổ (80%)</gold>, <green>Phong (80%)</green>";
            case EARTH -> "<green>Phong (80%)</green>";
            case WIND -> "<dark_purple>Bóng Tối (80%)</dark_purple>";
            case DARKNESS -> "<red>Hỏa (80%)</red>";
            default -> "<red>Tất cả (120% ST)</red>";
        };
    }
}
