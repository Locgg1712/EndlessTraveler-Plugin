package vn.endlesstraveler.manager;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.WaystoneGui;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WaystoneManager implements Listener {
    public static final int DEFAULT_WAYSTONE_SLOTS = 2;
    public static final int MAX_WAYSTONES = 30;
    public static final int EXPAND_STEP = 2;
    public static final int MAX_NAME_LENGTH = 32;
    private static final double TELEPORT_MANA_COST = 20.0;
    private static final long COOLDOWN_MS = 15_000L;
    private static final long PROMPT_TIMEOUT_MS = 45_000L;

    private record PendingPrompt(String oldName, long expiresAtMs) {}

    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, PendingPrompt> pendingPrompts = new ConcurrentHashMap<>();

    public record WaystoneEntry(String name, String world, double x, double y, double z, float yaw, float pitch) {}

    public WaystoneManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public static String sanitizeWaystoneName(String raw) {
        if (raw == null) return "";
        String clean = raw
                .replaceAll("<[^>]*>", "")
                .replace('\n', ' ')
                .replace('\r', ' ')
                .replace('=', ' ')
                .replaceAll("\\s+", " ")
                .trim();
        if (clean.length() > MAX_NAME_LENGTH) {
            clean = clean.substring(0, MAX_NAME_LENGTH).trim();
        }
        return clean;
    }

    public static boolean renameWaystoneInMap(Map<String, String> waystones, String oldName, String newName) {
        if (waystones == null || oldName == null || !waystones.containsKey(oldName)) return false;
        String cleanNew = sanitizeWaystoneName(newName);
        if (cleanNew.isEmpty()) return false;
        for (String existing : waystones.keySet()) {
            if (!existing.equals(oldName) && existing.equalsIgnoreCase(cleanNew)) {
                return false;
            }
        }
        Map<String, String> rebuilt = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : waystones.entrySet()) {
            if (entry.getKey().equals(oldName)) {
                rebuilt.put(cleanNew, entry.getValue());
            } else {
                rebuilt.put(entry.getKey(), entry.getValue());
            }
        }
        waystones.clear();
        waystones.putAll(rebuilt);
        return true;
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
        return saveCurrentLocation(player, null);
    }

    public boolean saveCurrentLocation(Player player, String customName) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int maxWaystones = getMaxWaystones(profile);
        if (profile.getWaystones().size() >= maxWaystones) {
            plugin.getMessages().send(player, "waystone-full", Map.of("max", String.valueOf(maxWaystones)));
            return false;
        }
        Location loc = player.getLocation();
        String name;
        if (customName != null) {
            name = sanitizeWaystoneName(customName);
            if (name.isEmpty()) {
                plugin.getMessages().send(player, "waystone-invalid-name", Map.of("max", String.valueOf(MAX_NAME_LENGTH)));
                player.playSound(loc, Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return false;
            }
            for (String existing : profile.getWaystones().keySet()) {
                if (existing.equalsIgnoreCase(name)) {
                    plugin.getMessages().send(player, "waystone-duplicate-name", Map.of("name", name));
                    player.playSound(loc, Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                    return false;
                }
            }
        } else {
            String biome = loc.getBlock().getBiome().getKey().getKey().replace('_', ' ');
            int idx = 1;
            do {
                name = "Điểm " + idx + " (" + biome + ")";
                idx++;
            } while (profile.getWaystones().containsKey(name));
        }

        String serialized = String.format(Locale.ROOT, "%s,%.2f,%.2f,%.2f,%.1f,%.1f",
                loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
        profile.getWaystones().put(name, serialized);
        profile.markDirty();
        player.playSound(loc, Sound.ITEM_LODESTONE_COMPASS_LOCK, 1.0f, 1.2f);
        plugin.getMessages().send(player, "waystone-saved", Map.of("name", name));
        return true;
    }

    public boolean renameWaystone(Player player, String oldName, String rawNewName) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (oldName == null || !profile.getWaystones().containsKey(oldName)) {
            plugin.getMessages().send(player, "waystone-not-found");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        String cleanNew = sanitizeWaystoneName(rawNewName);
        if (cleanNew.isEmpty()) {
            plugin.getMessages().send(player, "waystone-invalid-name", Map.of("max", String.valueOf(MAX_NAME_LENGTH)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        for (String existing : profile.getWaystones().keySet()) {
            if (!existing.equals(oldName) && existing.equalsIgnoreCase(cleanNew)) {
                plugin.getMessages().send(player, "waystone-duplicate-name", Map.of("name", cleanNew));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return false;
            }
        }
        if (!renameWaystoneInMap(profile.getWaystones(), oldName, cleanNew)) {
            return false;
        }
        profile.markDirty();
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.25f);
        plugin.getMessages().send(player, "waystone-renamed", Map.of("old", oldName, "new", cleanNew));
        return true;
    }

    public boolean renameWaystoneByIndex(Player player, int oneBasedIndex, String rawNewName) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        List<WaystoneEntry> entries = getWaystones(profile);
        if (oneBasedIndex < 1 || oneBasedIndex > entries.size()) {
            plugin.getMessages().send(player, "waystone-not-found");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        return renameWaystone(player, entries.get(oneBasedIndex - 1).name(), rawNewName);
    }

    public void promptRename(Player player, String oldName) {
        if (player == null || oldName == null) return;
        pendingPrompts.put(player.getUniqueId(), new PendingPrompt(oldName, System.currentTimeMillis() + PROMPT_TIMEOUT_MS));
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
        plugin.getMessages().send(player, "waystone-rename-prompt", Map.of("name", oldName));
    }

    public void promptSaveWithName(Player player) {
        if (player == null) return;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int maxWaystones = getMaxWaystones(profile);
        if (profile.getWaystones().size() >= maxWaystones) {
            plugin.getMessages().send(player, "waystone-full", Map.of("max", String.valueOf(maxWaystones)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }
        pendingPrompts.put(player.getUniqueId(), new PendingPrompt(null, System.currentTimeMillis() + PROMPT_TIMEOUT_MS));
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
        plugin.getMessages().send(player, "waystone-save-name-prompt");
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        PendingPrompt prompt = pendingPrompts.get(player.getUniqueId());
        if (prompt == null) return;

        if (System.currentTimeMillis() > prompt.expiresAtMs()) {
            pendingPrompts.remove(player.getUniqueId());
            return;
        }

        event.setCancelled(true);
        pendingPrompts.remove(player.getUniqueId());
        String input = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            if (input.equalsIgnoreCase("huy") || input.equalsIgnoreCase("hủy") || input.equalsIgnoreCase("cancel")) {
                plugin.getMessages().send(player, "waystone-rename-cancelled");
                WaystoneGui.open(plugin, player);
                return;
            }
            if (prompt.oldName() == null) {
                saveCurrentLocation(player, input);
            } else {
                renameWaystone(player, prompt.oldName(), input);
            }
            WaystoneGui.open(plugin, player);
        });
    }

    public void cleanup(UUID uuid) {
        if (uuid != null) {
            pendingPrompts.remove(uuid);
        }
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
