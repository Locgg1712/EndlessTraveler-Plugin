package vn.endlesstraveler;

import dev.triumphteam.gui.guis.Gui;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import vn.endlesstraveler.hook.OraxenHook;
import vn.endlesstraveler.manager.RecipeManager;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.PlayerProfile;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EndlessTravelerTest {

    @Test
    void all21RecipesMappedToValidDistinctQuests() throws Exception {
        Map<String, String> map = RecipeManager.QUEST_UNLOCK_MAP;
        assertEquals(21, map.size(), "Phải có đủ 21 công thức chế tạo.");

        Set<String> uniqueQuests = new HashSet<>(map.values());
        assertEquals(21, uniqueQuests.size(), "Mỗi vật phẩm chế tạo phải gắn với 1 nhiệm vụ cốt truyện riêng.");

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
    void all21CraftablesHaveUniqueVietnameseNames() {
        Set<String> names = new HashSet<>();
        for (String itemId : RecipeManager.QUEST_UNLOCK_MAP.keySet()) {
            String friendly = OraxenHook.resolveFriendlyName(itemId);
            assertNotEquals(itemId, friendly, "Vật phẩm " + itemId + " chưa có tên riêng tiếng Việt.");
            assertFalse(friendly.isBlank());
            assertTrue(names.add(friendly), "Tên riêng bị trùng: " + friendly);
        }
        assertEquals(21, names.size());
    }

    @Test
    void storylineUnlockProgressionAndLibrariesPresent() {
        PlayerProfile profile = new PlayerProfile(UUID.randomUUID(), "LuKhachTest", 5, 100.0, true);
        String orbQuest = RecipeManager.QUEST_UNLOCK_MAP.get("et_orb_rebirth");
        String bladeQuest = RecipeManager.QUEST_UNLOCK_MAP.get("et_blade_origin");

        assertEquals("q1_guardian", orbQuest);
        assertEquals("q1_wood", bladeQuest);
        assertFalse(profile.getClaimedQuests().contains(bladeQuest));
        assertFalse(profile.getClaimedQuests().contains(orbQuest));

        profile.getClaimedQuests().add(bladeQuest);
        assertTrue(profile.getClaimedQuests().contains(bladeQuest));
        assertFalse(profile.getClaimedQuests().contains(orbQuest));

        assertNotNull(Gui.class, "Triumph GUI library phải khả dụng.");
        assertNotNull(MockBukkit.class, "MockBukkit library phải khả dụng.");
    }
}
