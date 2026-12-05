package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.CookingManager;
import vn.endlesstraveler.manager.CookingManager.*;

import java.util.*;

/**
 * Sổ Tay Nấu Ăn (Cookbook) — mở khóa dần theo Cooking Level.
 * Toàn bộ thao tác chế biến thực hiện trực tiếp tại Trạm Nấu đặt trong thế giới (Nồi Nấu / Vỉ Nướng / Thớt Sơ Chế).
 */
public class CookingGui {
    private static final List<String> TABS = List.of("ALL", "COOKING_POT", "GRILL", "CUTTING_BOARD", "HIDDEN");

    public static void open(EndlessTravelerPlugin plugin, Player player) {
        open(plugin, player, "ALL");
    }

    public static void open(EndlessTravelerPlugin plugin, Player player, String tab) {
        CookingManager cm = plugin.getCookingManager();
        PlayerCookingStats stats = cm.getStats(player.getUniqueId());
        int needXp = cm.getXpForNextLevel(stats.cookingLevel);

        MenuHolder menu = new MenuHolder(plugin, 54,
                "<green><bold>📖 Sổ Tay Nấu Ăn</bold></green> <dark_gray>(Lv." + stats.cookingLevel + ")</dark_gray>");
        menu.fillBorder(plugin, Material.LIME_STAINED_GLASS_PANE);

        // Top tabs: slots 1, 2, 3, 4, 5
        int[] tabSlots = {1, 2, 3, 4, 5};
        Material[] tabMats = {Material.BOOK, Material.CAULDRON, Material.CAMPFIRE, Material.OAK_PRESSURE_PLATE, Material.NETHER_STAR};
        String[] tabNames = {"Tất Cả Công Thức", "Nồi Nấu (Súp/Hầm)", "Vỉ Nướng (Nướng/Chiên)", "Thớt Sơ Chế", "Công Thức Bí Mật"};
        for (int i = 0; i < TABS.size(); i++) {
            String t = TABS.get(i);
            boolean active = t.equalsIgnoreCase(tab);
            menu.setItem(tabSlots[i], MenuHolder.makeIcon(plugin, tabMats[i],
                    (active ? "<gold><bold>▸ " : "<gray>") + tabNames[i] + (active ? "</bold></gold>" : "</gray>"),
                    List.of(active ? "<green>✔ Đang xem</green>" : "<yellow>▸ Click để lọc"), active),
                    (p, c) -> {
                        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
                        open(plugin, p, t);
                    });
        }

        // Slot 7: Cooking Level & Active Buffs card
        List<String> statLore = new ArrayList<>();
        statLore.add("<gray>• Cấp Đầu Bếp: <gold>Lv." + stats.cookingLevel + " / " + cm.getMaxCookingLevel() + "</gold>");
        if (stats.cookingLevel < cm.getMaxCookingLevel()) {
            statLore.add("<gray>• Kinh nghiệm: <aqua>" + stats.cookingXp + " / " + needXp + " XP</aqua>");
        } else {
            statLore.add("<gold>★ Đã đạt cấp Đầu Bếp tối đa!</gold>");
        }
        statLore.add("<gray>• Tổng món đã nấu: <green>" + stats.totalCooked + "</green>");
        statLore.add("<gray>• Tuyệt Phẩm (Legendary): <gold>" + stats.legendaryDishes + "</gold>");
        statLore.add("<gray>• Bí Mật Đã Khám Phá: <light_purple>" + cm.getDiscoveredHiddenRecipeIds(player.getUniqueId()).size()
                + " / " + cm.getAllHiddenRules().size() + "</light_purple>");
        statLore.add("");
        statLore.add("<yellow>✦ Buff Ẩm Thực Đang Kích Hoạt:</yellow>");
        long now = System.currentTimeMillis();
        int activeCount = 0;
        for (ActiveFoodBuff ab : cm.getActiveBuffs(player.getUniqueId()).values()) {
            if (ab.expiresAt() <= now) continue;
            FoodBuffSpec spec = cm.getBuff(ab.buffId());
            if (spec == null) continue;
            int remSec = (int) Math.max(1L, (ab.expiresAt() - now) / 1000L);
            statLore.add("  <green>• [" + CookingManager.formatBuffGroup(ab.group()) + "] <white>"
                    + spec.displayName() + "</white> <gray>(" + CookingManager.formatDuration(remSec) + ")</gray>");
            activeCount++;
        }
        if (activeCount == 0) {
            statLore.add("  <dark_gray>Chưa có buff món ăn nào đang chạy.</dark_gray>");
        }
        menu.setItem(7, MenuHolder.makeIcon(plugin, Material.EXPERIENCE_BOTTLE,
                "<gold><bold>👨‍🍳 Hồ Sơ Đầu Bếp</bold></gold>", statLore, true), null);

        // Slot 8: Station How-To Guide
        menu.setItem(8, MenuHolder.makeIcon(plugin, Material.KNOWLEDGE_BOOK,
                "<aqua><bold>🔥 Hướng Dẫn Trạm Nấu Thế Giới</bold></aqua>",
                List.of(
                        "<gold>1. Thớt Sơ Chế:</gold> <gray>Đặt xuống → thả cá/rau → dùng <yellow>Dao Bếp</yellow> cắt.</gray>",
                        "<gold>2. Nồi Nấu:</gold> <gray>Đặt trên nguồn nhiệt → đổ Nước → thả nguyên liệu đúng thứ tự",
                        "   <gray>→ tay không đun → khuấy bằng <yellow>Muôi Bếp</yellow> → múc bằng <yellow>Bát Gỗ</yellow>.</gray>",
                        "<gold>3. Vỉ Nướng:</gold> <gray>Đặt trên nguồn nhiệt → thả nguyên liệu → tay không nướng",
                        "   <gray>→ lật bằng <yellow>Muôi Bếp</yellow> → tay không lấy món khi chín tới.</gray>",
                        "",
                        "<yellow>Mức Lửa:</yellow> <gray>Đuốc/Đèn = Nhỏ · Lửa Trại = Vừa · Magma/Lửa Linh Hồn = Cao</gray>",
                        "<dark_gray>Chế tạo trạm tại Bàn Chế Tạo hoặc mua tại /et shop!</dark_gray>"
                ), false), null);

        // Recipes list inside 28 inner slots
        int[] innerSlots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        List<CookingRecipe> list = new ArrayList<>();
        for (CookingRecipe r : cm.getAllRecipes()) {
            boolean isHidden = cm.isHiddenRecipe(r.id());
            if ("HIDDEN".equalsIgnoreCase(tab)) {
                if (!isHidden) continue;
            } else if (!"ALL".equalsIgnoreCase(tab)) {
                if (!r.station().name().equalsIgnoreCase(tab)) continue;
            }
            list.add(r);
        }
        list.sort(Comparator.comparing((CookingRecipe r) -> cm.isHiddenRecipe(r.id()))
                .thenComparingInt(CookingRecipe::requiredLevel)
                .thenComparing(CookingRecipe::id));

        for (int i = 0; i < list.size() && i < innerSlots.length; i++) {
            CookingRecipe r = list.get(i);
            boolean isHidden = cm.isHiddenRecipe(r.id());
            boolean unlocked = cm.isRecipeUnlockedForPlayer(player.getUniqueId(), r);
            if (unlocked) {
                List<String> lore = new ArrayList<>();
                if (isHidden) {
                    lore.add("<light_purple><bold>✦ CÔNG THỨC BÍ MẬT ĐÃ KHÁM PHÁ</bold></light_purple>");
                }
                lore.add("<gray>• Trạm: <gold>" + r.station().displayName() + "</gold> <dark_gray>·</dark_gray> <gray>Yêu cầu: <yellow>Lv." + r.requiredLevel() + "</yellow>");
                if (r.station() != StationType.CUTTING_BOARD) {
                    lore.add("<gray>• Nhiệt chuẩn: " + r.heat().displayName()
                            + (r.needsWater() ? " <dark_gray>·</dark_gray> <aqua>💧 Cần nước</aqua>" : ""));
                    lore.add("<gray>• Thời gian: <white>" + r.minTime() + "–" + r.maxTime() + "s</white> <green>(Lý tưởng: " + r.idealTime() + "s)</green>");
                    lore.add("<gray>• Thao tác: <aqua>" + (r.station() == StationType.COOKING_POT ? "Khuấy " : "Lật ")
                            + r.stirCount() + " lần bằng Muôi Bếp</aqua>");
                    if ("BOWL".equalsIgnoreCase(r.harvestContainer())) {
                        lore.add("<gray>• Thu món: <yellow>Chuột phải bằng Bát Gỗ (BOWL)</yellow>");
                    }
                } else {
                    lore.add("<gray>• Dụng cụ: <yellow>Chuột phải bằng Dao Bếp</yellow>");
                }
                lore.add("");
                lore.add("<gold>✦ Thứ tự nguyên liệu:</gold>");
                int idx = 1;
                for (String ing : r.ingredients()) {
                    lore.add("  <white>" + idx++ + ". " + cm.formatIngredientRequirement(ing) + "</white>");
                }
                FoodBuffSpec buff = r.buffId().isEmpty() ? null : cm.getBuff(r.buffId());
                if (buff != null) {
                    lore.add("");
                    lore.add("<green>✦ Buff [" + CookingManager.formatBuffGroup(buff.group()) + "]: <white>"
                            + buff.displayName() + "</white> (" + CookingManager.formatDuration(buff.durationSeconds()) + ")</green>");
                    if (buff.manaRegenBonus() > 0) lore.add("  <aqua>• +" + buff.manaRegenBonus() + " Mana/giây</aqua>");
                    if (buff.fishingLuckBonus() > 0) lore.add("  <aqua>• +" + Math.round(buff.fishingLuckBonus() * 100) + "% May Mắn Câu Cá</aqua>");
                    if (buff.elementalResistPct() > 0) lore.add("  <light_purple>• +" + Math.round(buff.elementalResistPct() * 100) + "% Kháng Nguyên Tố</light_purple>");
                }
                lore.add("");
                lore.add("<dark_gray>+" + r.cookingXp() + " Cooking XP · Chất lượng dựa trên kỹ thuật nấu</dark_gray>");

                ItemStack icon = plugin.getOraxenHook().createGuiIcon(r.resultItemId(), Material.MUSHROOM_STEW);
                menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, icon, r.displayName(), lore, isHidden || r.requiredLevel() >= 8), null);
            } else if (isHidden) {
                HiddenRecipeRule rule = cm.getHiddenRule(r.id());
                List<String> lore = new ArrayList<>();
                lore.add("<light_purple>🔒 Công Thức Bí Mật — Chưa Khám Phá</light_purple>");
                if (rule != null && !rule.hideRequirements()) {
                    lore.add("<gray>• Yêu cầu Đầu Bếp: <yellow>Lv." + rule.requiredLevel() + "</yellow>");
                } else {
                    lore.add(stats.cookingLevel >= r.requiredLevel()
                            ? "<green>✔ Đã đạt ngưỡng tay nghề Đầu Bếp</green>"
                            : "<gray>• Cần nâng cao <yellow>Cấp Đầu Bếp</yellow> và khám phá đại dương</gray>");
                }
                lore.add("");
                if (rule != null && !rule.hint().isEmpty()) {
                    lore.add("<aqua>✦ Manh mối:</aqua>");
                    lore.add("<gray><italic>\"" + rule.hint() + "\"</italic></gray>");
                }
                lore.add("");
                lore.add("<dark_gray>Nguyên liệu & cách chế biến được giữ bí mật cho đến khi khám phá!</dark_gray>");
                menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                        "<dark_purple><bold>??? — Công Thức Bí Mật</bold></dark_purple>", lore, false), null);
            } else {
                List<String> lore = new ArrayList<>();
                lore.add("<red>🔒 Mở khóa ở Cooking Level " + r.requiredLevel() + "</red>");
                lore.add("<gray>• Trạm chế biến: <gold>" + r.station().displayName() + "</gold>");
                if (r.station() != StationType.CUTTING_BOARD) {
                    lore.add("<gray>• Mức lửa gợi ý: " + r.heat().displayName());
                }
                lore.add("<gray>• Số nguyên liệu: <white>" + r.ingredients().size() + " món</white>");
                lore.add("");
                lore.add("<dark_gray>Nấu các món ở cấp thấp hơn để lên cấp mở khóa!</dark_gray>");
                menu.setItem(innerSlots[i], MenuHolder.makeIcon(plugin, Material.PAPER,
                        "<dark_gray><bold>??? (Cần Lv." + r.requiredLevel() + ")</bold></dark_gray>", lore, false), null);
            }
        }

        // Bottom navigation
        menu.setItem(47, MenuHolder.makeIcon(plugin, Material.FISHING_ROD,
                "<aqua><bold>🐟 Mở Fish Codex</bold></aqua>",
                List.of("<gray>Xem bộ sưu tập cá, cần câu & bán hải sản."), false),
                (p, c) -> FishCodexGui.open(plugin, p));

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW,
                "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        menu.setItem(51, MenuHolder.makeIcon(plugin, Material.GOLD_INGOT,
                "<gold><bold>🛒 Mua Trạm Bếp & Nguyên Liệu</bold></gold>",
                List.of("<gray>Mở Vô Tận Lữ Quán để mua Nồi, Vỉ, Thớt, Dao, Muôi & Gia Vị."), false),
                (p, c) -> ShopGui.open(plugin, p, 0));

        player.openInventory(menu.getInventory());
    }
}
