package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.FishingManager;

import java.util.*;

public class FishCodexGui {
    private static final List<String> CATEGORIES = List.of("ALL", "RIVER", "OCEAN", "SWAMP", "CAVE", "NETHER", "END", "SPECIAL");
    private static final List<String> RARITY_FILTERS = List.of("ALL", "COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY");

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        open(plugin, player, "ALL", "ALL");
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, String category, String rarityFilter) {
        FishingManager fm = plugin.getFishingManager();
        Map<String, FishingManager.CodexEntry> codex = fm.getCodex(player.getUniqueId());
        FishingManager.PlayerFishingStats stats = fm.getStats(player.getUniqueId());
        int totalSpecies = fm.getAllFish().size();
        int discovered = codex.size();

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<aqua><bold>🐟 Fish Codex</bold></aqua> <dark_gray>(" + discovered + "/" + totalSpecies + ")</dark_gray>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        // Top row: Category tabs (slots 1..8 -> wait: slot 0..8, let's place 8 tabs on slots 0..7 and Rarity filter on slot 8)
        for (int i = 0; i < CATEGORIES.size() && i < 8; i++) {
            String cat = CATEGORIES.get(i);
            boolean active = cat.equalsIgnoreCase(category);
            Material mat = switch (cat) {
                case "RIVER" -> Material.WATER_BUCKET;
                case "OCEAN" -> Material.HEART_OF_THE_SEA;
                case "SWAMP" -> Material.LILY_PAD;
                case "CAVE" -> Material.DEEPSLATE;
                case "NETHER" -> Material.MAGMA_CREAM;
                case "END" -> Material.CHORUS_FRUIT;
                case "SPECIAL" -> Material.NETHER_STAR;
                default -> Material.COMPASS;
            };
            menu.setItem(i, MenuHolder.makeIcon(plugin, mat,
                    (active ? "<gold><bold>▸ " : "<gray>") + FishingManager.formatCategoryName(cat) + (active ? "</bold></gold>" : "</gray>"),
                    List.of("<gray>Lọc danh sách cá theo vùng nước.", active ? "<green>✔ Đang chọn</green>" : "<yellow>▸ Click để xem"),
                    active), (p, c) -> {
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                open(plugin, p, cat, rarityFilter);
            });
        }

        // Slot 8: Rarity Filter cycle
        int rIdx = Math.max(0, RARITY_FILTERS.indexOf(rarityFilter.toUpperCase(Locale.ROOT)));
        String nextRarity = RARITY_FILTERS.get((rIdx + 1) % RARITY_FILTERS.size());
        FishingManager.RaritySpec activeRSpec = fm.getRarity(rarityFilter);
        String rLabel = "ALL".equalsIgnoreCase(rarityFilter) ? "<white>Tất Cả Độ Hiếm</white>"
                : (activeRSpec != null ? activeRSpec.displayName() : rarityFilter);
        menu.setItem(8, MenuHolder.makeIcon(plugin, Material.HOPPER,
                "<yellow><bold>⚑ Bộ Lọc Độ Hiếm</bold></yellow>",
                List.of(
                        "<gray>Hiện tại: " + rLabel,
                        "",
                        "<yellow>▸ Click để đổi độ hiếm"
                ), !"ALL".equalsIgnoreCase(rarityFilter)), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
            open(plugin, p, category, nextRarity);
        });

        // Inner slots (rows 1..4 -> 28 slots: 10..16, 19..25, 28..34, 37..43)
        int[] innerSlots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        List<FishingManager.FishSpec> filtered = new ArrayList<>();
        for (FishingManager.FishSpec f : fm.getAllFish().values()) {
            if (!"ALL".equalsIgnoreCase(category) && !f.category().equalsIgnoreCase(category)) continue;
            if (!"ALL".equalsIgnoreCase(rarityFilter) && !f.rarity().equalsIgnoreCase(rarityFilter)) continue;
            filtered.add(f);
        }

        for (int i = 0; i < filtered.size() && i < innerSlots.length; i++) {
            FishingManager.FishSpec fish = filtered.get(i);
            FishingManager.CodexEntry entry = codex.get(fish.id());
            FishingManager.RaritySpec rSpec = fm.getRarity(fish.rarity());
            String rDisp = rSpec != null ? rSpec.displayName() : fish.rarity();
            boolean caught = entry != null;

            if (caught) {
                FishingManager.FishQualitySpec bestQ = fm.getAllQualities().get(entry.bestQuality());
                String qDisp = bestQ != null ? bestQ.displayName() : entry.bestQuality();
                List<String> lore = new ArrayList<>();
                lore.add("<gray>" + fish.description() + "</gray>");
                lore.add("");
                lore.add("<gray>• Độ hiếm: " + rDisp);
                lore.add("<gray>• Vùng nước: <aqua>" + FishingManager.formatCategoryName(fish.category()) + "</aqua>");
                lore.add("<gray>• Thời điểm: <yellow>" + formatTimeCond(fish) + "</yellow>");
                lore.add("<gray>• Kích thước chuẩn: <white>" + fish.minWeight() + " – " + fish.maxWeight() + " kg</white>");
                lore.add("");
                lore.add("<gold>✦ Thành Tích Của Bạn:</gold>");
                lore.add("<green>• Đã câu: <white>" + entry.totalCaught() + " lần</white></green>");
                lore.add(String.format(Locale.US, "<yellow>• Kỷ lục nặng nhất: <white>%.2f kg</white></yellow>", entry.largestWeight()));
                lore.add("<aqua>• Phẩm chất cao nhất: " + qDisp);

                ItemStack icon = plugin.getOraxenHook().createGuiIcon(fish.itemId(), Material.COD);
                menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, icon,
                        (rSpec != null ? rSpec.color() : "<white>") + "<bold>" + fish.displayName() + "</bold>",
                        lore, "LEGENDARY".equals(fish.rarity()) || "EPIC".equals(fish.rarity())), null);
            } else {
                List<String> lore = new ArrayList<>();
                lore.add("<dark_gray>Chưa phát hiện loài cá này.</dark_gray>");
                lore.add("");
                lore.add("<gray>• Độ hiếm: " + rDisp);
                lore.add("<gray>• Vùng nước: <aqua>" + FishingManager.formatCategoryName(fish.category()) + "</aqua>");
                lore.add("<gray>• Gợi ý thời điểm: <yellow>" + formatTimeCond(fish) + "</yellow>");
                if (fish.maxY() < 60) {
                    lore.add("<gray>• Gợi ý độ sâu: <white>Y ≤ " + fish.maxY() + "</white>");
                }
                if ("LAVA_OR_WATER".equals(fish.fishingType()) || "LAVA".equals(fish.fishingType())) {
                    lore.add("<red>• Gợi ý: Cần Cần Câu Chịu Nhiệt tại Nether!</red>");
                }
                menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, Material.GRAY_DYE,
                        "<dark_gray><bold>???</bold></dark_gray>", lore, false), null);
            }
        }

        // Bottom bar: Stats (46), Rod Upgrade (48), Back (49), Sell All Fish (50), Baits Info (52)
        String largestName = stats.largestSpecies.isEmpty() ? "Chưa có"
                : (fm.getFish(stats.largestSpecies) != null ? fm.getFish(stats.largestSpecies).displayName() : stats.largestSpecies);
        menu.setItem(46, MenuHolder.makeIcon(plugin, Material.PAPER,
                "<gold><bold>📊 Thống Kê Câu Cá</bold></gold>",
                List.of(
                        "<gray>• Loài đã khám phá: <aqua>" + discovered + "/" + totalSpecies + "</aqua>",
                        "<gray>• Tổng cá custom đã câu: <green>" + stats.totalCaught + "</green>",
                        "<gray>• Chuỗi combo cao nhất: <gold>×" + stats.bestStreak + "</gold>",
                        String.format(Locale.US, "<gray>• Cá lớn nhất: <yellow>%.2f kg</yellow> <white>(%s)</white>", stats.largestWeight, largestName),
                        "<gray>• Cá Huyền Thoại đã bắt: <gold>" + stats.legendaryCaught + "</gold>",
                        String.format(Locale.US, "<gray>• Tổng tiền bán cá: <green>%.0f Vault</green>", stats.totalSoldVault)
                ), true), null);

        menu.setItem(47, MenuHolder.makeIcon(plugin, Material.KNOWLEDGE_BOOK,
                "<yellow><bold>📖 Hướng Dẫn Câu Cá RPG</bold></yellow>",
                List.of(
                        "<gold>1. Cần Câu RPG (6 bậc):</gold> <gray>Chế tạo Cần Lữ Khách/Thợ Săn hoặc mua ở <yellow>/et shop</yellow>.</gray>",
                        "   <gray>Cần <gold>Tinh Tú</gold> & <light_purple>Hư Không</light_purple> câu được cả trong <red>Dung Nham Nether</red>!</gray>",
                        "<gold>2. Mồi Câu:</gold> <gray>Đặt ở <yellow>Tay Phụ</yellow> hoặc túi đồ — tự tiêu hao 1 mồi mỗi lần câu trúng.</gray>",
                        "<gold>3. Điều Kiện Vùng Nước:</gold>",
                        "   <white>• Sông/Biển/Đầm Lầy:</white> <gray>Câu đúng quần xã tương ứng.</gray>",
                        "   <white>• Hang Động:</white> <gray>Câu ở hồ nước dưới độ cao <aqua>Y ≤ 54</aqua>.</gray>",
                        "   <white>• Ban Đêm & Trời Mưa:</white> <gray>Cá Nguyệt Ảnh, Cá Chép Mộ Quang (×1.5), Sao Biển Ngân Hà.</gray>",
                        "<gold>4. Chuỗi Combo:</gold> <gray>Câu liên tiếp trong 90s đạt <yellow>×3 (+10%)</yellow>, <yellow>×5 (+20%)</yellow>, <yellow>×8 (+30%)</yellow>.</gray>",
                        "<gold>5. Công Dụng Cá:</gold> <gray>Bán theo <yellow>kg × Phẩm chất</yellow> tại ô bên cạnh hoặc mang lên <green>Thớt / Nồi Nấu</green>!</gray>"
                ), false), null);

        menu.setItem(48, MenuHolder.makeIcon(plugin, Material.FISHING_ROD,
                "<aqua><bold>🎣 Nâng Cấp Cần Câu</bold></aqua>",
                List.of(
                        "<gray>Cầm Cần Câu RPG trên tay chính để nâng cấp",
                        "<gray>4 nhánh: <gold>Tài Lộc</gold> · <aqua>Tinh Xảo</aqua> · <green>Nhanh Nhạy</green> · <light_purple>Chuyên Biệt</light_purple>.",
                        "",
                        "<yellow>▸ Click để mở bàn nâng cấp cần câu"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            openRodUpgrade(plugin, p);
        });

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        menu.setItem(50, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>💰 Bán Toàn Bộ Cá Trong Túi</bold></gold>",
                List.of(
                        "<gray>Thu mua mọi loài cá custom theo <yellow>Cân Nặng × Phẩm Chất</yellow>.",
                        "<gray>Cá nặng & phẩm chất cao bán được giá cao hơn rất nhiều!",
                        "",
                        "<yellow>▸ Click để bán ngay"
                ), false), (p, c) -> {
            fm.sellAllCaughtFish(p);
            open(plugin, p, category, rarityFilter);
        });

        menu.setItem(51, MenuHolder.makeIcon(plugin, Material.ITEM_FRAME,
                "<gold><bold>🏆 Giá Trưng Bày Cá (Trophy)</bold></gold>",
                List.of(
                        "<gray>Xem bộ sưu tập giá cá đặt sàn & treo tường của bạn.",
                        "<aqua>▸ Giữ nguyên cân nặng, phẩm chất & nhãn Kỷ Lục cá đã câu!</aqua>",
                        "",
                        "<yellow>▸ Click để mở (/et fish trophy)"
                ), false), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.15f);
            FishTrophyGui.open(plugin, p);
        });

        menu.setItem(52, MenuHolder.makeIcon(plugin, Material.TROPICAL_FISH,
                "<light_purple><bold>🪱 Thông Tin Mồi Câu</bold></light_purple>",
                List.of(
                        "<gray>Giữ Mồi ở <yellow>Tay Phụ</yellow> hoặc trong túi đồ:",
                        "<white>• Mồi Cám Phổ Thông:</white> +tỉ lệ Common/Uncommon",
                        "<green>• Mồi Giun Sông Suối:</green> ×1.6 cá Sông, ×1.35 Đầm Lầy",
                        "<aqua>• Mồi Tép Biển Sâu:</aqua> ×1.65 cá Đại Dương",
                        "<light_purple>• Mồi Đom Đóm Mộ Quang:</light_purple> ×1.55 cá Đêm & Đặc Biệt",
                        "<gold>• Mồi Tinh Tú Ma Thuật:</gold> tăng trọng số Rare/Epic/Legendary",
                        "<dark_gray>Mua mồi tại /et shop (mục Ẩm Thực & Hải Sản)</dark_gray>"
                ), false), null);

        player.openInventory(menu.getInventory());
    }

    public static void openRodUpgrade(EndlessTravelerPlugin plugin, Player player) {
        FishingManager fm = plugin.getFishingManager();
        MenuHolder menu = new MenuHolder(plugin, 36, "<aqua><bold>🎣 Nâng Cấp Cần Câu RPG</bold></aqua>");
        menu.fillBorder(plugin, Material.BLUE_STAINED_GLASS_PANE);

        ItemStack held = player.getInventory().getItemInMainHand();
        FishingManager.EffectiveRodStats eff = fm.resolveRodStats(held);

        if (eff == null) {
            menu.setItem(13, MenuHolder.makeIcon(plugin, Material.BARRIER,
                    "<red><bold>Chưa Cầm Cần Câu RPG!</bold></red>",
                    List.of(
                            "<gray>Hãy cầm 1 trong 6 Cần Câu EndlessTraveler",
                            "<gray>trên <yellow>tay chính</yellow> rồi mở lại giao diện này.",
                            "<gray>(Mua hoặc chế tạo Cần Câu Lữ Khách để bắt đầu)"
                    ), false), null);
        } else {
            fm.applyRodLore(held, eff.base().id());
            menu.setItem(4, held.clone(), null);

            int nextLvl = eff.upgradeLevel() + 1;
            double nextCost = fm.getUpgradeVaultCost(nextLvl);
            boolean maxed = eff.upgradeLevel() >= eff.base().maxUpgradeLevel();

            int[] branchSlots = {11, 12, 14, 15};
            Material[] branchMats = {Material.GOLD_BLOCK, Material.DIAMOND, Material.SUGAR, Material.HEART_OF_THE_SEA};
            List<FishingManager.RodBranchSpec> branches = new ArrayList<>(fm.getAllBranches().values());

            for (int i = 0; i < branches.size() && i < branchSlots.length; i++) {
                FishingManager.RodBranchSpec b = branches.get(i);
                boolean lockedOther = !eff.branch().isEmpty() && !eff.branch().equalsIgnoreCase(b.id());
                boolean isSelected = eff.branch().equalsIgnoreCase(b.id());

                List<String> lore = new ArrayList<>();
                lore.add("<gray>" + b.description() + "</gray>");
                lore.add("");
                if (maxed && isSelected) {
                    lore.add("<gold>★ Đã đạt cấp tối đa (" + eff.upgradeLevel() + "/" + eff.base().maxUpgradeLevel() + ")!</gold>");
                } else if (lockedOther) {
                    lore.add("<red>Cần đã chọn nhánh khác.</red>");
                    lore.add("<gray>Dùng nút Reset bên dưới để đổi nhánh.</gray>");
                } else {
                    lore.add("<gray>Cấp kế tiếp: <yellow>+" + nextLvl + "/" + eff.base().maxUpgradeLevel() + "</yellow>");
                    lore.add(String.format(Locale.US, "<gray>Chi phí: <gold>%.0f Vault</gold>", nextCost));
                    if (nextLvl >= fm.getUpgradeRareFishFromLevel()) {
                        lore.add("<aqua>+ 1x Cá Hiếm/Sử Thi trong túi đồ</aqua>");
                    }
                    lore.add("");
                    lore.add("<yellow>▸ Click để nâng cấp nhánh này!</yellow>");
                }

                menu.setItem(branchSlots[i], MenuHolder.makeIcon(plugin, branchMats[i], b.displayName(), lore, isSelected),
                        (p, c) -> {
                            fm.upgradeHeldRod(p, b.id());
                            openRodUpgrade(plugin, p);
                        });
            }

            menu.setItem(22, MenuHolder.makeIcon(plugin, Material.GRINDSTONE,
                    "<red><bold>♻ Reset Nhánh Nâng Cấp</bold></red>",
                    List.of(
                            "<gray>Đưa cần câu về +0 để chọn nhánh khác.",
                            String.format(Locale.US, "<gray>Phí reset: <gold>%.0f Vault</gold>", fm.getUpgradeResetVault()),
                            "",
                            "<yellow>▸ Click để Reset nhánh"
                    ), false), (p, c) -> {
                fm.resetHeldRodBranch(p);
                openRodUpgrade(plugin, p);
            });
        }

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Fish Codex</yellow>", List.of(), false),
                (p, c) -> open(plugin, p));

        player.openInventory(menu.getInventory());
    }

    private static String formatTimeCond(FishingManager.FishSpec fish) {
        if ("NIGHT".equalsIgnoreCase(fish.time())) return "Ban Đêm";
        if ("DAY".equalsIgnoreCase(fish.time())) return "Ban Ngày";
        if (fish.nightMultiplier() > 1.0) return "Mọi lúc (Ban Đêm ×" + fish.nightMultiplier() + ")";
        if (fish.rainMultiplier() > 1.0) return "Mọi lúc (Trời Mưa ×" + fish.rainMultiplier() + ")";
        return "Mọi lúc";
    }
}
