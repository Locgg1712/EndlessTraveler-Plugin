package vn.endlesstraveler.listener;

import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import io.lumine.mythic.bukkit.events.MythicMobSpawnEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.util.HashSet;
import java.util.Set;

public class MythicMobsListener implements Listener {
    private final EndlessTravelerPlugin plugin;

    public MythicMobsListener(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMythicSpawn(MythicMobSpawnEvent event) {
        String mobId = event.getMobType().getInternalName();
        plugin.getBossVisualManager().applyBossVisuals(mobId, event.getEntity());
    }

    @EventHandler
    public void onMythicDeath(MythicMobDeathEvent event) {
        String mobId = event.getMobType().getInternalName();
        Set<Player> credited = new HashSet<>();

        if (event.getKiller() instanceof Player killer) {
            credited.add(killer);
        }
        Entity entity = event.getEntity();
        for (Entity nearby : entity.getNearbyEntities(28, 18, 28)) {
            if (nearby instanceof Player p) {
                credited.add(p);
            }
        }

        for (Player p : credited) {
            PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(p.getUniqueId(), p.getName());
            profile.getBossesSlain().merge(mobId, 1, Integer::sum);
            profile.markDirty();
            plugin.getQuestManager().handleProgress(p, QuestType.KILL_MYTHIC_BOSS, mobId, 1);
            plugin.getAchievementManager().checkAchievements(p, profile);
        }

        plugin.getWorldBossManager().handleBossDeath(entity.getUniqueId(), mobId, credited);
    }
}
