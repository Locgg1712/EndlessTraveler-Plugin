package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.WaystoneGui;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;

public class WaystoneManager {
    public static final int DEFAULT_WAYSTONE_SLOTS = 2;
    public static final int MAX_WAYSTONES = 12;
    public static final int EXPAND_STEP = 2;
    private static final double TELEPORT_MANA_COST = 20.0;
    private static final long COOLDOWN_MS = 15_000L;

    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public record WaystoneEntry(String name, String world, double x, double y, double z, float yaw, float pitch) {}

    public WaystoneManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public List<WaystoneEntry> getWaystones(PlayerProfile profile) {
        List<WaystoneEntry> list = new ArrayList<>();
        for (Map.Entry<String, String> e : profile.getWaystones().entrySet()) {
            String[] p = e.getValue().split(",");
            if (p.length < 4) continue;
            try {
                String w = p[0];
                double x = Double.parseDouble(p[1]);
                double y = Double.parseDouble(p[2]);
                double z = Double.parseDouble(p[3]);
                float yaw = p.length >= 5 ? Float.parseFloat(p[4]) : 0f;
                float pitch = p.length >= 6 ? Float.parseFloat(p[5]) : 0f;
                list.add(new WaystoneEntry(e.getKey(), w, x, y, z, yaw, pitch));
            } catch (NumberFormatException ignored) {
            }
        }
        return list;
    }

    public int getMaxWaystones(PlayerProfile profile) {
        int slots = Math.max(DEFAULT_WAYSTONE_SLOTS, Math.min(MAX_WAYSTONES, profile.getWaystoneSlots()));
        int existing = Math.min(MAX_WAYSTONES, profile.getWaystones().size());
        if (existing > slots) {
            slots = existing;
            profile.setWaystoneSlots(slots);
        }
        return slots;
    }

    public boolean tryExpandOrOpen(Player player, ItemStack item) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int currentMax = getMaxWaystones(profile);
        if (currentMax >= MAX_WAYSTONES) {
            plugin.getMessages().send(player, "waystone-max-size", Map.of("max", String.valueOf(MAX_WAYSTONES)));
            WaystoneGui.open(plugin, player);
            return false;
        }
        int newSlots = Math.min(MAX_WAYSTONES, currentMax + EXPAND_STEP);
        profile.setWaystoneSlots(newSlots);
        if (item != null && item.getAmount() > 0) {
            item.setAmount(item.getAmount() - 1);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.85f, 1.35f);
        plugin.getMessages().send(player, "waystone-expanded", Map.of(
                "slots", String.valueOf(newSlots),
                "max", String.valueOf(MAX_WAYSTONES)
        ));
        WaystoneGui.open(plugin, player);
        return true;
    }

    public boolean saveCurrentLocation(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int maxWaystones = getMaxWaystones(profile);
        if (profile.getWaystones().size() >= maxWaystones) {
            plugin.getMessages().send(player, "waystone-full", Map.of("max", String.valueOf(maxWaystones)));
            return false;
        }
        Location loc = player.getLocation();
        String biome = loc.getBlock().getBiome().getKey().getKey().replace('_', ' ');
        int idx = 1;
        String name;
        do {
            name = "Điểm " + idx + " (" + biome + ")";
            idx++;
        } while (profile.getWaystones().containsKey(name));

        String serialized = String.format(Locale.ROOT, "%s,%.2f,%.2f,%.2f,%.1f,%.1f",
                loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
        profile.getWaystones().put(name, serialized);
        profile.markDirty();
        player.playSound(loc, Sound.ITEM_LODESTONE_COMPASS_LOCK, 1.0f, 1.2f);
        plugin.getMessages().send(player, "waystone-saved", Map.of("name", name));
        return true;
    }

    public void deleteWaystone(Player player, String name) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (profile.getWaystones().remove(name) != null) {
            profile.markDirty();
            player.playSound(player.getLocation(), Sound.BLOCK_STONE_BREAK, 0.8f, 0.9f);
            plugin.getMessages().send(player, "waystone-deleted", Map.of("name", name));
        }
    }

    public boolean teleport(Player player, WaystoneEntry entry) {
        long now = System.currentTimeMillis();
        long last = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < COOLDOWN_MS) {
            long rem = Math.max(1L, (COOLDOWN_MS - (now - last) + 999) / 1000);
            plugin.getMessages().send(player, "spell-cooldown", Map.of("seconds", String.valueOf(rem)));
            return false;
        }
        World w = Bukkit.getWorld(entry.world());
        if (w == null) {
            plugin.getMessages().send(player, "realm-world-missing", Map.of("world", entry.world()));
            return false;
        }
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (profile.getMana() < TELEPORT_MANA_COST) {
            plugin.getMessages().send(player, "mana-not-enough", Map.of(
                    "cost", String.valueOf((int) TELEPORT_MANA_COST),
                    "current", String.valueOf((int) profile.getMana())
            ));
            return false;
        }

        profile.setMana(profile.getMana() - TELEPORT_MANA_COST);
        cooldowns.put(player.getUniqueId(), now);
        plugin.getSpellManager().sendManaActionBar(player, profile);

        Location dest = new Location(w, entry.x(), entry.y(), entry.z(), entry.yaw(), entry.pitch());
        w.getChunkAt(dest.getBlockX() >> 4, dest.getBlockZ() >> 4).load(true);
        player.setFallDistance(0f);
        player.teleport(dest);
        player.playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.1f);
        dest.getWorld().spawnParticle(Particle.PORTAL, dest.clone().add(0, 1.0, 0), 35, 0.5, 0.8, 0.5, 0.1);
        plugin.getMessages().send(player, "waystone-teleported", Map.of("name", entry.name()));
        return true;
    }
}
