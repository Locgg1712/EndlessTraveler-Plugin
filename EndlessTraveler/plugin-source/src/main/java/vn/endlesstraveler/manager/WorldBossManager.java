package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class WorldBossManager {
    private final EndlessTravelerPlugin plugin;
    private final Set<UUID> activeWorldBosses = new HashSet<>();
    private BukkitTask timerTask;

    public WorldBossManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        restartTimer();
    }

    public void restartTimer() {
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
        if (!plugin.getConfigManager().getConfig().getBoolean("world-boss.enabled", true)) return;
        long minutes = Math.max(10L, plugin.getConfigManager().getConfig().getLong("world-boss.interval-minutes", 120L));
        long ticks = minutes * 60L * 20L;
        this.timerTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            int minPlayers = plugin.getConfigManager().getConfig().getInt("world-boss.min-players", 1);
            if (Bukkit.getOnlinePlayers().size() >= minPlayers) {
                spawnWorldBoss(null, null);
            }
        }, ticks, ticks);
    }

    public boolean spawnWorldBoss(Player initiator, String requestedBossId) {
        if (!plugin.getMythicMobsHook().isAvailable()) {
            if (initiator != null) plugin.getMessages().send(initiator, "summon-no-mythicmobs");
            return false;
        }

        List<String> pool = plugin.getConfigManager().getConfig().getStringList("world-boss.boss-pool");
        if (pool.isEmpty()) {
            pool = List.of("ET_ForestGuardian", "ET_TwilightNaga", "ET_HoneyQueen",
                    "ET_CellWarden", "ET_FrostDragon", "ET_FireDragon", "ET_StarlightGolem");
        }
        String bossId = (requestedBossId != null && !requestedBossId.isEmpty())
                ? requestedBossId
                : pool.get(ThreadLocalRandom.current().nextInt(pool.size()));

        Location spawnLoc = chooseSpawnLocation(initiator);
        if (spawnLoc == null) return false;

        Entity spawned = plugin.getMythicMobsHook().spawnMob(bossId, spawnLoc);
        if (spawned == null) return false;

        activeWorldBosses.add(spawned.getUniqueId());
        plugin.getBossVisualManager().applyBossVisuals(bossId, spawned);

        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String name = spec != null ? spec.displayName() : bossId;
        String coords = spawnLoc.getWorld().getName() + " (" + spawnLoc.getBlockX() + ", " + spawnLoc.getBlockY() + ", " + spawnLoc.getBlockZ() + ")";

        Bukkit.broadcast(plugin.getMessages().parse(
                plugin.getMessages().format("worldboss-spawned", Map.of("boss", name, "coords", coords))));
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.7f, 1.0f);
        }
        return true;
    }

    public void handleBossDeath(UUID entityUuid, String bossId, Set<Player> creditedPlayers) {
        if (!activeWorldBosses.remove(entityUuid)) return;
        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String name = spec != null ? spec.displayName() : bossId;

        Bukkit.broadcast(plugin.getMessages().parse(
                plugin.getMessages().format("worldboss-defeated", Map.of("boss", name))));

        for (Player p : creditedPlayers) {
            PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(p.getUniqueId(), p.getName());
            profile.addCoins(5);
            if (plugin.getVaultHook().isAvailable()) {
                plugin.getVaultHook().deposit(p, 1500.0);
            }
            plugin.getQuestManager().handleProgress(p, QuestType.KILL_WORLD_BOSS, "ANY", 1);
            plugin.getMessages().send(p, "worldboss-reward", Map.of("coins", "5", "vault", "1500"));
        }
    }

    private Location chooseSpawnLocation(Player initiator) {
        if (initiator != null) {
            return findSurfaceNear(initiator.getLocation(), 8, 16);
        }
        List<? extends Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        if (!online.isEmpty()) {
            Player anchor = online.get(ThreadLocalRandom.current().nextInt(online.size()));
            return findSurfaceNear(anchor.getLocation(), 24, 42);
        }
        World w = Bukkit.getWorld("world");
        if (w == null && !Bukkit.getWorlds().isEmpty()) w = Bukkit.getWorlds().get(0);
        if (w == null) return null;
        return findSurfaceNear(w.getSpawnLocation(), 10, 25);
    }

    private Location findSurfaceNear(Location center, int minDist, int maxDist) {
        World w = center.getWorld();
        if (w == null) return center;
        double angle = ThreadLocalRandom.current().nextDouble(0, 2 * Math.PI);
        double dist = ThreadLocalRandom.current().nextDouble(minDist, maxDist);
        int x = (int) Math.round(center.getX() + Math.cos(angle) * dist);
        int z = (int) Math.round(center.getZ() + Math.sin(angle) * dist);
        w.getChunkAt(x >> 4, z >> 4).load(true);
        if (w.getEnvironment() == World.Environment.NETHER) {
            return new Location(w, x + 0.5, Math.min(110, Math.max(40, center.getY())), z + 0.5);
        }
        int y = w.getHighestBlockYAt(x, z);
        return new Location(w, x + 0.5, y + 1.0, z + 0.5);
    }

    public void shutdown() {
        if (timerTask != null) timerTask.cancel();
        activeWorldBosses.clear();
    }
}
