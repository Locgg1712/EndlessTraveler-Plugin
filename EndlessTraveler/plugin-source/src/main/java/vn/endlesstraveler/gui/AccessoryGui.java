package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.AccessoryManager;
import vn.endlesstraveler.manager.RecipeManager;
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
                        "<gray>Click vào ô đã gắn phía trên để tháo ra.",
                        "<dark_gray>Trần tổng 4 ô: +8 HP | +3 ST | +80 Mana | +20% Phép"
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
                    if (spec.vampiric()) lore.add("<red>• Hút 5% HP khi đánh</red>");
                    if (spec.chronicleRelic()) {
                        lore.add("<gold>✦ Hào Quang Lữ Khách: <gray>Tỏa hạt tinh tú hộ thể</gold>");
                        lore.add("<gold>✦ Bất Diệt Biên Niên (90s): <gray>Chặn đòn chí tử (+6 HP, +40 Mana, Hấp Thụ II)</gold>");
                        lore.add("<gold>✦ Hòa Hợp Ngũ Hành: <gray>Miễn bị khắc chế Ngũ Hành từ Boss</gold>");
                    }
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

        // Chapter Certificate Fusion button (slot 22)
        List<String> certLore = new ArrayList<>();
        certLore.add("<gray>Tụ tập đủ 5 Chứng Nhận hoàn thành Chương I–V");
        certLore.add("<gray>để hợp thành <aqua>Thánh Ấn Biên Niên Lữ Khách</aqua>:");
        int ownedCerts = 0;
        for (String certId : RecipeManager.CHRONICLE_CERTIFICATES) {
            boolean has = plugin.getQuestManager().countMatchingItems(player, certId) >= 1;
            if (has) ownedCerts++;
            certLore.add((has ? "  <green>✔ " : "  <red>✘ ") + plugin.getOraxenHook().friendlyName(certId));
        }
        certLore.add("");
        if (ownedCerts == RecipeManager.CHRONICLE_CERTIFICATES.size()) {
            certLore.add("<gold><bold>★ Đủ 5/5 Chứng Nhận — Click để Hợp Thành!</bold></gold>");
        } else {
            certLore.add("<yellow>Tiến độ: " + ownedCerts + "/5 Chứng Nhận</yellow>");
        }
        ItemStack chronicleIcon = plugin.getOraxenHook().createGuiIcon("et_emblem_chronicle", Material.NETHER_STAR);
        menu.setItem(21, MenuHolder.makeIcon(plugin, chronicleIcon,
                "<gradient:#00F5D4:#FFD700><bold>✦ Hợp Thành Thánh Ấn Biên Niên</bold></gradient>",
                certLore, ownedCerts == RecipeManager.CHRONICLE_CERTIFICATES.size()), (p, c) -> {
            plugin.getAccessoryManager().tryCraftChronicleEmblem(p);
            open(plugin, p);
        });

        // Datapack Relic Pouch button (slot 23)
        int storedRelics = plugin.getDatapackRelicManager() != null
                ? plugin.getDatapackRelicManager().countStoredItems(profile) : 0;
        int activeRelics = plugin.getDatapackRelicManager() != null
                ? plugin.getDatapackRelicManager().countActiveEffects(player.getUniqueId()) : 0;
        menu.setItem(23, MenuHolder.makeIcon(plugin, Material.ENDER_CHEST,
                "<aqua><bold>🧰 Rương Cổ Vật Datapack</bold></aqua>",
                List.of(
                        "<gray>Kho lưu trữ <yellow>18 ô</yellow> dành cho các cổ vật/bùa",
                        "<gray>của Datapack cần mang trong người để nhận hiệu ứng.",
                        "",
                        "<aqua>• Đang cất: <white>" + storedRelics + "/18 ô</white></aqua>",
                        "<green>• Hiệu ứng đang kích hoạt: <gold>" + activeRelics + "</gold></green>",
                        "<dark_gray>Hỗ trợ: 9 Mặt Dây Chuyền Hư Không, Mắt Rồng, Huy Hiệu Bay,",
                        "<dark_gray>Pha Lê Sinh Mệnh, Cỏ May Mắn, Bùa Lửa & cổ vật chỉ số.</dark_gray>",
                        "",
                        "<gold>▸ Click để mở Rương Cổ Vật!</gold>"
                ), activeRelics > 0), (p, c) -> {
            if (plugin.getDatapackRelicManager() != null) {
                plugin.getDatapackRelicManager().open(p);
            }
        });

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
