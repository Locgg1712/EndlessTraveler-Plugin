package vn.endlesstraveler.manager;

import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.BossVisualSpec;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class DungeonBossManager {
    private static final List<String> SKIP_KEYWORDS = List.of(
            "village", "mineshaft", "buried_treasure", "shipwreck", "igloo",
            "well", "tavern", "camp", "rubble", "fossil"
    );

    private static final List<String> EPIC_KEYWORDS = List.of(
            "castle", "manor", "mansion", "citadel", "fortress", "stronghold",
            "monument", "hideout", "dungeon", "tower", "crypt", "prison",
            "pyramid", "temple", "sanctum", "spire", "palace", "keep",
            "ruin", "outpost", "barracks", "ancient_city", "bastion",
            "leviathan", "garden", "tomb", "obelisk", "watch", "arena"
    );

    private final EndlessTravelerPlugin plugin;
    private final Map<String, Long> triggeredDungeons = new HashMap<>();
    private BukkitTask task;

    public DungeonBossManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        startTask();
    }

    public void restartTask() {
        if (task != null) task.cancel();
        startTask();
    }

    private void startTask() {
        this.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getConfigManager().getConfig().getBoolean("dungeon-boss.enabled", true)) return;
            if (!plugin.getMythicMobsHook().isAvailable()) return;

            long cooldownMs = Math.max(5L, plugin.getConfigManager().getConfig().getLong("dungeon-boss.respawn-minutes", 30L)) * 60_000L;
            long now = System.currentTimeMillis();

            for (Player player : Bukkit.getOnlinePlayers()) {
                Location loc = player.getLocation();
                Collection<GeneratedStructure> structures = loc.getChunk().getStructures();
                if (structures.isEmpty()) continue;

                for (GeneratedStructure gs : structures) {
                    String structKey = gs.getStructure().getKey().toString().toLowerCase(Locale.ROOT);
                    if (!isEpicStructure(structKey)) continue;

                    BoundingBox box = gs.getBoundingBox().clone().expand(10.0);
                    if (!box.contains(loc.getX(), loc.getY(), loc.getZ())) continue;

                    String instanceKey = loc.getWorld().getName() + ":" + structKey + ":"
                            + ((int) box.getCenterX() >> 5) + ":" + ((int) box.getCenterZ() >> 5);
                    long last = triggeredDungeons.getOrDefault(instanceKey, 0L);
                    if (now - last < cooldownMs) continue;

                    triggeredDungeons.put(instanceKey, now);
                    spawnGuardianForStructure(player, structKey, loc);
                    break;
                }
            }
        }, 40L, 40L);
    }

    private boolean isEpicStructure(String key) {
        for (String skip : SKIP_KEYWORDS) {
            if (key.contains(skip)) return false;
        }
        for (String epic : EPIC_KEYWORDS) {
            if (key.contains(epic)) return true;
        }
        return false;
    }

    private void spawnGuardianForStructure(Player player, String structKey, Location near) {
        String bossId = pickBossForStructure(structKey, near.getWorld());
        Location spawnLoc = findSpawnPos(near);
        Entity spawned = plugin.getMythicMobsHook().spawnMob(bossId, spawnLoc);
        if (spawned == null) return;

        plugin.getBossVisualManager().applyBossVisuals(bossId, spawned);
        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String bossName = spec != null ? spec.displayName() : bossId;
        String prettyStruct = prettifyStruct(structKey);

        player.showTitle(Title.title(
                plugin.getMessages().parse("<red><bold>⚔ THỦ LĨNH HẦM NGỤC</bold></red>"),
                plugin.getMessages().parse(bossName + " <gray>canh giữ</gray> <gold>" + prettyStruct + "</gold>"),
                Title.Times.times(Duration.ofMillis(350), Duration.ofSeconds(3), Duration.ofMillis(600))
        ));
        player.playSound(near, Sound.EVENT_RAID_HORN, 1.2f, 0.9f);
        plugin.getMessages().send(player, "dungeon-boss-triggered", Map.of(
                "boss", bossName,
                "structure", prettyStruct
        ));
    }

    private String pickBossForStructure(String key, World world) {
        List<String> pool;
        if (key.contains("ice") || key.contains("cold") || key.contains("snow") || key.contains("frost")) {
            pool = List.of("ET_SnowQueen", "ET_FrostDragon");
        } else if (world.getEnvironment() == World.Environment.NETHER || key.contains("nether")
                || key.contains("fortress") || key.contains("bastion") || key.contains("infernal") || key.contains("fire")) {
            pool = List.of("ET_FireDragon", "ET_FrostfireLord", "ET_PumpkinLord");
        } else if (world.getEnvironment() == World.Environment.THE_END || key.contains("end")
                || key.contains("star") || key.contains("obelisk")) {
            pool = List.of("ET_StarlightGolem", "ET_ValkyrieQueen");
        } else if (key.contains("ancient") || key.contains("deep") || key.contains("crypt")
                || key.contains("tomb") || key.contains("stronghold")) {
            pool = List.of("ET_AncientEcho", "ET_ForgottenGuardian", "ET_Wroughtnaut");
        } else if (key.contains("mansion") || key.contains("manor") || key.contains("prison")
                || key.contains("hideout") || key.contains("cell")) {
            pool = List.of("ET_CellWarden", "ET_TwilightLich", "ET_PumpkinLord");
        } else if (key.contains("pyramid") || key.contains("desert") || key.contains("sand")) {
            pool = List.of("ET_SunSpirit", "ET_Wroughtnaut");
        } else {
            pool = List.of("ET_ForestGuardian", "ET_TwilightNaga", "ET_HoneyQueen",
                    "ET_KingSlime", "ET_Wroughtnaut", "ET_TwilightLich");
        }
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    private Location findSpawnPos(Location base) {
        Location offset = base.clone().add(base.getDirection().setY(0).normalize().multiply(5.0));
        if (offset.getBlock().isPassable() && offset.clone().add(0, 1, 0).getBlock().isPassable()) {
            return offset;
        }
        return base.clone().add(0, 0.5, 0);
    }

    private String prettifyStruct(String key) {
        String name = key.contains(":") ? key.substring(key.indexOf(':') + 1) : key;
        if (name.contains("/")) name = name.substring(name.lastIndexOf('/') + 1);
        String[] parts = name.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }

    public void shutdown() {
        if (task != null) task.cancel();
        triggeredDungeons.clear();
    }
}
