package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Marker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tự động kiểm tra, chống đè Cổng Rồng Vanilla và sửa Bàn Thờ Stellarity 6.0.1
 * trên PaperMC 26.3 bằng async chunk loading (không gây đơ main thread),
 * đồng thời tự động thức tỉnh Hắc Long Stellarity ở lần đặt chân đầu tiên.
 */
public class EndDragonFixManager implements Listener {
    private static final double MONITOR_RADIUS_SQ = 145.0 * 145.0;
    private static final double AWAKEN_RADIUS_SQ = 90.0 * 90.0;
    private static final String FIRST_AWAKENED_KEY = "#et.first_dragon_awakened";

    private final EndlessTravelerPlugin plugin;
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private BukkitTask monitorTask;
    private long lastCheckMillis = 0L;

    public EndDragonFixManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        startTask();
    }

    public void restartTask() {
        if (monitorTask != null) {
            monitorTask.cancel();
            monitorTask = null;
        }
        startTask();
    }

    private void startTask() {
        this.monitorTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickCheck, 40L, 40L);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        if (event.getPlayer().getWorld().getEnvironment() == World.Environment.THE_END) {
            scheduleInspection(event.getPlayer().getWorld(), 20L);
        }
    }

    @EventHandler
    public void onJoinInEnd(PlayerJoinEvent event) {
        if (event.getPlayer().getWorld().getEnvironment() == World.Environment.THE_END) {
            scheduleInspection(event.getPlayer().getWorld(), 30L);
        }
    }

    private void tickCheck() {
        if (!plugin.getConfigManager().getConfig().getBoolean("end-dragon-fix.enabled", true)) {
            return;
        }
        if (busy.get()) {
            return;
        }
        World endWorld = findPlayerNearOriginInEnd();
        if (endWorld == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastCheckMillis < 4000L) {
            return;
        }
        lastCheckMillis = now;
        inspectAndHealAsync(endWorld, null, false);
    }

    private void scheduleInspection(World world, long delayTicks) {
        if (!plugin.getConfigManager().getConfig().getBoolean("end-dragon-fix.enabled", true)) {
            return;
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (world.getPlayers().isEmpty() || busy.get()) return;
            lastCheckMillis = System.currentTimeMillis();
            inspectAndHealAsync(world, null, false);
        }, delayTicks);
    }

    private World findPlayerNearOriginInEnd() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            World w = player.getWorld();
            if (w.getEnvironment() != World.Environment.THE_END) continue;
            var loc = player.getLocation();
            double distSq = loc.getX() * loc.getX() + loc.getZ() * loc.getZ();
            if (distSq <= MONITOR_RADIUS_SQ) {
                return w;
            }
        }
        return null;
    }

    private boolean hasPlayerWithinAwakenRadius(World world) {
        for (Player player : world.getPlayers()) {
            var loc = player.getLocation();
            if (loc.getX() * loc.getX() + loc.getZ() * loc.getZ() <= AWAKEN_RADIUS_SQ) {
                return true;
            }
        }
        return false;
    }

    public boolean forceFixEnd(CommandSender sender, boolean awakenDragon) {
        World endWorld = null;
        if (sender instanceof Player p && p.getWorld().getEnvironment() == World.Environment.THE_END) {
            endWorld = p.getWorld();
        } else {
            for (World w : Bukkit.getWorlds()) {
                if (w.getEnvironment() == World.Environment.THE_END) {
                    endWorld = w;
                    break;
                }
            }
        }
        if (endWorld == null) {
            plugin.getMessages().sendRaw(sender, "<red>Không tìm thấy thế giới The End trên server!</red>");
            return false;
        }
        plugin.getMessages().sendRaw(sender, "<yellow>Đang nạp chunk không đồng bộ quanh (0, 61, 0) ở " + endWorld.getName() + " để kiểm tra & sửa Bàn Thờ Rồng...</yellow>");
        inspectAndHealAsync(endWorld, sender, awakenDragon);
        return true;
    }

    private void inspectAndHealAsync(World world, CommandSender feedbackTarget, boolean forceRepairAndAwaken) {
        if (!busy.compareAndSet(false, true)) {
            if (feedbackTarget != null) {
                plugin.getMessages().sendRaw(feedbackTarget, "<yellow>Tiến trình sửa The End khác đang chạy, vui lòng đợi vài giây...</yellow>");
            }
            return;
        }

        List<CompletableFuture<Chunk>> chunkFutures = new ArrayList<>(81);
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = -4; cz <= 4; cz++) {
                chunkFutures.add(world.getChunkAtAsync(cx, cz));
            }
        }

        CompletableFuture.allOf(chunkFutures.toArray(new CompletableFuture[0])).whenComplete((v, ex) -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                List<Chunk> ticketed = new ArrayList<>();
                try {
                    if (ex != null) {
                        plugin.getLogger().warning("[EndDragonFix] Lỗi nạp async chunk The End: " + ex.getMessage());
                        if (feedbackTarget != null) {
                            plugin.getMessages().sendRaw(feedbackTarget, "<red>Lỗi nạp chunk The End: " + ex.getMessage() + "</red>");
                        }
                        return;
                    }

                    for (CompletableFuture<Chunk> cf : chunkFutures) {
                        Chunk c = cf.getNow(null);
                        if (c != null && c.addPluginChunkTicket(plugin)) {
                            ticketed.add(c);
                        }
                    }

                    // Keep Paper EndDragonFight sentinel dirt at (0, 255, 0) intact
                    if (world.getBlockAt(0, 255, 0).getType().isAir()) {
                        world.getBlockAt(0, 255, 0).setType(Material.DIRT, false);
                    }

                    boolean autoRepair = plugin.getConfigManager().getConfig().getBoolean("end-dragon-fix.auto-repair-altar", true);
                    boolean corrupted = isAltarCorrupted(world);
                    boolean repaired = false;

                    if (forceRepairAndAwaken || (autoRepair && corrupted)) {
                        clearVanillaCenterBlocks(world);
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "function stellarity:_cmd/fix_dragon_altar");
                        repaired = true;
                        plugin.getLogger().info("[EndDragonFix] Đã tự động dọn khối Vanilla bị đẩy lên và khôi phục Bàn Thờ Rồng Stellarity tại " + world.getName());
                        if (feedbackTarget != null) {
                            plugin.getMessages().sendRaw(feedbackTarget, "<green>✔ Đã sửa xong Bàn Thờ Rồng Stellarity và rương 4 End Crystal tại (0, 61, 0).</green>");
                        }
                    } else if (feedbackTarget != null) {
                        plugin.getMessages().sendRaw(feedbackTarget, "<green>✔ Bàn Thờ Rồng tại (0, 61, 0) đang nguyên vẹn.</green>");
                    }

                    boolean autoAwaken = plugin.getConfigManager().getConfig().getBoolean("end-dragon-fix.auto-awaken-first-dragon", true);
                    if (forceRepairAndAwaken || (autoAwaken && hasPlayerWithinAwakenRadius(world))) {
                        long delay = repaired ? 25L : 5L;
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            tryAwakenDragon(world, forceRepairAndAwaken, feedbackTarget);
                        }, delay);
                    }
                } finally {
                    if (!ticketed.isEmpty()) {
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            for (Chunk c : ticketed) {
                                if (c.isLoaded()) {
                                    c.removePluginChunkTicket(plugin);
                                }
                            }
                        }, 750L);
                    }
                    busy.set(false);
                }
            });
        });
    }

    /**
     * Phát hiện tình trạng Vanilla EndDragonFight đẩy cổng bedrock lên Y=65..254
     * hoặc khối đảo Vanilla chôn lấp 4 bệ đặt End Crystal của Stellarity.
     */
    public boolean isAltarCorrupted(World world) {
        // 1. Vanilla pushed-up portal bedrock/end_portal above altar roof (Y=67..254)
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = 67; y <= 120; y++) {
                    Material type = world.getBlockAt(x, y, z).getType();
                    if (type == Material.BEDROCK || type == Material.END_PORTAL) {
                        return true;
                    }
                }
                for (int y = 248; y <= 254; y++) {
                    Material type = world.getBlockAt(x, y, z).getType();
                    if (type == Material.BEDROCK || type == Material.END_PORTAL) {
                        return true;
                    }
                }
            }
        }

        // 2. Any of the 4 Stellarity crystal pedestals (Y=61 bedrock, Y=62 passable) broken or buried
        int[][] pedestals = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}};
        for (int[] p : pedestals) {
            if (world.getBlockAt(p[0], 61, p[1]).getType() != Material.BEDROCK) {
                return true;
            }
            if (!world.getBlockAt(p[0], 62, p[1]).isPassable()) {
                return true;
            }
        }

        // 3. Stellarity Exit Portal marker missing at (0.5, 61, 0.5)
        return findExitPortalMarker(world) == null;
    }

    private void clearVanillaCenterBlocks(World world) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = 248; y <= 254; y++) {
                    var b = world.getBlockAt(x, y, z);
                    if (!b.getType().isAir()) b.setType(Material.AIR, false);
                }
            }
        }
        world.getBlockAt(0, 255, 0).setType(Material.DIRT, false);
    }

    private Marker findExitPortalMarker(World world) {
        var center = new org.bukkit.Location(world, 0.5, 61.0, 0.5);
        for (Marker marker : world.getNearbyEntitiesByType(Marker.class, center, 8.0)) {
            if (marker.getScoreboardTags().contains("stellarity.exit_portal")) {
                return marker;
            }
        }
        return null;
    }

    private void tryAwakenDragon(World world, boolean forced, CommandSender feedbackTarget) {
        if (!world.getEntitiesByClass(EnderDragon.class).isEmpty()) {
            if (forced && feedbackTarget != null) {
                plugin.getMessages().sendRaw(feedbackTarget, "<yellow>Rồng Ender đang còn sống trong The End.</yellow>");
            }
            return;
        }

        Marker portal = findExitPortalMarker(world);
        if (portal == null) return;

        Set<String> tags = portal.getScoreboardTags();
        if (tags.contains("stellarity.respawn_dragon") || tags.contains("stellarity.in_dragon_fight")) {
            return;
        }

        Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
        Objective miscObj = sb.getObjective("stellarity.misc");
        Objective killedObj = sb.getObjective("stellarity.dragon.times_killed");
        if (miscObj == null) return;

        if (!forced) {
            int killedCount = 0;
            if (killedObj != null) {
                Score killedScore = killedObj.getScoreFor(portal);
                if (killedScore.isScoreSet()) {
                    killedCount = killedScore.getScore();
                }
            }
            if (killedCount > 0) {
                return;
            }
            Score awakenedScore = miscObj.getScore(FIRST_AWAKENED_KEY);
            if (awakenedScore.isScoreSet() && awakenedScore.getScore() >= 1) {
                return;
            }
        }

        miscObj.getScore(FIRST_AWAKENED_KEY).setScore(1);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "function stellarity:_cmd/awaken_first_dragon");
        var msg = plugin.getMessages().parse(
                "<light_purple><bold>🐉 PHONG ẤN HƯ KHÔNG THỨC TỈNH!</bold></light_purple> <gray>4 Tinh Thể Cổ Đại đã kích hoạt nghi thức triệu hồi Hắc Long Stellarity!</gray>"
        );
        for (Player p : world.getPlayers()) {
            p.sendMessage(msg);
        }
        if (feedbackTarget != null && !(feedbackTarget instanceof Player fp && fp.getWorld().equals(world))) {
            feedbackTarget.sendMessage(msg);
        }
    }

    public void shutdown() {
        if (monitorTask != null) {
            monitorTask.cancel();
            monitorTask = null;
        }
        for (World w : Bukkit.getWorlds()) {
            if (w.getEnvironment() == World.Environment.THE_END) {
                w.removePluginChunkTickets(plugin);
            }
        }
    }
}
