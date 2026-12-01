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
                "<yellow>▸ Chuột phải để lật đọc 10 trang hướng dẫn!",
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
                        "<dark_purple><bold>4. NGỌC LUÂN HỒI</bold></dark_purple>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Chế tạo <dark_purple>Ngọc Luân Hồi</dark_purple> trên Bàn Chế Tạo 3x3 để đổi Tộc & Hệ:\n\n"
                                + "<dark_blue>  A  -  D  -  A\n"
                                + "  B  -  E  -  B\n"
                                + "  A  -  D  -  A</dark_blue>\n\n"
                                + "<dark_gray>A: Mảnh Thạch Anh\n"
                                + "D: Kim Cương | B: Bột Blaze\n"
                                + "E: Mắt Ender\n"
                                + "<black>Chuột phải vào Ngọc để đổi!"
                ),
                page(plugin,
                        "<dark_red><bold>5. CHIẾN ĐẤU & PHẢN ĐÒN</bold></dark_red>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black><bold>Combo 3 Đòn:</bold> Chém đủ nhịp 3 nhát liên tiếp sẽ gây <dark_red>115%</dark_red> → <dark_red>135% + Quét AOE</dark_red>.\n\n"
                                + "<dark_blue><bold>Phản Đòn Khiên (Parry):</bold></dark_blue>\n"
                                + "<black>Giơ khiên đúng lúc kẻ địch vừa chém trúng để giảm 85% ST, hất văng & hồi <dark_aqua>+15 Mana</dark_aqua>!\n"
                                + "<dark_gray>Khiên Medusa: Hóa đá quái."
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
                                + "<black>4 ô Nhẫn, Dây Chuyền, Đai Đèn (tự phát sáng), Huy Hiệu. Đeo trực tiếp không cần cầm!\n\n"
                                + "<gold>▸ Lò Rèn (/et forge):</gold>\n"
                                + "<black>Nâng cấp vũ khí/sách <dark_red>+1~+10</dark_red>.\n\n"
                                + "<dark_aqua>▸ Pet (/et pet):</dark_aqua> Mua bằng Tiền+Xu; có Máu riêng (chết chờ 120s hồi sinh)."
                ),
                page(plugin,
                        "<gold><bold>8. SINH TỒN & TIỆN ÍCH</bold></gold>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>• <dark_blue>Ba Lô (/et bp):</dark_blue> 27 ô an toàn.\n"
                                + "<black>• <dark_blue>Waystone (/et ws):</dark_blue> Lưu tối đa 6 điểm dịch chuyển (-20 Mana).\n"
                                + "<black>• <dark_blue>Nấu Ăn (/et cook):</dark_blue> Chế món buff Mana & chiến đấu.\n"
                                + "<black>• <dark_blue>Câu Cá:</dark_blue> Rớt Cá Ánh Sao & Rương Vực Sâu."
                ),
                page(plugin,
                        "<dark_red><bold>9. CỐT TRUYỆN & SĂN RỒNG</bold></dark_red>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>Chinh phục Chương I → V qua Overworld, Địa Ngục (Incendium) & The End (Stellarity).\n\n"
                                + "<dark_red><bold>Cách Triệu Hồi Rồng/Boss:</bold></dark_red>\n"
                                + "<black>1. Mua Đá Triệu Hồi ở <dark_blue>/et shop</dark_blue> rồi chuột phải xuống đất.\n"
                                + "<black>2. Bước vào Lâu Đài / Hầm Ngục lớn Boss tự thức tỉnh!\n"
                                + "<black>3. Săn Ender Dragon tại The End."
                ),
                page(plugin,
                        "<dark_blue><bold>10. LỆNH HỮU ÍCH</bold></dark_blue>\n"
                                + "<dark_gray>------------------</dark_gray>\n"
                                + "<black>• <dark_blue>/et</dark_blue> : Mở Sổ Tay\n"
                                + "• <dark_blue>/et guide</dark_blue> : Đọc Cẩm Nang\n"
                                + "• <dark_blue>/et origin</dark_blue> : Tộc & Hệ\n"
                                + "• <dark_blue>/et power</dark_blue> : Chiêu Tộc\n"
                                + "• <dark_blue>/et progress</dark_blue> : Tiến Trình\n"
                                + "• <dark_blue>/et acc</dark_blue> : Phụ Kiện\n"
                                + "• <dark_blue>/et forge</dark_blue> : Lò Rèn\n"
                                + "• <dark_blue>/et bp</dark_blue> | <dark_blue>/et ws</dark_blue> : Balo / Waystone\n"
                                + "• <dark_blue>/et shop</dark_blue> | <dark_blue>/et top</dark_blue> | <dark_blue>/et hud</dark_blue>"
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
        Map<Integer, ItemStack> left = player.getInventory().addItem(book);
        for (ItemStack drop : left.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8f, 1.2f);
        plugin.getMessages().send(player, "guide-received");
    }
}
