package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.List;

public class RebirthGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        ElementType curElem = plugin.getElementManager().ensureAssigned(player, profile, false);
        OriginType curOrigin = OriginType.fromString(profile.getOriginType());
        boolean isHuman = curOrigin == OriginType.HUMAN;
        ElementType secElem = isHuman ? plugin.getElementManager().getSecondaryElement(profile) : ElementType.NONE;
        String elemDisplay = plugin.getElementManager().formatElementsDisplay(player, profile);

        MenuHolder menu = new MenuHolder(plugin, 27, "<gradient:#FF66FF:#55FFFF><bold>🔮 Ngọc Luân Hồi Tộc & Hệ</bold></gradient>");
        menu.fillBorder(plugin, Material.MAGENTA_STAINED_GLASS_PANE);

        String originLabel = curOrigin != null ? curOrigin.coloredName() : "<gray>Chưa chọn</gray>";
        menu.setItem(11, MenuHolder.makeIcon(plugin, Material.PLAYER_HEAD,
                "<aqua><bold>🧬 Đổi Chủng Tộc (Origins)</bold></aqua>",
                List.of(
                        "<gray>Chủng tộc hiện tại: " + originLabel,
                        "<gray>Mở bảng 9 Chủng Tộc để chọn lại.",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để chọn Chủng Tộc mới"
                ), false), (p, c) -> {
            if (!plugin.getOriginManager().hasRebirthOrb(p)) {
                plugin.getMessages().send(p, "rebirth-missing-orb");
                return;
            }
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
            OriginGui.openPicker(plugin, p, true);
        });

        List<String> elemDesc = isHuman
                ? (!secElem.isPlayable()
                        ? List.of(
                                "<gray>Hệ hiện tại: " + elemDisplay,
                                "<gold>✦ Viên Ngọc đầu tiên: Thức tỉnh ngẫu nhiên Hệ Thứ 2!",
                                "<gray>Từ viên thứ 2 trở đi: Quay ngẫu nhiên Hệ 1, Hệ 2 hoặc cả 2.",
                                "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                                "",
                                "<yellow>▸ Click để thức tỉnh ngẫu nhiên Hệ Thứ 2"
                        )
                        : List.of(
                                "<gray>Song Hệ hiện tại: " + elemDisplay,
                                "<gold>✦ Được chọn quay ngẫu nhiên Hệ 1, Hệ 2 hoặc cả 2 Hệ!",
                                "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                                "",
                                "<yellow>▸ Click để quay ngẫu nhiên Song Hệ"
                        ))
                : List.of(
                        "<gray>Hệ hiện tại: " + elemDisplay,
                        "<gray>Quay ngẫu nhiên sang 1 Hệ Nguyên Tố khác.",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để quay ngẫu nhiên Hệ mới"
                );
        menu.setItem(13, MenuHolder.makeIcon(plugin, curElem.icon(),
                isHuman ? "<gold><bold>✨ Thức Tỉnh / Quay Song Hệ (Human)</bold></gold>"
                        : "<gold><bold>✨ Đổi Hệ Nguyên Tố (Ngẫu Nhiên)</bold></gold>",
                elemDesc, true), (p, c) -> {
            if (!plugin.getOriginManager().hasRebirthOrb(p)) {
                plugin.getMessages().send(p, "rebirth-missing-orb");
                return;
            }
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
            openElementPicker(plugin, p);
        });

        menu.setItem(15, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_orb_rebirth", Material.NETHER_STAR),
                "<light_purple><bold>🌟 Tái Sinh Toàn Diện (Tộc + Hệ)</bold></light_purple>",
                List.of(
                        isHuman
                                ? "<gray>Quay ngẫu nhiên cặp Song Hệ mới và chọn lại Chủng Tộc!"
                                : "<gray>Vừa quay ngẫu nhiên Hệ Nguyên Tố mới, vừa chọn lại Chủng Tộc!",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để Tái Sinh Toàn Diện!"
                ), true), (p, c) -> {
            if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                plugin.getMessages().send(p, "rebirth-missing-orb");
                return;
            }
            if (plugin.getElementManager().isDualElementEligible(profile)) {
                plugin.getElementManager().rerollDualRandom(p, profile);
            } else {
                plugin.getElementManager().rerollRandom(p, profile);
            }
            OriginGui.openPicker(plugin, p, false);
        });

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Hồ Sơ Tộc & Hệ</yellow>", List.of(), false),
                (p, c) -> OriginGui.openProfile(plugin, p));

        player.openInventory(menu.getInventory());
    }

    public static void openElementPicker(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        ElementType current = plugin.getElementManager().ensureAssigned(player, profile, false);
        boolean isHuman = plugin.getElementManager().isDualElementEligible(profile);
        ElementType secCurrent = plugin.getElementManager().getSecondaryElement(profile);

        if (isHuman && !secCurrent.isPlayable()) {
            MenuHolder menu = new MenuHolder(plugin, 27,
                    "<gradient:#FFD700:#FF5555><bold>✨ Ngọc Đầu Tiên: Thức Tỉnh Hệ 2</bold></gradient>");
            menu.fillBorder(plugin, Material.BLACK_STAINED_GLASS_PANE);

            menu.setItem(11, MenuHolder.makeIcon(plugin, current.icon(),
                    "<gold>[Hệ 1 Hiện Tại]</gold> " + current.coloredName(),
                    List.of(
                            "<gray>Nội tại: <aqua>" + current.passiveSummary() + "</aqua>",
                            "<green>▲ Khắc chế: " + current.strongAgainstText(),
                            "<red>▼ Bị khắc: " + current.weakAgainstText(),
                            "",
                            "<gray>Được giữ nguyên khi thức tỉnh Hệ Thứ 2!"
                    ), true), null);

            menu.setItem(13, MenuHolder.makeIcon(plugin, Material.EXPERIENCE_BOTTLE,
                    "<gold><bold>🎲 Thức Tỉnh Ngẫu Nhiên Hệ Thứ 2</bold></gold>",
                    List.of(
                            "<gray>Viên Ngọc đầu tiên giúp Nhân Loại mở khóa thêm",
                            "<aqua>1 Hệ Nguyên Tố ngẫu nhiên</aqua> khác với Hệ 1.",
                            "<dark_gray>(Từ viên Ngọc thứ 2 trở đi có thể quay 1 trong 2 hoặc cả 2)",
                            "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                            "",
                            "<green>▸ Click để thức tỉnh ngẫu nhiên Hệ 2!"
                    ), true), (p, c) -> {
                if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                    plugin.getMessages().send(p, "rebirth-missing-orb");
                    return;
                }
                p.closeInventory();
                plugin.getElementManager().awakenRandomSecondary(p, profile);
            });

            menu.setItem(15, MenuHolder.makeIcon(plugin, Material.GRAY_DYE,
                    "<dark_gray><bold>❓ Hệ Thứ 2 (Chưa Thức Tỉnh)</bold></dark_gray>",
                    List.of("<gray>Bấm nút ở giữa để mở khóa Hệ thứ 2 ngẫu nhiên."), false), null);

            menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại</yellow>", List.of(), false),
                    (p, c) -> open(plugin, p));

            player.openInventory(menu.getInventory());
            return;
        }

        if (isHuman) {
            MenuHolder menu = new MenuHolder(plugin, 27,
                    "<gradient:#FFD700:#FF5555><bold>🎲 Quay Ngẫu Nhiên Song Hệ (Human)</bold></gradient>");
            menu.fillBorder(plugin, Material.BLACK_STAINED_GLASS_PANE);

            menu.setItem(11, MenuHolder.makeIcon(plugin, current.icon(),
                    "<gold><bold>🎲 Quay Ngẫu Nhiên Hệ 1</bold></gold>",
                    List.of(
                            "<gray>Hệ 1 hiện tại: " + current.coloredName(),
                            "<gray>Hệ 2 (giữ nguyên): " + secCurrent.coloredName(),
                            "<gray>Đảm bảo ra hệ mới khác cả Hệ 1 & Hệ 2.",
                            "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                            "",
                            "<yellow>▸ Click để quay ngẫu nhiên Hệ 1!"
                    ), true), (p, c) -> {
                if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                    plugin.getMessages().send(p, "rebirth-missing-orb");
                    return;
                }
                p.closeInventory();
                plugin.getElementManager().rerollPrimaryForHuman(p, profile);
            });

            menu.setItem(13, MenuHolder.makeIcon(plugin, secCurrent.icon(),
                    "<aqua><bold>🎲 Quay Ngẫu Nhiên Hệ 2</bold></aqua>",
                    List.of(
                            "<gray>Hệ 1 (giữ nguyên): " + current.coloredName(),
                            "<gray>Hệ 2 hiện tại: " + secCurrent.coloredName(),
                            "<gray>Đảm bảo ra hệ mới khác cả Hệ 1 & Hệ 2.",
                            "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                            "",
                            "<yellow>▸ Click để quay ngẫu nhiên Hệ 2!"
                    ), true), (p, c) -> {
                if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                    plugin.getMessages().send(p, "rebirth-missing-orb");
                    return;
                }
                p.closeInventory();
                plugin.getElementManager().rerollSecondaryForHuman(p, profile);
            });

            menu.setItem(15, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                    "<light_purple><bold>🌟 Quay Ngẫu Nhiên Cả 2 Hệ</bold></light_purple>",
                    List.of(
                            "<gray>Song Hệ hiện tại: " + plugin.getElementManager().formatElementsDisplay(player, profile),
                            "<gray>Quay lại đồng thời cả <gold>Hệ 1 & Hệ 2</gold> (2 hệ khác nhau).",
                            "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                            "",
                            "<yellow>▸ Click để quay ngẫu nhiên cả 2 Hệ!"
                    ), true), (p, c) -> {
                if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                    plugin.getMessages().send(p, "rebirth-missing-orb");
                    return;
                }
                p.closeInventory();
                plugin.getElementManager().rerollDualRandom(p, profile);
            });

            menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại</yellow>", List.of(), false),
                    (p, c) -> open(plugin, p));

            player.openInventory(menu.getInventory());
            return;
        }

        MenuHolder menu = new MenuHolder(plugin, 27, "<gradient:#FFD700:#FF5555><bold>🎲 Đổi Hệ Ngũ Hành (Ngẫu Nhiên)</bold></gradient>");
        menu.fillBorder(plugin, Material.BLACK_STAINED_GLASS_PANE);

        menu.setItem(11, MenuHolder.makeIcon(plugin, current.icon(),
                "<gold>[Hệ Hiện Tại]</gold> " + current.coloredName(),
                List.of(
                        "<gray>Nội tại: <aqua>" + current.passiveSummary() + "</aqua>",
                        "<green>▲ Khắc chế: " + current.strongAgainstText(),
                        "<red>▼ Bị khắc: " + current.weakAgainstText()
                ), true), null);

        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.EXPERIENCE_BOTTLE,
                "<light_purple><bold>🎲 Quay Ngẫu Nhiên Hệ Khác</bold></light_purple>",
                List.of(
                        "<gray>Đảm bảo ra hệ mới khác với hệ hiện tại.",
                        "<gray>Ngũ Hành MU: Hỏa · Thủy · Thổ · Phong · Bóng Tối",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để quay ngẫu nhiên Hệ mới!"
                ), true), (p, c) -> {
            if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                plugin.getMessages().send(p, "rebirth-missing-orb");
                return;
            }
            p.closeInventory();
            plugin.getElementManager().rerollRandom(p, profile);
        });

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại</yellow>", List.of(), false),
                (p, c) -> open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
