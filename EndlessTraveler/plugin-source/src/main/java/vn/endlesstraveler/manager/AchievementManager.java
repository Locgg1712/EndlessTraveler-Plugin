package vn.endlesstraveler.manager;

import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.Achievement;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class AchievementManager {
    private final EndlessTravelerPlugin plugin;
    private final List<Achievement> achievements = new ArrayList<>();

    public AchievementManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        achievements.clear();
        YamlConfiguration cfg = plugin.getConfigManager().getQuests();
        ConfigurationSection sec = cfg.getConfigurationSection("achievements");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            ConfigurationSection a = sec.getConfigurationSection(id);
            if (a == null) continue;
            achievements.add(new Achievement(
                    id,
                    a.getString("title", id),
                    a.getString("description", ""),
                    a.getString("unlock-title", ""),
                    a.getInt("required-bosses-slain", 0),
                    a.getInt("required-quests-done", 0)
            ));
        }
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }

    public void checkAchievements(Player player, PlayerProfile profile) {
        int bosses = profile.getTotalBossesSlain();
        int quests = profile.getClaimedQuests().size();
        for (Achievement ach : achievements) {
            if (bosses >= ach.requiredBossesSlain() && quests >= ach.requiredQuestsDone()) {
                if (!ach.unlockTitle().isEmpty() && profile.getUnlockedTitles().add(ach.unlockTitle())) {
                    profile.markDirty();
                    if (player != null && player.isOnline()) {
                        plugin.getMessages().sendRaw(player,
                                "<gold>🏆 Mở khóa Huân Chương <yellow>" + ach.title()
                                        + "</yellow> -> Danh hiệu " + ach.unlockTitle());
                        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.25f);
                    }
                }
            }
        }
    }
}
