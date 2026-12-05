package vn.endlesstraveler.storage;

import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DatabaseManager {
    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    private Connection connection;

    public record LeaderboardEntry(String playerName, int value) {}

    public DatabaseManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        initDatabase();
    }

    private void initDatabase() {
        try {
            File folder = plugin.getDataFolder();
            if (!folder.exists()) {
                folder.mkdirs();
            }
            String dbFile = plugin.getConfigManager().getConfig().getString("storage.file", "data.db");
            File path = new File(folder, dbFile);
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection("jdbc:sqlite:" + path.getAbsolutePath());

            try (Statement st = connection.createStatement()) {
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS et_players (
                        uuid TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        coins INTEGER NOT NULL DEFAULT 0,
                        active_title TEXT NOT NULL DEFAULT '',
                        max_mana REAL NOT NULL DEFAULT 100.0,
                        hud_enabled INTEGER NOT NULL DEFAULT 1,
                        mana_hud_enabled INTEGER NOT NULL DEFAULT 1,
                        region_titles_enabled INTEGER NOT NULL DEFAULT 1,
                        unlocked_chapters TEXT NOT NULL DEFAULT '',
                        quest_progress TEXT NOT NULL DEFAULT '',
                        completed_quests TEXT NOT NULL DEFAULT '',
                        claimed_quests TEXT NOT NULL DEFAULT '',
                        bosses_slain TEXT NOT NULL DEFAULT '',
                        unlocked_titles TEXT NOT NULL DEFAULT '',
                        unlocked_realms TEXT NOT NULL DEFAULT '',
                        accessories TEXT NOT NULL DEFAULT '',
                        pet_type TEXT NOT NULL DEFAULT '',
                        pet_level INTEGER NOT NULL DEFAULT 1,
                        pet_active INTEGER NOT NULL DEFAULT 0,
                        discovered_biomes TEXT NOT NULL DEFAULT '',
                        backpack_data TEXT NOT NULL DEFAULT '',
                        waystones TEXT NOT NULL DEFAULT '',
                        origin_type TEXT NOT NULL DEFAULT '',
                        element_type TEXT NOT NULL DEFAULT '',
                        owned_pets TEXT NOT NULL DEFAULT '',
                        pet_revive_at INTEGER NOT NULL DEFAULT 0,
                        backpack_rows INTEGER NOT NULL DEFAULT 1,
                        waystone_slots INTEGER NOT NULL DEFAULT 2,
                        secondary_element_type TEXT NOT NULL DEFAULT '',
                        title_font_scale INTEGER NOT NULL DEFAULT 0,
                        relic_pouch_data TEXT NOT NULL DEFAULT ''
                    )
                    """);
            }

            ensureColumn("mana_hud_enabled", "INTEGER NOT NULL DEFAULT 1");
            ensureColumn("region_titles_enabled", "INTEGER NOT NULL DEFAULT 1");
            ensureColumn("accessories", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("pet_type", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("pet_level", "INTEGER NOT NULL DEFAULT 1");
            ensureColumn("pet_active", "INTEGER NOT NULL DEFAULT 0");
            ensureColumn("discovered_biomes", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("backpack_data", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("waystones", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("origin_type", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("element_type", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("owned_pets", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("pet_revive_at", "INTEGER NOT NULL DEFAULT 0");
            ensureColumn("backpack_rows", "INTEGER NOT NULL DEFAULT 1");
            ensureColumn("waystone_slots", "INTEGER NOT NULL DEFAULT 2");
            ensureColumn("secondary_element_type", "TEXT NOT NULL DEFAULT ''");
            ensureColumn("title_font_scale", "INTEGER NOT NULL DEFAULT 0");
            ensureColumn("relic_pouch_data", "TEXT NOT NULL DEFAULT ''");

            try (Statement st = connection.createStatement()) {
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS et_market_listings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        seller_uuid TEXT NOT NULL,
                        seller_name TEXT NOT NULL,
                        item_id TEXT NOT NULL,
                        display_name TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        price_vault REAL NOT NULL,
                        item_data TEXT NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS et_market_earnings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        seller_uuid TEXT NOT NULL,
                        amount REAL NOT NULL,
                        summary TEXT NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_fishing_stats (
                        uuid TEXT PRIMARY KEY,
                        total_caught INTEGER NOT NULL DEFAULT 0,
                        best_streak INTEGER NOT NULL DEFAULT 0,
                        largest_weight REAL NOT NULL DEFAULT 0.0,
                        largest_species TEXT NOT NULL DEFAULT '',
                        total_sold_vault REAL NOT NULL DEFAULT 0.0,
                        legendary_caught INTEGER NOT NULL DEFAULT 0
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_fish_codex (
                        uuid TEXT NOT NULL,
                        species_id TEXT NOT NULL,
                        first_caught_at INTEGER NOT NULL DEFAULT 0,
                        total_caught INTEGER NOT NULL DEFAULT 0,
                        largest_weight REAL NOT NULL DEFAULT 0.0,
                        best_quality TEXT NOT NULL DEFAULT 'NORMAL',
                        PRIMARY KEY (uuid, species_id)
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_cooking_stats (
                        uuid TEXT PRIMARY KEY,
                        cooking_level INTEGER NOT NULL DEFAULT 1,
                        cooking_xp INTEGER NOT NULL DEFAULT 0,
                        total_cooked INTEGER NOT NULL DEFAULT 0,
                        legendary_dishes INTEGER NOT NULL DEFAULT 0,
                        daily_recipe_counts TEXT NOT NULL DEFAULT '',
                        daily_reset_day INTEGER NOT NULL DEFAULT 0
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_recipe_unlocks (
                        uuid TEXT NOT NULL,
                        recipe_id TEXT NOT NULL,
                        unlocked_at INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY (uuid, recipe_id)
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_food_buffs (
                        uuid TEXT NOT NULL,
                        buff_group TEXT NOT NULL,
                        buff_id TEXT NOT NULL,
                        quality TEXT NOT NULL DEFAULT 'NORMAL',
                        power_mult REAL NOT NULL DEFAULT 1.0,
                        expires_at INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY (uuid, buff_group)
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS et_cooking_stations (
                        id TEXT PRIMARY KEY,
                        world TEXT NOT NULL,
                        x INTEGER NOT NULL,
                        y INTEGER NOT NULL,
                        z INTEGER NOT NULL,
                        station_type TEXT NOT NULL,
                        owner_uuid TEXT NOT NULL,
                        has_water INTEGER NOT NULL DEFAULT 0,
                        state_data TEXT NOT NULL DEFAULT '',
                        updated_at INTEGER NOT NULL DEFAULT 0
                    )
                    """);
            }

            backupBeforeMigrationIfNeeded(path, List.of(
                    "discovered_recipes", "fish_trophy_stands", "fish_trophy_contents", "et_placed_feasts",
                    "player_farming_progress", "farm_crops", "farm_machines",
                    "ranch_animals", "ranch_stations"));

            try (Statement st = connection.createStatement()) {
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS et_placed_feasts (
                        feast_id TEXT PRIMARY KEY,
                        world_name TEXT NOT NULL,
                        block_x INTEGER NOT NULL,
                        block_y INTEGER NOT NULL,
                        block_z INTEGER NOT NULL,
                        facing TEXT NOT NULL DEFAULT 'NORTH',
                        item_id TEXT NOT NULL,
                        recipe_id TEXT NOT NULL DEFAULT '',
                        quality_id TEXT NOT NULL DEFAULT 'NORMAL',
                        buff_id TEXT NOT NULL DEFAULT '',
                        servings INTEGER NOT NULL DEFAULT 4,
                        max_servings INTEGER NOT NULL DEFAULT 4,
                        owner_uuid TEXT NOT NULL,
                        owner_name TEXT NOT NULL DEFAULT '',
                        created_at INTEGER NOT NULL
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS discovered_recipes (
                        player_uuid TEXT NOT NULL,
                        recipe_id TEXT NOT NULL,
                        discovered_at INTEGER NOT NULL,
                        discovery_source TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY (player_uuid, recipe_id)
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS fish_trophy_stands (
                        stand_id TEXT PRIMARY KEY,
                        world_name TEXT NOT NULL,
                        block_x INTEGER NOT NULL,
                        block_y INTEGER NOT NULL,
                        block_z INTEGER NOT NULL,
                        facing TEXT NOT NULL DEFAULT 'NORTH',
                        stand_type TEXT NOT NULL,
                        owner_uuid TEXT NOT NULL,
                        owner_name TEXT NOT NULL DEFAULT '',
                        created_at INTEGER NOT NULL
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS fish_trophy_contents (
                        stand_id TEXT PRIMARY KEY,
                        fish_id TEXT NOT NULL,
                        fish_weight REAL NOT NULL,
                        fish_rarity TEXT NOT NULL,
                        fish_quality TEXT NOT NULL,
                        catcher_uuid TEXT NOT NULL,
                        catcher_name TEXT NOT NULL DEFAULT '',
                        caught_at INTEGER NOT NULL DEFAULT 0,
                        is_record INTEGER NOT NULL DEFAULT 0,
                        fish_metadata TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY (stand_id) REFERENCES fish_trophy_stands(stand_id) ON DELETE CASCADE
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_farming_progress (
                        player_uuid TEXT PRIMARY KEY,
                        farming_xp INTEGER NOT NULL DEFAULT 0,
                        farming_level INTEGER NOT NULL DEFAULT 1,
                        ranching_xp INTEGER NOT NULL DEFAULT 0,
                        ranching_level INTEGER NOT NULL DEFAULT 1,
                        total_harvested INTEGER NOT NULL DEFAULT 0,
                        data_version INTEGER NOT NULL DEFAULT 1
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS farm_crops (
                        crop_id TEXT PRIMARY KEY,
                        world_name TEXT NOT NULL,
                        block_x INTEGER NOT NULL,
                        block_y INTEGER NOT NULL,
                        block_z INTEGER NOT NULL,
                        crop_type TEXT NOT NULL,
                        owner_uuid TEXT NOT NULL,
                        planted_at INTEGER NOT NULL,
                        last_watered_at INTEGER NOT NULL DEFAULT 0,
                        last_harvest_at INTEGER NOT NULL DEFAULT 0,
                        fertilizer_id TEXT NOT NULL DEFAULT '',
                        regrow_count INTEGER NOT NULL DEFAULT 0,
                        finalized_grade TEXT NOT NULL DEFAULT '',
                        data_version INTEGER NOT NULL DEFAULT 1
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS farm_machines (
                        machine_id TEXT PRIMARY KEY,
                        owner_uuid TEXT NOT NULL,
                        owner_name TEXT NOT NULL DEFAULT '',
                        world_name TEXT NOT NULL,
                        block_x INTEGER NOT NULL,
                        block_y INTEGER NOT NULL,
                        block_z INTEGER NOT NULL,
                        machine_type TEXT NOT NULL,
                        machine_level INTEGER NOT NULL DEFAULT 1,
                        stored_water INTEGER NOT NULL DEFAULT 0,
                        stored_items TEXT NOT NULL DEFAULT '',
                        last_cycle_at INTEGER NOT NULL DEFAULT 0,
                        enabled INTEGER NOT NULL DEFAULT 1,
                        data_version INTEGER NOT NULL DEFAULT 1
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS ranch_animals (
                        entity_uuid TEXT PRIMARY KEY,
                        owner_uuid TEXT NOT NULL,
                        owner_name TEXT NOT NULL DEFAULT '',
                        world_name TEXT NOT NULL,
                        animal_type TEXT NOT NULL,
                        last_fed_at INTEGER NOT NULL DEFAULT 0,
                        last_watered_at INTEGER NOT NULL DEFAULT 0,
                        last_bred_at INTEGER NOT NULL DEFAULT 0,
                        last_produce_at INTEGER NOT NULL DEFAULT 0,
                        data_version INTEGER NOT NULL DEFAULT 1
                    )
                    """);
                st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS ranch_stations (
                        station_id TEXT PRIMARY KEY,
                        owner_uuid TEXT NOT NULL,
                        owner_name TEXT NOT NULL DEFAULT '',
                        world_name TEXT NOT NULL,
                        block_x INTEGER NOT NULL,
                        block_y INTEGER NOT NULL,
                        block_z INTEGER NOT NULL,
                        station_type TEXT NOT NULL,
                        stored_amount INTEGER NOT NULL DEFAULT 0,
                        stored_food_type TEXT NOT NULL DEFAULT '',
                        last_cycle_at INTEGER NOT NULL DEFAULT 0,
                        enabled INTEGER NOT NULL DEFAULT 1,
                        data_version INTEGER NOT NULL DEFAULT 1
                    )
                    """);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Lỗi khởi tạo SQLite: " + e.getMessage());
        }
    }

    private void backupBeforeMigrationIfNeeded(File dbPath, List<String> requiredTables) {
        if (connection == null || dbPath == null || !dbPath.exists() || dbPath.length() == 0L) return;
        boolean needsMigration = false;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?")) {
            for (String tbl : requiredTables) {
                ps.setString(1, tbl);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        needsMigration = true;
                        break;
                    }
                }
            }
        } catch (SQLException ignored) {
            return;
        }
        if (!needsMigration) return;

        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        File bakFile = new File(dbPath.getParentFile(), dbPath.getName() + ".bak-" + stamp);
        try {
            Files.copy(dbPath.toPath(), bakFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            plugin.getLogger().info("[Database] Đã sao lưu database trước khi nâng cấp bảng: " + bakFile.getName());
        } catch (Exception e) {
            plugin.getLogger().warning("[Database] Không thể tạo file backup trước migration: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }

    private void ensureColumn(String colName, String colDef) {
        if (connection == null) return;
        boolean exists = false;
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(et_players)")) {
            while (rs.next()) {
                if (colName.equalsIgnoreCase(rs.getString("name"))) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                st.executeUpdate("ALTER TABLE et_players ADD COLUMN " + colName + " " + colDef);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Không thể di trú cột " + colName + ": " + e.getMessage());
        }
    }

    public PlayerProfile getOrLoad(UUID uuid, String name) {
        PlayerProfile existing = profiles.get(uuid);
        if (existing != null) {
            if (name != null && !name.isEmpty()) {
                existing.setPlayerName(name);
            }
            return existing;
        }
        PlayerProfile loaded = loadFromDb(uuid, name);
        profiles.put(uuid, loaded);
        return loaded;
    }

    public PlayerProfile getCached(UUID uuid) {
        return profiles.get(uuid);
    }

    private PlayerProfile loadFromDb(UUID uuid, String name) {
        int startCoins = plugin.getConfigManager().getConfig().getInt("plugin.starting-coins", 5);
        double maxMana = plugin.getConfigManager().getConfig().getDouble("mana.max-mana", 100.0);
        boolean hudDefault = plugin.getConfigManager().getConfig().getBoolean("plugin.actionbar-hud-default", true);
        boolean regionDefault = plugin.getConfigManager().getConfig().getBoolean("region-titles.enabled-by-default", true);
        PlayerProfile profile = new PlayerProfile(uuid, name == null ? "Traveler" : name, startCoins, maxMana, hudDefault);
        profile.setRegionTitlesEnabled(regionDefault);

        if (connection == null) return profile;

        String sql = "SELECT * FROM et_players WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    profile.setCoins(rs.getInt("coins"));
                    profile.setActiveTitle(rs.getString("active_title"));
                    profile.setMaxMana(rs.getDouble("max_mana"));
                    profile.setMana(profile.getMaxMana());
                    int manaHudVal = rs.getInt("mana_hud_enabled");
                    profile.setHudEnabled(!rs.wasNull() ? manaHudVal == 1 : hudDefault);
                    int regVal = rs.getInt("region_titles_enabled");
                    profile.setRegionTitlesEnabled(!rs.wasNull() ? regVal == 1 : regionDefault);
                    readSet(rs.getString("unlocked_chapters"), profile.getUnlockedChapters());
                    readIntMap(rs.getString("quest_progress"), profile.getQuestProgress());
                    readSet(rs.getString("completed_quests"), profile.getCompletedQuests());
                    readSet(rs.getString("claimed_quests"), profile.getClaimedQuests());
                    readIntMap(rs.getString("bosses_slain"), profile.getBossesSlain());
                    readSet(rs.getString("unlocked_titles"), profile.getUnlockedTitles());
                    readSet(rs.getString("unlocked_realms"), profile.getUnlockedRealms());
                    readStringMap(rs.getString("accessories"), profile.getEquippedAccessories());
                    profile.setPetType(rs.getString("pet_type"));
                    profile.setPetLevel(Math.max(1, rs.getInt("pet_level")));
                    profile.setPetActive(rs.getInt("pet_active") == 1);
                    readSet(rs.getString("discovered_biomes"), profile.getDiscoveredBiomes());
                    profile.setBackpackData(rs.getString("backpack_data"));
                    readStringMap(rs.getString("waystones"), profile.getWaystones());
                    profile.setOriginType(rs.getString("origin_type"));
                    profile.setElementType(rs.getString("element_type"));
                    readSet(rs.getString("owned_pets"), profile.getOwnedPets());
                    if (!profile.getPetType().isEmpty() && profile.getOwnedPets().isEmpty()) {
                        profile.getOwnedPets().add(profile.getPetType().toUpperCase(Locale.ROOT));
                    }
                    profile.setPetReviveAt(rs.getLong("pet_revive_at"));
                    int bpRows = rs.getInt("backpack_rows");
                    profile.setBackpackRows(!rs.wasNull() && bpRows >= 1 ? bpRows : 1);
                    int wsSlots = rs.getInt("waystone_slots");
                    profile.setWaystoneSlots(!rs.wasNull() && wsSlots >= 2 ? wsSlots : 2);
                    profile.setSecondaryElementType(rs.getString("secondary_element_type"));
                    int fontScale = rs.getInt("title_font_scale");
                    profile.setTitleFontScale(!rs.wasNull() ? fontScale : 0);
                    profile.setRelicPouchData(rs.getString("relic_pouch_data"));
                    profile.clearDirty();
                } else {
                    profile.markDirty();
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi đọc dữ liệu người chơi " + uuid + ": " + e.getMessage());
        }
        return profile;
    }

    public synchronized void saveProfile(PlayerProfile profile) {
        if (connection == null || profile == null) return;
        String sql = """
            INSERT INTO et_players (
                uuid, name, coins, active_title, max_mana, hud_enabled, mana_hud_enabled,
                region_titles_enabled, unlocked_chapters, quest_progress, completed_quests,
                claimed_quests, bosses_slain, unlocked_titles, unlocked_realms,
                accessories, pet_type, pet_level, pet_active, discovered_biomes,
                backpack_data, waystones, origin_type, element_type, owned_pets, pet_revive_at,
                backpack_rows, waystone_slots, secondary_element_type, title_font_scale, relic_pouch_data
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                name = excluded.name,
                coins = excluded.coins,
                active_title = excluded.active_title,
                max_mana = excluded.max_mana,
                hud_enabled = excluded.hud_enabled,
                mana_hud_enabled = excluded.mana_hud_enabled,
                region_titles_enabled = excluded.region_titles_enabled,
                unlocked_chapters = excluded.unlocked_chapters,
                quest_progress = excluded.quest_progress,
                completed_quests = excluded.completed_quests,
                claimed_quests = excluded.claimed_quests,
                bosses_slain = excluded.bosses_slain,
                unlocked_titles = excluded.unlocked_titles,
                unlocked_realms = excluded.unlocked_realms,
                accessories = excluded.accessories,
                pet_type = excluded.pet_type,
                pet_level = excluded.pet_level,
                pet_active = excluded.pet_active,
                discovered_biomes = excluded.discovered_biomes,
                backpack_data = excluded.backpack_data,
                waystones = excluded.waystones,
                origin_type = excluded.origin_type,
                element_type = excluded.element_type,
                owned_pets = excluded.owned_pets,
                pet_revive_at = excluded.pet_revive_at,
                backpack_rows = excluded.backpack_rows,
                waystone_slots = excluded.waystone_slots,
                secondary_element_type = excluded.secondary_element_type,
                title_font_scale = excluded.title_font_scale,
                relic_pouch_data = excluded.relic_pouch_data
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, profile.getUuid().toString());
            ps.setString(2, profile.getPlayerName());
            ps.setInt(3, profile.getCoins());
            ps.setString(4, profile.getActiveTitle());
            ps.setDouble(5, profile.getMaxMana());
            ps.setInt(6, profile.isHudEnabled() ? 1 : 0);
            ps.setInt(7, profile.isHudEnabled() ? 1 : 0);
            ps.setInt(8, profile.isRegionTitlesEnabled() ? 1 : 0);
            ps.setString(9, writeSet(profile.getUnlockedChapters()));
            ps.setString(10, writeIntMap(profile.getQuestProgress()));
            ps.setString(11, writeSet(profile.getCompletedQuests()));
            ps.setString(12, writeSet(profile.getClaimedQuests()));
            ps.setString(13, writeIntMap(profile.getBossesSlain()));
            ps.setString(14, writeSet(profile.getUnlockedTitles()));
            ps.setString(15, writeSet(profile.getUnlockedRealms()));
            ps.setString(16, writeStringMap(profile.getEquippedAccessories()));
            ps.setString(17, profile.getPetType());
            ps.setInt(18, profile.getPetLevel());
            ps.setInt(19, profile.isPetActive() ? 1 : 0);
            ps.setString(20, writeSet(profile.getDiscoveredBiomes()));
            ps.setString(21, profile.getBackpackData());
            ps.setString(22, writeStringMap(profile.getWaystones()));
            ps.setString(23, profile.getOriginType());
            ps.setString(24, profile.getElementType());
            ps.setString(25, writeSet(profile.getOwnedPets()));
            ps.setLong(26, profile.getPetReviveAt());
            ps.setInt(27, profile.getBackpackRows());
            ps.setInt(28, profile.getWaystoneSlots());
            ps.setString(29, profile.getSecondaryElementType());
            ps.setInt(30, profile.getTitleFontScale());
            ps.setString(31, profile.getRelicPouchData());
            ps.executeUpdate();
            profile.clearDirty();
        } catch (SQLException e) {
            plugin.getLogger().warning("Lỗi lưu dữ liệu người chơi " + profile.getUuid() + ": " + e.getMessage());
        }
    }

    public List<LeaderboardEntry> getTopBosses(int limit) {
        return getTopByCategory("BOSSES", limit);
    }

    public List<LeaderboardEntry> getTopQuests(int limit) {
        return getTopByCategory("QUESTS", limit);
    }

    public List<LeaderboardEntry> getTopCoins(int limit) {
        return getTopByCategory("COINS", limit);
    }

    private synchronized List<LeaderboardEntry> getTopByCategory(String category, int limit) {
        Map<String, LeaderboardEntry> byUuid = new LinkedHashMap<>();
        if (connection != null) {
            String sql = "SELECT uuid, name, coins, claimed_quests, bosses_slain FROM et_players";
            try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    String uuid = rs.getString("uuid");
                    String name = rs.getString("name");
                    int val = switch (category) {
                        case "COINS" -> rs.getInt("coins");
                        case "QUESTS" -> countLines(rs.getString("claimed_quests"));
                        default -> sumMapValues(rs.getString("bosses_slain"));
                    };
                    byUuid.put(uuid, new LeaderboardEntry(name, val));
                }
            } catch (SQLException ignored) {
            }
        }
        for (PlayerProfile p : profiles.values()) {
            int val = switch (category) {
                case "COINS" -> p.getCoins();
                case "QUESTS" -> p.getClaimedQuests().size();
                default -> p.getTotalBossesSlain();
            };
            byUuid.put(p.getUuid().toString(), new LeaderboardEntry(p.getPlayerName(), val));
        }
        return byUuid.values().stream()
                .sorted(Comparator.comparingInt(LeaderboardEntry::value).reversed())
                .limit(Math.max(1, limit))
                .toList();
    }

    private static int countLines(String raw) {
        if (raw == null || raw.isEmpty()) return 0;
        int cnt = 0;
        for (String s : raw.split("\n")) {
            if (!s.trim().isEmpty()) cnt++;
        }
        return cnt;
    }

    private static int sumMapValues(String raw) {
        if (raw == null || raw.isEmpty()) return 0;
        int sum = 0;
        for (String line : raw.split("\n")) {
            int idx = line.lastIndexOf('=');
            if (idx > 0) {
                try {
                    sum += Integer.parseInt(line.substring(idx + 1).trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return sum;
    }

    public void saveAllDirty() {
        for (PlayerProfile p : profiles.values()) {
            if (p.isDirty()) {
                saveProfile(p);
            }
        }
    }

    public void unload(UUID uuid) {
        PlayerProfile p = profiles.remove(uuid);
        if (p != null) {
            saveProfile(p);
        }
    }

    public void close() {
        saveAllDirty();
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private static String writeSet(Set<String> set) {
        return String.join("\n", set);
    }

    private static void readSet(String raw, Set<String> target) {
        if (raw == null || raw.isEmpty()) return;
        for (String line : raw.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) target.add(trimmed);
        }
    }

    private static String writeIntMap(Map<String, Integer> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (!sb.isEmpty()) sb.append('\n');
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        return sb.toString();
    }

    private static void readIntMap(String raw, Map<String, Integer> target) {
        if (raw == null || raw.isEmpty()) return;
        for (String line : raw.split("\n")) {
            int idx = line.lastIndexOf('=');
            if (idx > 0) {
                String k = line.substring(0, idx).trim();
                try {
                    int v = Integer.parseInt(line.substring(idx + 1).trim());
                    target.put(k, v);
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private static String writeStringMap(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (!sb.isEmpty()) sb.append('\n');
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        return sb.toString();
    }

    private static void readStringMap(String raw, Map<String, String> target) {
        if (raw == null || raw.isEmpty()) return;
        for (String line : raw.split("\n")) {
            int idx = line.lastIndexOf('=');
            if (idx > 0) {
                String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if (!k.isEmpty() && !v.isEmpty()) {
                    target.put(k, v);
                }
            }
        }
    }
}
