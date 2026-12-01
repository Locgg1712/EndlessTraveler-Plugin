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

        menu.setItem(13, MenuHolder.makeIcon(plugin, curElem.icon(),
                "<gold><bold>✨ Chọn Hệ Nguyên Tố (MU)</bold></gold>",
                List.of(
                        "<gray>Hệ hiện tại: " + curElem.coloredName(),
                        "<gray>Mở bảng Ngũ Hành (Hỏa/Thủy/Thổ/Phong/Bóng Tối)",
                        "<gray>hoặc quay ngẫu nhiên sang hệ khác.",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để chọn Hệ Nguyên Tố"
                ), true), (p, c) -> {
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
                        "<gray>Vừa quay ngẫu nhiên Hệ Nguyên Tố mới,",
                        "<gray>vừa cho phép chọn lại Chủng Tộc!",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để Tái Sinh Toàn Diện!"
                ), true), (p, c) -> {
            if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                plugin.getMessages().send(p, "rebirth-missing-orb");
                return;
            }
            plugin.getElementManager().rerollRandom(p, profile);
            OriginGui.openPicker(plugin, p, false);
        });

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Hồ Sơ Tộc & Hệ</yellow>", List.of(), false),
                (p, c) -> OriginGui.openProfile(plugin, p));

        player.openInventory(menu.getInventory());
    }

    public static void openElementPicker(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        ElementType current = plugin.getElementManager().ensureAssigned(player, profile, false);

        MenuHolder menu = new MenuHolder(plugin, 27, "<gradient:#FFD700:#FF5555><bold>✨ Chọn Hệ Ngũ Hành (MU)</bold></gradient>");
        menu.fillBorder(plugin, Material.BLACK_STAINED_GLASS_PANE);

        int[] slots = {10, 11, 12, 13, 14};
        ElementType[] pool = ElementType.playableValues();
        for (int i = 0; i < pool.length && i < slots.length; i++) {
            ElementType el = pool[i];
            boolean isCur = (el == current);
            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, el.icon(), el.coloredName(), List.of(
                    "<gray>Nội tại: <aqua>" + el.passiveSummary() + "</aqua>",
                    "<green>▲ Khắc chế: " + el.strongAgainstText(),
                    "<red>▼ Bị khắc: " + el.weakAgainstText(),
                    "",
                    isCur ? "<green>✔ Hệ hiện tại" : "<yellow>▸ Click để chuyển sang hệ này (-1 Ngọc)"
            ), isCur), (p, c) -> {
                if (el == current) return;
                if (!plugin.getOriginManager().consumeRebirthOrb(p)) {
                    plugin.getMessages().send(p, "rebirth-missing-orb");
                    return;
                }
                p.closeInventory();
                plugin.getElementManager().setElement(p, profile, el);
            });
        }

        menu.setItem(16, MenuHolder.makeIcon(plugin, Material.EXPERIENCE_BOTTLE,
                "<light_purple><bold>🎲 Quay Ngẫu Nhiên Hệ Khác</bold></light_purple>",
                List.of(
                        "<gray>Đảm bảo ra hệ khác với hệ hiện tại.",
                        "<yellow>Tiêu hao: <light_purple>1x Ngọc Luân Hồi</light_purple>",
                        "",
                        "<yellow>▸ Click để quay!"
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
