package vn.endlesstraveler;

import dev.triumphteam.gui.guis.Gui;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import vn.endlesstraveler.hook.OraxenHook;
import vn.endlesstraveler.listener.CustomItemProtectionListener;
import vn.endlesstraveler.listener.PlayerActivityListener;
import vn.endlesstraveler.manager.AccessoryManager;
import vn.endlesstraveler.manager.CombatManager;
import vn.endlesstraveler.manager.DungeonBossManager;
import vn.endlesstraveler.manager.ForgeManager;
import vn.endlesstraveler.manager.QuestManager;
import vn.endlesstraveler.manager.RecipeManager;
import vn.endlesstraveler.manager.RegionTitleManager;
import vn.endlesstraveler.manager.RetiredItemRecallManager;
import vn.endlesstraveler.manager.SurvivalManager;
import vn.endlesstraveler.model.ElementType;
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
            assertTrue(sec.contains("fish_carp"), "Shop phải thu mua Cá Chép Mộ Quang.");
            for (String key : sec.getKeys(false)) {
                String itemId = sec.getString(key + ".item-id", "");
                boolean buyable = sec.getBoolean(key + ".buyable", true);
                assertFalse(itemId.startsWith("et_summon_"), "Shop không được bán Đá Triệu Hồi: " + itemId);
                assertNotEquals("et_upgrade_stone", itemId, "Shop không được bán Đá Tinh Luyện.");
                assertFalse(ALL_WEAPONS_AND_SHIELDS.contains(itemId), "Shop không được bán vũ khí/khiên: " + itemId);
                if (buyable) {
                    assertTrue(sec.getDouble(key + ".vault-price", 0.0) > 0.0 || sec.getInt(key + ".coins-price", 0) > 0,
                            "Shop item mở bán phải có giá > 0: " + key);
                } else {
                    assertTrue(sec.getDouble(key + ".sell-vault", 0.0) > 0.0,
                            "Shop item chỉ thu mua phải có giá bán lại > 0: " + key);
                }
            }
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
}
