package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.RanchGui;
import vn.endlesstraveler.manager.FarmingManager.FarmingStats;
import vn.endlesstraveler.model.QuestType;
import vn.endlesstraveler.util.InventoryUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Hệ thống Chăn Nuôi Trang Trại (Ranching Phase 2):
 * - Tách biệt 100% với Pet ALLAY/WOLF/FOX/BREEZE của CompanionManager.
 * - Hỗ trợ 5 loài vanilla: COW, SHEEP, PIG, CHICKEN, RABBIT.
 * - Máng Thức Ăn Gỗ/Sắt 3D & Máng Nước 3D (ItemDisplay + Interaction + TextDisplay).
 * - Phân phối thức ăn/nước & sinh sản có kiểm soát (cooldown + population cap) theo batch 45s trên chunk đã load.
 */
public class RanchingManager implements Listener {

    public static final Set<EntityType> SUPPORTED_ANIMALS = Set.of(
            EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN, EntityType.RABBIT
    );

    public record AnimalSpec(EntityType type, String displayName, Set<Material> feeds,
                             String produceItemId, int xpCare, int xpBreed) {}

    public record RanchStationSpec(String itemId, String displayName, String kind, int tier,
                                   int requiredLevel, int radius, int maxCapacity) {}

    public static class RegisteredAnimal {
        public final UUID entityUuid;
        public final UUID ownerUuid;
        public final String ownerName;
        public final String worldName;
        public final EntityType animalType;
        public volatile long lastFedAt;
        public volatile long lastWateredAt;
        public volatile long lastBredAt;
        public volatile long lastProduceAt;

        public RegisteredAnimal(UUID entityUuid, UUID ownerUuid, String ownerName, String worldName,
                                EntityType animalType, long lastFedAt, long lastWateredAt,
                                long lastBredAt, long lastProduceAt) {
            this.entityUuid = entityUuid;
            this.ownerUuid = ownerUuid;
            this.ownerName = ownerName != null ? ownerName : "";
            this.worldName = worldName;
            this.animalType = animalType;
            this.lastFedAt = lastFedAt;
            this.lastWateredAt = lastWateredAt;
            this.lastBredAt = lastBredAt;
            this.lastProduceAt = lastProduceAt;
        }
    }

    public static class RanchStation {
        public final String stationId;
        public final UUID ownerUuid;
        public final String ownerName;
        public final String worldName;
        public final int x, y, z;
        public final String stationType;
        public volatile int storedAmount;
        public volatile String storedFoodType;
        public volatile long lastCycleAt;
        public volatile boolean enabled;

        public UUID itemDisplayUuid;
        public UUID textDisplayUuid;
        public UUID interactionUuid;
        public final AtomicBoolean busy = new AtomicBoolean(false);

        public RanchStation(String stationId, UUID ownerUuid, String ownerName, String worldName,
                            int x, int y, int z, String stationType, int storedAmount,
                            String storedFoodType, long lastCycleAt, boolean enabled) {
            this.stationId = stationId;
            this.ownerUuid = ownerUuid;
            this.ownerName = ownerName != null ? ownerName : "";
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.stationType = stationType;
            this.storedAmount = Math.max(0, storedAmount);
            this.storedFoodType = storedFoodType != null ? storedFoodType : "";
            this.lastCycleAt = lastCycleAt;
            this.enabled = enabled;
        }
    }

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey keyRanchOwner;
    private final Map<EntityType, AnimalSpec> animalSpecs = new EnumMap<>(EntityType.class);
    private final Map<String, RanchStationSpec> stationSpecs = new LinkedHashMap<>();

    private final Map<UUID, RegisteredAnimal> animalsByUuid = new ConcurrentHashMap<>();
    private final Map<String, RanchStation> stationsById = new ConcurrentHashMap<>();
    private final Map<String, RanchStation> stationsByBlockKey = new ConcurrentHashMap<>();
    private final Map<UUID, RanchStation> stationInteractionIndex = new ConcurrentHashMap<>();
    private final Map<UUID, Long> cooldownMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastInteractMs = new ConcurrentHashMap<>();
    private BukkitTask batchTask;

    private boolean enabled = true;
    private int maxLevel = 10;
    private int batchIntervalSeconds = 45;
    private int maxAnimalsPerOwner = 16;
    private int maxAnimalsPerChunk = 24;
    private long breedingCooldownMs = 1_500_000L;
    private boolean autoBreedingEnabled = true;
    private long fedDurationMs = 1_800_000L;
    private long wateredDurationMs = 1_800_000L;
    private long produceCooldownMs = 600_000L;
    private int maxStationsPerPlayer = 16;
    private int maxStationsPerChunk = 8;

