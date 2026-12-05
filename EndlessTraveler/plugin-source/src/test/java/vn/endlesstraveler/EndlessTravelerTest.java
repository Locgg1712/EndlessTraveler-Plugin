package vn.endlesstraveler;

import dev.triumphteam.gui.guis.Gui;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import vn.endlesstraveler.config.ConfigManager;
import vn.endlesstraveler.hook.OraxenHook;
import vn.endlesstraveler.listener.CustomEnchantListener;
import vn.endlesstraveler.listener.CustomItemProtectionListener;
import vn.endlesstraveler.listener.PlayerActivityListener;
import vn.endlesstraveler.manager.AccessoryManager;
import vn.endlesstraveler.manager.BackpackManager;
import vn.endlesstraveler.manager.CombatManager;
import vn.endlesstraveler.manager.CookingManager;
import vn.endlesstraveler.manager.CookingStationManager;
import vn.endlesstraveler.manager.FarmingManager;
import vn.endlesstraveler.manager.FeastDisplayManager;
import vn.endlesstraveler.manager.FishTrophyManager;
import vn.endlesstraveler.manager.RanchingManager;
import vn.endlesstraveler.manager.CrownManager;
import vn.endlesstraveler.manager.DungeonBossManager;
import vn.endlesstraveler.manager.ElementManager;
import vn.endlesstraveler.manager.FishingManager;
import vn.endlesstraveler.manager.ForgeManager;
import vn.endlesstraveler.manager.MarketManager;
import vn.endlesstraveler.manager.QuestManager;
import vn.endlesstraveler.manager.RecipeManager;
import vn.endlesstraveler.manager.RegionTitleManager;
import vn.endlesstraveler.manager.RetiredItemRecallManager;
import vn.endlesstraveler.manager.SpellManager;
import vn.endlesstraveler.manager.SurvivalManager;
import vn.endlesstraveler.manager.WaystoneManager;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class EndlessTravelerTest {
    private static final Set<String> ALL_WEAPONS_AND_SHIELDS = Set.of(
            "et_blade_origin", "et_blade_twilight", "et_staff_lich", "et_scythe_reaper",
            "et_dagger_shadow", "et_shield_medusa", "et_trident_aegir", "et_spear_valkyrie",
            "et_greatsword_surtr", "et_shield_aether", "et_hammer_mjolnir", "et_greatsword_endless",
            "et_blade_echo", "et_staff_frost", "et_staff_snake", "et_staff_anubis", "et_gauntlet_titan"
    );

    @Test
    void all19RecipesMappedToValidDistinctQuestsAndNoWeaponsCraftable() throws Exception {
        Map<String, String> map = RecipeManager.QUEST_UNLOCK_MAP;
        assertEquals(19, map.size(), "Phải có đủ 19 công thức chế tạo.");
        assertTrue(map.containsKey("et_emblem_chronicle"), "Phải có công thức Thánh Ấn Biên Niên.");
        assertEquals("q5_overlord", map.get("et_emblem_chronicle"));

        for (String w : ALL_WEAPONS_AND_SHIELDS) {
            assertFalse(map.containsKey(w), "Vũ khí/khiên " + w + " không được phép chế tạo.");
        }
        assertFalse(map.containsKey("et_upgrade_stone"), "Đá Tinh Luyện không được phép chế tạo.");

        Set<String> uniqueQuests = new HashSet<>(map.values());
        assertEquals(19, uniqueQuests.size(), "Mỗi vật phẩm chế tạo phải gắn với 1 nhiệm vụ riêng.");

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("quests.yml")) {
            assertNotNull(is, "quests.yml phải tồn tại trên classpath.");
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(new InputStreamReader(is, StandardCharsets.UTF_8));
            ConfigurationSection chapters = cfg.getConfigurationSection("chapters");
            assertNotNull(chapters);

            Map<String, String> allQuests = new HashMap<>();
            for (String chId : chapters.getKeys(false)) {
                ConfigurationSection qSec = chapters.getConfigurationSection(chId + ".quests");
                if (qSec == null) continue;
                for (String qId : qSec.getKeys(false)) {
                    allQuests.put(qId, qSec.getString(qId + ".title", qId));
                }
            }

            for (Map.Entry<String, String> e : map.entrySet()) {
                assertTrue(allQuests.containsKey(e.getValue()),
                        "Nhiệm vụ '" + e.getValue() + "' cho công thức '" + e.getKey() + "' không có trong quests.yml");
            }
        }
    }

    @Test
    void elementMatrixIntegrity() {
        assertEquals(1.20, ElementType.WATER.damageMultiplierAgainst(ElementType.FIRE), 0.001);
        assertEquals(1.20, ElementType.FIRE.damageMultiplierAgainst(ElementType.DARKNESS), 0.001);
        assertEquals(0.80, ElementType.FIRE.damageMultiplierAgainst(ElementType.WATER), 0.001);
        assertEquals(1.20, ElementType.DARKNESS.damageMultiplierAgainst(ElementType.NONE), 0.001);
    }

    @Test
    void all19CraftablesAndCertificatesHaveUniqueVietnameseNames() {
        Set<String> names = new HashSet<>();
        for (String itemId : RecipeManager.QUEST_UNLOCK_MAP.keySet()) {
            String friendly = OraxenHook.resolveFriendlyName(itemId);
            assertNotEquals(itemId, friendly, "Vật phẩm " + itemId + " chưa có tên riêng tiếng Việt.");
            assertFalse(friendly.isBlank());
            assertTrue(names.add(friendly), "Tên riêng bị trùng: " + friendly);
        }
        assertEquals(19, names.size());

        for (String cert : RecipeManager.CHRONICLE_CERTIFICATES) {
            String friendly = OraxenHook.resolveFriendlyName(cert);
            assertNotEquals(cert, friendly, "Chứng nhận " + cert + " chưa có tên riêng.");
        }
    }

    @Test
    void storylineUnlockProgressionAndLibrariesPresent() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "LuKhachTest", 5, 100.0, true);
        String orbQuest = RecipeManager.QUEST_UNLOCK_MAP.get("et_orb_rebirth");
        String chronicleQuest = RecipeManager.QUEST_UNLOCK_MAP.get("et_emblem_chronicle");

        assertEquals("q1_guardian", orbQuest);
        assertEquals("q5_overlord", chronicleQuest);
        assertFalse(profile.getClaimedQuests().contains(orbQuest));
        assertFalse(profile.getClaimedQuests().contains(chronicleQuest));

        profile.getClaimedQuests().add(orbQuest);
        assertTrue(profile.getClaimedQuests().contains(orbQuest));

        assertNotNull(Gui.class, "Triumph GUI library phải khả dụng.");
        assertNotNull(MockBukkit.class, "MockBukkit library phải khả dụng.");
    }

    @Test
    void forgeChapterCapAndCostScaling() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "ForgeTester", 5, 100.0, true);
        assertEquals(2, ForgeManager.getMaxEnhanceForProfile(profile));

        profile.getUnlockedChapters().add("ch2_twilight");
        assertEquals(3, ForgeManager.getMaxEnhanceForProfile(profile));

        profile.getUnlockedChapters().add("ch3_undergarden");
        assertEquals(5, ForgeManager.getMaxEnhanceForProfile(profile));

        profile.getUnlockedChapters().add("ch4_aether");
        assertEquals(7, ForgeManager.getMaxEnhanceForProfile(profile));

        profile.getUnlockedChapters().add("ch5_cataclysm");
        assertEquals(10, ForgeManager.getMaxEnhanceForProfile(profile));
    }

    @Test
    void accessoryGlobalCapsAndChronicleRelicSpec() {
        Map<String, AccessoryManager.AccessorySpec> specs = new LinkedHashMap<>();
        AccessoryManager.registerDefaultSpecs(specs);
        assertEquals(9, specs.size());
        assertTrue(specs.containsKey("et_emblem_chronicle"));
        assertTrue(specs.get("et_emblem_chronicle").chronicleRelic());

        // Equip highest stat combination and verify hard caps
        List<AccessoryManager.AccessorySpec> maxLoadout = List.of(
                specs.get("et_ring_power"),
                specs.get("et_amulet_vitality"),
                specs.get("et_belt_lantern"),
                specs.get("et_emblem_endless")
        );
        AccessoryManager.CappedAccessoryTotals totals = AccessoryManager.computeCappedStats(maxLoadout);
        assertTrue(totals.maxHealth() <= AccessoryManager.MAX_HP_CAP);
        assertTrue(totals.attackDamage() <= AccessoryManager.MAX_DMG_CAP);
        assertTrue(totals.maxMana() <= AccessoryManager.MAX_MANA_CAP);
        assertTrue(totals.spellPowerBonus() <= AccessoryManager.MAX_SPELL_POWER_CAP);

        // Even with stacked mana items, mana stays capped at 80
        List<AccessoryManager.AccessorySpec> manaLoadout = List.of(
                specs.get("et_ring_mana"),
                specs.get("et_belt_lantern"),
                specs.get("et_emblem_chronicle"),
                specs.get("et_emblem_endless")
        );
        assertEquals(80.0, AccessoryManager.computeCappedStats(manaLoadout).maxMana(), 0.001);
    }

    @Test
    void retiredWeaponCapsAndCustomIdCheck() {
        assertEquals(9.0, CombatManager.getRetiredWeaponCap("et_blade_echo"));
        assertEquals(9.0, CombatManager.getRetiredWeaponCap("et_gauntlet_titan"));
        assertEquals(3.0, CombatManager.getRetiredWeaponCap("et_staff_frost"));
        assertEquals(3.0, CombatManager.getRetiredWeaponCap("et_staff_snake"));
        assertEquals(3.0, CombatManager.getRetiredWeaponCap("et_staff_anubis"));
        assertNull(CombatManager.getRetiredWeaponCap("et_greatsword_endless"));

        assertTrue(CustomItemProtectionListener.isCustomEtId("et_blade_origin"));
        assertTrue(CustomItemProtectionListener.isCustomEtId("ET_SUMMON_NAGA"));
        assertFalse(CustomItemProtectionListener.isCustomEtId("IRON_SWORD"));
        assertFalse(CustomItemProtectionListener.isCustomEtId(null));

        assertEquals("ch1_origin", DungeonBossManager.getRequiredChapterForBoss("ET_ForestGuardian"));
        assertEquals("ch2b_bumblezone", DungeonBossManager.getRequiredChapterForBoss("ET_HoneyQueen"));
        assertEquals("ch2_twilight", DungeonBossManager.getRequiredChapterForBoss("ET_KingSlime"));
        assertEquals("ch5_cataclysm", DungeonBossManager.getRequiredChapterForBoss("ET_EndlessOverlord"));
        assertFalse(DungeonBossManager.getAllowedStructuresForBoss("ET_ForestGuardian").isEmpty());

        assertTrue(CombatManager.isRetiredWeapon("et_blade_echo"));
        assertTrue(CombatManager.isRetiredWeapon("et_staff_frost"));
        assertTrue(CombatManager.isRetiredWeapon("et_staff_snake"));
        assertTrue(CombatManager.isRetiredWeapon("et_staff_anubis"));
        assertTrue(CombatManager.isRetiredWeapon("et_gauntlet_titan"));
        assertFalse(CombatManager.isRetiredWeapon("et_greatsword_endless"));

        assertTrue(RetiredItemRecallManager.isSummonStone("et_summon_guardian"));
        assertTrue(RetiredItemRecallManager.isSummonStone("ET_SUMMON_OVERLORD"));
        assertFalse(RetiredItemRecallManager.isSummonStone("et_boss_map"));

        assertEquals(0.0, SurvivalManager.computeRareChanceBonus(0, false, 0), 0.001);
        assertEquals(0.10, SurvivalManager.computeRareChanceBonus(3, false, 0), 0.001);
        assertEquals(0.35, SurvivalManager.computeRareChanceBonus(5, true, 0), 0.001);
        assertEquals(0.60, SurvivalManager.computeRareChanceBonus(10, true, 5), 0.001);
    }

    @Test
    void weaponChapterProgressionAndInteractiveBlockPriority() {
        assertEquals("ch1_origin", CombatManager.getRequiredChapterForItem("et_blade_origin"));
        assertEquals("ch2_twilight", CombatManager.getRequiredChapterForItem("et_blade_twilight"));
        assertEquals("ch2_twilight", CombatManager.getRequiredChapterForItem("et_staff_lich"));
        assertEquals("ch2_twilight", CombatManager.getRequiredChapterForItem("et_spellbook_fire"));
        assertEquals("ch2_twilight", CombatManager.getRequiredChapterForItem("et_spellbook_frost"));
        assertEquals("ch2c_minecells", CombatManager.getRequiredChapterForItem("et_scythe_reaper"));
        assertEquals("ch2c_minecells", CombatManager.getRequiredChapterForItem("et_spellbook_void"));
        assertEquals("ch3_undergarden", CombatManager.getRequiredChapterForItem("et_dagger_shadow"));
        assertEquals("ch3_undergarden", CombatManager.getRequiredChapterForItem("et_shield_medusa"));
        assertEquals("ch4_aether", CombatManager.getRequiredChapterForItem("et_trident_aegir"));
        assertEquals("ch4_aether", CombatManager.getRequiredChapterForItem("et_greatsword_surtr"));
        assertEquals("ch4_aether", CombatManager.getRequiredChapterForItem("et_spear_valkyrie"));
        assertEquals("ch4_aether", CombatManager.getRequiredChapterForItem("et_shield_aether"));
        assertEquals("ch4_aether", CombatManager.getRequiredChapterForItem("et_spellbook_lightning"));
        assertEquals("ch4b_starlight", CombatManager.getRequiredChapterForItem("et_hammer_mjolnir"));
        assertEquals("ch4b_starlight", CombatManager.getRequiredChapterForItem("et_spellbook_holy"));
        assertEquals("ch5_cataclysm", CombatManager.getRequiredChapterForItem("et_greatsword_endless"));
        assertNull(CombatManager.getRequiredChapterForItem("et_handbook"));

        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.CHEST));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.TRAPPED_CHEST));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.ENDER_CHEST));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.BARREL));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.SHULKER_BOX));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.CRAFTING_TABLE));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.FURNACE));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.BLAST_FURNACE));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.SMOKER));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.ANVIL));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.SMITHING_TABLE));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.ENCHANTING_TABLE));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.OAK_DOOR));
        assertTrue(PlayerActivityListener.isInteractiveBlock(Material.LEVER));

        assertFalse(PlayerActivityListener.isInteractiveBlock(Material.STONE));
        assertFalse(PlayerActivityListener.isInteractiveBlock(Material.DIRT));
        assertFalse(PlayerActivityListener.isInteractiveBlock(Material.GRASS_BLOCK));
        assertFalse(PlayerActivityListener.isInteractiveBlock(Material.OAK_LOG));
        assertFalse(PlayerActivityListener.isInteractiveBlock(Material.REDSTONE_ORE));
        assertFalse(PlayerActivityListener.isInteractiveBlock(Material.TNT));
        assertFalse(PlayerActivityListener.isInteractiveBlock(null));

        assertEquals("endlesstraveler:region_title", RegionTitleManager.REGION_FONT.asString());
        assertEquals("endlesstraveler:chapter_title", QuestManager.CHAPTER_FONT.asString());

        assertEquals(18, DungeonBossManager.getAllRitualSpecs().size(), "Phải có đủ 18 nghi thức Boss.");
        for (DungeonBossManager.RitualSpec rs : DungeonBossManager.getAllRitualSpecs()) {
            assertNotNull(rs.offering1(), "Boss " + rs.bossId() + " phải có lễ vật chính.");
            assertTrue(rs.amount1() > 0 && rs.manaCost() > 0, "Boss " + rs.bossId() + " phải tốn lễ vật & Mana.");
        }
        PlayerProfile prog = new PlayerProfile(UUID.randomUUID(), "BossMapTester", 5, 100.0, true);
        prog.getUnlockedChapters().add("ch1_origin");
        assertEquals("ET_ForestGuardian", DungeonBossManager.getNextStorylineBoss(prog));
        prog.getBossesSlain().put("ET_ForestGuardian", 1);
        prog.getClaimedQuests().add("q1_guardian");
        prog.getUnlockedChapters().add("ch2_twilight");
        prog.getUnlockedChapters().add("ch2b_bumblezone");
        assertEquals("ET_HoneyQueen", DungeonBossManager.getNextStorylineBoss(prog));
    }

    @Test
    void balanceConfigShopAndQuestsIntegrity() throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.yml")) {
            assertNotNull(is);
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(new InputStreamReader(is, StandardCharsets.UTF_8));
            assertFalse(cfg.getBoolean("world-boss.enabled", true), "World Boss ngẫu nhiên phải tắt.");
            assertEquals(360, cfg.getInt("dungeon-boss.respawn-minutes"), "Boss công trình hồi sau 360 phút.");
            assertTrue(cfg.getBoolean("dungeon-boss.one-boss-per-structure"));
            assertTrue(cfg.getBoolean("dungeon-boss.summon-stone-only-inside-structure"));
            assertTrue(cfg.getBoolean("boss-damage-cap.enabled"));
            assertEquals(0.35, cfg.getDouble("boss-damage-cap.melee-max-percent"), 0.001);
            assertEquals(0.50, cfg.getDouble("boss-damage-cap.skill-max-percent"), 0.001);
            List<String> soulbound = cfg.getStringList("plugin.soulbound-items");
            assertTrue(soulbound.contains("et_emblem_chronicle"));
            assertTrue(soulbound.contains("et_trophy_endless"));
            assertTrue(cfg.getBoolean("retired-item-recall.enabled", false));
            assertTrue(cfg.getInt("retired-item-recall.compensate-upgrade-stones", 0) >= 1);
            assertTrue(cfg.getBoolean("retired-item-recall.recall-summon-stones", false));
            assertFalse(cfg.getBoolean("dungeon-boss.auto-spawn-on-enter", true), "Boss công trình không được tự spawn khi bước vào.");
        }

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("shop.yml")) {
            assertNotNull(is);
            YamlConfiguration shop = YamlConfiguration.loadConfiguration(new InputStreamReader(is, StandardCharsets.UTF_8));
            ConfigurationSection sec = shop.getConfigurationSection("shop");
            assertNotNull(sec);
            assertTrue(sec.contains("boss_map"), "Shop phải mở bán Bản Đồ Du Hành Thủ Lĩnh.");
            assertEquals("et_boss_map", sec.getString("boss_map.item-id"));
            assertTrue(sec.contains("ing_carrot"), "Shop phải bán nguyên liệu nấu ăn.");
            assertTrue(sec.contains("ing_beef"), "Shop phải bán Thịt Bò Nấu Ăn.");
            assertTrue(sec.contains("ing_honey"), "Shop phải bán Chai Mật Ong.");
            assertTrue(sec.contains("ing_blaze_powder"), "Shop phải bán Bột Quỷ Lửa.");
            assertTrue(sec.contains("fish_star"), "Shop phải giao dịch Cá Ánh Sao.");
            assertTrue(sec.contains("fish_carp"), "Shop phải giao dịch Cá Chép Mộ Quang.");
            assertTrue(sec.contains("ring_vampiric"), "Shop phải mở bán Nhẫn Huyết Nguyệt.");
            assertTrue(sec.contains("emblem_endless"), "Shop phải mở bán Huy Hiệu Vô Tận.");
            assertTrue(sec.contains("spellbook_fire"), "Shop phải mở bán Sách Phép.");
            assertTrue(sec.contains("crown_overlord"), "Shop phải mở bán Vương Miện & Mũ 3D.");
            assertTrue(sec.contains("mat_diamond"), "Shop phải mở bán Khoáng Sản & Lễ Vật.");
            assertTrue(sec.contains("ing_beetroot"), "Shop phải có thêm nông sản Củ Dền.");
            assertTrue(sec.contains("ing_apple"), "Shop phải có thêm Táo Đỏ.");
            assertTrue(sec.contains("mat_spruce_log"), "Shop phải có thêm Gỗ Vân Sam.");
            assertTrue(sec.contains("mat_gunpowder"), "Shop phải có thêm Thuốc Súng.");
            assertTrue(sec.contains("mat_shulker_shell"), "Shop phải có thêm Vỏ Shulker.");
            assertTrue(sec.contains("boss_sell_upgrade_stone"), "Shop phải thu mua Đá Tinh Luyện.");
            assertTrue(sec.contains("boss_sell_greatsword_endless"), "Shop phải thu mua Đại Kiếm Vô Tận.");
            assertTrue(sec.getKeys(false).size() >= 220, "Shop phải có đầy đủ >= 220 mặt hàng, hiện có: " + sec.getKeys(false).size());
            assertTrue(sec.getInt("abyss_chest.coins-price", 0) >= 10,
                    "Giá Rương Vực Sâu phải >= 10 Xu để tránh lỗ/farm Xu.");
            Set<String> retiredWeapons = Set.of(
                    "et_blade_echo", "et_staff_frost", "et_staff_snake", "et_staff_anubis", "et_gauntlet_titan"
            );
            int bossSellCount = 0;
            for (String key : sec.getKeys(false)) {
                String category = sec.getString(key + ".category", "");
                String itemId = sec.getString(key + ".item-id", "");
                String iconMaterial = sec.getString(key + ".icon-material", "");
                boolean buyable = sec.getBoolean(key + ".buyable", true);
                int amount = Math.max(1, sec.getInt(key + ".amount", 1));
                double vaultPrice = sec.getDouble(key + ".vault-price", 0.0);
                int coinsPrice = sec.getInt(key + ".coins-price", 0);
                double sellVault = sec.getDouble(key + ".sell-vault", 0.0);
                assertFalse(itemId.startsWith("et_summon_"), "Shop không được chứa Đá Triệu Hồi: " + itemId);
                assertFalse(retiredWeapons.contains(itemId), "Shop không được chứa vũ khí retire: " + itemId);
                assertNotEquals("ELYTRA", itemId, "Cửa hàng không được chứa Cánh Cứng Elytra.");
                assertNotEquals("NETHERITE_SCRAP", itemId, "Cửa hàng không được chứa Mảnh Netherite.");
                assertNotEquals("NETHERITE_INGOT", itemId, "Cửa hàng không được chứa Phôi Netherite.");

                String friendly = OraxenHook.resolveFriendlyName(itemId);
                assertNotEquals(itemId, friendly, "Vật phẩm chưa có tên tiếng Việt: " + itemId);
                assertFalse(friendly.contains("_"), "Tên hiển thị không được chứa mã ID gạch dưới: " + friendly);

                Material iconMat = Material.matchMaterial(iconMaterial);
                assertNotNull(iconMat, "icon-material không hợp lệ: " + iconMaterial + " (" + key + ")");
                assertNotEquals(Material.AIR, iconMat, "icon-material không được là AIR: " + key);
                if (!itemId.startsWith("et_")) {
                    assertEquals(itemId, iconMaterial, "Vật phẩm vanilla phải dùng icon trùng item-id: " + key);
                } else {
                    if (!"et_boss_map".equals(itemId)) {
                        assertNotEquals("FILLED_MAP", iconMaterial, "Không dùng FILLED_MAP cho vật phẩm thường: " + key);
                    }
                    if (itemId.startsWith("et_ring_") || itemId.startsWith("et_amulet_") || itemId.startsWith("et_emblem_")
                            || "et_waystone_scroll".equals(itemId)) {
                        assertNotEquals("PAPER", iconMaterial, "Phụ kiện/Cuộn dịch chuyển phải dùng icon đặc trưng thay vì PAPER: " + key);
                    }
                }
                if (buyable) {
                    assertNotEquals("et_upgrade_stone", itemId, "Shop không được mở bán Đá Tinh Luyện.");
                    assertFalse(ALL_WEAPONS_AND_SHIELDS.contains(itemId), "Shop không được mở bán vũ khí/khiên: " + itemId);
                    assertTrue(vaultPrice > 0.0, "Mặt hàng mua được phải có giá Vault > 0: " + key);
                    assertTrue(sellVault > 0.0, "Mặt hàng mua được phải bán lại được: " + key);
                    assertTrue(sellVault < (vaultPrice / amount),
                            "Giá bán lại phải nhỏ hơn đơn giá mua để tránh farm tiền vô hạn: " + key);
                } else {
                    bossSellCount++;
                    assertEquals("BOSS_SELL", category, "Mặt hàng chỉ thu mua phải thuộc BOSS_SELL: " + key);
                    assertEquals(0.0, vaultPrice, 0.0001, "Mặt hàng chỉ thu mua phải có vault-price=0: " + key);
                    assertEquals(0, coinsPrice, "Mặt hàng chỉ thu mua phải có coins-price=0: " + key);
                    assertTrue(sellVault > 0.0, "Mặt hàng BOSS_SELL phải có sell-vault > 0: " + key);
                    assertTrue(itemId.equals("et_upgrade_stone")
                                    || (ALL_WEAPONS_AND_SHIELDS.contains(itemId) && !retiredWeapons.contains(itemId)),
                            "BOSS_SELL chỉ dành cho 12 vũ khí Boss active + Đá Tinh Luyện: " + key);
                }
            }
            assertEquals(13, bossSellCount, "Phải có đúng 13 mục Thu Mua Đồ Boss (12 vũ khí Boss + Đá Tinh Luyện).");
        }

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("quests.yml")) {
            assertNotNull(is);
            String raw = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            assertFalse(raw.contains("<yellow>12x Sáp Ong (HONEYCOMB)</white>"), "Không được còn thẻ lệch </white>.");
            YamlConfiguration quests = YamlConfiguration.loadConfiguration(new java.io.StringReader(raw));
            ConfigurationSection chapters = quests.getConfigurationSection("chapters");
            assertNotNull(chapters);
            for (String chId : chapters.getKeys(false)) {
                ConfigurationSection qSec = chapters.getConfigurationSection(chId + ".quests");
                if (qSec == null) continue;
                for (String qId : qSec.getKeys(false)) {
                    assertNotEquals("KILL_WORLD_BOSS", qSec.getString(qId + ".type"),
                            "Quest " + qId + " không được phụ thuộc World Boss đã tắt.");
                    for (String rw : qSec.getStringList(qId + ".rewards.items")) {
                        String iid = rw.split(":")[0].trim();
                        assertFalse(ALL_WEAPONS_AND_SHIELDS.contains(iid),
                                "Quest " + qId + " không được thưởng vũ khí/khiên: " + iid);
                        assertFalse(iid.startsWith("et_summon_"),
                                "Quest " + qId + " không được thưởng Đá Triệu Hồi nữa: " + iid);
                    }
                }
            }
        }
    }

    @Test
    void backpackAndWaystoneSlotDefaultsAndClamping() {
        assertEquals(1, BackpackManager.DEFAULT_ROWS);
        assertEquals(6, BackpackManager.MAX_ROWS);
        assertEquals(2, WaystoneManager.DEFAULT_WAYSTONE_SLOTS);
        assertEquals(30, WaystoneManager.MAX_WAYSTONES);

        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "SlotTester", 5, 100.0, true);
        assertEquals(1, profile.getBackpackRows());
        assertEquals(2, profile.getWaystoneSlots());

        profile.setBackpackRows(0);
        assertEquals(1, profile.getBackpackRows());
        profile.setBackpackRows(10);
        assertEquals(6, profile.getBackpackRows());

        profile.setWaystoneSlots(1);
        assertEquals(2, profile.getWaystoneSlots());
        profile.setWaystoneSlots(50);
        assertEquals(30, profile.getWaystoneSlots());
    }

    @Test
    void all12CrownsRegisteredWithVietnameseNames() {
        Map<String, CrownManager.CrownSpec> specs = new LinkedHashMap<>();
        CrownManager.registerDefaultSpecs(specs);
        assertEquals(12, specs.size(), "Phải đăng ký đủ 12 Vương Miện / Mũ 3D.");
        for (CrownManager.CrownSpec spec : specs.values()) {
            assertTrue(spec.armor() > 0.0, "Mũ " + spec.itemId() + " phải có giáp.");
            assertFalse(spec.passiveSummary().isBlank(), "Mũ " + spec.itemId() + " phải có nội tại.");
            String friendly = OraxenHook.resolveFriendlyName(spec.itemId());
            assertNotEquals(spec.itemId(), friendly, "Mũ " + spec.itemId() + " chưa có tên tiếng Việt.");
        }
    }

    @Test
    void humanDualElementReworkAndMultiplier() {
        assertEquals(0, OriginType.HUMAN.activeCooldownSec());
        assertEquals(0, OriginType.HUMAN.activeManaCost());
        assertTrue(OriginType.HUMAN.powers().stream().anyMatch(p -> p.contains("Song Hệ")));

        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "HumanTester", 5, 100.0, true);
        assertEquals("", profile.getSecondaryElementType());
        profile.setOriginType("HUMAN");
        profile.setElementType("FIRE");
        profile.setSecondaryElementType("WATER");
        assertEquals("WATER", profile.getSecondaryElementType());

        double bestAtk = ElementManager.computeMultiElementMultiplier(
                List.of(ElementType.FIRE, ElementType.WATER), List.of(ElementType.FIRE), false, false);
        assertEquals(1.20, bestAtk, 0.001, "Song Hệ Fire+Water đánh Fire phải lấy hệ có lợi nhất (Water=1.20).");

        double bestDef = ElementManager.computeMultiElementMultiplier(
                List.of(ElementType.FIRE), List.of(ElementType.FIRE, ElementType.WATER), false, false);
        assertEquals(0.80, bestDef, 0.001, "Đánh vào người có Song Hệ Fire+Water bị bù trừ (Water=0.80).");

        for (int i = 0; i < 15; i++) {
            ElementType rolled = ElementManager.rollDistinctElement(ElementType.FIRE, ElementType.WATER);
            assertTrue(rolled.isPlayable());
            assertNotEquals(ElementType.FIRE, rolled);
            assertNotEquals(ElementType.WATER, rolled);
        }
    }

    @Test
    void marketManagerConstantsBlocklistAndShopMaterialsNamed() {
        assertEquals(8, MarketManager.MAX_LISTINGS_PER_PLAYER);
        assertEquals(10.0, MarketManager.MIN_PRICE, 0.001);
        assertEquals(10_000_000.0, MarketManager.MAX_PRICE, 0.001);
        assertTrue(MarketManager.isBlockedItemId("et_handbook"));
        assertTrue(MarketManager.isBlockedItemId("et_guide_book"));
        assertTrue(MarketManager.isBlockedItemId("et_summon_naga"));
        assertTrue(MarketManager.isBlockedItemId("et_blade_echo"));
        assertFalse(MarketManager.isBlockedItemId("et_blade_origin"));
        assertFalse(MarketManager.isBlockedItemId("DIAMOND"));

        assertEquals("Củ Dền", OraxenHook.resolveFriendlyName("BEETROOT"));
        assertEquals("Gỗ Vân Sam", OraxenHook.resolveFriendlyName("SPRUCE_LOG"));
        assertEquals("Vỏ Shulker", OraxenHook.resolveFriendlyName("SHULKER_SHELL"));
    }

    @Test
    void bossMapSelectsNextStoryFirstThenRandomizesOldUnlockedBosses() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "MapTester", 0, 100.0, true);
        profile.getUnlockedChapters().addAll(List.of("ch1_origin", "ch2_twilight", "ch2b_bumblezone"));
        profile.getClaimedQuests().add("q1_guardian");
        profile.getBossesSlain().put("ET_ForestGuardian", 1);

        String expectedNext = DungeonBossManager.getNextStorylineBoss(profile);
        assertEquals("ET_HoneyQueen", expectedNext);
        assertTrue(DungeonBossManager.hasPendingStorylineBoss(profile));

        // 1st map (no map pointing to next storyline boss yet): deterministically picks nextStory
        DungeonBossManager.NewMapSelection first = DungeonBossManager.selectBossForNewMap(
                profile, Set.of(), new Random(42L));
        assertEquals("ET_HoneyQueen", first.bossId());
        assertFalse(first.randomized());

        // 2nd map (already holding map to ET_HoneyQueen): randomly rolls another unlocked boss (old or other unlocked)
        Set<String> unlocked = Set.copyOf(DungeonBossManager.getUnlockedStorylineBosses(profile));
        DungeonBossManager.NewMapSelection second = DungeonBossManager.selectBossForNewMap(
                profile, Set.of("ET_HoneyQueen"), new Random(42L));
        assertTrue(second.randomized());
        assertTrue(unlocked.contains(second.bossId()));
        assertNotEquals("ET_HoneyQueen", second.bossId());

        // 3rd map prefers bosses not yet mapped
        DungeonBossManager.NewMapSelection third = DungeonBossManager.selectBossForNewMap(
                profile, Set.of("ET_HoneyQueen", second.bossId()), new Random(99L));
        assertTrue(third.randomized());
        assertTrue(unlocked.contains(third.bossId()));
        assertNotEquals("ET_HoneyQueen", third.bossId());
        assertNotEquals(second.bossId(), third.bossId());

        // Player who has slain & claimed every unlocked boss gets randomized immediately even without holding maps
        PlayerProfile maxedUnlocked = new PlayerProfile(UUID.randomUUID(), "ReplayTester", 0, 100.0, true);
        maxedUnlocked.getUnlockedChapters().addAll(List.of("ch1_origin", "ch2b_bumblezone"));
        maxedUnlocked.getClaimedQuests().addAll(List.of("q1_guardian", "q2b_queen"));
        maxedUnlocked.getBossesSlain().put("ET_ForestGuardian", 2);
        maxedUnlocked.getBossesSlain().put("ET_HoneyQueen", 1);
        assertFalse(DungeonBossManager.hasPendingStorylineBoss(maxedUnlocked));

        DungeonBossManager.NewMapSelection replay = DungeonBossManager.selectBossForNewMap(
                maxedUnlocked, Set.of(), new Random(7L));
        assertTrue(replay.randomized());
        assertTrue(Set.of("ET_ForestGuardian", "ET_HoneyQueen").contains(replay.bossId()));
    }

    @Test
    void configMergeUpdatesOldShopYamlAndReplacesPaperAccessoryIcons() throws Exception {
        YamlConfiguration defShop;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("shop.yml")) {
            assertNotNull(is);
            defShop = YamlConfiguration.loadConfiguration(new InputStreamReader(is, StandardCharsets.UTF_8));
        }
        YamlConfiguration oldShop = new YamlConfiguration();
        oldShop.set("shop.handbook.item-id", "et_handbook");
        oldShop.set("shop.handbook.vault-price", 99.0); // Custom admin price must be preserved
        oldShop.set("shop.ring_mana.item-id", "et_ring_mana");
        oldShop.set("shop.ring_mana.icon-material", "PAPER");
        oldShop.set("shop.util_elytra.item-id", "ELYTRA");
        oldShop.set("shop.mat_netherite_scrap.item-id", "NETHERITE_SCRAP");
        oldShop.set("shop.mat_netherite_ingot.item-id", "NETHERITE_INGOT");

        boolean dirty = ConfigManager.mergeShopDefaults(oldShop, defShop);
        assertTrue(dirty, "mergeShopDefaults phải đánh dấu thay đổi khi nạp shop.yml cũ.");
        assertEquals(99.0, oldShop.getDouble("shop.handbook.vault-price"), 0.001, "Giá admin tùy chỉnh phải được giữ nguyên.");
        assertEquals("UTILITY", oldShop.getString("shop.handbook.category"), "Category thiếu phải được tự bổ sung.");
        assertEquals("PRISMARINE_CRYSTALS", oldShop.getString("shop.ring_mana.icon-material"),
                "Icon PAPER cũ của Phụ Kiện phải tự cập nhật sang icon mới.");
        assertTrue(oldShop.isConfigurationSection("shop.util_trident"), "Mặt hàng mới phải được tự chép vào shop cũ.");
        assertFalse(oldShop.contains("shop.util_elytra"), "Elytra phải tự bị xóa khỏi shop cũ.");
        assertFalse(oldShop.contains("shop.mat_netherite_scrap"), "Mảnh Netherite phải tự bị xóa khỏi shop cũ.");
        assertFalse(oldShop.contains("shop.mat_netherite_ingot"), "Phôi Netherite phải tự bị xóa khỏi shop cũ.");
        assertTrue(oldShop.getConfigurationSection("shop").getKeys(false).size() >= 220);
        assertFalse(ConfigManager.mergeShopDefaults(oldShop, defShop), "Lần gọi merge thứ hai không được còn dirty.");
    }

    @Test
    void waystoneSanitizationAndRenamePreservesOrderAndBlocksDuplicates() {
        assertEquals("Nhà Chính", WaystoneManager.sanitizeWaystoneName("  <gold>Nhà   Chính</gold>  "));
        assertEquals("Cổng Nether", WaystoneManager.sanitizeWaystoneName("Cổng=Nether\n"));
        assertTrue(WaystoneManager.sanitizeWaystoneName("A".repeat(50)).length() <= WaystoneManager.MAX_NAME_LENGTH);
        assertEquals("", WaystoneManager.sanitizeWaystoneName("<red>   ===\n</red>"));

        Map<String, String> waystones = new LinkedHashMap<>();
        waystones.put("Điểm 1 (plains)", "world,10,64,20,0,0");
        waystones.put("Điểm 2 (forest)", "world,100,70,-50,0,0");
        waystones.put("Điểm 3 (desert)", "world,-200,68,300,0,0");

        assertTrue(WaystoneManager.renameWaystoneInMap(waystones, "Điểm 2 (forest)", "Nhà Chính"));
        assertEquals(List.of("Điểm 1 (plains)", "Nhà Chính", "Điểm 3 (desert)"), new ArrayList<>(waystones.keySet()),
                "Đổi tên Waystone phải giữ nguyên đúng thứ tự vị trí ô.");
        assertEquals("world,100,70,-50,0,0", waystones.get("Nhà Chính"));

        assertFalse(WaystoneManager.renameWaystoneInMap(waystones, "Điểm 1 (plains)", "nhà chính"),
                "Không được đổi tên trùng với Waystone khác (không phân biệt hoa thường).");
        assertFalse(WaystoneManager.renameWaystoneInMap(waystones, "Không tồn tại", "Test"));
    }

    @Test
    void weaponSpecsReflectActualDamageAndTitleFontScaleClamps() {
        assertEquals(12, CombatManager.getAllActiveWeaponSpecs().size(), "Phải có đúng 12 vũ khí & khiên Boss active.");
        CombatManager.WeaponSpec hel = CombatManager.getWeaponSpec("et_scythe_reaper");
        assertNotNull(hel);
        assertEquals(8.0, hel.actualBaseDamage(), 0.001, "Lưỡi Hái Hel (+7 modifier + 1 tay không) phải hiển thị 8.0 ST thực tế.");
        assertEquals(1.0, hel.actualAttackSpeed(), 0.001);

        CombatManager.WeaponSpec endless = CombatManager.getWeaponSpec("et_greatsword_endless");
        assertNotNull(endless);
        assertEquals(12.0, endless.actualBaseDamage(), 0.001);

        PlayerProfile p = new PlayerProfile(UUID.randomUUID(), "FontTester", 0, 100.0, true);
        assertEquals(0, p.getTitleFontScale());
        p.setTitleFontScale(2);
        assertEquals(2, p.getTitleFontScale());
        p.setTitleFontScale(99);
        assertEquals(3, p.getTitleFontScale());
        p.setTitleFontScale(-5);
        assertEquals(0, p.getTitleFontScale());

        assertEquals(vn.endlesstraveler.config.MessageManager.CHAPTER_FONT,
                vn.endlesstraveler.config.MessageManager.resolveFontForScale(0, false));
        assertEquals(vn.endlesstraveler.config.MessageManager.REGION_FONT,
                vn.endlesstraveler.config.MessageManager.resolveFontForScale(1, false));
        assertEquals(vn.endlesstraveler.config.MessageManager.FONT_SMALL,
                vn.endlesstraveler.config.MessageManager.resolveFontForScale(2, false));
        assertEquals(vn.endlesstraveler.config.MessageManager.FONT_TINY,
                vn.endlesstraveler.config.MessageManager.resolveFontForScale(3, false));
        assertEquals(vn.endlesstraveler.config.MessageManager.FONT_SMALL,
                vn.endlesstraveler.config.MessageManager.resolveFontForScale(1, true));
    }

    @Test
    void fishingRegistryWeightedSelectionAndRodCaps() throws Exception {
        try (InputStream fis = getClass().getClassLoader().getResourceAsStream("fishing/fish.yml");
             InputStream ris = getClass().getClassLoader().getResourceAsStream("fishing/rarities.yml");
             InputStream rodsIs = getClass().getClassLoader().getResourceAsStream("fishing/rods.yml");
             InputStream baitsIs = getClass().getClassLoader().getResourceAsStream("fishing/baits.yml")) {
            assertNotNull(fis, "fishing/fish.yml phải tồn tại");
            assertNotNull(ris, "fishing/rarities.yml phải tồn tại");
            assertNotNull(rodsIs, "fishing/rods.yml phải tồn tại");
            assertNotNull(baitsIs, "fishing/baits.yml phải tồn tại");

            YamlConfiguration fishCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(fis, StandardCharsets.UTF_8));
            YamlConfiguration rarCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(ris, StandardCharsets.UTF_8));
            YamlConfiguration rodCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(rodsIs, StandardCharsets.UTF_8));
            YamlConfiguration baitCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(baitsIs, StandardCharsets.UTF_8));

            ConfigurationSection fishSec = fishCfg.getConfigurationSection("fish");
            assertNotNull(fishSec);
            assertTrue(fishSec.getKeys(false).size() >= 20, "Phải có ít nhất 20 loài cá.");
            assertTrue(fishSec.contains("et_star_fish"), "Phải bảo toàn ID cũ et_star_fish.");
            assertTrue(fishSec.contains("et_twilight_carp"), "Phải bảo toàn ID cũ et_twilight_carp.");
            for (String fid : fishSec.getKeys(false)) {
                String friendly = OraxenHook.resolveFriendlyName(fid);
                assertFalse(friendly.contains("_"), "Cá " + fid + " phải có tên tiếng Việt: " + friendly);
            }
            assertEquals(6, rodCfg.getConfigurationSection("rods").getKeys(false).size(), "Phải có 6 Cần Câu RPG.");
            assertEquals(5, baitCfg.getConfigurationSection("baits").getKeys(false).size(), "Phải có 5 Mồi Câu.");
            assertEquals(5, rarCfg.getConfigurationSection("rarities").getKeys(false).size(), "Phải có 5 bậc độ hiếm cá.");
        }

        // Verify condition filtering & rod upgrade caps
        FishingManager.FishSpec riverFish = new FishingManager.FishSpec(
                "et_fish_oak_carp", "et_fish_oak_carp", "Cá Chép Gỗ Sồi", "", "COMMON", "RIVER", 18.0,
                List.of("NORMAL"), List.of("river"), -128, 320, "ANY", "ANY", 1.0, 1.0, "WATER",
                0.8, 3.5, 25.0, 0.0, List.of("fish_river"));
        FishingManager.FishSpec netherFish = new FishingManager.FishSpec(
                "et_fish_magma_cod", "et_fish_magma_cod", "Cá Tuyết Dung Nham", "", "RARE", "NETHER", 12.0,
                List.of("NETHER"), List.of(), -128, 320, "ANY", "ANY", 1.0, 1.0, "LAVA_OR_WATER",
                2.5, 8.5, 165.0, 0.0, List.of("fish_nether"));
        FishingManager.FishSpec legendFish = new FishingManager.FishSpec(
                "et_fish_galaxy_starfish", "et_fish_galaxy_starfish", "Sao Biển Ngân Hà", "", "LEGENDARY", "SPECIAL", 10.0,
                List.of("NORMAL"), List.of(), -128, 320, "ANY", "ANY", 1.8, 1.0, "WATER",
                5.0, 18.0, 650.0, 150.0, List.of("fish_legendary"));

        FishingManager.RodSpec lavaRod = new FishingManager.RodSpec(
                "et_rod_starlight", "Cần Câu Tinh Tú", 5, 0.18, 0.14, 0.14, 0.15, "NETHER", 1.35, true, 5, "");
        FishingManager.RodBranchSpec swiftBranch = new FishingManager.RodBranchSpec(
                "SWIFT", "Nhanh Nhạy", "", 0.0, 0.0, 0.0, 0.06, 0.0);
        FishingManager.EffectiveRodStats maxedSwift = FishingManager.computeRodEffectiveStats(lavaRod, swiftBranch, 10);
        assertEquals(5, maxedSwift.upgradeLevel(), "Cấp nâng cấp phải bị giới hạn theo maxUpgradeLevel.");
        assertTrue(maxedSwift.biteSpeedBonus() <= 0.35 + 0.0001, "Tốc độ cắn câu phải áp trần <= 35%.");

        FishingManager.FishingContext overworldCtx = new FishingManager.FishingContext(
                "NORMAL", "world", "river", 64, false, false, false, 3, 2, 0.0, maxedSwift, null);
        List<FishingManager.FishSpec> owValid = FishingManager.filterValidFish(overworldCtx, List.of(riverFish, netherFish, legendFish));
        assertTrue(owValid.contains(riverFish));
        assertTrue(owValid.contains(legendFish));
        assertFalse(owValid.contains(netherFish), "Cá Nether không thể xuất hiện ở Overworld.");

        FishingManager.FishingContext netherLavaCtx = new FishingManager.FishingContext(
                "NETHER", "world_nether", "nether_wastes", 40, false, false, true, 0, 0, 0.0, maxedSwift, null);
        assertTrue(FishingManager.matchesConditions(netherFish, netherLavaCtx), "Cần chịu nhiệt phải câu được cá Nether trong dung nham.");
        assertFalse(FishingManager.matchesConditions(riverFish, netherLavaCtx));

        // Verify sell value scales with weight and quality
        FishingManager.FishQualitySpec poorQ = new FishingManager.FishQualitySpec("POOR", "Kém", 12, 0.75, -10);
        FishingManager.FishQualitySpec pristineQ = new FishingManager.FishQualitySpec("PRISTINE", "Hoàn Hảo", 4, 2.10, 18);
        double lowVal = FishingManager.computeFishSellValue(riverFish, 0.9, poorQ);
        double highVal = FishingManager.computeFishSellValue(riverFish, 3.4, pristineQ);
        assertTrue(highVal > lowVal * 3.0, "Cá nặng phẩm chất Hoàn Hảo phải bán giá cao hơn hẳn cá nhỏ Kém.");

        // Verify weighted selection & Legendary maxEffectiveShare cap
        Map<String, FishingManager.RaritySpec> rarMap = Map.of(
                "COMMON", new FishingManager.RaritySpec("COMMON", "Phổ Thông", "<white>", 55.0, 1.0, 4, 5.0, 1.0),
                "LEGENDARY", new FishingManager.RaritySpec("LEGENDARY", "Huyền Thoại", "<gold>", 1.5, 6.0, 45, 25.0, 0.12)
        );
        Random seeded = new Random(12345L);
        int legCount = 0;
        for (int i = 0; i < 1000; i++) {
            FishingManager.FishSpec picked = FishingManager.selectWeightedSpecies(owValid, rarMap, overworldCtx, seeded);
            assertNotNull(picked);
            if ("LEGENDARY".equals(picked.rarity())) legCount++;
        }
        assertTrue(legCount < 160, "Tỉ lệ cá Huyền Thoại thực tế phải được kiểm soát dưới trần (hiện: " + legCount + "/1000)");
    }

    @Test
    void cookingRegistryQualityScoringAndDiminishingReturns() throws Exception {
        try (InputStream iis = getClass().getClassLoader().getResourceAsStream("cooking/ingredients.yml");
             InputStream ris = getClass().getClassLoader().getResourceAsStream("cooking/recipes.yml");
             InputStream qis = getClass().getClassLoader().getResourceAsStream("cooking/quality.yml");
             InputStream bis = getClass().getClassLoader().getResourceAsStream("cooking/buffs.yml")) {
            assertNotNull(iis);
            assertNotNull(ris);
            assertNotNull(qis);
            assertNotNull(bis);

            YamlConfiguration recCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(ris, StandardCharsets.UTF_8));
            YamlConfiguration buffCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(bis, StandardCharsets.UTF_8));
            ConfigurationSection rSec = recCfg.getConfigurationSection("recipes");
            ConfigurationSection bSec = buffCfg.getConfigurationSection("buffs");
            assertNotNull(rSec);
            assertNotNull(bSec);
            assertTrue(rSec.getKeys(false).size() >= 20, "Phải có ít nhất 20 công thức nấu ăn thế giới.");

            // Legacy 5 dishes preserved
            for (String legacy : List.of("stew_traveler", "honey_cake", "dish_herb_soup", "dish_star_feast", "dish_dragon_steak")) {
                assertTrue(rSec.contains(legacy), "Phải bảo toàn công thức cũ: " + legacy);
            }
            // All recipe buffs exist and all result items have Vietnamese names
            for (String rid : rSec.getKeys(false)) {
                String resId = rSec.getString(rid + ".result-item-id", "");
                String buffId = rSec.getString(rid + ".buff-id", "");
                assertFalse(OraxenHook.resolveFriendlyName(resId).contains("_"),
                        "Món ăn " + resId + " phải có tên tiếng Việt.");
                if (!buffId.isEmpty()) {
                    assertTrue(bSec.contains(buffId), "Buff " + buffId + " của công thức " + rid + " thiếu trong buffs.yml");
                }
            }
        }

        // Verify Vietnamese names for stations, tools & prepped ingredients
        for (String id : List.of("et_station_cooking_pot", "et_station_grill", "et_station_cutting_board",
                "et_cooking_tool_knife", "et_cooking_tool_ladle", "et_ingredient_fish_fillet",
                "et_ingredient_chopped_veg", "et_ingredient_herb_blend", "et_ingredient_sea_salt", "et_ingredient_spice_mix")) {
            String name = OraxenHook.resolveFriendlyName(id);
            assertNotEquals(id, name);
            assertFalse(name.contains("_"));
        }

        assertEquals(0, CookingManager.HeatLevel.NONE.rank());
        assertEquals(1, CookingManager.HeatLevel.LOW.rank());
        assertEquals(2, CookingManager.HeatLevel.MEDIUM.rank());
        assertEquals(3, CookingManager.HeatLevel.HIGH.rank());
        assertEquals(CookingManager.StationType.COOKING_POT, CookingManager.StationType.fromString("COOKING_POT"));
        assertEquals(CookingManager.StationType.GRILL, CookingManager.StationType.fromString("GRILL"));
        assertEquals(CookingManager.StationType.CUTTING_BOARD, CookingManager.StationType.fromString("CUTTING_BOARD"));

        for (CookingManager.StationType st : CookingManager.StationType.values()) {
            float scale = CookingStationManager.stationDisplayScale(st);
            double yOff = CookingStationManager.stationDisplayYOffset(st);
            double bottomY = yOff - 0.5 * scale;
            assertTrue(bottomY >= 0.0 && bottomY <= 0.01,
                    "Model 3D của " + st + " phải đặt sát mặt block (không chìm xuống đất), bottomY=" + bottomY);
            assertTrue(CookingStationManager.stationHitboxWidth(st) >= 0.7f, "Hitbox width quá nhỏ cho " + st);
            assertTrue(CookingStationManager.stationHitboxHeight(st) >= 0.12f, "Hitbox height quá nhỏ cho " + st);
            assertTrue(CookingStationManager.stationTextYOffset(st) > CookingStationManager.stationHitboxHeight(st),
                    "Hologram phải nằm trên hitbox cho " + st);
        }
    }

    @Test
    void witchHatMagicForgeCooldownReductionAndCustomEnchantSupport() {
        // 1. Witch Hat has 15% CDR while other crowns default to 0%
        Map<String, CrownManager.CrownSpec> crowns = new LinkedHashMap<>();
        CrownManager.registerDefaultSpecs(crowns);
        CrownManager.CrownSpec witch = crowns.get("et_hat_witch");
        assertNotNull(witch);
        assertEquals(0.15, witch.cooldownReduction(), 0.0001);
        assertEquals(0.0, crowns.get("et_crown_overlord").cooldownReduction(), 0.0001);

        // 2. Magic items (spellbooks + staffs) gain +3% CDR per Forge level up to -30% at +10
        assertTrue(ForgeManager.isMagicItem("et_spellbook_fire"));
        assertTrue(ForgeManager.isMagicItem("et_spellbook_holy"));
        assertTrue(ForgeManager.isMagicItem("et_staff_lich"));
        assertFalse(ForgeManager.isMagicItem("et_greatsword_endless"));
        assertFalse(ForgeManager.isMagicItem("et_scythe_reaper"));
        assertEquals(0, ForgeManager.getBonusCooldownReductionPercent(0));
        assertEquals(15, ForgeManager.getBonusCooldownReductionPercent(5));
        assertEquals(30, ForgeManager.getBonusCooldownReductionPercent(10));
        assertEquals(30, ForgeManager.getBonusCooldownReductionPercent(15));

        // 3. Cooldown reduction formula, stacking, 50% hard cap & 500ms floor
        assertEquals(10_000L, SpellManager.computeEffectiveCooldownMs(10, 0.0));
        assertEquals(8_500L, SpellManager.computeEffectiveCooldownMs(10, 0.15));
        assertEquals(5_500L, SpellManager.computeEffectiveCooldownMs(10, 0.45));
        assertEquals(5_000L, SpellManager.computeEffectiveCooldownMs(10, 0.80)); // capped at 50%
        assertEquals(500L, SpellManager.computeEffectiveCooldownMs(1, 0.50));   // floor 500ms
        assertEquals("2.6", SpellManager.formatCooldownLabel(2550L));
        assertEquals("3", SpellManager.formatCooldownLabel(3000L));

        // 4. Custom equipment enchanting classification & proxy materials
        assertTrue(CustomEnchantListener.isEnchantableEquipment("et_scythe_reaper", Material.NETHERITE_HOE));
        assertTrue(CustomEnchantListener.isEnchantableEquipment("et_staff_lich", Material.BLAZE_ROD));
        assertTrue(CustomEnchantListener.isEnchantableEquipment("et_hat_witch", Material.PAPER));
        assertTrue(CustomEnchantListener.isEnchantableEquipment("et_crown_overlord", Material.PAPER));
        assertTrue(CustomEnchantListener.isEnchantableEquipment("et_greatsword_endless", Material.NETHERITE_SWORD));
        assertTrue(CustomEnchantListener.isEnchantableEquipment("et_rod_void", Material.FISHING_ROD));
        assertFalse(CustomEnchantListener.isEnchantableEquipment("et_spellbook_fire", Material.ENCHANTED_BOOK));
        assertFalse(CustomEnchantListener.isEnchantableEquipment("et_ring_mana", Material.PAPER));
        assertFalse(CustomEnchantListener.isEnchantableEquipment("et_fish_dragonfish", Material.SALMON));

        assertEquals(Material.DIAMOND_SWORD, CustomEnchantListener.resolveEnchantProxyMaterial("et_scythe_reaper", Material.NETHERITE_HOE));
        assertEquals(Material.DIAMOND_SWORD, CustomEnchantListener.resolveEnchantProxyMaterial("et_staff_lich", Material.BLAZE_ROD));
        assertEquals(Material.DIAMOND_HELMET, CustomEnchantListener.resolveEnchantProxyMaterial("et_hat_witch", Material.PAPER));
        assertEquals(Material.DIAMOND_HELMET, CustomEnchantListener.resolveEnchantProxyMaterial("et_crown_starlight", Material.PAPER));
        assertNull(CustomEnchantListener.resolveEnchantProxyMaterial("et_greatsword_endless", Material.NETHERITE_SWORD));
        assertNull(CustomEnchantListener.resolveEnchantProxyMaterial("et_hammer_mjolnir", Material.MACE));
        assertNull(CustomEnchantListener.resolveEnchantProxyMaterial("et_rod_ocean", Material.FISHING_ROD));

        assertTrue(CustomEnchantListener.isZeroDurability(Material.PAPER));
        assertTrue(CustomEnchantListener.isZeroDurability(Material.BLAZE_ROD));
        assertFalse(CustomEnchantListener.isZeroDurability(Material.NETHERITE_HOE));

        // 5. Fishing & Cooking Xu (Coin) rewards
        assertEquals(1, FishingManager.computeCatchCoinReward("COMMON", "NORMAL", false));
        assertEquals(2, FishingManager.computeCatchCoinReward("RARE", "GOOD", false));
        assertEquals(4, FishingManager.computeCatchCoinReward("EPIC", "PERFECT", false));
        assertEquals(8, FishingManager.computeCatchCoinReward("LEGENDARY", "PERFECT", true));

        assertEquals(1, CookingManager.computeCookCoinReward("NORMAL", true));
        assertEquals(0, CookingManager.computeCookCoinReward("BURNT", false));
        assertEquals(1, CookingManager.computeCookCoinReward("NORMAL", false));
        assertEquals(2, CookingManager.computeCookCoinReward("GOOD", false));
        assertEquals(3, CookingManager.computeCookCoinReward("EXCELLENT", false));
        assertEquals(5, CookingManager.computeCookCoinReward("LEGENDARY", false));

        // 6. Forge vanilla/datapack base damage resolution & Relic Pouch sizing
        assertEquals(8.0, ForgeManager.resolveVanillaBaseDamage(Material.NETHERITE_SWORD), 0.001);
        assertEquals(10.0, ForgeManager.resolveVanillaBaseDamage(Material.NETHERITE_AXE), 0.001);
        assertEquals(9.0, ForgeManager.resolveVanillaBaseDamage(Material.TRIDENT), 0.001);
        assertEquals(0.0, ForgeManager.resolveVanillaBaseDamage(Material.BOW), 0.001);
        assertEquals(18, vn.endlesstraveler.manager.DatapackRelicManager.RELIC_POUCH_SIZE);
    }

    @Test
    void hiddenRecipeDiscoveryAndFishTrophySystem() throws Exception {
        // 1. Validate 24 recipes, 20 buffs, 4 hidden recipes & zero multiset collisions
        try (InputStream ris = getClass().getClassLoader().getResourceAsStream("cooking/recipes.yml");
             InputStream bis = getClass().getClassLoader().getResourceAsStream("cooking/buffs.yml");
             InputStream his = getClass().getClassLoader().getResourceAsStream("cooking/hidden_recipes.yml");
             InputStream fis = getClass().getClassLoader().getResourceAsStream("fishing/fish.yml");
             InputStream tis = getClass().getClassLoader().getResourceAsStream("fishing/trophy.yml")) {
            assertNotNull(ris);
            assertNotNull(bis);
            assertNotNull(his);
            assertNotNull(fis);
            assertNotNull(tis);

            YamlConfiguration recCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(ris, StandardCharsets.UTF_8));
            YamlConfiguration buffCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(bis, StandardCharsets.UTF_8));
            YamlConfiguration hidCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(his, StandardCharsets.UTF_8));
            YamlConfiguration fishCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(fis, StandardCharsets.UTF_8));
            YamlConfiguration trpCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(tis, StandardCharsets.UTF_8));

            ConfigurationSection rSec = recCfg.getConfigurationSection("recipes");
            ConfigurationSection bSec = buffCfg.getConfigurationSection("buffs");
            ConfigurationSection hSec = hidCfg.getConfigurationSection("hidden-recipes");
            ConfigurationSection fSec = fishCfg.getConfigurationSection("fish");
            assertNotNull(rSec);
            assertNotNull(bSec);
            assertNotNull(hSec);
            assertNotNull(fSec);

            assertTrue(rSec.getKeys(false).size() >= 28, "Phải có đủ >= 28 công thức (24 cá/truyền thống + 4 Farm-to-Table).");
            assertTrue(bSec.getKeys(false).size() >= 24, "Phải có đủ >= 24 buff ẩm thực.");
            assertTrue(hSec.getKeys(false).size() >= 5, "Phải có đủ >= 5 công thức bí mật (4 cá + Salad Ánh Sao).");

            Set<String> signatures = new HashSet<>();
            for (String rid : rSec.getKeys(false)) {
                String station = rSec.getString(rid + ".station", "COOKING_POT");
                List<String> ings = new ArrayList<>(rSec.getStringList(rid + ".ingredients"));
                Collections.sort(ings);
                String sig = station + "::" + String.join("+", ings);
                assertTrue(signatures.add(sig), "Trùng tổ hợp nguyên liệu ở công thức: " + rid);
            }

            for (String hid : hSec.getKeys(false)) {
                String recId = hSec.getString(hid + ".recipe-id", "");
                String resId = hSec.getString(hid + ".result-item-id", "");
                assertTrue(rSec.contains(recId), "Hidden recipe " + hid + " phải tồn tại trong recipes.yml");
                assertTrue(rSec.getBoolean(recId + ".hidden", false), "Recipe " + recId + " phải bật hidden: true");
                assertFalse(OraxenHook.resolveFriendlyName(resId).contains("_"), "Thiếu tên tiếng Việt cho " + resId);
                for (Map<?, ?> reqFish : hSec.getMapList(hid + ".discovery.required-fish")) {
                    String fid = String.valueOf(reqFish.get("item-id"));
                    assertTrue(fSec.contains(fid), "Hidden recipe " + hid + " tham chiếu cá không hợp lệ: " + fid);
                }
            }

            assertTrue(trpCfg.getBoolean("fish-trophy.enabled", false));
            assertEquals("et_fish_trophy_stand", trpCfg.getString("fish-trophy.stands.floor.item-id"));
            assertEquals("et_fish_trophy_wall", trpCfg.getString("fish-trophy.stands.wall.item-id"));

            for (String easterId : List.of(
                    "et_fish_easter_crown_koi", "et_fish_easter_lantern_angler",
                    "et_fish_easter_crystal_octopus", "et_fish_easter_phoenix_betta")) {
                assertTrue(fSec.contains(easterId), "Thiếu loài cá Easter Egg 3D trong fish.yml: " + easterId);
                assertTrue(trpCfg.contains("easter-egg-fish-models.fish." + easterId),
                        "Thiếu cấu hình trưng bày 3D trong trophy.yml: " + easterId);
                String vnName = OraxenHook.resolveFriendlyName(easterId);
                assertNotEquals(easterId, vnName);
                assertFalse(vnName.contains("_"), "Tên có gạch dưới: " + vnName);
                assertNotEquals(Material.BOOK, OraxenHook.resolveFallbackMaterial(easterId));
            }
        }

        // 2. Verify Vietnamese names & fallback materials for all 6 new Oraxen items
        for (String id : List.of(
                "et_food_star_feast_secret", "et_food_twilight_banquet_secret",
                "et_food_galaxy_banquet_secret", "et_food_abyss_dragonfish_secret",
                "et_fish_trophy_stand", "et_fish_trophy_wall")) {
            String vn = OraxenHook.resolveFriendlyName(id);
            assertNotEquals(id, vn);
            assertFalse(vn.contains("_"), "Tên có gạch dưới: " + vn);
            assertNotEquals(Material.BOOK, OraxenHook.resolveFallbackMaterial(id), "Phải có fallback material riêng cho " + id);
        }

        // 3. Test Hidden Recipe AND condition evaluator (level + target fish + quality + biome/time/weather)
        var twilightRule = new CookingManager.HiddenRecipeRule(
                "twilight_banquet_secret", "et_food_twilight_banquet_secret", "Tiệc Mộ Quang Bí Ẩn",
                true, 7,
                List.of(new CookingManager.FishRequirement("et_twilight_carp", "EPIC", "FINE")),
                "", "", List.of(), List.of(), "ANY", "ANY", "",
                true, true, "hint", "title", "msg", true
        );
        var fineCarp = new FishingManager.CodexEntry("et_twilight_carp", 1000L, 1, 6.5, "FINE");
        var poorCarp = new FishingManager.CodexEntry("et_twilight_carp", 1000L, 1, 4.0, "POOR");

        assertFalse(CookingManager.evaluateHiddenRule(twilightRule, 6, Map.of("et_twilight_carp", fineCarp), null, Set.of()),
                "Không được mở khóa khi chưa đủ Cooking Level 7.");
        assertFalse(CookingManager.evaluateHiddenRule(twilightRule, 8, Map.of(), null, Set.of()),
                "Không được mở khóa khi đủ Level nhưng chưa câu được cá mục tiêu.");
        assertFalse(CookingManager.evaluateHiddenRule(twilightRule, 8, Map.of("et_twilight_carp", poorCarp), null, Set.of()),
                "Không được mở khóa khi cá chưa đạt phẩm chất tối thiểu FINE.");
        assertTrue(CookingManager.evaluateHiddenRule(twilightRule, 7, Map.of("et_twilight_carp", fineCarp), null, Set.of()),
                "Phải mở khóa khi đủ đồng thời Cooking Level 7 và từng câu cá đạt FINE.");

        var nightSwampRule = new CookingManager.HiddenRecipeRule(
                "test_cond", "et_food_test", "Test", true, 5,
                List.of(new CookingManager.FishRequirement("et_star_fish", "RARE", "NORMAL")),
                "RARE", "NORMAL", List.of("swamp"), List.of("NORMAL"), "NIGHT", "RAIN", "",
                true, true, "", "", "", true
        );
        var validCtx = new CookingManager.DiscoveryCheckContext("et_star_fish", "RARE", "NORMAL", "NORMAL", "mangrove_swamp", true, true);
        var dayCtx = new CookingManager.DiscoveryCheckContext("et_star_fish", "RARE", "NORMAL", "NORMAL", "mangrove_swamp", false, true);
        assertTrue(CookingManager.evaluateHiddenRule(nightSwampRule, 5, Map.of(), validCtx, Set.of()));
        assertFalse(CookingManager.evaluateHiddenRule(nightSwampRule, 5, Map.of(), dayCtx, Set.of()));

        // 4. Test FishTrophyManager geometry, permissions & safe fallback serialization
        assertEquals(0.501, FishTrophyManager.standDisplayYOffset(FishTrophyManager.StandType.FLOOR), 0.0001);
        assertTrue(FishTrophyManager.isHorizontalFace(org.bukkit.block.BlockFace.NORTH));
        assertFalse(FishTrophyManager.isHorizontalFace(org.bukkit.block.BlockFace.UP));
        assertEquals(180f, FishTrophyManager.facingYawDegrees(org.bukkit.block.BlockFace.NORTH));
        assertEquals(-90f, FishTrophyManager.facingYawDegrees(org.bukkit.block.BlockFace.EAST));

        UUID owner = UUID.randomUUID();
        UUID stranger = UUID.randomUUID();
        UUID admin = UUID.randomUUID();
        var stand = new FishTrophyManager.TrophyStand("trp_test", "world", 10, 64, 10,
                org.bukkit.block.BlockFace.NORTH, FishTrophyManager.StandType.FLOOR, owner, "Owner", 1000L);
        assertTrue(FishTrophyManager.canModifyStand(stand, owner, false, true, true));
        assertFalse(FishTrophyManager.canModifyStand(stand, stranger, false, true, true));
        assertTrue(FishTrophyManager.canModifyStand(stand, admin, true, true, true));
        assertFalse(FishTrophyManager.canModifyStand(stand, admin, true, true, false));
        assertNull(FishTrophyManager.deserializeMetadata(""));
        assertNull(FishTrophyManager.deserializeMetadata("corrupt_base64!"));

        // 5. Test Cake-style placeable 3D Feast helper math
        assertTrue(FeastDisplayManager.isPlaceableFeast("et_food_star_feast_secret"));
        assertTrue(FeastDisplayManager.isPlaceableFeast("et_food_twilight_banquet_secret"));
        assertTrue(FeastDisplayManager.isPlaceableFeast("et_food_galaxy_banquet_secret"));
        assertTrue(FeastDisplayManager.isPlaceableFeast("et_food_abyss_dragonfish_secret"));
        assertFalse(FeastDisplayManager.isPlaceableFeast("et_fish_dragonfish"));
        assertEquals(1.0f, FeastDisplayManager.scaleForServings(4, 4), 0.001f);
        assertEquals(0.775f, FeastDisplayManager.scaleForServings(1, 4), 0.001f);
        for (int s = 1; s <= 4; s++) {
            float sc = FeastDisplayManager.scaleForServings(s, 4);
            double yOff = FeastDisplayManager.displayYOffset(s, 4);
            assertTrue(yOff - 0.5 * sc >= 0.0, "Đĩa thức ăn phải nằm sát mặt bàn với s=" + s);
        }
    }

    @Test
    void farmingSystemConfigsGrowthGradesAndSprinklers() throws Exception {
        try (InputStream cis = getClass().getClassLoader().getResourceAsStream("farming/crops.yml");
             InputStream mis = getClass().getClassLoader().getResourceAsStream("farming/machines.yml")) {
            assertNotNull(cis, "farming/crops.yml phải tồn tại");
            assertNotNull(mis, "farming/machines.yml phải tồn tại");

            YamlConfiguration cropCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(cis, StandardCharsets.UTF_8));
            YamlConfiguration machCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(mis, StandardCharsets.UTF_8));

            ConfigurationSection cSec = cropCfg.getConfigurationSection("crops");
            ConfigurationSection gSec = cropCfg.getConfigurationSection("grades");
            ConfigurationSection fSec = cropCfg.getConfigurationSection("fertilizers");
            ConfigurationSection sSec = machCfg.getConfigurationSection("sprinklers");
            assertNotNull(cSec);
            assertNotNull(gSec);
            assertNotNull(fSec);
            assertNotNull(sSec);

            assertEquals(10, cSec.getKeys(false).size(), "Phase 1 phải có đủ 10 giống cây.");
            assertEquals(5, gSec.getKeys(false).size(), "Phải có đúng 5 bậc chất lượng nông sản.");
            assertEquals(3, fSec.getKeys(false).size(), "Phải có đúng 3 loại phân bón.");
            assertEquals(4, sSec.getKeys(false).size(), "Phải có đúng 4 cấp máy tưới.");

            for (String cid : cSec.getKeys(false)) {
                String seedId = cSec.getString(cid + ".seed-item-id", "");
                String prodId = cSec.getString(cid + ".produce-item-id", "");
                assertFalse(OraxenHook.resolveFriendlyName(seedId).contains("_"), "Seed thiếu tên VN: " + seedId);
                assertFalse(OraxenHook.resolveFriendlyName(prodId).contains("_"), "Produce thiếu tên VN: " + prodId);
                assertNotEquals(Material.BOOK, OraxenHook.resolveFallbackMaterial(seedId));
                assertNotEquals(Material.BOOK, OraxenHook.resolveFallbackMaterial(prodId));
            }
            for (String sid : List.of("et_sprinkler_wood", "et_sprinkler_copper", "et_sprinkler_crystal", "et_sprinkler_starlight", "et_compost_bin")) {
                assertFalse(OraxenHook.resolveFriendlyName(sid).contains("_"), "Machine thiếu tên VN: " + sid);
                assertNotEquals(Material.BOOK, OraxenHook.resolveFallbackMaterial(sid));
            }
        }

        long t0 = 1_000_000L;
        assertEquals(0, FarmingManager.computeStage(t0, t0, 400L, true, 0.0, 0, false));
        assertEquals(1, FarmingManager.computeStage(t0 + 100_000L, t0, 400L, true, 0.0, 0, false));
        assertEquals(2, FarmingManager.computeStage(t0 + 200_000L, t0, 400L, true, 0.0, 0, false));
        assertEquals(3, FarmingManager.computeStage(t0 + 300_000L, t0, 400L, true, 0.0, 0, false));
        assertEquals(4, FarmingManager.computeStage(t0 + 400_000L, t0, 400L, true, 0.0, 0, false));
        assertEquals(2, FarmingManager.computeStage(t0, t0, 400L, true, 0.0, 2, true),
                "Cây regrow sau khi hái không được lùi thấp hơn regrowStage.");

        assertTrue(FarmingManager.isWithinSprinklerRadius(10, 10, 12, 8, 2));
        assertFalse(FarmingManager.isWithinSprinklerRadius(10, 10, 13, 10, 2));
        assertTrue(FarmingManager.isValidSoilForWaterGroup(Material.WATER, "AQUATIC"));
        assertFalse(FarmingManager.isValidSoilForWaterGroup(Material.FARMLAND, "AQUATIC"));
        assertTrue(FarmingManager.isValidSoilForWaterGroup(Material.FARMLAND, "NORMAL_WATER"));
        assertTrue(FarmingManager.computeXpForNextLevel(5) > FarmingManager.computeXpForNextLevel(1));

        Random rng = new Random(42L);
        int highGrades = 0;
        for (int i = 0; i < 100; i++) {
            String g = FarmingManager.rollCropGrade(true, true, 0.35, 9, rng);
            if ("EXCELLENT".equals(g) || "PERFECT".equals(g)) highGrades++;
        }
        assertTrue(highGrades >= 40, "Đủ nước + phân Tinh Tú + Lv.9 phải cho nhiều nông sản Cao Cấp/Hoàn Hảo, thực tế=" + highGrades);
        assertTrue(FarmingManager.isOpenCollaborativeFarm(), "Nông trại phải bật chế độ mở chung (không khóa chủ sở hữu).");
    }

    @Test
    void ranchingSystemFarmDishesAndLeisureQuests() throws Exception {
        try (InputStream ris = getClass().getClassLoader().getResourceAsStream("ranching/ranching.yml");
             InputStream recIs = getClass().getClassLoader().getResourceAsStream("cooking/recipes.yml");
             InputStream qIs = getClass().getClassLoader().getResourceAsStream("quests.yml")) {
            assertNotNull(ris, "ranching/ranching.yml phải tồn tại");
            assertNotNull(recIs);
            assertNotNull(qIs);

            YamlConfiguration ranchCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(ris, StandardCharsets.UTF_8));
            YamlConfiguration recCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(recIs, StandardCharsets.UTF_8));
            YamlConfiguration qCfg = YamlConfiguration.loadConfiguration(new InputStreamReader(qIs, StandardCharsets.UTF_8));

            ConfigurationSection aSec = ranchCfg.getConfigurationSection("animals");
            ConfigurationSection sSec = ranchCfg.getConfigurationSection("stations");
            assertNotNull(aSec);
            assertNotNull(sSec);
            assertEquals(5, aSec.getKeys(false).size(), "Phải hỗ trợ đúng 5 loài vật nuôi vanilla.");
            assertEquals(3, sSec.getKeys(false).size(), "Phải có 3 thiết bị chăn nuôi 3D (2 Máng ăn + 1 Máng nước).");

            for (String dishId : List.of("food_cabbage_soup", "food_herb_omelette", "food_farm_steak", "starlight_salad_secret")) {
                assertTrue(recCfg.contains("recipes." + dishId), "Thiếu công thức Farm-to-Table: " + dishId);
            }
            for (String itemId : List.of("et_farm_registry", "et_feeder_wood", "et_feeder_iron", "et_animal_water_trough",
                    "et_animal_egg", "et_animal_milk", "et_animal_wool",
                    "et_food_cabbage_soup", "et_food_herb_omelette", "et_food_farm_steak", "et_food_starlight_salad_secret")) {
                String vn = OraxenHook.resolveFriendlyName(itemId);
                assertFalse(vn.contains("_"), "Thiếu tên tiếng Việt cho " + itemId);
            }

            ConfigurationSection farmQuests = qCfg.getConfigurationSection("chapters.leisure_farming.quests");
            assertNotNull(farmQuests, "Phải có chương LEISURE leisure_farming trong quests.yml.");
            assertEquals(6, farmQuests.getKeys(false).size(), "Phải có đủ 6 nhiệm vụ LEISURE Farming/Ranching.");
        }

        // Strict Pet vs Livestock separation
        for (var animal : List.of(org.bukkit.entity.EntityType.COW, org.bukkit.entity.EntityType.SHEEP,
                org.bukkit.entity.EntityType.PIG, org.bukkit.entity.EntityType.CHICKEN, org.bukkit.entity.EntityType.RABBIT)) {
            assertTrue(RanchingManager.isSupportedLivestock(animal));
        }
        for (var pet : List.of(org.bukkit.entity.EntityType.ALLAY, org.bukkit.entity.EntityType.WOLF,
                org.bukkit.entity.EntityType.FOX, org.bukkit.entity.EntityType.BREEZE)) {
            assertFalse(RanchingManager.isSupportedLivestock(pet), "Không được biến Pet " + pet + " thành gia súc.");
        }

        // Species feed whitelist
        assertTrue(RanchingManager.isValidFeedForAnimal(org.bukkit.entity.EntityType.COW, Material.WHEAT));
        assertFalse(RanchingManager.isValidFeedForAnimal(org.bukkit.entity.EntityType.COW, Material.CARROT));
        assertTrue(RanchingManager.isValidFeedForAnimal(org.bukkit.entity.EntityType.CHICKEN, Material.WHEAT_SEEDS));
        assertTrue(RanchingManager.isValidFeedForAnimal(org.bukkit.entity.EntityType.PIG, Material.CARROT));

        // Controlled breeding constraints (fed + watered + off cooldown + below cap)
        long now = 5_000_000L;
        assertTrue(RanchingManager.canBreedPair(true, true, true, true, true, true, now, 0L, 0L, 1_500_000L, 6, 16));
        assertFalse(RanchingManager.canBreedPair(true, true, true, true, false, true, now, 0L, 0L, 1_500_000L, 6, 16));
        assertFalse(RanchingManager.canBreedPair(true, true, true, true, true, true, now, now - 10_000L, 0L, 1_500_000L, 6, 16));
        assertFalse(RanchingManager.canBreedPair(true, true, true, true, true, true, now, 0L, 0L, 1_500_000L, 16, 16));
        assertTrue(RanchingManager.isOpenCollaborativeRanch(), "Chăn nuôi phải bật chế độ mở chung (không khóa chủ sở hữu).");
    }

    @Test
    void villagersAreProtectedFromSkillsWhileHostileUndeadAreNot() {
        assertTrue(SpellManager.isProtectedVillagerType(org.bukkit.entity.EntityType.VILLAGER));
        assertTrue(SpellManager.isProtectedVillagerType(org.bukkit.entity.EntityType.WANDERING_TRADER));
        assertFalse(SpellManager.isProtectedVillagerType(org.bukkit.entity.EntityType.ZOMBIE_VILLAGER));
        assertFalse(SpellManager.isProtectedVillagerType(org.bukkit.entity.EntityType.PILLAGER));
        assertFalse(SpellManager.isProtectedVillagerType(org.bukkit.entity.EntityType.ZOMBIE));
        assertFalse(SpellManager.isProtectedVillagerType(null));
    }
}
