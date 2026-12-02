package vn.endlesstraveler.listener;

import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import io.lumine.mythic.bukkit.events.MythicMobSpawnEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MythicMobsListener implements Listener {
    private static final int MAX_MINIONS_NEARBY = 4;
    private static final Set<String> MINION_IDS = Set.of(
            "ET_TwilightMinion",
            "ET_FrostWisp",
            "ET_AbyssalShade",
            "ET_HoneyGuard",
            "ET_CellPrisoner",
            "ET_MiniSlime"
    );

    private final EndlessTravelerPlugin plugin;

    public MythicMobsListener(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMythicSpawn(MythicMobSpawnEvent event) {
        String mobId = event.getMobType().getInternalName();
        Entity spawned = event.getEntity();
        if (MINION_IDS.contains(mobId)) {
            int nearbyCount = 0;
            for (Entity nearby : spawned.getNearbyEntities(28, 16, 28)) {
                if (nearby.equals(spawned)) continue;
                if (mobId.equals(plugin.getBossVisualManager().getBossId(nearby))) {
                    nearbyCount++;
                }
            }
            if (nearbyCount >= MAX_MINIONS_NEARBY) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (spawned.isValid()) spawned.remove();
                });
                return;
            }
        }
        plugin.getBossVisualManager().applyBossVisuals(mobId, spawned);
    }

    @EventHandler
    public void onMythicDeath(MythicMobDeathEvent event) {
        String mobId = event.getMobType().getInternalName();
        Entity entity = event.getEntity();

        // Do not count boss minions as Mythic Boss kills for quests/achievements
        if (MINION_IDS.contains(mobId)) {
            return;
        }

        Set<Player> credited = new HashSet<>();
        if (event.getKiller() instanceof Player killer) {
            credited.add(killer);
        }
        if (entity.getLastDamageCause() instanceof EntityDamageByEntityEvent dbe) {
            Entity damager = dbe.getDamager();
            if (damager instanceof Player p) {
                credited.add(p);
            } else if (damager instanceof Projectile proj && proj.getShooter() instanceof Player shooter) {
                credited.add(shooter);
            }
        }
        UUID ownerUuid = plugin.getDungeonBossManager().getActiveBossOwner(entity.getUniqueId());
        if (ownerUuid != null) {
            Player owner = Bukkit.getPlayer(ownerUuid);
            if (owner != null && owner.isOnline()
                    && owner.getWorld().equals(entity.getWorld())
                    && owner.getLocation().distanceSquared(entity.getLocation()) <= 64.0 * 64.0) {
                credited.add(owner);
            }
        }
        for (Entity nearby : entity.getNearbyEntities(48, 32, 48)) {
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

        plugin.getDungeonBossManager().handleBossDeath(entity.getUniqueId());
        plugin.getWorldBossManager().handleBossDeath(entity.getUniqueId(), mobId, credited);
    }
}
