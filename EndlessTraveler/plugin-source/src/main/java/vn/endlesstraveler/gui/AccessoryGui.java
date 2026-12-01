package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.AccessoryManager;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class AccessoryGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        MenuHolder menu = new MenuHolder(plugin, 36, "<light_purple><bold>💍 Khoang Phụ Kiện (Curios)</bold></light_purple>");
        menu.fillBorder(plugin, Material.PURPLE_STAINED_GLASS_PANE);

        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                "<gold><bold>Hướng Dẫn Trang Bị</bold></gold>",
                List.of(
                        "<gray>Click trực tiếp vào Phụ Kiện trong túi đồ",
                        "<gray>bên dưới để gắn nhanh vào ô tương ứng!",
                        "<gray>Click vào ô đã gắn phía trên để tháo ra."
                ), true), null);

        AccessoryManager.SlotType[] types = {
                AccessoryManager.SlotType.RING,
                AccessoryManager.SlotType.NECKLACE,
                AccessoryManager.SlotType.LANTERN,
                AccessoryManager.SlotType.EMBLEM
        };
        int[] slots = {10, 12, 14, 16};

        for (int i = 0; i < types.length; i++) {
            AccessoryManager.SlotType st = types[i];
            String equippedId = profile.getEquippedAccessories().get(st.name());
            if (equippedId != null && !equippedId.isEmpty()) {
                AccessoryManager.AccessorySpec spec = plugin.getAccessoryManager().getSpec(equippedId);
                List<String> lore = new ArrayList<>();
                lore.add("<gray>Vị trí: " + st.coloredTitle());
                if (spec != null) {
                    if (spec.maxHealthBonus() > 0) lore.add("<green>• +" + (int) spec.maxHealthBonus() + " Máu Tối Đa</green>");
                    if (spec.attackDamageBonus() > 0) lore.add("<red>• +" + spec.attackDamageBonus() + " Sát Thương</red>");
                    if (spec.moveSpeedPercent() > 0) lore.add("<aqua>• +" + (int) (spec.moveSpeedPercent() * 100) + "% Tốc Độ</aqua>");
                    if (spec.maxManaBonus() > 0) lore.add("<aqua>• +" + (int) spec.maxManaBonus() + " Mana Tối Đa</aqua>");
                    if (spec.manaRegenBonus() > 0) lore.add("<aqua>• +" + spec.manaRegenBonus() + " Mana/giây</aqua>");
                    if (spec.spellPowerBonus() > 0) lore.add("<light_purple>• +" + (int) (spec.spellPowerBonus() * 100) + "% Phép Thuật</light_purple>");
                    if (spec.xpBonus() > 0) lore.add("<green>• +" + (int) (spec.xpBonus() * 100) + "% Kinh Nghiệm</green>");
                    if (spec.dynamicLight()) lore.add("<yellow>• Phát sáng quanh người chơi</yellow>");
                    if (spec.vampiric()) lore.add("<red>• Hút 8% HP khi đánh</red>");
                }
                lore.add("");
                lore.add("<red>▸ Click để tháo phụ kiện</red>");
                ItemStack icon = plugin.getOraxenHook().createGuiIcon(equippedId, Material.EMERALD);
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, icon,
                        "<gold>" + plugin.getOraxenHook().friendlyName(equippedId) + "</gold>", lore, true), (p, c) -> {
                    plugin.getAccessoryManager().unequipSlot(p, st);
                    open(plugin, p);
                });
            } else {
                menu.setItem(slots[i], MenuHolder.makeIcon(plugin, Material.GRAY_STAINED_GLASS_PANE,
                        st.coloredTitle() + " <dark_gray>(Trống)</dark_gray>",
                        List.of("<gray>Click vào phụ kiện loại <white>" + st.plainName() + "</white>",
                                "<gray>trong túi đồ bên dưới để trang bị."), false), null);
            }
        }

        menu.setBottomClickHandler((p, clicked) -> {
            if (plugin.getAccessoryManager().equipFromInventory(p, clicked)) {
                open(plugin, p);
            }
        });

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