    public RanchingManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.keyRanchOwner = new NamespacedKey(plugin, "et_ranch_owner");
        reload();
        loadAllFromDb();
        restartTask();
    }

    public synchronized void reload() {
        animalSpecs.clear();
        stationSpecs.clear();
        YamlConfiguration cfg = plugin.getConfigManager().getRanchingConfig();
        if (cfg != null) {
            enabled = cfg.getBoolean("settings.enabled", true);
            maxLevel = Math.max(1, cfg.getInt("settings.max-level", 10));
            batchIntervalSeconds = Math.max(15, cfg.getInt("settings.batch-interval-seconds", 45));
            maxAnimalsPerOwner = Math.max(2, cfg.getInt("settings.max-animals-per-owner", 16));
            maxAnimalsPerChunk = Math.max(4, cfg.getInt("settings.max-animals-per-chunk", 24));
            breedingCooldownMs = Math.max(60L, cfg.getLong("settings.breeding-cooldown-seconds", 1500L)) * 1000L;
            autoBreedingEnabled = cfg.getBoolean("settings.auto-breeding-enabled", true);
            fedDurationMs = Math.max(60L, cfg.getLong("settings.fed-duration-seconds", 1800L)) * 1000L;
            wateredDurationMs = Math.max(60L, cfg.getLong("settings.watered-duration-seconds", 1800L)) * 1000L;
            produceCooldownMs = Math.max(60L, cfg.getLong("settings.produce-cooldown-seconds", 600L)) * 1000L;
            maxStationsPerPlayer = Math.max(1, cfg.getInt("settings.max-stations-per-player", 16));
            maxStationsPerChunk = Math.max(1, cfg.getInt("settings.max-stations-per-chunk", 8));

            ConfigurationSection aSec = cfg.getConfigurationSection("animals");
            if (aSec != null) {
                for (String key : aSec.getKeys(false)) {
                    try {
                        EntityType et = EntityType.valueOf(key.toUpperCase(Locale.ROOT));
                        if (!isSupportedLivestock(et)) continue;
                        Set<Material> feeds = new LinkedHashSet<>();
                        for (String mName : aSec.getStringList(key + ".feeds")) {
                            Material m = Material.matchMaterial(mName);
                            if (m != null) feeds.add(m);
                        }
                        animalSpecs.put(et, new AnimalSpec(
                                et,
                                aSec.getString(key + ".display-name", key),
                                Set.copyOf(feeds),
                                aSec.getString(key + ".produce-item-id", "").toLowerCase(Locale.ROOT),
                                Math.max(1, aSec.getInt(key + ".xp-care", 6)),
                                Math.max(5, aSec.getInt(key + ".xp-breed", 20))
                        ));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }

            ConfigurationSection sSec = cfg.getConfigurationSection("stations");
            if (sSec != null) {
                for (String sid : sSec.getKeys(false)) {
                    String idLow = sid.toLowerCase(Locale.ROOT);
                    stationSpecs.put(idLow, new RanchStationSpec(
                            idLow,
                            sSec.getString(sid + ".display-name", sid),
                            sSec.getString(sid + ".kind", "FEEDER").toUpperCase(Locale.ROOT),
                            Math.max(1, sSec.getInt(sid + ".tier", 1)),
                            Math.max(1, sSec.getInt(sid + ".required-ranching-level", 1)),
                            Math.max(2, sSec.getInt(sid + ".radius", 6)),
                            Math.max(16, sSec.getInt(sid + ".max-capacity", 64))
                    ));
                }
            }
        }
        plugin.getLogger().info("[Ranching] Đã nạp " + animalSpecs.size() + " loài gia súc & " + stationSpecs.size() + " thiết bị.");
    }

    public void restartTask() {
        if (batchTask != null) {
            batchTask.cancel();
            batchTask = null;
        }
        if (!enabled) return;
        long ticks = batchIntervalSeconds * 20L;
        batchTask = Bukkit.getScheduler().runTaskTimer(plugin, this::runBatchCycle, ticks, ticks);
    }

    // =========================================================================
    // Pure Helpers (Unit-Testable)
    // =========================================================================

    public static boolean isSupportedLivestock(EntityType type) {
        return type != null && SUPPORTED_ANIMALS.contains(type);
    }

    public static boolean isValidFeedForAnimal(EntityType type, Material food) {
        if (type == null || food == null) return false;
        return switch (type) {
            case COW, SHEEP -> food == Material.WHEAT;
            case PIG -> food == Material.CARROT || food == Material.POTATO || food == Material.BEETROOT;
            case CHICKEN -> food == Material.WHEAT_SEEDS || food == Material.BEETROOT_SEEDS
                    || food == Material.MELON_SEEDS || food == Material.PUMPKIN_SEEDS;
            case RABBIT -> food == Material.CARROT || food == Material.GOLDEN_CARROT || food == Material.DANDELION;
            default -> false;
        };
    }

    public static boolean isAnyValidRanchFeed(Material food) {
        if (food == null) return false;
        for (EntityType et : SUPPORTED_ANIMALS) {
            if (isValidFeedForAnimal(et, food)) return true;
        }
        return false;
    }

    public static boolean canBreedPair(boolean adultA, boolean adultB, boolean fedA, boolean fedB,
                                       boolean wateredA, boolean wateredB, long nowMs,
                                       long lastBredA, long lastBredB, long cooldownMs,
                                       int currentCount, int maxCount) {
        if (!adultA || !adultB || !fedA || !fedB || !wateredA || !wateredB) return false;
        if (currentCount >= maxCount) return false;
        return (nowMs - lastBredA) >= cooldownMs && (nowMs - lastBredB) >= cooldownMs;
    }

    public static int computeXpForNextLevel(int currentLevel) {
        int lvl = Math.max(1, currentLevel);
        return 75 + (lvl - 1) * 60 + (lvl - 1) * (lvl - 1) * 16;
    }

    public static String blockKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public static String blockKey(Block b) {
        return blockKey(b.getWorld().getName(), b.getX(), b.getY(), b.getZ());
    }

    public Map<EntityType, AnimalSpec> getAllAnimalSpecs() { return Collections.unmodifiableMap(animalSpecs); }
    public Map<String, RanchStationSpec> getAllStationSpecs() { return Collections.unmodifiableMap(stationSpecs); }
    public RanchStation getStation(String id) { return stationsById.get(id); }
    public int getMaxLevel() { return maxLevel; }
    public int getMaxAnimalsPerOwner() { return maxAnimalsPerOwner; }
    public int getMaxAnimalsPerChunk() { return maxAnimalsPerChunk; }
    public long getBreedingCooldownMinutes() { return breedingCooldownMs / 60_000L; }

    public static boolean isOpenCollaborativeRanch() {
        return true;
    }

    public int countTotalAnimals() {
        return animalsByUuid.size();
    }

    public Map<EntityType, Integer> countAllAnimalsByType() {
        Map<EntityType, Integer> map = new EnumMap<>(EntityType.class);
        for (RegisteredAnimal ra : animalsByUuid.values()) {
            map.merge(ra.animalType, 1, Integer::sum);
        }
        return map;
    }

    public int countOwnerAnimals(UUID ownerUuid) {
        int c = 0;
        for (RegisteredAnimal ra : animalsByUuid.values()) {
            if (ra.ownerUuid.equals(ownerUuid)) c++;
        }
        return c;
    }

    public int countOwnerStations(UUID ownerUuid) {
        int c = 0;
        for (RanchStation s : stationsById.values()) {
            if (s.ownerUuid.equals(ownerUuid)) c++;
        }
        return c;
    }

    public Map<EntityType, Integer> countOwnerAnimalsByType(UUID ownerUuid) {
        Map<EntityType, Integer> map = new EnumMap<>(EntityType.class);
        for (RegisteredAnimal ra : animalsByUuid.values()) {
            if (ra.ownerUuid.equals(ownerUuid)) {
                map.merge(ra.animalType, 1, Integer::sum);
            }
        }
        return map;
    }

    public void addRanchingXp(Player player, int amount) {
        if (player == null || amount <= 0 || plugin.getFarmingManager() == null) return;
        FarmingStats st = plugin.getFarmingManager().getStats(player.getUniqueId());
        st.ranchingXp += amount;
        boolean leveled = false;
        while (st.ranchingLevel < maxLevel) {
            int need = computeXpForNextLevel(st.ranchingLevel);
            if (st.ranchingXp < need) break;
            st.ranchingXp -= need;
            st.ranchingLevel++;
            leveled = true;
        }
        saveStatsRanchSync(st);
        if (leveled) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.85f, 1.2f);
            plugin.getMessages().sendRaw(player, "<gold>🐄 <bold>Thăng Cấp Chăn Nuôi!</bold> Bạn đã đạt <yellow>Ranching Lv."
                    + st.ranchingLevel + "</yellow>!</gold>");
        }
    }

    // =========================================================================
    // Placing Ranching 3D Stations
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteractBlock(PlayerInteractEvent event) {
        if (!enabled || event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) return;

        String itemId = plugin.getOraxenHook().getCustomItemId(hand);
        if (itemId == null) return;
        String lowId = itemId.toLowerCase(Locale.ROOT);
        RanchStationSpec spec = stationSpecs.get(lowId);
        if (spec == null) return;

        event.setCancelled(true);
        Block clicked = event.getClickedBlock();
        if (clicked == null || event.getBlockFace() != BlockFace.UP || !clicked.getType().isSolid() || clicked.isLiquid()) {
            plugin.getMessages().sendRaw(player, "<red>Hãy chuột phải lên mặt khối rắn để đặt thiết bị chăn nuôi!");
            return;
        }
        if (!player.hasPermission("endlesstraveler.ranch.use")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền sử dụng tính năng Chăn Nuôi.");
            return;
        }

        long now = System.currentTimeMillis();
        Long prev = cooldownMs.get(player.getUniqueId());
        if (prev != null && now - prev < 200L) return;
        cooldownMs.put(player.getUniqueId(), now);

        FarmingStats st = plugin.getFarmingManager().getStats(player.getUniqueId());
        if (st.ranchingLevel < spec.requiredLevel()) {
            plugin.getMessages().sendRaw(player, "<red>Cần <yellow>Ranching Lv." + spec.requiredLevel()
                    + "</yellow> để đặt <gold>" + spec.displayName() + "</gold>!");
            return;
        }

        Block target = clicked.getRelative(BlockFace.UP);
        if (!target.getType().isAir()) {
            plugin.getMessages().sendRaw(player, "<red>Vị trí phía trên đang có vật cản!");
            return;
        }
        String bKey = blockKey(target);
        if (stationsByBlockKey.containsKey(bKey) || (plugin.getFarmingManager() != null && plugin.getFarmingManager().isFarmBlock(target))) {
            plugin.getMessages().sendRaw(player, "<red>Ô này đã có công trình trang trại!");
            return;
        }
        if (countOwnerStations(player.getUniqueId()) >= maxStationsPerPlayer && !player.hasPermission("endlesstraveler.farm.admin")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn đã đạt giới hạn <yellow>" + maxStationsPerPlayer + "</yellow> thiết bị chăn nuôi.");
            return;
        }
        int inChunk = countStationsInChunk(target.getWorld().getName(), target.getX() >> 4, target.getZ() >> 4);
        if (inChunk >= maxStationsPerChunk) {
            plugin.getMessages().sendRaw(player, "<red>Chunk này đã đạt tối đa <yellow>" + maxStationsPerChunk + "</yellow> thiết bị chăn nuôi.");
            return;
        }

        String sid = "rnc_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        RanchStation rs = new RanchStation(sid, player.getUniqueId(), player.getName(), target.getWorld().getName(),
                target.getX(), target.getY(), target.getZ(), spec.itemId(), 0, "", now, true);
        if (!insertStationSync(rs)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi lưu thiết bị chăn nuôi vào SQLite!");
            return;
        }

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);

        stationsById.put(rs.stationId, rs);
        stationsByBlockKey.put(bKey, rs);
        spawnStationDisplays(rs);

        target.getWorld().playSound(target.getLocation().add(0.5, 0.5, 0.5), Sound.BLOCK_WOOD_PLACE, 0.9f, 1.0f);
        if ("FEEDER".equals(spec.kind()) && plugin.getQuestManager() != null) {
            plugin.getQuestManager().handleProgress(player, QuestType.RANCH_FEEDER, "ANY", 1);
        }
        plugin.getMessages().sendRaw(player, "<green>✔ Đã đặt <gold>" + spec.displayName() + "</gold>! Chuột phải để nạp thức ăn/nước.");
    }

    // =========================================================================
    // Register Animals, Collect Care Products & Open Station GUIs
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (handleEntityInteract(event.getPlayer(), event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (handleEntityInteract(event.getPlayer(), event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    private boolean handleEntityInteract(Player player, Entity entity) {
        RanchStation st = stationInteractionIndex.get(entity.getUniqueId());
        if (st != null) {
            long now = System.currentTimeMillis();
            Long last = lastInteractMs.get(player.getUniqueId());
            if (last != null && now - last < 180L) return true;
            lastInteractMs.put(player.getUniqueId(), now);
            handleStationInteract(player, st);
            return true;
        }

        if (!enabled || !isSupportedLivestock(entity.getType())) return false;
        // Never touch CompanionManager pets!
        if (plugin.getCompanionManager() != null && plugin.getCompanionManager().isCompanionEntity(entity)) {
            return false;
        }

        ItemStack hand = player.getInventory().getItemInMainHand();
        String itemId = hand.getType().isAir() ? null : plugin.getOraxenHook().getCustomItemId(hand);

        // 1. Register / Unregister / Inspect with et_farm_registry
        if ("et_farm_registry".equalsIgnoreCase(itemId)) {
            long now = System.currentTimeMillis();
            Long last = lastInteractMs.get(player.getUniqueId());
            if (last != null && now - last < 200L) return true;
            lastInteractMs.put(player.getUniqueId(), now);
            handleRegistryBookUse(player, entity, now);
            return true;
        }

        // 2. Collect Bonus Ranching Produce if registered & well-cared (empty hand or bucket on cow)
        RegisteredAnimal ra = animalsByUuid.get(entity.getUniqueId());
        if (ra != null && player.hasPermission("endlesstraveler.ranch.collect")) {
            if (hand.getType().isAir() && !player.isSneaking()) {
                tryCollectCareProduce(player, ra, entity);
                return false;
            }
        }
        return false;
    }

    private void handleRegistryBookUse(Player player, Entity entity, long now) {
        if (!player.hasPermission("endlesstraveler.ranch.use")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền đăng ký vật nuôi.");
            return;
        }
        RegisteredAnimal existing = animalsByUuid.get(entity.getUniqueId());
        if (existing != null) {
            if (player.isSneaking()) {
                if (deleteAnimalSync(entity.getUniqueId())) {
                    animalsByUuid.remove(entity.getUniqueId());
                    entity.getPersistentDataContainer().remove(keyRanchOwner);
                    entity.customName(null);
                    entity.setCustomNameVisible(false);
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 0.8f, 1.0f);
                    plugin.getMessages().sendRaw(player, "<yellow>✔ Đã hủy đăng ký vật nuôi này khỏi trang trại.");
                }
                return;
            }
            boolean fed = (now - existing.lastFedAt) <= fedDurationMs;
            boolean watered = (now - existing.lastWateredAt) <= wateredDurationMs;
            boolean offCd = (now - existing.lastBredAt) >= breedingCooldownMs;
            plugin.getMessages().sendRaw(player, "<gold>🐄 Trạng thái vật nuôi:</gold> <gray>Ăn: "
                    + (fed ? "<green>Đã No</green>" : "<red>Đói</red>")
                    + " · Nước: " + (watered ? "<aqua>Đủ Nước</aqua>" : "<red>Khát</red>")
                    + " · Sinh sản: " + (offCd ? "<green>Sẵn sàng</green>" : "<yellow>Đang hồi</yellow>")
                    + " <dark_gray>(Ngồi + Chuột phải để hủy ĐK)</dark_gray></gray>");
            return;
        }

        if (countOwnerAnimals(player.getUniqueId()) >= maxAnimalsPerOwner && !player.hasPermission("endlesstraveler.farm.admin")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn đã đạt tối đa <yellow>" + maxAnimalsPerOwner + "</yellow> vật nuôi đăng ký.");
            return;
        }
        Chunk ch = entity.getLocation().getChunk();
        int chunkReg = 0;
        for (Entity e : ch.getEntities()) {
            if (animalsByUuid.containsKey(e.getUniqueId())) chunkReg++;
        }
        if (chunkReg >= maxAnimalsPerChunk) {
            plugin.getMessages().sendRaw(player, "<red>Chunk này đã đạt tối đa <yellow>" + maxAnimalsPerChunk + "</yellow> vật nuôi.");
            return;
        }

        RegisteredAnimal ra = new RegisteredAnimal(entity.getUniqueId(), player.getUniqueId(), player.getName(),
                entity.getWorld().getName(), entity.getType(), 0L, 0L, 0L, 0L);
        if (!upsertAnimalSync(ra)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi lưu dữ liệu vật nuôi vào SQLite!");
            return;
        }
        animalsByUuid.put(entity.getUniqueId(), ra);
        entity.getPersistentDataContainer().set(keyRanchOwner, PersistentDataType.STRING, player.getUniqueId().toString());
        AnimalSpec spec = animalSpecs.get(entity.getType());
        String aName = spec != null ? spec.displayName() : entity.getType().name();
        entity.customName(plugin.getMessages().parse("<yellow>✦ " + aName + " Trang Trại</yellow>"));
        entity.setCustomNameVisible(true);
        player.playSound(entity.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.25f);
        entity.getWorld().spawnParticle(Particle.HEART, entity.getLocation().add(0, 0.8, 0), 5, 0.3, 0.2, 0.3);
        plugin.getMessages().sendRaw(player, "<green>✔ Đã đăng ký <gold>" + aName + "</gold> vào trang trại chung!</green>");
    }

    private void tryCollectCareProduce(Player player, RegisteredAnimal ra, Entity entity) {
        AnimalSpec spec = animalSpecs.get(ra.animalType);
        if (spec == null || spec.produceItemId().isEmpty()) return;
        long now = System.currentTimeMillis();
        if ((now - ra.lastFedAt) > fedDurationMs || (now - ra.lastWateredAt) > wateredDurationMs) return;
        if ((now - ra.lastProduceAt) < produceCooldownMs) return;

        ItemStack prod = plugin.getOraxenHook().createItem(spec.produceItemId(), 1);
        if (prod == null || !InventoryUtil.canFit(player, List.of(prod))) return;

        ra.lastProduceAt = now;
        upsertAnimalSync(ra);
        InventoryUtil.giveOrDrop(plugin, player, prod);
        addRanchingXp(player, spec.xpCare());
        entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.85f, 1.15f);
        plugin.getMessages().sendRaw(player, "<green>🧺 Thu nhận <gold>1x " + plugin.getOraxenHook().friendlyName(spec.produceItemId())
                + "</gold> từ <white>" + spec.displayName() + "</white> <gray>(+" + spec.xpCare() + " Ranching XP)</gray>");
    }

    private void handleStationInteract(Player player, RanchStation st) {
        if (!st.busy.compareAndSet(false, true)) return;
        try {
            RanchStationSpec spec = stationSpecs.get(st.stationType);
            if (spec == null) return;
            if ("WATER_TROUGH".equals(spec.kind())) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand.getType() == Material.WATER_BUCKET) {
                    if (st.storedAmount >= spec.maxCapacity()) {
                        plugin.getMessages().sendRaw(player, "<aqua>Máng nước đã đầy (" + st.storedAmount + "/" + spec.maxCapacity() + ")!</aqua>");
                        return;
                    }
                    st.storedAmount = Math.min(spec.maxCapacity(), st.storedAmount + 25);
                    updateStationSync(st);
                    hand.setAmount(hand.getAmount() - 1);
                    if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(new ItemStack(Material.BUCKET));
                    else InventoryUtil.giveOrDrop(plugin, player, new ItemStack(Material.BUCKET));
                    updateStationHologram(st);
                    player.playSound(player.getLocation(), Sound.ITEM_BUCKET_EMPTY, 0.85f, 1.2f);
                    plugin.getMessages().sendRaw(player, "<aqua>💧 Đã nạp +25 nước vào Máng Nước (" + st.storedAmount + "/" + spec.maxCapacity() + ")!</aqua>");
                    return;
                }
                RanchGui.openWaterTroughGui(plugin, player, st.stationId);
                return;
            }
            RanchGui.openFeederGui(plugin, player, st.stationId);
        } finally {
            st.busy.set(false);
        }
    }

    public void depositFeedFromGui(Player player, RanchStation st, boolean allItems) {
        RanchStationSpec spec = stationSpecs.get(st.stationType);
        if (spec == null || !"FEEDER".equals(spec.kind())) return;
        int need = spec.maxCapacity() - st.storedAmount;
        if (need <= 0) {
            plugin.getMessages().sendRaw(player, "<yellow>Máng thức ăn đã đầy!</yellow>");
            return;
        }
        int added = 0;
        for (int i = 0; i < player.getInventory().getSize() && need > 0; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s == null || s.getType().isAir()) continue;
            if (plugin.getOraxenHook().getCustomItemId(s) != null) continue;
            if (!isAnyValidRanchFeed(s.getType())) continue;

            int take = allItems ? Math.min(need, s.getAmount()) : 1;
            s.setAmount(s.getAmount() - take);
            if (s.getAmount() <= 0) player.getInventory().setItem(i, null);
            st.storedFoodType = s.getType().name();
            added += take;
            need -= take;
            if (!allItems) break;
        }
        if (added == 0) {
            plugin.getMessages().sendRaw(player, "<red>Không có thức ăn gia súc hợp lệ (Lúa mì, Cà rốt, Khoai tây, Hạt giống...).");
            return;
        }
        st.storedAmount += added;
        updateStationSync(st);
        updateStationHologram(st);
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.85f, 1.1f);
        RanchGui.openFeederGui(plugin, player, st.stationId);
    }

    public void refillWaterTroughFromGui(Player player, RanchStation st) {
        RanchStationSpec spec = stationSpecs.get(st.stationType);
        if (spec == null || !"WATER_TROUGH".equals(spec.kind())) return;
        if (st.storedAmount >= spec.maxCapacity()) {
            plugin.getMessages().sendRaw(player, "<aqua>Máng nước đã đầy rồi!</aqua>");
            return;
        }
        int slot = -1;
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s != null && s.getType() == Material.WATER_BUCKET) {
                slot = i;
                break;
            }
        }
        if (slot < 0) {
            plugin.getMessages().sendRaw(player, "<red>Bạn cần có ít nhất 1 Xô Nước (WATER_BUCKET) trong túi đồ!");
            return;
        }
        st.storedAmount = Math.min(spec.maxCapacity(), st.storedAmount + 25);
        updateStationSync(st);
        player.getInventory().setItem(slot, new ItemStack(Material.BUCKET));
        updateStationHologram(st);
        player.playSound(player.getLocation(), Sound.ITEM_BUCKET_EMPTY, 0.85f, 1.2f);
        RanchGui.openWaterTroughGui(plugin, player, st.stationId);
    }

    public void toggleStationFromGui(Player player, RanchStation st) {
        if (st == null || !player.hasPermission("endlesstraveler.ranch.use")) return;
        st.enabled = !st.enabled;
        updateStationSync(st);
        updateStationHologram(st);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
        RanchStationSpec spec = stationSpecs.get(st.stationType);
        if (spec != null && "WATER_TROUGH".equals(spec.kind())) RanchGui.openWaterTroughGui(plugin, player, st.stationId);
        else RanchGui.openFeederGui(plugin, player, st.stationId);
    }

    public boolean pickupStation(Player player, RanchStation st) {
        if (st == null) return false;
        if (!player.hasPermission("endlesstraveler.ranch.use")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền tháo thiết bị chăn nuôi.");
            return false;
        }
        ItemStack item = plugin.getOraxenHook().createItem(st.stationType, 1);
        if (item == null || !InventoryUtil.canFit(player, List.of(item))) {
            plugin.getMessages().sendRaw(player, "<red>Túi đồ đầy! Hãy dọn trống ít nhất 1 ô.");
            return false;
        }
        if (!deleteStationSync(st.stationId)) return false;
        stationsById.remove(st.stationId);
        stationsByBlockKey.remove(blockKey(st.worldName, st.x, st.y, st.z));
        despawnStationDisplays(st);
        InventoryUtil.giveOrDrop(plugin, player, item);
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.BLOCK_WOOD_BREAK, 0.9f, 1.0f);
        plugin.getMessages().sendRaw(player, "<yellow>✔ Đã thu hồi thiết bị chăn nuôi vào túi đồ.");
        return true;
    }

    public boolean adminRemoveStation(String stationId) {
        RanchStation st = stationsById.remove(stationId);
        if (st == null) return false;
        stationsByBlockKey.remove(blockKey(st.worldName, st.x, st.y, st.z));
        despawnStationDisplays(st);
        deleteStationSync(stationId);
        return true;
    }

    // =========================================================================
    // Batch Scheduler (Loaded Chunks Only - Feed, Water, Controlled Breeding)
    // =========================================================================

    private void runBatchCycle() {
        long now = System.currentTimeMillis();

        // 1. Stations distribute feed & water to nearby registered animals
        for (RanchStation st : stationsById.values()) {
            World w = Bukkit.getWorld(st.worldName);
            if (w == null || !w.isChunkLoaded(st.x >> 4, st.z >> 4)) continue;
            RanchStationSpec spec = stationSpecs.get(st.stationType);
            if (spec == null) continue;

            if (st.enabled && st.storedAmount > 0) {
                Location center = new Location(w, st.x + 0.5, st.y + 0.5, st.z + 0.5);
                int r = spec.radius();
                Collection<Entity> nearby = w.getNearbyEntities(center, r, 4, r);
                boolean changed = false;
                for (Entity e : nearby) {
                    if (st.storedAmount <= 0) break;
                    RegisteredAnimal ra = animalsByUuid.get(e.getUniqueId());
                    if (ra == null) continue;

                    if ("FEEDER".equals(spec.kind()) && (now - ra.lastFedAt) > fedDurationMs) {
                        st.storedAmount--;
                        ra.lastFedAt = now;
                        upsertAnimalSync(ra);
                        changed = true;
                        w.spawnParticle(Particle.HAPPY_VILLAGER, e.getLocation().add(0, 0.7, 0), 3, 0.2, 0.2, 0.2);
                    } else if ("WATER_TROUGH".equals(spec.kind()) && (now - ra.lastWateredAt) > wateredDurationMs) {
                        st.storedAmount--;
                        ra.lastWateredAt = now;
                        upsertAnimalSync(ra);
                        changed = true;
                        w.spawnParticle(Particle.SPLASH, e.getLocation().add(0, 0.5, 0), 4, 0.2, 0.1, 0.2);
                    }
                }
                if (changed) {
                    st.lastCycleAt = now;
                    updateStationSync(st);
                }
            }
            updateStationHologram(st);
        }

        // 2. Controlled breeding for well-fed & watered adult pairs on loaded worlds
        if (!autoBreedingEnabled) return;
        Map<String, List<RegisteredAnimal>> byWorldAndType = new HashMap<>();
        for (RegisteredAnimal ra : animalsByUuid.values()) {
            World w = Bukkit.getWorld(ra.worldName);
            if (w == null) continue;
            Entity ent = Bukkit.getEntity(ra.entityUuid);
            if (!(ent instanceof Animals animal) || !animal.isValid() || animal.isDead()) continue;
            if (!w.isChunkLoaded(ent.getLocation().getBlockX() >> 4, ent.getLocation().getBlockZ() >> 4)) continue;

            String grpKey = ra.worldName + "::" + ra.animalType.name();
            byWorldAndType.computeIfAbsent(grpKey, k -> new ArrayList<>()).add(ra);
        }

        for (List<RegisteredAnimal> list : byWorldAndType.values()) {
            if (list.size() < 2) continue;
            RegisteredAnimal a = null;
            Entity entA = null;
            for (RegisteredAnimal cand : list) {
                Entity e = Bukkit.getEntity(cand.entityUuid);
                if (!(e instanceof Ageable age) || !age.isAdult()) continue;
                boolean fed = (now - cand.lastFedAt) <= fedDurationMs;
                boolean wat = (now - cand.lastWateredAt) <= wateredDurationMs;
                if (!fed || !wat || (now - cand.lastBredAt) < breedingCooldownMs) continue;
                if (a == null) {
                    a = cand;
                    entA = e;
                } else {
                    if (entA.getWorld().equals(e.getWorld()) && entA.getLocation().distanceSquared(e.getLocation()) <= 64.0) {
                        int chunkCount = 0;
                        for (Entity chEnt : entA.getLocation().getChunk().getEntities()) {
                            if (animalsByUuid.containsKey(chEnt.getUniqueId())) chunkCount++;
                        }
                        if (canBreedPair(true, true, true, true, true, true,
                                now, a.lastBredAt, cand.lastBredAt, breedingCooldownMs, chunkCount, maxAnimalsPerChunk)) {
                            spawnOffspring(a, cand, entA.getLocation(), now);
                            break;
                        }
                    }
                }
            }
        }
    }

    private void spawnOffspring(RegisteredAnimal a, RegisteredAnimal b, Location spawnLoc, long now) {
        World w = spawnLoc.getWorld();
        if (w == null) return;
        Chunk ch = spawnLoc.getChunk();
        int chunkReg = 0;
        for (Entity e : ch.getEntities()) {
            if (animalsByUuid.containsKey(e.getUniqueId())) chunkReg++;
        }
        if (chunkReg >= maxAnimalsPerChunk) return;

        Entity baby = w.spawnEntity(spawnLoc, a.animalType);
        if (baby instanceof Ageable age) {
            age.setBaby();
        }
        AnimalSpec spec = animalSpecs.get(a.animalType);
        String aName = spec != null ? spec.displayName() : a.animalType.name();
        baby.getPersistentDataContainer().set(keyRanchOwner, PersistentDataType.STRING, a.ownerUuid.toString());
        baby.customName(plugin.getMessages().parse("<yellow>✦ " + aName + " Non</yellow>"));
        baby.setCustomNameVisible(true);

        RegisteredAnimal child = new RegisteredAnimal(baby.getUniqueId(), a.ownerUuid, a.ownerName,
                w.getName(), a.animalType, now, now, now, now);
        animalsByUuid.put(baby.getUniqueId(), child);
        upsertAnimalSync(child);

        a.lastBredAt = now;
        b.lastBredAt = now;
        upsertAnimalSync(a);
        upsertAnimalSync(b);

        w.spawnParticle(Particle.HEART, spawnLoc.clone().add(0, 1.0, 0), 10, 0.4, 0.3, 0.4);
        w.playSound(spawnLoc, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.4f);

        int xpReward = spec != null ? spec.xpBreed() : 20;
        List<Player> nearbyPlayers = new ArrayList<>();
        for (Player p : w.getPlayers()) {
            if (p.isOnline() && p.getLocation().distanceSquared(spawnLoc) <= 576.0) {
                nearbyPlayers.add(p);
            }
        }
        if (!nearbyPlayers.isEmpty()) {
            for (Player p : nearbyPlayers) {
                addRanchingXp(p, xpReward);
                if (plugin.getQuestManager() != null) {
                    plugin.getQuestManager().handleProgress(p, QuestType.RANCH_BREED, "ANY", 1);
                }
                plugin.getMessages().sendRaw(p, "<green>🐣 Đàn <gold>" + aName + "</gold> trong trang trại vừa sinh sản thành công 1 con non!</green>");
            }
        } else {
            Player owner = Bukkit.getPlayer(a.ownerUuid);
            if (owner != null && owner.isOnline()) {
                addRanchingXp(owner, xpReward);
                if (plugin.getQuestManager() != null) {
                    plugin.getQuestManager().handleProgress(owner, QuestType.RANCH_BREED, "ANY", 1);
                }
                plugin.getMessages().sendRaw(owner, "<green>🐣 Đàn <gold>" + aName + "</gold> trong trang trại vừa sinh sản thành công 1 con non!</green>");
            }
        }
    }

    // =========================================================================
    // Protections & Display Management
    // =========================================================================

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        UUID uid = event.getEntity().getUniqueId();
        if (animalsByUuid.remove(uid) != null) {
            deleteAnimalSync(uid);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (stationsByBlockKey.containsKey(blockKey(event.getBlock()))) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(), "<red>Vị trí này đang đặt thiết bị chăn nuôi!");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSupportBreak(BlockBreakEvent event) {
        Block b = event.getBlock();
        String above = blockKey(b.getWorld().getName(), b.getX(), b.getY() + 1, b.getZ());
        if (stationsByBlockKey.containsKey(above)) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(), "<red>Khối này đang đỡ thiết bị chăn nuôi! Hãy tháo thiết bị trước.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamageInteraction(EntityDamageByEntityEvent event) {
        if (stationInteractionIndex.containsKey(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(b -> stationsByBlockKey.containsKey(blockKey(b))
                || stationsByBlockKey.containsKey(blockKey(b.getWorld().getName(), b.getX(), b.getY() + 1, b.getZ())));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(b -> stationsByBlockKey.containsKey(blockKey(b))
                || stationsByBlockKey.containsKey(blockKey(b.getWorld().getName(), b.getX(), b.getY() + 1, b.getZ())));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        for (Block b : event.getBlocks()) {
            if (stationsByBlockKey.containsKey(blockKey(b))) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        for (Block b : event.getBlocks()) {
            if (stationsByBlockKey.containsKey(blockKey(b))) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk ch = event.getChunk();
        String w = ch.getWorld().getName();
        int cx = ch.getX(), cz = ch.getZ();
        for (RanchStation st : stationsById.values()) {
            if (st.worldName.equals(w) && (st.x >> 4) == cx && (st.z >> 4) == cz) spawnStationDisplays(st);
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk ch = event.getChunk();
        String w = ch.getWorld().getName();
        int cx = ch.getX(), cz = ch.getZ();
        for (RanchStation st : stationsById.values()) {
            if (st.worldName.equals(w) && (st.x >> 4) == cx && (st.z >> 4) == cz) despawnStationDisplays(st);
        }
    }

    private void spawnStationDisplays(RanchStation st) {
        World w = Bukkit.getWorld(st.worldName);
        if (w == null || !w.isChunkLoaded(st.x >> 4, st.z >> 4)) return;
        despawnStationDisplays(st);

        ItemStack visual = plugin.getOraxenHook().createItem(st.stationType, 1);
        ItemDisplay disp = w.spawn(new Location(w, st.x + 0.5, st.y + 0.501, st.z + 0.5), ItemDisplay.class, d -> {
            d.setPersistent(false);
            if (visual != null) d.setItemStack(visual);
            d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            d.setTransformation(new Transformation(new Vector3f(0f, 0f, 0f), new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(1f, 1f, 1f), new AxisAngle4f(0f, 0f, 1f, 0f)));
            d.setViewRange(0.65f);
        });
        st.itemDisplayUuid = disp.getUniqueId();

        Interaction box = w.spawn(new Location(w, st.x + 0.5, st.y, st.z + 0.5), Interaction.class, it -> {
            it.setPersistent(false);
            it.setInteractionWidth(0.92f);
            it.setInteractionHeight(0.95f);
            it.setResponsive(true);
        });
        st.interactionUuid = box.getUniqueId();
        stationInteractionIndex.put(box.getUniqueId(), st);

        TextDisplay td = w.spawn(new Location(w, st.x + 0.5, st.y + 1.25, st.z + 0.5), TextDisplay.class, t -> {
            t.setPersistent(false);
            t.setBillboard(Display.Billboard.CENTER);
            t.setBackgroundColor(Color.fromARGB(135, 16, 18, 28));
            t.setShadowed(true);
            t.setViewRange(0.22f);
            t.setTransformation(new Transformation(new Vector3f(0f, 0f, 0f), new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.68f, 0.68f, 0.68f), new AxisAngle4f(0f, 0f, 1f, 0f)));
        });
        st.textDisplayUuid = td.getUniqueId();
        updateStationHologram(st);
    }

    private void updateStationHologram(RanchStation st) {
        if (st.textDisplayUuid == null) return;
        Entity e = Bukkit.getEntity(st.textDisplayUuid);
        if (!(e instanceof TextDisplay td) || !td.isValid()) return;
        RanchStationSpec spec = stationSpecs.get(st.stationType);
        if (spec == null) return;
        String status = !st.enabled ? "<red>TẮT</red>"
                : (st.storedAmount <= 0 ? "<yellow>TRỐNG</yellow>" : "<green>HOẠT ĐỘNG</green>");
        String unit = "WATER_TROUGH".equals(spec.kind()) ? "<aqua>💧 " : "<yellow>🌾 ";
        td.text(plugin.getMessages().parse("<gold><bold>" + spec.displayName() + "</bold></gold>\n"
                + unit + st.storedAmount + "/" + spec.maxCapacity() + "</reset> <dark_gray>·</dark_gray> " + status));
    }

    private void despawnStationDisplays(RanchStation st) {
        if (st.itemDisplayUuid != null) {
            Entity e = Bukkit.getEntity(st.itemDisplayUuid);
            if (e != null) e.remove();
            st.itemDisplayUuid = null;
        }
        if (st.textDisplayUuid != null) {
            Entity e = Bukkit.getEntity(st.textDisplayUuid);
            if (e != null) e.remove();
            st.textDisplayUuid = null;
        }
        if (st.interactionUuid != null) {
            stationInteractionIndex.remove(st.interactionUuid);
            Entity e = Bukkit.getEntity(st.interactionUuid);
            if (e != null) e.remove();
            st.interactionUuid = null;
        }
    }

    private int countStationsInChunk(String world, int cx, int cz) {
        int c = 0;
        for (RanchStation s : stationsById.values()) {
            if (s.worldName.equals(world) && (s.x >> 4) == cx && (s.z >> 4) == cz) c++;
        }
        return c;
    }

    // =========================================================================
    // SQLite Persistence
    // =========================================================================

    private Connection conn() {
        return plugin.getDatabaseManager().getConnection();
    }

    private void saveStatsRanchSync(FarmingStats st) {
        Connection c = conn();
        if (c == null) return;
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO player_farming_progress (player_uuid, farming_xp, farming_level, ranching_xp, ranching_level, total_harvested, data_version)
                VALUES (?, ?, ?, ?, ?, ?, 1)
                ON CONFLICT(player_uuid) DO UPDATE SET
                    ranching_xp = excluded.ranching_xp,
                    ranching_level = excluded.ranching_level
                """)) {
            ps.setString(1, st.playerUuid.toString());
            ps.setInt(2, st.farmingXp);
            ps.setInt(3, st.farmingLevel);
            ps.setInt(4, st.ranchingXp);
            ps.setInt(5, st.ranchingLevel);
            ps.setInt(6, st.totalHarvested);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("[Ranching] Lỗi lưu ranching XP: " + e.getMessage());
        }
    }

    private void loadAllFromDb() {
        Connection c = conn();
        if (c == null) return;
        try (Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT entity_uuid, owner_uuid, owner_name, world_name, animal_type, last_fed_at, last_watered_at, last_bred_at, last_produce_at FROM ranch_animals")) {
                while (rs.next()) {
                    try {
                        RegisteredAnimal ra = new RegisteredAnimal(
                                UUID.fromString(rs.getString(1)),
                                UUID.fromString(rs.getString(2)),
                                rs.getString(3),
                                rs.getString(4),
                                EntityType.valueOf(rs.getString(5)),
                                rs.getLong(6), rs.getLong(7), rs.getLong(8), rs.getLong(9)
                        );
                        animalsByUuid.put(ra.entityUuid, ra);
                    } catch (Exception ignored) {
                    }
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT station_id, owner_uuid, owner_name, world_name, block_x, block_y, block_z, station_type, stored_amount, stored_food_type, last_cycle_at, enabled FROM ranch_stations")) {
                while (rs.next()) {
                    RanchStation rst = new RanchStation(
                            rs.getString(1), UUID.fromString(rs.getString(2)), rs.getString(3),
                            rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getInt(7),
                            rs.getString(8), rs.getInt(9), rs.getString(10),
                            rs.getLong(11), rs.getInt(12) == 1
                    );
                    stationsById.put(rst.stationId, rst);
                    stationsByBlockKey.put(blockKey(rst.worldName, rst.x, rst.y, rst.z), rst);
                    World w = Bukkit.getWorld(rst.worldName);
                    if (w != null && w.isChunkLoaded(rst.x >> 4, rst.z >> 4)) spawnStationDisplays(rst);
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[Ranching] Lỗi nạp SQLite Ranching: " + e.getMessage());
        }
    }

    private boolean upsertAnimalSync(RegisteredAnimal ra) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO ranch_animals (entity_uuid, owner_uuid, owner_name, world_name, animal_type, last_fed_at, last_watered_at, last_bred_at, last_produce_at, data_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                ON CONFLICT(entity_uuid) DO UPDATE SET
                    last_fed_at = excluded.last_fed_at,
                    last_watered_at = excluded.last_watered_at,
                    last_bred_at = excluded.last_bred_at,
                    last_produce_at = excluded.last_produce_at
                """)) {
            ps.setString(1, ra.entityUuid.toString());
            ps.setString(2, ra.ownerUuid.toString());
            ps.setString(3, ra.ownerName);
            ps.setString(4, ra.worldName);
            ps.setString(5, ra.animalType.name());
            ps.setLong(6, ra.lastFedAt);
            ps.setLong(7, ra.lastWateredAt);
            ps.setLong(8, ra.lastBredAt);
            ps.setLong(9, ra.lastProduceAt);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean deleteAnimalSync(UUID entityUuid) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM ranch_animals WHERE entity_uuid = ?")) {
            ps.setString(1, entityUuid.toString());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean insertStationSync(RanchStation st) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO ranch_stations (station_id, owner_uuid, owner_name, world_name, block_x, block_y, block_z, station_type, stored_amount, stored_food_type, last_cycle_at, enabled, data_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                """)) {
            ps.setString(1, st.stationId);
            ps.setString(2, st.ownerUuid.toString());
            ps.setString(3, st.ownerName);
            ps.setString(4, st.worldName);
            ps.setInt(5, st.x);
            ps.setInt(6, st.y);
            ps.setInt(7, st.z);
            ps.setString(8, st.stationType);
            ps.setInt(9, st.storedAmount);
            ps.setString(10, st.storedFoodType);
            ps.setLong(11, st.lastCycleAt);
            ps.setInt(12, st.enabled ? 1 : 0);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean updateStationSync(RanchStation st) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                UPDATE ranch_stations SET stored_amount = ?, stored_food_type = ?, last_cycle_at = ?, enabled = ?
                WHERE station_id = ?
                """)) {
            ps.setInt(1, st.storedAmount);
            ps.setString(2, st.storedFoodType);
            ps.setLong(3, st.lastCycleAt);
            ps.setInt(4, st.enabled ? 1 : 0);
            ps.setString(5, st.stationId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean deleteStationSync(String stationId) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM ranch_stations WHERE station_id = ?")) {
            ps.setString(1, stationId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public void shutdown() {
        if (batchTask != null) {
            batchTask.cancel();
            batchTask = null;
        }
        for (RanchStation st : stationsById.values()) despawnStationDisplays(st);
    }
}
