package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.List;
import java.util.Map;

public class MainMenuGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        ElementType elem = plugin.getElementManager().ensureAssigned(player, profile, false);
        OriginType origin = OriginType.fromString(profile.getOriginType());

        MenuHolder menu = new MenuHolder(plugin, 54, "<gradient:#FFD700:#55FFFF><bold>Sổ Tay Vô Tận Lữ Khách</bold></gradient>");
        menu.fillBorder(plugin, Material.BLACK_STAINED_GLASS_PANE);

        String titleStr = profile.getActiveTitle().isEmpty() ? "<gray>Chưa có</gray>" : profile.getActiveTitle();
        String originStr = origin != null ? origin.coloredName() : "<red>Chưa chọn (Click ô 11)</red>";
        String vaultStr = plugin.getVaultHook().isAvailable()
                ? plugin.getVaultHook().format(plugin.getVaultHook().getBalance(player))
                : "<dark_gray>Chưa kết nối Vault</dark_gray>";
        String petStr = profile.getPetType().isEmpty()
                ? "<gray>Chưa chọn</gray>"
                : "<aqua>" + profile.getPetType() + " Lv." + profile.getPetLevel() + (profile.isPetActive() ? " (Đang đi cùng)" : " (Đang nghỉ)") + "</aqua>";

        // Player info card (slot 4)
        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                "<gold><bold>Hồ Sơ Lữ Khách: " + player.getName() + "</bold></gold>",
                List.of(
                        "<gray>Chủng tộc: " + originStr,
                        "<gray>Hệ Ngũ Hành (MU): " + elem.coloredName(),
                        "<gray>Danh hiệu: " + titleStr,
                        "<gray>Chương hiện tại: " + plugin.getQuestManager().getHighestUnlockedChapterTitle(profile),
                        "<gray>Nhiệm vụ: <green>" + profile.getClaimedQuests().size() + "</green>/<yellow>" + plugin.getQuestManager().getTotalQuests() + "</yellow>",
                        "<gray>Boss đã hạ: <red>" + profile.getTotalBossesSlain() + "</red>",
                        "<gray>Xu Lữ Khách: <gold>" + profile.getCoins() + "</gold> | Vault: <yellow>" + vaultStr + "</yellow>",
                        "<gray>Mana: <aqua>" + (int) profile.getMana() + "/" + (int) profile.getMaxMana() + "</aqua> | Phụ kiện: <light_purple>" + profile.getEquippedAccessories().size() + "/4</light_purple>",
                        "<gray>Bạn đồng hành: " + petStr
                ), true), null);

        // Origin, Guide Book & MU Element quick-access cards on Row 2 (slots 11, 13, 15)
        menu.setItem(11, MenuHolder.makeIcon(plugin, origin != null ? origin.icon() : Material.PLAYER_HEAD,
                "<light_purple><bold>🧬 Chủng Tộc (Origins)</bold></light_purple>",
                List.of(
                        "<gray>Hiện tại: " + originStr,
                        origin != null ? "<gray>Kỹ năng (<yellow>Shift+F</yellow>): <aqua>" + origin.activeName() + "</aqua>" : "<yellow>▸ Click để chọn Chủng Tộc khởi nguyên!",
                        "",
                        "<yellow>▸ Click để xem sức mạnh hoặc chọn tộc"
                ), origin == null), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            OriginGui.openProfile(plugin, p);
        });

        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.WRITTEN_BOOK,
                "<gold><bold>📖 Cẩm Nang Hướng Dẫn Chơi</bold></gold>",
                List.of(
                        "<gray>Sách hướng dẫn 12 trang cho Lữ Khách:",
                        "<gray>Tộc, Ngũ Hành, Câu Cá RPG, Nấu Ăn 3D, Phép & Boss.",
                        "",
                        "<yellow>▸ Chuột trái để ĐỌC NGAY (12 trang)",
                        "<aqua>▸ Chuột phải để nhận 1 cuốn vào túi đồ"
                ), true), (p, c) -> {
            if (c.isRightClick()) {
                GuideBookGui.giveIfNotOwned(plugin, p);
            } else {
                p.closeInventory();
                GuideBookGui.open(plugin, p);
            }
        });

        menu.setItem(15, MenuHolder.makeIcon(plugin, elem.icon(),
                "<gold><bold>✨ Ngũ Hành (MU) & Đổi Hệ</bold></gold>",
                List.of(
                        "<gray>Hệ hiện tại: " + plugin.getElementManager().formatElementsDisplay(player, profile),
                        "<gray>Khắc chế: " + elem.strongAgainstText(),
                        "<gray>Dùng <light_purple>Ngọc Đổi Nguyên Tố</light_purple> để quay Hệ mới (Human mở Song Hệ).",
                        "",
                        "<yellow>▸ Click để xem bảng Ngũ Hành & Đổi Nguyên Tố"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            if (plugin.getOriginManager().hasRebirthOrb(p)) {
                RebirthGui.open(plugin, p);
            } else {
                OriginGui.openProfile(plugin, p);
            }
        });

        // Row 2: Storyline branches centered cleanly
        menu.setItem(20, MenuHolder.makeIcon(plugin, Material.ENCHANTED_BOOK,
                "<green><bold>✦ Tuyến Chính: Hành Trình Lữ Khách</bold></green>",
                List.of(
                        "<gray>Cốt truyện chính xuyên suốt các Chương",
                        "<gray>Mộ Quang, Mật Ngọt, Tế Bào, Địa Hạ, Thiên Cảnh & Hư Vô.",
                        "",
                        "<yellow>▸ Click để mở các Chương cốt truyện"
                ), true), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ChapterListGui.open(plugin, p, "MAIN");
        });

        menu.setItem(22, MenuHolder.makeIcon(plugin, Material.DIAMOND_SWORD,
                "<red><bold>⚔ Chiến Đấu Phiên: Khảo Nghiệm</bold></red>",
                List.of(
                        "<gray>Săn quái, Khúc Ca Băng Hỏa & Trấn Áp Thế Giới.",
                        "",
                        "<yellow>▸ Click để xem nhiệm vụ Chiến Đấu"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ChapterListGui.open(plugin, p, "COMBAT");
        });

        menu.setItem(24, MenuHolder.makeIcon(plugin, Material.FISHING_ROD,
                "<aqua><bold>✿ Lưu Thủy Chi Âm: Sinh Tồn</bold></aqua>",
                List.of(
                        "<gray>Câu cá, ẩm thực, thảo dược & bạn đồng hành.",
                        "",
                        "<yellow>▸ Click để xem nhiệm vụ Sinh Tồn"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ChapterListGui.open(plugin, p, "LEISURE");
        });

        // Row 3: RPG Systems
        menu.setItem(28, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>🪙 Vô Tận Lữ Quán (Cửa Hàng)</bold></gold>",
                List.of(
                        "<gray>Mua Linh Dịch Mana, Ẩm thực, Ba Lô,",
                        "<gray>Waystone & phụ kiện khởi đầu (Nhẫn Ma Lực, Đai Đèn).",
                        "",
                        "<yellow>▸ Click để mở Cửa Hàng"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ShopGui.open(plugin, p, 0);
        });

        menu.setItem(29, MenuHolder.makeIcon(plugin, Material.ENDER_CHEST,
                "<light_purple><bold>🏪 Shop 2: Chợ Người Chơi</bold></light_purple>",
                List.of(
                        "<gray>Rao bán vật phẩm thu thập được & đồ hiếm",
                        "<gray>cho những Lữ Khách khác bằng Tiền Vault.",
                        "<aqua>Lệnh nhanh: <white>/et market</white> · <white>/et sell <giá></white>",
                        "",
                        "<yellow>▸ Click để mở Chợ Người Chơi"
                ), true), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.15f);
            MarketGui.open(plugin, p, 0);
        });

        menu.setItem(30, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_ring_mana", Material.EMERALD),
                "<light_purple><bold>💍 Khoang Phụ Kiện (Curios)</bold></light_purple>",
                List.of(
                        "<gray>Trang bị Nhẫn, Dây Chuyền, Đai Đèn & Huy Hiệu",
                        "<gray>để tăng Máu, Sát thương, Mana và phát sáng.",
                        "",
                        "<yellow>▸ Click để mở Khoang Phụ Kiện"
                ), true), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            AccessoryGui.open(plugin, p);
        });

        menu.setItem(32, MenuHolder.makeIcon(plugin, Material.ANVIL,
                "<gold><bold>⚒ Lò Rèn Cường Hóa (+1 ~ +10)</bold></gold>",
                List.of(
                        "<gray>Dùng Đá Tinh Luyện nâng cấp vũ khí và Sách Phép.",
                        "<gray>Tăng mạnh sát thương cận chiến & sức mạnh phép!",
                        "",
                        "<yellow>▸ Click để mở Lò Rèn"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ForgeGui.open(plugin, p);
        });

        int fishFound = plugin.getFishingManager() != null ? plugin.getFishingManager().getCodex(player.getUniqueId()).size() : 0;
        int fishTotal = plugin.getFishingManager() != null ? plugin.getFishingManager().getAllFish().size() : 21;
        menu.setItem(33, MenuHolder.makeIcon(plugin, Material.TROPICAL_FISH,
                "<aqua><bold>🐟 Fish Codex & Cần Câu</bold></aqua>",
                List.of(
                        "<gray>Bộ sưu tập <aqua>" + fishFound + "/" + fishTotal + "</aqua> loài cá theo vùng nước,",
                        "<gray>nâng cấp Cần Câu RPG 4 nhánh & bán cá theo kg.",
                        "<aqua>Lệnh nhanh: <white>/et fish</white>",
                        "",
                        "<yellow>▸ Click để mở Fish Codex"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            FishCodexGui.open(plugin, p);
        });

        int cookLvl = plugin.getCookingManager() != null ? plugin.getCookingManager().getStats(player.getUniqueId()).cookingLevel : 1;
        menu.setItem(34, MenuHolder.makeIcon(plugin, Material.CAULDRON,
                "<green><bold>📖 Sổ Tay Nấu Ăn (Lv." + cookLvl + ")</bold></green>",
                List.of(
                        "<gray>Tra cứu công thức Nồi Nấu, Vỉ Nướng & Thớt 3D,",
                        "<gray>mở khóa dần theo Cooking Level & xem Buff ẩm thực.",
                        "<aqua>Lệnh nhanh: <white>/et cook</white> · <white>/et cooking</white>",
                        "",
                        "<yellow>▸ Click để mở Sổ Tay Nấu Ăn"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            CookingGui.open(plugin, p);
        });

        // Row 4: Companion, HUD toggles, Achievements
        menu.setItem(37, MenuHolder.makeIcon(plugin, Material.ALLAY_SPAWN_EGG,
                "<aqua><bold>🐾 Bạn Đồng Hành (Pet)</bold></aqua>",
                List.of(
                        "<gray>Triệu hồi và nâng cấp Tiên Linh, Chiến Lang,",
                        "<gray>Linh Hồ hoặc Phong Linh đồng hành cùng bạn.",
                        "",
                        "<yellow>▸ Click để quản lý Bạn Đồng Hành"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            CompanionGui.open(plugin, p);
        });

        boolean manaOn = profile.isHudEnabled();
        menu.setItem(39, MenuHolder.makeIcon(plugin, manaOn ? Material.HEART_OF_THE_SEA : Material.GRAY_DYE,
                "<aqua><bold>✦ Thanh Mana Ngoài Màn Hình</bold></aqua>",
                List.of(
                        "<gray>Trạng thái hiện tại: " + (manaOn ? "<green>ĐANG BẬT</green>" : "<red>ĐANG TẮT</red>"),
                        "<gray>Chỉ hiển thị duy nhất thanh Mana trên ActionBar.",
                        "",
                        "<yellow>▸ Click để Bật/Tắt"
                ), manaOn), (p, c) -> {
            profile.setHudEnabled(!profile.isHudEnabled());
            if (!profile.isHudEnabled()) {
                plugin.getSpellManager().clearActionBar(p);
            } else {
                plugin.getSpellManager().sendManaActionBar(p, profile);
            }
            plugin.getMessages().send(p, "hud-toggled",
                    Map.of("state", profile.isHudEnabled() ? "<green>BẬT</green>" : "<red>TẮT</red>"));
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p);
        });

        int fontScale = profile.getTitleFontScale();
        menu.setItem(40, MenuHolder.makeIcon(plugin, Material.NAME_TAG,
                "<gold><bold>🔤 Cỡ Chữ Thông Báo</bold></gold>",
                List.of(
                        "<gray>Cỡ hiện tại: " + vn.endlesstraveler.config.MessageManager.formatFontScaleLabel(fontScale),
                        "<gray>Áp dụng cho chữ giới thiệu Vùng Đất, Chương,",
                        "<gray>Chủng Tộc, Hệ Nguyên Tố & Thủ Lĩnh.",
                        "",
                        "<green>▸ Chuột trái: Giảm cỡ chữ xuống</green>",
                        "<yellow>▸ Chuột phải: Tăng cỡ chữ lên</yellow>"
                ), fontScale > 0), (p, click) -> {
            int nextScale = click.isRightClick()
                    ? (profile.getTitleFontScale() + 3) % 4
                    : (profile.getTitleFontScale() + 1) % 4;
            profile.setTitleFontScale(nextScale);
            String label = vn.endlesstraveler.config.MessageManager.formatFontScaleLabel(nextScale);
            plugin.getMessages().send(p, "fontsize-changed", Map.of("size", label));
            plugin.getMessages().showScaledBanner(
                    p,
                    profile,
                    "<aqua>✦ Xem thử cỡ chữ thông báo</aqua> <dark_gray>·</dark_gray> " + label,
                    false,
                    java.time.Duration.ofMillis(200), java.time.Duration.ofMillis(1600), java.time.Duration.ofMillis(350)
            );
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.75f, 1.2f);
            open(plugin, p);
        });

        boolean titleOn = profile.isRegionTitlesEnabled();
        menu.setItem(41, MenuHolder.makeIcon(plugin, titleOn ? Material.FILLED_MAP : Material.MAP,
                "<yellow><bold>🗺 Tên Vùng Đất (Titles)</bold></yellow>",
                List.of(
                        "<gray>Trạng thái hiện tại: " + (titleOn ? "<green>ĐANG BẬT</green>" : "<red>ĐANG TẮT</red>"),
                        "<gray>Hiện tên vùng đất/quần xã khi khám phá thế giới.",
                        "",
                        "<yellow>▸ Click để Bật/Tắt"
                ), titleOn), (p, c) -> {
            profile.setRegionTitlesEnabled(!profile.isRegionTitlesEnabled());
            plugin.getMessages().send(p, "regiontitle-toggled",
                    Map.of("state", profile.isRegionTitlesEnabled() ? "<green>BẬT</green>" : "<red>TẮT</red>"));
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p);
        });

        menu.setItem(43, MenuHolder.makeIcon(plugin, Material.TOTEM_OF_UNDYING,
                "<yellow><bold>🏆 Huân Chương & Danh Hiệu</bold></yellow>",
                List.of(
                        "<gray>Xem thành tựu và trang bị danh hiệu Lữ Khách.",
                        "",
                        "<yellow>▸ Click để mở"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            AchievementGui.open(plugin, p);
        });

        // Row 5: Progress, Backpack, Waystones, Leaderboard
        menu.setItem(46, MenuHolder.makeIcon(plugin, Material.WRITABLE_BOOK,
                "<aqua><bold>📊 Tiến Trình & Sưu Tập Boss</bold></aqua>",
                List.of(
                        "<gray>Xem % hoàn thành nhiệm vụ, 18 Boss,",
                        "<gray>trang bị & tài sản đang sở hữu.",
                        "",
                        "<yellow>▸ Click để xem Tiến Trình"
                ), true), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            ProgressGui.open(plugin, p, 0);
        });

        int bpCap = plugin.getBackpackManager().getCapacitySlots(profile);
        int bpUsed = plugin.getBackpackManager().countUsedSlots(profile);
        menu.setItem(48, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_backpack", Material.CHEST),
                "<gold><bold>🎒 Ba Lô Lữ Khách (" + bpCap + " Ô)</bold></gold>",
                List.of(
                        "<gray>Kho đồ di động lưu an toàn (không mất khi chết).",
                        "<gray>Đang dùng: <yellow>" + bpUsed + "/" + bpCap + " ô</yellow>",
                        bpCap < 54
                                ? "<gray>Mở rộng: <aqua>Mua thêm Ba Lô trong Shop → Chuột phải (+9 ô, tối đa 54)</aqua>"
                                : "<green>✔ Đã mở khóa sức chứa tối đa 54 ô!",
                        "",
                        "<yellow>▸ Click để mở Ba Lô"
                ), false), (p, c) -> plugin.getBackpackManager().open(p));

        int wsMax = plugin.getWaystoneManager().getMaxWaystones(profile);
        menu.setItem(50, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_waystone_scroll", Material.LODESTONE),
                "<aqua><bold>🗿 Đá Dịch Chuyển (" + wsMax + " Ô)</bold></aqua>",
                List.of(
                        "<gray>Lưu tọa độ cá nhân và dịch chuyển nhanh mọi nơi.",
                        "<gray>Đã lưu: <aqua>" + profile.getWaystones().size() + "/" + wsMax + " điểm</aqua>",
                        wsMax < 12
                                ? "<gray>Mở rộng: <aqua>Mua Cuộn Đá Dịch Chuyển → Chuột phải (+2 ô, tối đa 12)</aqua>"
                                : "<green>✔ Đã mở khóa tối đa 12 ô Waystones!",
                        "",
                        "<yellow>▸ Click để mở Waystones"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            WaystoneGui.open(plugin, p);
        });

        menu.setItem(52, MenuHolder.makeIcon(plugin, Material.DIAMOND,
                "<gold><bold>📈 Bảng Xếp Hạng Lữ Khách</bold></gold>",
                List.of(
                        "<gray>Top Săn Boss, Top Nhiệm Vụ & Top Xu Lữ Khách.",
                        "",
                        "<yellow>▸ Click để xem Bảng Xếp Hạng"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            LeaderboardGui.open(plugin, p, "BOSSES");
        });

        player.openInventory(menu.getInventory());
    }
}
