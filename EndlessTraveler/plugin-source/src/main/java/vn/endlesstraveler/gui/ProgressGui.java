package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.AccessoryManager;
import vn.endlesstraveler.manager.DungeonBossManager;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ProgressGui {
    public static void open(EndlessTravelerPlugin plugin, Player player, int page) {
        if (page == 1) {
            openBossCollection(plugin, player);
        } else {
            openOverview(plugin, player);
        }
    }

    private static void openOverview(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);

        MenuHolder menu = new MenuHolder(plugin, 54, "<gradient:#55FFFF:#FFD700><bold>📊 Tiến Trình & Tài Sản Lữ Khách</bold></gradient>");
        menu.fillBorder(plugin, Material.CYAN_STAINED_GLASS_PANE);

        int totalQ = Math.max(1, plugin.getQuestManager().getTotalQuests());
        int doneQ = profile.getClaimedQuests().size();
        int pct = (int) Math.round((doneQ * 100.0) / totalQ);
        int totalBossTypes = plugin.getBossVisualManager().getBossIds().size();
        long uniqueBossesSlain = plugin.getBossVisualManager().getBossIds().stream()
                .filter(id -> profile.getBossesSlain().getOrDefault(id, 0) > 0)
                .count();
        double baseRegen = plugin.getConfigManager().getConfig().getDouble("mana.regen-per-second", 4.5);
        double totalRegen = baseRegen
                + plugin.getAccessoryManager().getBonusManaRegen(profile)
                + plugin.getCompanionManager().getBonusManaRegen(profile)
                + plugin.getElementManager().getBonusManaRegen(player, profile)
                + profile.getActiveFoodManaBonus();
        ElementType elem = plugin.getElementManager().ensureAssigned(player, profile, false);
        OriginType origin = OriginType.fromString(profile.getOriginType());

        menu.setItem(4, MenuHolder.makeIcon(plugin, Material.NETHER_STAR,
                "<gold><bold>Tổng Quan Lữ Khách: " + player.getName() + "</bold></gold>",
                List.of(
                        "<gray>Chủng tộc: " + (origin != null ? origin.coloredName() : "<red>Chưa chọn</red>") + " <dark_gray>|</dark_gray> Hệ: " + elem.coloredName(),
                        "<gray>Tiến độ nhiệm vụ tổng: <green>" + doneQ + "</green>/<yellow>" + totalQ + "</yellow> <aqua>(" + pct + "%)</aqua>",
                        "<gray>Bộ sưu tập Boss: <red>" + uniqueBossesSlain + "/" + totalBossTypes + "</red> <dark_gray>(Tổng hạ: " + profile.getTotalBossesSlain() + ")</dark_gray>",
                        "<gray>Biomes đã khám phá: <aqua>" + profile.getDiscoveredBiomes().size() + "</aqua>",
                        "<gray>Mana: <aqua>" + (int) profile.getMana() + "/" + (int) profile.getMaxMana() + "</aqua> <dark_gray>(+" + String.format("%.1f", totalRegen) + "/s)</dark_gray>",
                        "<gray>Xu Lữ Khách: <gold>" + profile.getCoins() + "</gold>"
                ), true), null);

        // Row 2: 3 Quest branches + Origin/Element card
        addBranchCard(plugin, menu, profile, 10, "MAIN", Material.ENCHANTED_BOOK, "<green><bold>Tuyến Chính (MAIN)</bold></green>");
        addBranchCard(plugin, menu, profile, 12, "COMBAT", Material.DIAMOND_SWORD, "<red><bold>Chiến Đấu Phiên (COMBAT)</bold></red>");
        addBranchCard(plugin, menu, profile, 14, "LEISURE", Material.FISHING_ROD, "<aqua><bold>Lưu Thủy Chi Âm (LEISURE)</bold></aqua>");

        menu.setItem(16, MenuHolder.makeIcon(plugin, origin != null ? origin.icon() : elem.icon(),
                "<light_purple><bold>🧬 Chủng Tộc & Ngũ Hành (MU)</bold></light_purple>",
                List.of(
                        "<gray>Chủng tộc: " + (origin != null ? origin.coloredName() : "<red>Chưa chọn</red>"),
                        "<gray>Hệ Ngũ Hành: " + elem.coloredName(),
                        "<gray>Nội tại: <aqua>" + elem.passiveSummary() + "</aqua>",
                        "",
                        "<yellow>▸ Click để xem chi tiết / Luân Hồi"
                ), false), (p, c) -> OriginGui.openProfile(plugin, p));

        // Row 3: Equipped Gear & RPG Systems
        List<String> accLore = new ArrayList<>();
        for (AccessoryManager.SlotType st : AccessoryManager.SlotType.values()) {
            String eq = profile.getEquippedAccessories().get(st.name());
            String name = (eq == null || eq.isEmpty()) ? "<dark_gray>Trống</dark_gray>" : "<gold>" + plugin.getOraxenHook().friendlyName(eq) + "</gold>";
            accLore.add("<gray>" + st.plainName() + ": " + name);
        }
        accLore.add("");
        accLore.add("<aqua>• Hệ số Phép: " + String.format("%.0f%%", plugin.getAccessoryManager().getSpellPowerMultiplier(profile) * 100) + "</aqua>");
        accLore.add("<green>• Hệ số XP: " + String.format("%.0f%%", plugin.getAccessoryManager().getXpMultiplier(profile) * 100) + "</green>");
        menu.setItem(19, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_ring_mana", Material.EMERALD),
                "<light_purple><bold>Phụ Kiện Đang Đeo (" + profile.getEquippedAccessories().size() + "/4)</bold></light_purple>",
                accLore, false), (p, c) -> AccessoryGui.open(plugin, p));

        ItemStack hand = player.getInventory().getItemInMainHand();
        int enh = plugin.getForgeManager().getEnhanceLevel(hand);
        String handName = (hand.getType() == Material.AIR) ? "<gray>Tay không</gray>" : plugin.getOraxenHook().friendlyName(plugin.getOraxenHook().getItemId(hand));
        menu.setItem(21, MenuHolder.makeIcon(plugin, Material.ANVIL,
                "<gold><bold>Vũ Khí Hiện Tại</bold></gold>",
                List.of(
                        "<gray>Đang cầm: <white>" + handName + "</white>",
                        "<gray>Cường hóa: <yellow>+" + enh + "/10</yellow>",
                        "<gray>Hiệu lực cường hóa: <red>+" + plugin.getForgeManager().getBonusDamagePercent(enh) + "% ST & Phép</red>"
                ), enh > 0), (p, c) -> ForgeGui.open(plugin, p));

        String petInfo = profile.getPetType().isEmpty()
                ? "<gray>Chưa chọn bạn đồng hành</gray>"
                : "<aqua>" + profile.getPetType() + " Lv." + profile.getPetLevel() + "/5 " + (profile.isPetActive() ? "(Đang bật)" : "(Đang nghỉ)") + "</aqua>";
        menu.setItem(23, MenuHolder.makeIcon(plugin, Material.ALLAY_SPAWN_EGG,
                "<aqua><bold>Bạn Đồng Hành & Thành Tựu</bold></aqua>",
                List.of(
                        "<gray>Pet: " + petInfo,
                        "<gray>Danh hiệu đang đeo: " + (profile.getActiveTitle().isEmpty() ? "<gray>Chưa có</gray>" : profile.getActiveTitle()),
                        "<gray>Danh hiệu đã mở: <yellow>" + profile.getUnlockedTitles().size() + "</yellow>"
                ), false), (p, c) -> CompanionGui.open(plugin, p));

        int bpUsed = plugin.getBackpackManager().countUsedSlots(profile);
        menu.setItem(25, MenuHolder.makeIcon(plugin,
                plugin.getOraxenHook().createGuiIcon("et_backpack", Material.CHEST),
                "<gold><bold>Ba Lô & Waystones</bold></gold>",
                List.of(
                        "<gray>Ba Lô Lữ Khách: <yellow>" + bpUsed + "/27 ô đang chứa đồ</yellow>",
                        "<gray>Đá Dịch Chuyển: <aqua>" + profile.getWaystones().size() + "/6 điểm đã lưu</aqua>",
                        "",
                        "<yellow>▸ Click để mở Ba Lô</yellow>"
                ), false), (p, c) -> plugin.getBackpackManager().open(p));

        // Switch to Boss Collection page (slot 40)
        menu.setItem(40, MenuHolder.makeIcon(plugin, Material.DRAGON_HEAD,
                "<red><bold>🐉 Xem Sổ Sưu Tập 18 Boss (Trang 2)</bold></red>",
                List.of("<gray>Xem chi tiết từng Boss bạn đã hạ hoặc chưa chinh phục."), true), (p, c) -> {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.1f);
            open(plugin, p, 1);
        });

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }

    private static void addBranchCard(EndlessTravelerPlugin plugin, MenuHolder menu, PlayerProfile profile, int slot,
                                      String branch, Material mat, String title) {
        List<Chapter> list = plugin.getQuestManager().getChaptersByBranch(branch);
        int doneCh = 0;
        int totalQ = 0;
        int doneQ = 0;
        for (Chapter ch : list) {
            if (plugin.getQuestManager().isChapterCompleted(profile, ch)) doneCh++;
            totalQ += ch.quests().size();
            for (var q : ch.quests()) {
                if (profile.getClaimedQuests().contains(q.id())) doneQ++;
            }
        }
        menu.setItem(slot, MenuHolder.makeIcon(plugin, mat, title, List.of(
                "<gray>Chương hoàn thành: <aqua>" + doneCh + "/" + list.size() + "</aqua>",
                "<gray>Nhiệm vụ đã nhận: <green>" + doneQ + "/" + totalQ + "</green>",
                "",
                "<yellow>▸ Click để mở nhánh này</yellow>"
        ), doneCh == list.size() && !list.isEmpty()), (p, c) -> ChapterListGui.open(plugin, p, branch));
    }

    private static void openBossCollection(EndlessTravelerPlugin plugin, Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        MenuHolder menu = new MenuHolder(plugin, 54, "<red><bold>🐉 Sổ Sưu Tập Boss Vô Tận Giới</bold></red>");
        menu.fillBorder(plugin, Material.RED_STAINED_GLASS_PANE);

        int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };
        Collection<String> bossIds = plugin.getBossVisualManager().getBossIds();
        int idx = 0;
        for (String bossId : bossIds) {
            if (idx >= slots.length) break;
            BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
            int kills = profile.getBossesSlain().getOrDefault(bossId, 0);
            boolean slain = kills > 0;
            ItemStack icon = slain
                    ? plugin.getOraxenHook().createGuiIcon(spec.helmetOraxenId(), Material.NETHER_STAR)
                    : new ItemStack(Material.GRAY_DYE);
            String reqChId = DungeonBossManager.getRequiredChapterForBoss(bossId);
            Chapter reqCh = plugin.getQuestManager().getChapter(reqChId);
            String chapLabel = reqCh != null ? reqCh.title() : reqChId;
            menu.setItem(slots[idx], MenuHolder.makeIcon(plugin, icon, spec.displayName(), List.of(
                    "<gray>Khu vực: <gold>" + chapLabel + "</gold>",
                    slain ? "<green>✔ Đã hạ gục: <gold>" + kills + " lần</gold></green>" : "<red>✘ Chưa từng đánh bại</red>"
            ), slain), null);
            idx++;
        }

        menu.setItem(49, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Tổng Quan Tiến Trình</yellow>", List.of(), false),
                (p, c) -> open(plugin, p, 0));

        player.openInventory(menu.getInventory());
    }
}
