package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.CompanionManager;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class CompanionGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        MenuHolder menu = new MenuHolder(plugin, 36, "<aqua><bold>🐾 Bạn Đồng Hành Lữ Khách</bold></aqua>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        long cdSec = plugin.getCompanionManager().getRemainingReviveSeconds(profile);
        LivingEntity activePet = plugin.getCompanionManager().getActivePetLiving(player.getUniqueId());
        boolean vaultAvail = plugin.getVaultHook().isAvailable();

        CompanionManager.PetType[] pets = CompanionManager.PetType.values();
        int[] slots = {10, 12, 14, 16};
        for (int i = 0; i < pets.length && i < slots.length; i++) {
            CompanionManager.PetType pt = pets[i];
            boolean owned = profile.getOwnedPets().contains(pt.name());
            boolean selected = pt.name().equalsIgnoreCase(profile.getPetType()) && profile.isPetActive() && cdSec <= 0;
            int maxHp = (int) Math.ceil(pt.maxHealthForLevel(profile.getPetLevel()));

            List<String> lore = new ArrayList<>();
            lore.add("<gray>" + pt.summary());
            lore.add("<gray>Cấp hiện tại: <yellow>Lv." + profile.getPetLevel() + "/5</yellow>");
            if (selected && activePet != null) {
                AttributeInstance attr = activePet.getAttribute(Attribute.MAX_HEALTH);
                int curHp = (int) Math.ceil(activePet.getHealth());
                int liveMax = attr != null ? (int) Math.ceil(attr.getValue()) : maxHp;
                lore.add("<red>❤ Máu hiện tại: <white>" + curHp + "/" + liveMax + " HP</white>");
            } else {
                lore.add("<red>❤ Máu tối đa: <white>" + maxHp + " HP</white> <dark_gray>(+" + (int) pt.hpPerLevel() + " HP/cấp)</dark_gray>");
            }
            lore.add("");

            if (!owned) {
                String priceStr = vaultAvail
                        ? "<yellow>" + plugin.getVaultHook().format(pt.buyVault()) + "</yellow> + <gold>" + pt.buyCoins() + " Xu</gold>"
                        : "<gold>" + pt.buyCoins() + " Xu Lữ Khách</gold>";
                lore.add("<red>🔒 Chưa sở hữu</red>");
                lore.add("<gray>Giá mở khóa: " + priceStr);
                lore.add("<yellow>▸ Click để MUA & Triệu Hồi!</yellow>");
            } else if (cdSec > 0) {
                lore.add("<red>⏳ Pet vừa hết máu — đang hồi sức: <yellow>" + cdSec + "s</yellow></red>");
            } else if (selected) {
                lore.add("<green>✔ Đang đồng hành cùng bạn</green>");
            } else {
                lore.add("<green>✔ Đã sở hữu</green>");
                lore.add("<yellow>▸ Click để triệu hồi bạn đồng hành này</yellow>");
            }

            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, pt.icon(), pt.coloredName(), lore, selected), (p, c) -> {
                plugin.getCompanionManager().buyOrSelectAndSpawn(p, pt);
                open(plugin, p);
            });
        }

        int lvl = profile.getPetLevel();
        List<String> upLore = lvl >= 5
                ? List.of("<gold>Pet đã đạt cấp tối đa Lv.5!")
                : List.of(
                "<gray>Nâng từ <yellow>Lv." + lvl + "</yellow> lên <green>Lv." + (lvl + 1) + "</green>",
                "<gray>Tăng sức mạnh kỹ năng & <red>+8~12 Máu tối đa</red>",
                "<gray>Cần: <yellow>" + (lvl + 1) + "x Bánh Mật Ngọt</yellow> + <gold>" + (lvl * 2) + " Xu</gold>",
                "",
                "<yellow>▸ Click để Nâng Cấp Pet"
        );
        menu.setItem(21, MenuHolder.makeIcon(plugin, Material.GOLDEN_APPLE,
                "<gold><bold>★ Nâng Cấp Bạn Đồng Hành</bold></gold>", upLore, lvl < 5), (p, c) -> {
            plugin.getCompanionManager().upgradePet(p);
            open(plugin, p);
        });

        menu.setItem(23, MenuHolder.makeIcon(plugin, Material.BARRIER,
                "<red><bold>Thu Hồi Bạn Đồng Hành</bold></red>",
                List.of("<gray>Cho bạn đồng hành tạm nghỉ (tránh mất máu)."), false), (p, c) -> {
            plugin.getCompanionManager().dismiss(p, true);
            open(plugin, p);
        });

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
