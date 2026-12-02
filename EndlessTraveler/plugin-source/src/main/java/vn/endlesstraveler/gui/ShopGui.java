package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.AccessoryManager;
import vn.endlesstraveler.manager.CombatManager;
import vn.endlesstraveler.manager.CrownManager;
import vn.endlesstraveler.manager.DungeonBossManager;
import vn.endlesstraveler.manager.SurvivalManager;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.ShopItem;

import java.util.ArrayList;
import java.util.List;

public class ShopGui {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        open(plugin, player, "ALL", 0);
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, int page) {
        open(plugin, player, "ALL", page);
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, String category, int page) {
        String activeCategory = (category == null || category.isBlank()) ? "ALL" : category;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        List<ShopItem> all = plugin.getShopManager().getShopItems(activeCategory);
        int pageSize = SLOTS.length;
        int totalPages = Math.max(1, (int) Math.ceil(all.size() / (double) pageSize));
        int safePage = Math.max(0, Math.min(totalPages - 1, page));

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<gold><bold>🪙 Vô Tận Lữ Quán</bold></gold> <gray>(" + categoryTitle(activeCategory) + " · " + (safePage + 1) + "/" + totalPages + ")</gray>");
        menu.fillBorder(plugin, Material.YELLOW_STAINED_GLASS_PANE);

        setCategoryTab(plugin, menu, 0, "ALL", activeCategory, Material.NETHER_STAR, "<gold><bold>✦ Tất Cả</bold></gold>");
        setCategoryTab(plugin, menu, 1, "UTILITY", activeCategory, Material.CHEST, "<aqua><bold>🎒 Tiện Ích</bold></aqua>");
        setCategoryTab(plugin, menu, 2, "FOOD", activeCategory, Material.COOKED_BEEF, "<green><bold>🍲 Ẩm Thực & Cá</bold></green>");
        setCategoryTab(plugin, menu, 3, "MATERIAL", activeCategory, Material.DIAMOND, "<yellow><bold>⛏ Khoáng Sản & Lễ Vật</bold></yellow>");

        String vaultBal = plugin.getVaultHook().isAvailable()
                ? plugin.getVaultHook().format(plugin.getVaultHook().getBalance(player))
                : "0";
        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.SUNFLOWER,
                "<gold><bold>Ví Của Bạn</bold></gold>",
                List.of(
                        "<gray>Tiền Vault: <yellow>" + vaultBal + "</yellow>",
                        "<gray>Xu Lữ Khách: <gold>" + profile.getCoins() + " Xu</gold>",
                        "<gray>Mục hiện tại: <aqua>" + all.size() + " mặt hàng</aqua>",
                        "",
                        "<aqua>✦ Mẹo: <white>Shift + Chuột trái</white> để xem công dụng chi tiết!</aqua>"
                ), true), null);

        setCategoryTab(plugin, menu, 5, "ACCESSORY", activeCategory, Material.AMETHYST_SHARD, "<light_purple><bold>💍 Phụ Kiện</bold></light_purple>");
        setCategoryTab(plugin, menu, 6, "SPELLBOOK", activeCategory, Material.ENCHANTED_BOOK, "<blue><bold>📖 Sách Phép</bold></blue>");
        setCategoryTab(plugin, menu, 7, "CROWN", activeCategory, Material.GOLDEN_HELMET, "<gold><bold>👑 Mũ & Vương Miện</bold></gold>");

        int start = safePage * pageSize;
        for (int i = 0; i < pageSize && (start + i) < all.size(); i++) {
            ShopItem item = all.get(start + i);
            List<String> lore = new ArrayList<>();
            String summary = shortSummary(plugin, item.itemId());
            if (summary != null && !summary.isEmpty()) {
                lore.add("<dark_aqua>" + summary + "</dark_aqua>");
                lore.add("");
            }
            if (item.buyable() && (item.vaultPrice() > 0 || item.coinsPrice() > 0)) {
                lore.add("<gray>Số lượng mỗi lần mua: <white>" + item.amount() + "x</white>");
                if (item.vaultPrice() > 0) {
                    lore.add("<gray>Giá Tiền Vault: <yellow>" + plugin.getVaultHook().format(item.vaultPrice()) + "</yellow>");
                }
                if (item.coinsPrice() > 0) {
                    lore.add("<gray>Giá Xu Lữ Khách: <gold>" + item.coinsPrice() + " Xu</gold>");
                }
            } else {
                lore.add("<dark_gray>Chỉ thu mua (không mở bán)</dark_gray>");
            }
            if (item.sellVault() > 0) {
                lore.add("<gray>Bán lại (1x): <green>" + plugin.getVaultHook().format(item.sellVault()) + "</green>");
            }
            lore.add("");
            if (item.buyable() && (item.vaultPrice() > 0 || item.coinsPrice() > 0)) {
                lore.add("<green>▸ Chuột trái: Mua</green>");
            }
            lore.add("<aqua>▸ Shift + Chuột trái: Xem chi tiết công dụng</aqua>");
            if (item.sellVault() > 0) {
                lore.add("<yellow>▸ Chuột phải: Bán 1x</yellow>");
                lore.add("<gold>▸ Shift + Chuột phải: Bán tất cả</gold>");
            }

            ItemStack icon = plugin.getOraxenHook().createGuiIcon(item.itemId(), item.iconMaterial());
            menu.setItem(SLOTS[i], MenuHolder.makeIcon(plugin, icon,
                    "<gold>" + plugin.getOraxenHook().friendlyName(item.itemId()) + "</gold>",
                    lore, false), (p, click) -> {
                if (click == ClickType.SHIFT_LEFT) {
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    openDetail(plugin, p, item, activeCategory, safePage);
                    return;
                }
                if (click == ClickType.SHIFT_RIGHT) {
                    plugin.getShopManager().sell(p, item, true);
                } else if (click == ClickType.RIGHT) {
                    plugin.getShopManager().sell(p, item, false);
                } else {
                    plugin.getShopManager().buy(p, item);
                }
                open(plugin, p, activeCategory, safePage);
            });
        }

        if (safePage > 0) {
            menu.setItem(48, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<yellow>◀ Trang Trước</yellow>", List.of(), false), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, activeCategory, safePage - 1);
            });
        }
        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));
        if (safePage < totalPages - 1) {
            menu.setItem(50, MenuHolder.makeIcon(plugin, Material.SPECTRAL_ARROW,
                    "<yellow>Trang Sau ▶</yellow>", List.of(), false), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, activeCategory, safePage + 1);
            });
        }

        player.openInventory(menu.getInventory());
    }

    public static void openDetail(EndlessTravelerPlugin plugin, Player player, ShopItem item,
                                  String returnCategory, int returnPage) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        String friendly = plugin.getOraxenHook().friendlyName(item.itemId());

        MenuHolder menu = new MenuHolder(plugin, 36,
                "<gold><bold>🔍 Chi Tiết: " + friendly + "</bold></gold>");
        menu.fillBorder(plugin, Material.YELLOW_STAINED_GLASS_PANE);

        ItemStack preview = plugin.getOraxenHook().createItem(item.itemId(), item.amount());
        if (preview == null) {
            preview = new ItemStack(item.iconMaterial(), Math.max(1, item.amount()));
        }
        menu.setItem(11, preview, null);

        List<String> detailLore = buildDetailedLore(plugin, item.itemId());
        menu.setItem(13, MenuHolder.makeIcon(plugin, Material.BOOK,
                "<aqua><bold>📖 Công Dụng & Chỉ Số Chi Tiết</bold></aqua>",
                detailLore, true), null);

        int owned = plugin.getQuestManager().countMatchingItems(player, item.itemId());
        String vaultBal = plugin.getVaultHook().isAvailable()
                ? plugin.getVaultHook().format(plugin.getVaultHook().getBalance(player))
                : "0";
        List<String> tradeLore = new ArrayList<>();
        tradeLore.add("<gray>Danh mục: <aqua>" + categoryTitle(item.category()) + "</aqua>");
        tradeLore.add("<gray>Số lượng mỗi gói mua: <white>" + item.amount() + "x</white>");
        if (item.vaultPrice() > 0) {
            tradeLore.add("<gray>Giá Mua (Vault): <yellow>" + plugin.getVaultHook().format(item.vaultPrice()) + "</yellow>");
        }
        if (item.coinsPrice() > 0) {
            tradeLore.add("<gray>Giá Mua (Xu): <gold>" + item.coinsPrice() + " Xu</gold>");
        }
        if (item.sellVault() > 0) {
            tradeLore.add("<gray>Giá Bán Lại (1x): <green>" + plugin.getVaultHook().format(item.sellVault()) + "</green>");
        }
        tradeLore.add("");
        tradeLore.add("<gray>Ví của bạn: <yellow>" + vaultBal + "</yellow> · <gold>" + profile.getCoins() + " Xu</gold>");
        tradeLore.add("<gray>Trong túi đồ hiện có: <aqua>" + owned + "x</aqua>");
        menu.setItem(15, MenuHolder.makeIcon(plugin, Material.EMERALD,
                "<green><bold>💰 Bảng Giá & Kho Của Bạn</bold></green>",
                tradeLore, true), null);

        if (item.buyable() && (item.vaultPrice() > 0 || item.coinsPrice() > 0)) {
            List<String> buyLore = new ArrayList<>();
            buyLore.add("<gray>Nhận ngay: <white>" + item.amount() + "x " + friendly + "</white>");
            if (item.vaultPrice() > 0) buyLore.add("<gray>Phí Vault: <yellow>" + plugin.getVaultHook().format(item.vaultPrice()) + "</yellow>");
            if (item.coinsPrice() > 0) buyLore.add("<gray>Phí Xu: <gold>" + item.coinsPrice() + " Xu</gold>");
            buyLore.add("");
            buyLore.add("<green>▸ Click để MUA NGAY</green>");
            menu.setItem(29, MenuHolder.makeIcon(plugin, Material.LIME_CONCRETE,
                    "<green><bold>✔ Mua Vật Phẩm</bold></green>", buyLore, true), (p, c) -> {
                plugin.getShopManager().buy(p, item);
                openDetail(plugin, p, item, returnCategory, returnPage);
            });
        }

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Cửa Hàng</yellow>", List.of(), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, returnCategory, returnPage);
        });

        if (item.sellVault() > 0) {
            menu.setItem(33, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                    "<gold><bold>🪙 Bán Lại Cho Cửa Hàng</bold></gold>",
                    List.of(
                            "<gray>Đơn giá thu mua (1x): <green>" + plugin.getVaultHook().format(item.sellVault()) + "</green>",
                            "<gray>Đang có trong túi: <aqua>" + owned + "x</aqua>",
                            "",
                            "<yellow>▸ Chuột trái: Bán 1x</yellow>",
                            "<gold>▸ Chuột phải / Shift: Bán toàn bộ</gold>"
                    ), false), (p, click) -> {
                boolean sellAll = click.isRightClick() || click.isShiftClick();
                plugin.getShopManager().sell(p, item, sellAll);
                openDetail(plugin, p, item, returnCategory, returnPage);
            });
        }

        player.openInventory(menu.getInventory());
    }

    private static List<String> buildDetailedLore(EndlessTravelerPlugin plugin, String itemId) {
        List<String> out = new ArrayList<>();
        String id = itemId.toLowerCase();

        CrownManager.CrownSpec crown = plugin.getCrownManager() != null ? plugin.getCrownManager().getSpec(id) : null;
        if (crown != null) {
            out.add("<gold><bold>✦ Vương Miện / Mũ 3D (Ô Đầu)</bold></gold>");
            if (crown.armor() > 0) out.add("  <gray>• Giáp: <green>+" + (int) crown.armor() + "</green>");
            if (crown.maxHealth() > 0) out.add("  <gray>• Máu Tối Đa: <green>+" + (int) crown.maxHealth() + " HP</green>");
            if (crown.attackDamage() > 0) out.add("  <gray>• Sát Thương Cận Chiến: <red>+" + crown.attackDamage() + "</red>");
            if (crown.moveSpeedPct() > 0) out.add("  <gray>• Tốc Độ Chạy: <aqua>+" + Math.round(crown.moveSpeedPct() * 100) + "%</aqua>");
            if (crown.knockbackResist() > 0) out.add("  <gray>• Kháng Đẩy Lùi: <yellow>+" + Math.round(crown.knockbackResist() * 100) + "%</yellow>");
            if (crown.maxMana() > 0) out.add("  <gray>• Mana Tối Đa: <aqua>+" + (int) crown.maxMana() + "</aqua>");
            if (crown.manaRegen() > 0) out.add("  <gray>• Hồi Mana: <aqua>+" + crown.manaRegen() + "/giây</aqua>");
            if (crown.spellPowerBonus() > 0) out.add("  <gray>• Sát Thương Phép: <light_purple>+" + Math.round(crown.spellPowerBonus() * 100) + "%</light_purple>");
            if (crown.xpBonus() > 0) out.add("  <gray>• Kinh Nghiệm (XP): <green>+" + Math.round(crown.xpBonus() * 100) + "%</green>");
            out.add("  <gold>• Nội tại: <white>" + crown.passiveSummary() + "</white>");
            out.add("");
            out.add("<yellow>Cách dùng: Chuột phải trên tay hoặc kéo / Shift+Click vào ô Mũ.</yellow>");
        }

        AccessoryManager.AccessorySpec acc = plugin.getAccessoryManager().getSpec(id);
        if (acc != null) {
            out.add("<light_purple><bold>✦ Phụ Kiện Curios — Ô [" + acc.slot().plainName() + "]</bold></light_purple>");
            if (acc.maxHealthBonus() > 0) out.add("  <gray>• Máu Tối Đa: <green>+" + acc.maxHealthBonus() + " HP</green>");
            if (acc.attackDamageBonus() > 0) out.add("  <gray>• Sát Thương Cận Chiến: <red>+" + acc.attackDamageBonus() + "</red>");
            if (acc.moveSpeedPercent() > 0) out.add("  <gray>• Tốc Độ Di Chuyển: <aqua>+" + Math.round(acc.moveSpeedPercent() * 100) + "%</aqua>");
            if (acc.maxManaBonus() > 0) out.add("  <gray>• Mana Tối Đa: <aqua>+" + (int) acc.maxManaBonus() + "</aqua>");
            if (acc.manaRegenBonus() > 0) out.add("  <gray>• Hồi Mana: <aqua>+" + acc.manaRegenBonus() + "/giây</aqua>");
            if (acc.spellPowerBonus() > 0) out.add("  <gray>• Sức Mạnh Phép: <light_purple>+" + Math.round(acc.spellPowerBonus() * 100) + "%</light_purple>");
            if (acc.xpBonus() > 0) out.add("  <gray>• Kinh Nghiệm (XP): <green>+" + Math.round(acc.xpBonus() * 100) + "%</green>");
            if (acc.vampiric()) out.add("  <gray>• Hút Máu: <red>Hồi 5% ST gây ra (tối đa +3.0 HP/đòn)</red>");
            if (acc.dynamicLight()) out.add("  <gray>• Phát Sáng Động: <yellow>Tự thắp sáng quanh người trong hang tối</yellow>");
            if (acc.chronicleRelic()) out.add("  <gray>• Thánh Vật Biên Niên: <gold>Chặn đòn chí tử (90s hồi)</gold>");
            out.add("");
            out.add("<yellow>Cách dùng: Chuột phải ngoài rương để đeo nhanh hoặc mở /et acc.</yellow>");
        }

        if (plugin.getSpellManager().isSpellbook(id)) {
            String reqChId = CombatManager.getRequiredChapterForItem(id);
            Chapter reqCh = reqChId != null ? plugin.getQuestManager().getChapter(reqChId) : null;
            out.add("<blue><bold>✦ Sách Phép Cổ Xưa (3 Bí Thuật)</bold></blue>");
            if (reqCh != null) {
                out.add("  <gray>• Yêu cầu mở khóa: <yellow>" + reqCh.title() + "</yellow>");
            }
            out.addAll(plugin.getSpellManager().getSpellbookSummaries(id));
            out.add("");
            out.add("<yellow>Cách dùng: Chuột phải để thi triển, Shift + Chuột phải để đổi chiêu.</yellow>");
            out.add("<gray>Có thể cường hóa tới +10 tại Lò Rèn (/et forge).</gray>");
        }

        switch (id) {
            case "et_handbook" -> {
                out.add("<gold><bold>✦ Sổ Tay Vô Tận Lữ Khách</bold></gold>");
                out.add("<gray>Menu trung tâm quản lý Nhiệm vụ, Thành tựu, Phụ kiện,");
                out.add("<gray>Lò Rèn, Nồi Nấu, Pet, Ba Lô, Waystones & Cửa Hàng (/et).");
                out.add("<aqua>✦ Soulbound: Không rơi khi chết.</aqua>");
            }
            case "et_boss_map" -> {
                out.add("<gold><bold>✦ Bản Đồ Du Hành Thủ Lĩnh</bold></gold>");
                out.add("<gray>• Ngoài công trình: Chuột phải để định vị Boss cốt truyện kế tiếp.");
                out.add("<gray>• Shift + Chuột phải: Chuyển mục tiêu giữa các Boss đã mở khóa.");
                out.add("<gray>• Trong công trình: Chuột phải để dâng Lễ Vật + Mana triệu hồi Boss!");
            }
            case "et_mana_elixir" -> {
                out.add("<aqua><bold>✦ Linh Dịch Mana</bold></aqua>");
                out.add("<gray>Chuột phải uống ngay để hồi <aqua>+60 Mana</aqua> tức thì trong giao tranh.");
            }
            case "et_backpack" -> {
                out.add("<gold><bold>✦ Ba Lô Vô Tận Lữ Khách</bold></gold>");
                out.add("<gray>• Ba Lô mặc định của mỗi người chơi có sẵn <yellow>9 ô (1 hàng)</yellow>.");
                out.add("<gray>• Chuột phải vật phẩm này để <green>mở rộng +9 ô</green> tới tối đa <gold>54 ô (6 hàng)</gold>.");
                out.add("<gray>• Khi đã đạt 54 ô: chuột phải để mở trực tiếp Ba Lô.");
                out.add("<aqua>✦ Dữ liệu lưu SQLite & không mất đồ khi chết.</aqua>");
            }
            case "et_waystone_scroll" -> {
                out.add("<aqua><bold>✦ Cuộn Đá Dịch Chuyển (Waystones)</bold></aqua>");
                out.add("<gray>• Waystones mặc định lưu được <yellow>2 tọa độ</yellow>.");
                out.add("<gray>• Chuột phải cuộn giấy để <green>mở rộng +2 ô</green> tới tối đa <aqua>12 điểm</aqua>.");
                out.add("<gray>• Dịch chuyển tiêu tốn <aqua>20 Mana</aqua> (Hồi 15 giây).");
            }
            case "et_orb_rebirth" -> {
                out.add("<light_purple><bold>✦ Ngọc Luân Hồi Tộc & Hệ</bold></light_purple>");
                out.add("<gray>Chuột phải mở bảng đổi <aqua>Chủng Tộc (Origins)</aqua> hoặc quay ngẫu nhiên <gold>Hệ Ngũ Hành</gold>.");
                out.add("<gold>✦ Nhân Loại (Human): Viên đầu tiên thức tỉnh ngẫu nhiên Hệ 2; từ viên 2 chọn quay ngẫu nhiên Hệ 1, Hệ 2 hoặc cả 2!</gold>");
            }
            case "et_abyss_chest" -> {
                out.add("<dark_aqua><bold>✦ Rương Kho Báu Vực Sâu</bold></dark_aqua>");
                out.add("<gray>Chuột phải để mở kho báu (yêu cầu ≥ 2 ô trống):");
                out.add("  <yellow>• 2–5 Xu Lữ Khách</yellow>");
                out.add("  <light_purple>• 1–2x Đá Tinh Luyện / Linh Dịch / Cá Ánh Sao / Bản Đồ Thủ Lĩnh</light_purple>");
                out.add("  <green>• 25% cơ hội rơi thẳng 1 Phụ Kiện Curios hiếm!</green>");
            }
            case "experience_bottle" -> {
                out.add("<green><bold>✦ Chai Kinh Nghiệm</bold></green>");
                out.add("<gray>Ném để nhận XP nhanh phục vụ sửa đồ Mending và nhiệm vụ Cấp Độ.");
            }
            case "et_herb_vital" -> {
                out.add("<green><bold>✦ Thảo Dược Sinh Mệnh</bold></green>");
                out.add("<gray>Dược liệu nền tảng để nấu Canh Thảo Dược và Yến Tiệc tại /et cook.");
            }
            case "et_stew_traveler" -> {
                out.add("<gold><bold>✦ Món Hầm Lữ Khách</bold></gold>");
                out.add("<green>• Hồi phục I (5 phút) + Bảo Hòa no lâu (20s).</green>");
            }
            case "et_honey_cake" -> {
                out.add("<yellow><bold>✦ Bánh Mật Ngọt</bold></yellow>");
                out.add("<yellow>• Tốc Độ I (6 phút) + Hồi phục I (2 phút).</yellow>");
                out.add("<aqua>• Dùng để nâng cấp Bạn Đồng Hành (/et pet) lên Lv.5!</aqua>");
            }
            case "et_dish_herb_soup" -> {
                out.add("<green><bold>✦ Canh Thảo Dược Sinh Mệnh</bold></green>");
                out.add("<green>• Hồi phục II (8 phút) + +3.0 hồi Mana/giây (8 phút).</green>");
            }
            case "et_dish_star_feast" -> {
                out.add("<aqua><bold>✦ Yến Tiệc Cá Ánh Sao</bold></aqua>");
                out.add("<aqua>• Tốc Độ II + Hấp Thụ II + Nhìn Đêm + +5.0 hồi Mana/s (10 phút).</aqua>");
            }
            case "et_dish_dragon_steak" -> {
                out.add("<red><bold>✦ Bít Tết Long Hỏa</bold></red>");
                out.add("<red>• Sức Mạnh II + Kháng Lửa + Tăng Máu (+4 HP) trong 10 phút.</red>");
            }
            case "et_star_fish" -> {
                out.add("<aqua><bold>✦ Cá Ánh Sao</bold></aqua>");
                out.add("<gray>Nguyên liệu nấu Yến Tiệc Cá Ánh Sao (/et cook) hoặc bán lấy Vault.");
            }
            case "et_twilight_carp" -> {
                out.add("<light_purple><bold>✦ Cá Chép Mộ Quang</bold></light_purple>");
                out.add("<gray>Cá sử thi câu vào ban đêm / rừng sâu. Dùng nấu Yến Tiệc hoặc bán giá cao.</gray>");
            }
            default -> {}
        }

        // Check cooking recipes using this item
        List<String> usedInDishes = new ArrayList<>();
        for (SurvivalManager.CookRecipe r : plugin.getSurvivalManager().getRecipes()) {
            for (SurvivalManager.IngredientReq req : r.ingredients()) {
                if (req.itemId().equalsIgnoreCase(itemId)) {
                    usedInDishes.add(r.displayName());
                    break;
                }
            }
        }
        if (!usedInDishes.isEmpty()) {
            if (!out.isEmpty()) out.add("");
            out.add("<green>🍲 Dùng để nấu tại /et cook:</green>");
            for (String dish : usedInDishes) {
                out.add("  <gray>• " + dish);
            }
        }

        // Check Boss Rituals using this item
        List<String> usedInRituals = new ArrayList<>();
        for (DungeonBossManager.RitualSpec rs : DungeonBossManager.getAllRitualSpecs()) {
            boolean match1 = rs.offering1() != null && rs.offering1().name().equalsIgnoreCase(itemId);
            boolean match2 = rs.offering2() != null && rs.offering2().name().equalsIgnoreCase(itemId);
            if (match1 || match2) {
                BossVisualSpec bSpec = plugin.getBossVisualManager().getByBossId(rs.bossId());
                String bossName = bSpec != null ? bSpec.displayName() : rs.bossId();
                int reqAmt = match1 ? rs.amount1() : rs.amount2();
                usedInRituals.add("<white>" + reqAmt + "x</white> → " + bossName);
            }
        }
        if (!usedInRituals.isEmpty()) {
            if (!out.isEmpty()) out.add("");
            out.add("<gold>🗺 Lễ vật Nghi Thức thức tỉnh Boss:</gold>");
            for (String line : usedInRituals) {
                out.add("  <gray>• " + line);
            }
        }

        if (out.isEmpty()) {
            out.add("<yellow>✦ Nguyên Liệu & Khoáng Sản Cơ Bản</yellow>");
            out.add("<gray>Dùng để chế tạo trang bị, công cụ, rèn giáp,");
            out.add("<gray>nâng cấp công trình hoặc bán lại đổi Tiền Vault.");
        }

        return out;
    }

    private static String shortSummary(EndlessTravelerPlugin plugin, String itemId) {
        String id = itemId.toLowerCase();
        CrownManager.CrownSpec crown = plugin.getCrownManager() != null ? plugin.getCrownManager().getSpec(id) : null;
        if (crown != null) {
            return "+" + (int) crown.armor() + " Giáp"
                    + (crown.maxHealth() > 0 ? " · +" + (int) crown.maxHealth() + " HP" : "")
                    + (crown.maxMana() > 0 ? " · +" + (int) crown.maxMana() + " Mana" : "")
                    + " · " + crown.passiveSummary();
        }
        AccessoryManager.AccessorySpec acc = plugin.getAccessoryManager().getSpec(id);
        if (acc != null) {
            return "Phụ Kiện [" + acc.slot().plainName() + "] · Xem Shift+Chuột trái";
        }
        if (plugin.getSpellManager().isSpellbook(id)) {
            return "Sách Phép 3 chiêu · Shift+Chuột trái xem chi tiết";
        }
        return switch (id) {
            case "et_backpack" -> "Mở rộng Ba Lô +9 ô (tối đa 54 ô)";
            case "et_waystone_scroll" -> "Mở rộng Waystones +2 ô (tối đa 12 ô)";
            case "et_orb_rebirth" -> "Đổi Chủng Tộc / Hệ (Human mở Song Hệ)";
            case "et_abyss_chest" -> "Mở kho báu Xu, Đá Tinh Luyện & 25% Phụ Kiện";
            case "et_boss_map" -> "Định vị & triệu hồi 18 Boss tại công trình";
            case "et_mana_elixir" -> "Hồi nhanh +60 Mana khi chiến đấu";
            default -> "Shift + Chuột trái để xem công dụng chi tiết";
        };
    }

    private static void setCategoryTab(EndlessTravelerPlugin plugin, MenuHolder menu, int slot,
                                       String targetCategory, String activeCategory,
                                       Material mat, String title) {
        boolean active = targetCategory.equalsIgnoreCase(activeCategory);
        menu.setItem(slot, MenuHolder.makeIcon(plugin, mat, title,
                List.of(active ? "<green>✔ Đang hiển thị mục này" : "<yellow>▸ Click để lọc danh mục"),
                active), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
            open(plugin, p, targetCategory, 0);
        });
    }

    private static String categoryTitle(String category) {
        return switch (category.toUpperCase()) {
            case "UTILITY" -> "Tiện Ích";
            case "FOOD" -> "Ẩm Thực & Cá";
            case "MATERIAL" -> "Khoáng Sản & Lễ Vật";
            case "ACCESSORY" -> "Phụ Kiện";
            case "SPELLBOOK" -> "Sách Phép";
            case "CROWN" -> "Mũ & Vương Miện";
            default -> "Tất Cả";
        };
    }
}
