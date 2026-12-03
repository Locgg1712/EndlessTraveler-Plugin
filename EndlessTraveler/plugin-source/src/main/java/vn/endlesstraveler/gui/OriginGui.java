package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class OriginGui {
    private static final int[] PICKER_SLOTS = {10, 12, 14, 16, 20, 22, 24, 30, 32};

    public static void openPicker(EndlessTravelerPlugin plugin, Player player, boolean consumeOrbOnPick) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        ElementType elem = plugin.getElementManager().ensureAssigned(player, profile, false);
        String elemDisplay = plugin.getElementManager().formatElementsDisplay(player, profile);

        String title = consumeOrbOnPick
                ? "<gradient:#FF66FF:#55FFFF><bold>🔮 Đổi Chủng Tộc (Tốn 1 Ngọc)</bold></gradient>"
                : "<gradient:#FFD700:#55FFFF><bold>✦ Chọn Chủng Tộc Khởi Nguyên</bold></gradient>";
        MenuHolder menu = new MenuHolder(plugin, 54, title);
        menu.fillBorder(plugin, Material.PURPLE_STAINED_GLASS_PANE);

        menu.setItem(4, MenuHolder.makeIcon(plugin, elem.icon(),
                "<gold><bold>Hệ Nguyên Tố Ngẫu Nhiên Của Bạn</bold></gold>",
                List.of(
                        "<gray>Hệ hiện tại: " + elemDisplay,
                        "<gray>Nội tại: <aqua>" + elem.passiveSummary() + "</aqua>",
                        "<gray>Khắc chế: " + elem.strongAgainstText(),
                        "<gold>✦ Chủng tộc Nhân Loại có Tiềm Năng Song Hệ (2 Nguyên Tố) khi dùng Ngọc Đổi Nguyên Tố!</gold>",
                        "",
                        "<yellow>▸ Hãy chọn 1 trong 9 Chủng Tộc bên dưới!"
                ), true), null);

        OriginType[] all = OriginType.values();
        OriginType current = OriginType.fromString(profile.getOriginType());
        for (int i = 0; i < all.length && i < PICKER_SLOTS.length; i++) {
            OriginType o = all[i];
            List<String> lore = new ArrayList<>();
            lore.add("<green><bold>✦ Sức Mạnh (Powers):</bold></green>");
            for (String p : o.powers()) {
                lore.add("  <green>+ <gray>" + p);
            }
            lore.add("<red><bold>✖ Điểm Yếu (Weaknesses):</bold></red>");
            for (String w : o.weaknesses()) {
                lore.add("  <red>- <gray>" + w);
            }
            lore.add("");
            lore.add("<aqua><bold>⚡ Kỹ Năng (<yellow>Shift+F</yellow> / <yellow>/et power</yellow>):</bold></aqua>");
            lore.add("  <gold>" + o.activeName() + " <dark_gray>(" + o.activeManaCost() + " Mana | " + o.activeCooldownSec() + "s)</dark_gray>");
            lore.add("  <gray>" + o.activeDesc());
            lore.add("");
            lore.add(o == current ? "<green>✔ Bạn đang thuộc tộc này</green>" : "<yellow>▸ Click để chọn Chủng Tộc này!</yellow>");

            menu.setItem(PICKER_SLOTS[i], MenuHolder.makeIcon(plugin, o.icon(), o.coloredName(), lore, o == current), (p, c) -> {
                p.closeInventory();
                plugin.getOriginManager().selectOrigin(p, profile, o, consumeOrbOnPick);
            });
        }

        if (current != null) {
            menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Hồ Sơ Tộc & Hệ</yellow>", List.of(), false),
                    (p, c) -> openProfile(plugin, p));
        }

        player.openInventory(menu.getInventory());
    }

    public static void openProfile(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        ElementType elem = plugin.getElementManager().ensureAssigned(player, profile, false);
        OriginType origin = OriginType.fromString(profile.getOriginType());
        if (origin == null) {
            openPicker(plugin, player, false);
            return;
        }

        MenuHolder menu = new MenuHolder(plugin, 27, "<gradient:#FF66FF:#FFD700><bold>🧬 Chủng Tộc & Ngũ Hành MU</bold></gradient>");
        menu.fillBorder(plugin, Material.BLACK_STAINED_GLASS_PANE);

        List<String> oLore = new ArrayList<>();
        oLore.add("<green><bold>✦ Sức Mạnh:</bold></green>");
        for (String p : origin.powers()) oLore.add("  <green>+ <gray>" + p);
        oLore.add("<red><bold>✖ Điểm Yếu:</bold></red>");
        for (String w : origin.weaknesses()) oLore.add("  <red>- <gray>" + w);
        oLore.add("");
        if (origin == OriginType.HUMAN) {
            oLore.add("<gold>✦ Tiềm Năng Song Hệ (Nội Tại — Không dùng Shift+F)</gold>");
            oLore.add("  <gray>" + origin.activeDesc());
            oLore.add("");
            oLore.add("<dark_gray>(Click vào Ngọc Đổi Nguyên Tố bên phải để thức tỉnh/quay Song Hệ)");
        } else {
            oLore.add("<aqua>⚡ Kỹ năng (<yellow>Shift+F</yellow> hoặc <yellow>/et power</yellow>):");
            oLore.add("  <gold>" + origin.activeName() + " <dark_gray>(" + origin.activeManaCost() + " Mana | " + origin.activeCooldownSec() + "s)</dark_gray>");
            oLore.add("  <gray>" + origin.activeDesc());
            oLore.add("");
            oLore.add("<yellow>▸ Click để kích hoạt ngay Kỹ Năng Tộc!");
        }
        menu.setItem(11, MenuHolder.makeIcon(plugin, origin.icon(), origin.coloredName(), oLore, true), (p, c) -> {
            p.closeInventory();
            plugin.getOriginManager().triggerActivePower(p);
        });

        ElementType secElem = plugin.getElementManager().getSecondaryElement(profile);
        String elemDisplay = plugin.getElementManager().formatElementsDisplay(player, profile);
        List<String> eLore = new ArrayList<>();
        eLore.add("<gray>Hệ nguyên tố (Ngũ Hành MU): " + elemDisplay);
        eLore.add("<gray>Nội tại Chính: <aqua>" + elem.passiveSummary() + "</aqua>");
        if (secElem.isPlayable()) {
            eLore.add("<gray>Nội tại Phụ: <aqua>" + secElem.passiveSummary() + "</aqua>");
            eLore.add("<gold>✦ Đang kích hoạt Song Hệ (hưởng khắc chế tốt nhất từ cả 2 Hệ!)</gold>");
        } else if (origin == OriginType.HUMAN) {
            eLore.add("<yellow>✦ Bạn là Nhân Loại — hãy dùng Ngọc Đổi Nguyên Tố để thức tỉnh thêm Hệ thứ 2!</yellow>");
        }
        eLore.add("");
        eLore.add("<green>▲ Khắc chế mạnh (" + elem.plainName() + "): " + elem.strongAgainstText());
        eLore.add("<red>▼ Bị khắc chế bởi (" + elem.plainName() + "): " + elem.weakAgainstText());
        if (secElem.isPlayable()) {
            eLore.add("<green>▲ Khắc chế mạnh (" + secElem.plainName() + "): " + secElem.strongAgainstText());
        }
        eLore.add("<gray>✦ Kẻ địch Vô Hệ (None): <gold>120% Sát Thương</gold>");
        eLore.add("");
        eLore.add("<dark_gray>Chu kỳ: Hỏa > Bóng Tối > Phong/Thổ > Thủy > Hỏa");
        menu.setItem(13, MenuHolder.makeIcon(plugin, elem.icon(), elemDisplay, eLore, true), null);

        boolean hasOrb = plugin.getOriginManager().hasRebirthOrb(player);
        menu.setItem(15, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_orb_rebirth", Material.AMETHYST_SHARD),
                "<gradient:#FF66FF:#55FFFF><bold>🔮 Ngọc Đổi Nguyên Tố</bold></gradient>",
                List.of(
                        "<gray>Chỉ dùng để quay ngẫu nhiên Hệ Nguyên Tố (không đổi Chủng Tộc).",
                        "<gray>Chế tạo trên Bàn Chế Tạo (3x3):",
                        "  <light_purple>A - D - A</light_purple>   <dark_gray>(A = Mảnh Thạch Anh, D = Kim Cương)</dark_gray>",
                        "  <gold>B - E - B</gold>   <dark_gray>(B = Bột Quỷ Lửa, E = Mắt Ender)</dark_gray>",
                        "  <light_purple>A - D - A</light_purple>",
                        "",
                        hasOrb ? "<green>✔ Bạn đang có Ngọc Đổi Nguyên Tố! Click để sử dụng." : "<red>✖ Bạn chưa có Ngọc Đổi Nguyên Tố trong túi đồ."
                ), hasOrb), (p, c) -> {
            if (plugin.getOriginManager().hasRebirthOrb(p)) {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
                RebirthGui.open(plugin, p);
            } else {
                plugin.getMessages().send(p, "rebirth-missing-orb");
            }
        });

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
