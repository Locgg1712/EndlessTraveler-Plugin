package vn.endlesstraveler.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.util.InventoryUtil;

import java.util.List;
import java.util.Map;

public class GuideBookGui {
    public static final String GUIDE_BOOK_ID = "et_guide_book";

    public static ItemStack createPhysicalBook(EndlessTravelerPlugin plugin) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK, 1);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta == null) return book;

        meta.title(plugin.getMessages().parse("<gold><bold>Cẩm Nang Lữ Khách</bold></gold>"));
        meta.author(plugin.getMessages().parse("<dark_aqua>EndlessTraveler</dark_aqua>"));
        meta.setGeneration(BookMeta.Generation.ORIGINAL);

        meta.displayName(plugin.getMessages().parse("<gradient:#FFD700:#55FFFF><bold>📖 Cẩm Nang Hướng Dẫn Chơi</bold></gradient>"));
        meta.lore(plugin.getMessages().parseList(List.of(
                "<gray>Sách hướng dẫn toàn tập dành cho Lữ Khách mới.",
                "<yellow>▸ Chuột phải để lật đọc 14 trang hướng dẫn & Bảng Xếp Hạng!",
                "<aqua>✦ Linh Hồn Gắn Kết: <gray>Không bị rơi khi chết"
        )));
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "et_item_id"), PersistentDataType.STRING, GUIDE_BOOK_ID);

        meta.addPages(
                page(plugin,
                        "<dark_blue><bold>1. CHÀO MỪNG LỮ KHÁCH</bold></dark_blue>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Chào mừng bạn đến với\n"
                                + "<dark_purple><bold>Vô Tận Lữ Khách</bold></dark_purple>!\n\n"
                                + "<dark_green>▸ Sổ Tay Nhiệm Vụ:</dark_green>\n"
                                + "<black>Chuột phải Sổ Tay hoặc gõ <dark_blue>/et</dark_blue> để mở giao diện chính.\n\n"
                                + "<dark_aqua>✦ Không Rơi Khi Chết:</dark_aqua>\n"
                                + "<black>Sổ Tay, Cẩm Nang, Ba Lô và Ấn Ký đều an toàn khi tử nạn."
                ),
                page(plugin,
                        "<dark_purple><bold>2. CHỦNG TỘC (ORIGINS)</bold></dark_purple>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Khi vào map lần đầu, bạn chọn 1 trong <dark_blue>9 Tộc</dark_blue>:\n"
                                + "<black>Human, Avian, Blazeborn, Enderian, Merling, Feline, Arachnid, Shulk, Phantom.\n\n"
                                + "<dark_red>▸ Kỹ Năng Tộc:</dark_red>\n"
                                + "<black>Bấm <dark_blue><bold>Shift + F</bold></dark_blue> hoặc gõ <dark_blue>/et power</dark_blue> để dùng chiêu!\n"
                                + "<dark_gray>Xem chi tiết: /et origin"
                ),
                page(plugin,
                        "<dark_red><bold>3. NGŨ HÀNH (MU ONLINE)</bold></dark_red>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Bạn được quay ngẫu nhiên 1 trong 5 Hệ:\n"
                                + "<dark_red>Hỏa</dark_red>·<dark_aqua>Thủy</dark_aqua>·<gold>Thổ</gold>·<dark_green>Phong</dark_green>·<dark_purple>Bóng Tối</dark_purple>\n\n"
                                + "<black>Khắc chế <dark_green>120%</dark_green> | Yếu <dark_red>80%</dark_red>:\n"
                                + "<black>Hỏa > Bóng Tối\n"
                                + "<black>Thủy > Hỏa\n"
                                + "<black>Thổ > Thủy\n"
                                + "<black>Phong > Thổ\n"
                                + "<black>Bóng Tối > Thổ/Phong"
                ),
                page(plugin,
                        "<dark_purple><bold>4. NGỌC ĐỔI NGUYÊN TỐ & THÁNH ẤN</bold></dark_purple>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Chế tạo <dark_purple>Ngọc Đổi Nguyên Tố</dark_purple> trên Bàn 3x3 để quay Hệ mới (Human mở Song Hệ):\n"
                                + "<dark_blue>A-D-A / B-E-B / A-D-A</dark_blue>\n"
                                + "<dark_gray>(A=Thạch Anh, D=Kim Cương, B=Bột Blaze, E=Mắt Ender)\n\n"
                                + "<dark_green><bold>Chứng Nhận Chương:</bold></dark_green>\n"
                                + "<black>Tụ tập đủ 5 Chứng Nhận Chương I–V hợp thành <dark_blue>Thánh Ấn Biên Niên</dark_blue> tại /et acc!"
                ),
                page(plugin,
                        "<dark_red><bold>5. CHIẾN ĐẤU & VŨ KHÍ BOSS</bold></dark_red>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black><bold>1 Boss = 1 Vũ Khí:</bold> 12 Vũ khí & Khiên 3D chỉ rơi độc quyền từ Boss (không bán Shop).\n\n"
                                + "<black><bold>Combo 3 Đòn:</bold> 115% → 135% + Quét AOE.\n"
                                + "<dark_blue><bold>Phản Đòn (Parry):</bold></dark_blue> Giơ khiên đúng lúc giảm 85% ST, phản ST & hồi <dark_aqua>+15~20 Mana</dark_aqua>!"
                ),
                page(plugin,
                        "<dark_aqua><bold>6. MANA & PHÉP THUẬT</bold></dark_aqua>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Thanh <dark_aqua>Mana</dark_aqua> nằm gọn ngay phía trên thanh Máu.\n"
                                + "<dark_gray>Bật/tắt: /et hud\n\n"
                                + "<dark_purple><bold>5 Sách Phép:</bold></dark_purple>\n"
                                + "<black>Hỏa / Băng / Lôi / Hư Vô / Thánh.\n"
                                + "<black>• <dark_blue>Shift + Chuột Phải</dark_blue>: Đổi chiêu\n"
                                + "<black>• <dark_blue>Chuột Phải</dark_blue>: Tung phép\n"
                                + "<black>Vũ khí 3D Boss cũng có chiêu riêng!"
                ),
                page(plugin,
                        "<dark_green><bold>7. PHỤ KIỆN, RÈN & PET</bold></dark_green>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<dark_purple>▸ Phụ Kiện (/et acc):</dark_purple>\n"
                                + "<black>4 ô + <dark_aqua>Rương Cổ Vật Datapack (18 ô)</dark_aqua> kích hoạt bùa thụ động!\n\n"
                                + "<gold>▸ Lò Rèn (/et forge):</gold>\n"
                                + "<black>Nâng cả đồ Plugin & Datapack (+4% ST/cấp; đồ Phép thêm -3% Hồi Chiêu/cấp).\n"
                                + "<dark_gray>Trần: I(+2)·II(+3)·III(+5)·IV(+7)·V(+10)"
                ),
                page(plugin,
                        "<gold><bold>8. SINH TỒN & TIỆN ÍCH</bold></gold>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>• <dark_blue>Ba Lô (/et bp):</dark_blue> 9 → 54 ô an toàn.\n"
                                + "<black>• <dark_blue>Waystone (/et ws):</dark_blue> 2 → 30 điểm dịch chuyển (-20 Mana).\n"
                                + "<black>• <dark_blue>Shop 1 (/et shop)</dark_blue> & <dark_purple>Shop 2 P2P (/et market)</dark_purple>.\n"
                                + "<black>• Xem <dark_aqua>Trang 13–14</dark_aqua>: Bảng Xếp Hạng Vũ Khí & Cách Nâng Cấp!"
                ),
                page(plugin,
                        "<dark_aqua><bold>9. HƯỚNG DẪN CÂU CÁ RPG</bold></dark_aqua>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>1. Dùng <dark_blue>6 Cần Câu RPG</dark_blue> (chế tạo hoặc mua tại /et shop).\n"
                                + "<black>2. Giữ <dark_green>Mồi Câu</dark_green> ở tay phụ hoặc túi đồ để hút cá theo vùng.\n"
                                + "<black>3. Có <dark_blue>21 loài cá</dark_blue> theo Sông, Biển, Đầm Lầy, Hang (Y≤54), Đêm, Nether (cần chịu nhiệt câu Lava!) & The End.\n"
                                + "<black>4. Câu liên tiếp tạo <gold>Combo ×3/×5/×8</gold>.\n"
                                + "<dark_blue>/et fish</dark_blue>: Codex · Nâng cấp cần · Bán cá!"
                ),
                page(plugin,
                        "<dark_green><bold>10. HƯỚNG DẪN NẤU ĂN 3D</bold></dark_green>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Mở <dark_blue>/et cook</dark_blue> xem Sổ Tay công thức (mở dần theo Cooking Lv).\n"
                                + "<black>1. <dark_green>Thớt Sơ Chế:</dark_green> Đặt cá/rau → dùng <dark_blue>Dao Bếp</dark_blue> cắt.\n"
                                + "<black>2. <gold>Nồi Nấu / Vỉ Nướng:</gold> Đặt trên <dark_red>Đuốc</dark_red> (Nhỏ), <gold>Lửa Trại</gold> (Vừa) hay <dark_red>Magma</dark_red> (Cao).\n"
                                + "<black>3. Đổ nước (Nồi) → thả nguyên liệu đúng thứ tự → tay không đun → <dark_blue>Muôi Bếp</dark_blue> khuấy/lật → thu món!"
                ),
                page(plugin,
                        "<dark_red><bold>11. CỐT TRUYỆN & SĂN BOSS</bold></dark_red>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Chinh phục Chương I → V qua Overworld, Nether (Incendium) & The End (Stellarity).\n\n"
                                + "<dark_red><bold>Luật Boss Công Trình:</bold></dark_red>\n"
                                + "<black>1. Mua <gold>Bản Đồ Thủ Lĩnh</gold> tại /et shop để dò tọa độ.\n"
                                + "<black>2. Vào công trình dâng lễ vật + Mana (/et ritual).\n"
                                + "<black>3. Hạ Boss nhận Vũ Khí độc quyền & Đá Tinh Luyện!"
                ),
                page(plugin,
                        "<dark_blue><bold>12. LỆNH HỮU ÍCH</bold></dark_blue>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>• <dark_blue>/et</dark_blue> : Sổ Tay · <dark_blue>/et guide</dark_blue> : Cẩm Nang\n"
                                + "• <dark_blue>/et fish</dark_blue> : Fish Codex & Nâng cấp Cần\n"
                                + "• <dark_blue>/et cook</dark_blue> | <dark_blue>/et cooking</dark_blue> : Sổ Tay Nấu Ăn\n"
                                + "• <dark_blue>/et origin</dark_blue> | <dark_blue>/et power</dark_blue> : Tộc & Chiêu\n"
                                + "• <dark_blue>/et acc</dark_blue> | <dark_blue>/et forge</dark_blue> | <dark_blue>/et pet</dark_blue>\n"
                                + "• <dark_blue>/et bp</dark_blue> | <dark_blue>/et ws</dark_blue> | <dark_blue>/et shop</dark_blue> | <dark_blue>/et market</dark_blue>"
                ),
                page(plugin,
                        "<dark_red><bold>13. XẾP HẠNG VŨ KHÍ</bold></dark_red>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<dark_red><bold>Hạng S+:</bold></dark_red>\n"
                                + "<black>• Đại Kiếm Vô Tận (12→16.8)\n"
                                + "• Dragonblade (9→12.6, Boss ×1.75)\n"
                                + "• Mjolnir (11→15.4) · Firestorm\n\n"
                                + "<gold><bold>Hạng S:</bold></gold>\n"
                                + "<black>• Hỏa Kiếm Surtr · Starless Scythe\n"
                                + "• Kaleidoscope · Call of The Void\n"
                                + "• Slayer Crossbow · 5 Sách Phép\n"
                                + "<dark_purple>Mũ S+: Vương Miện Vô Tận, Mũ Phù Thủy (-15% Hồi Chiêu)</dark_purple>"
                ),
                page(plugin,
                        "<dark_purple><bold>14. CÁCH NÂNG CẤP MAX</bold></dark_purple>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black><bold>1. Tế Đàn End (Stellarity):</bold>\n"
                                + "Hạ Rồng mở Tế Đàn giữa đảo End để rèn Dragonblade, khảm 9 Void Pendant & đổi sách hiếm.\n\n"
                                + "<bold>2. Lò Rèn (/et forge):</bold>\n"
                                + "Nâng +1→+10 cho CẢ đồ Plugin & Datapack (+40% ST, đồ phép -30% CD).\n\n"
                                + "<bold>3. Enchant (Bàn & Đe):</bold>\n"
                                + "Ép Sắc Bén/Chí Mạng, Hư Không, Tẩm Khô Héo, Sửa Chữa lên mọi vũ khí & Mũ 3D!"
                )
        );

        book.setItemMeta(meta);
        return book;
    }

    private static Component page(EndlessTravelerPlugin plugin, String miniMessageText) {
        return plugin.getMessages().parse(miniMessageText);
    }

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.05f);
        player.openBook(createPhysicalBook(plugin));
    }

    public static void giveIfNotOwned(EndlessTravelerPlugin plugin, Player player) {
        if (plugin.getQuestManager().countMatchingItems(player, GUIDE_BOOK_ID) > 0) {
            plugin.getMessages().send(player, "guide-already-owned");
            return;
        }
        ItemStack book = createPhysicalBook(plugin);
        InventoryUtil.giveOrDrop(plugin, player, book);
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8f, 1.2f);
        plugin.getMessages().send(player, "guide-received");
    }
}
