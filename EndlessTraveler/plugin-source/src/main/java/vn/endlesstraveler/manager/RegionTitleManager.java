package vn.endlesstraveler.manager;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.time.Duration;
import java.util.*;

public class RegionTitleManager {
    public static final Key REGION_FONT = Key.key("endlesstraveler", "region_title");

    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, String> lastBiome = new HashMap<>();
    private final Map<UUID, Long> lastTitleShown = new HashMap<>();
    private BukkitTask task;

    public RegionTitleManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        startTask();
    }

    private void startTask() {
        this.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getConfigManager().getConfig().getBoolean("region-titles.enabled", true)) return;
            boolean onlyOnce = plugin.getConfigManager().getConfig().getBoolean("region-titles.show-only-once", true);
            long cooldownMs = plugin.getConfigManager().getConfig().getLong("region-titles.cooldown-seconds", 15L) * 1000L;
            long now = System.currentTimeMillis();

            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                if (!profile.isRegionTitlesEnabled()) continue;

                NamespacedKey key = player.getLocation().getBlock().getBiome().getKey();
                String biomeId = key.toString();
                String prev = lastBiome.get(player.getUniqueId());
                if (biomeId.equals(prev)) continue;
                lastBiome.put(player.getUniqueId(), biomeId);

                boolean firstTime = profile.getDiscoveredBiomes().add(biomeId);
                if (firstTime) {
                    profile.markDirty();
                    player.giveExp(15);
                    plugin.getQuestManager().handleProgress(player, QuestType.DISCOVER_BIOME, "ANY", 1);
                }
                if (onlyOnce && !firstTime) continue;

                long prevShown = lastTitleShown.getOrDefault(player.getUniqueId(), 0L);
                if (now - prevShown < cooldownMs) continue;
                lastTitleShown.put(player.getUniqueId(), now);

                String prettyBiome = prettifyBiome(key);
                String realmSubtitle = prettifyWorld(player.getWorld().getName());
                player.showTitle(Title.title(
                        Component.empty(),
                        plugin.getMessages().parse("<gray>✦ </gray><aqua>" + prettyBiome + "</aqua> <dark_gray>·</dark_gray> <gray>" + realmSubtitle + "</gray>").font(REGION_FONT),
                        Title.Times.times(Duration.ofMillis(250), Duration.ofMillis(1600), Duration.ofMillis(400))
                ));
            }
        }, 30L, 30L);
    }

    private String prettifyWorld(String worldName) {
        String low = worldName.toLowerCase(Locale.ROOT);
        if (low.contains("twilight")) return "Rừng Mộ Quang";
        if (low.contains("undergarden") || low.contains("nether")) return "Địa Ngục / Vườn Địa Hạ";
        if (low.contains("aether")) return "Không Vực Thiên Cảnh";
        if (low.contains("cataclysm") || low.contains("the_end")) return "Hư Vô Chi Địa";
        return "Đại Lục Vô Tận";
    }

    private String prettifyBiome(NamespacedKey key) {
        String k = key.getKey().toLowerCase(Locale.ROOT);
        return switch (k) {
            case "plains" -> "Đồng Bằng Khởi Nguyên";
            case "forest" -> "Khu Rừng Xanh";
            case "dark_forest" -> "Rừng Mộ Quang Tối";
            case "cherry_grove" -> "Rừng Hoa Anh Đào";
            case "taiga", "snowy_taiga" -> "Rừng Thông Phương Bắc";
            case "snowy_plains", "ice_spikes" -> "Bình Nguyên Băng Giá";
            case "desert" -> "Sa Mạc Nắng Cháy";
            case "jungle", "bamboo_jungle" -> "Rừng Rậm Nhiệt Đới";
            case "swamp", "mangrove_swamp" -> "Đầm Lầy Sương Mù";
            case "deep_dark" -> "Vực Sâu Viễn Cổ";
            case "lush_caves" -> "Hang Động Rêu Xanh";
            case "nether_wastes" -> "Vùng Đất Lửa Địa Ngục";
            case "crimson_forest" -> "Rừng Đỏ Thẫm";
            case "warped_forest" -> "Rừng Dị Biến";
            case "soul_sand_valley" -> "Thung Lũng Linh Hồn";
            case "the_end", "end_highlands" -> "Bờ Vực Hư Không";
            default -> {
                String[] parts = k.split("_");
                StringBuilder sb = new StringBuilder();
                for (String p : parts) {
                    if (p.isEmpty()) continue;
                    if (!sb.isEmpty()) sb.append(' ');
                    sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
                }
                yield sb.toString();
            }
        };
    }

    public void cleanup(UUID uuid) {
        lastBiome.remove(uuid);
        lastTitleShown.remove(uuid);
    }

    public void shutdown() {
        if (task != null) task.cancel();
    }
}
