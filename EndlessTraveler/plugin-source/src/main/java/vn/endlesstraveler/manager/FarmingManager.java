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
import org.bukkit.block.data.Levelled;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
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
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.FarmGui;
import vn.endlesstraveler.util.InventoryUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Hệ thống Nông Trại & Tưới Tiêu Tự Động (Phase 1):
 * - 10 giống cây trồng qua 5 giai đoạn 3D (ItemDisplay + Interaction hitbox).
 * - Tính tăng trưởng theo timestamp thực (không chạy task riêng mỗi cây).
 * - Hệ thống tưới ẩm, phân bón, chất lượng nông sản (5 grade) & regrow.
 * - Máy tưới 4 cấp (Gỗ, Đồng, Pha Lê, Ánh Sao) + Thùng Ủ Phân Hữu Cơ.
 */
public class FarmingManager implements Listener {

    public record CropSpec(
            String id,
            String displayName,
            String seedItemId,
            String produceItemId,
            String stageModelPrefix,
            int requiredLevel,
            long baseGrowthSeconds,
            String waterGroup,
            boolean nightOnly,
            int regrowMaxHarvests,
            int regrowStage,
            int minYield,
            int maxYield,
            int xpReward,
            double baseValue,
            List<String> cookingTags
    ) {
        public String stageItemId(int stage) {
            int clamped = Math.max(0, Math.min(4, stage));
            return stageModelPrefix.replace("_crop_stage_", "_crop_stage_").startsWith("et_")
                    ? stageModelPrefix + clamped
                    : "et_crop_stage_" + id + "_s" + clamped;
        }
    }

    public record GradeSpec(String id, String displayName, String color, double priceMultiplier) {}

    public record FertilizerSpec(String itemId, String displayName, double growthSpeedBonus, double qualityBonus) {}

    public record SprinklerSpec(String itemId, String displayName, int tier, int requiredLevel, int radius, int maxWater, int waterPerCrop) {}

    public record CompostSpec(String itemId, String displayName, int requiredLevel, int inputNeeded,
                              long processSeconds, String outputBasic, String outputRich, double richChance, Set<Material> whitelist) {}

    public static class FarmingStats {
        public final UUID playerUuid;
        public volatile int farmingXp;
        public volatile int farmingLevel;
        public volatile int ranchingXp;
        public volatile int ranchingLevel;
        public volatile int totalHarvested;

        public FarmingStats(UUID playerUuid, int farmingXp, int farmingLevel, int ranchingXp, int ranchingLevel, int totalHarvested) {
            this.playerUuid = playerUuid;
            this.farmingXp = Math.max(0, farmingXp);
            this.farmingLevel = Math.max(1, farmingLevel);
            this.ranchingXp = Math.max(0, ranchingXp);
            this.ranchingLevel = Math.max(1, ranchingLevel);
            this.totalHarvested = Math.max(0, totalHarvested);
        }
    }

    public static class PlantedCrop {
        public final String cropId;
        public final String worldName;
        public final int x, y, z;
        public final String cropType;
        public final UUID ownerUuid;
        public volatile long plantedAt;
        public volatile long lastWateredAt;
        public volatile long lastHarvestAt;
        public volatile String fertilizerId;
        public volatile int regrowCount;
        public volatile String finalizedGrade;
        public volatile int lastRenderedStage = -1;

        public UUID itemDisplayUuid;
        public UUID interactionUuid;
        public final AtomicBoolean busy = new AtomicBoolean(false);

        public PlantedCrop(String cropId, String worldName, int x, int y, int z, String cropType, UUID ownerUuid,
                           long plantedAt, long lastWateredAt, long lastHarvestAt, String fertilizerId,
                           int regrowCount, String finalizedGrade) {
            this.cropId = cropId;
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.cropType = cropType;
            this.ownerUuid = ownerUuid;
            this.plantedAt = plantedAt;
            this.lastWateredAt = lastWateredAt;
            this.lastHarvestAt = lastHarvestAt;
            this.fertilizerId = fertilizerId != null ? fertilizerId : "";
            this.regrowCount = Math.max(0, regrowCount);
            this.finalizedGrade = finalizedGrade != null ? finalizedGrade : "";
        }
    }

    public static class FarmMachine {
        public final String machineId;
        public final UUID ownerUuid;
        public final String ownerName;
        public final String worldName;
        public final int x, y, z;
        public final String machineType;
        public final int machineLevel;
        public volatile int storedWater;
        public volatile int compostCount;
        public volatile long compostStartAt;
        public volatile String compostReadyItem;
        public volatile long lastCycleAt;
        public volatile boolean enabled;

        public UUID itemDisplayUuid;
        public UUID textDisplayUuid;
        public UUID interactionUuid;
        public final AtomicBoolean busy = new AtomicBoolean(false);

        public FarmMachine(String machineId, UUID ownerUuid, String ownerName, String worldName, int x, int y, int z,
                           String machineType, int machineLevel, int storedWater, int compostCount,
                           long compostStartAt, String compostReadyItem, long lastCycleAt, boolean enabled) {
            this.machineId = machineId;
            this.ownerUuid = ownerUuid;
            this.ownerName = ownerName != null ? ownerName : "";
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.machineType = machineType;
            this.machineLevel = machineLevel;
            this.storedWater = Math.max(0, storedWater);
            this.compostCount = Math.max(0, compostCount);
            this.compostStartAt = compostStartAt;
            this.compostReadyItem = compostReadyItem != null ? compostReadyItem : "";
            this.lastCycleAt = lastCycleAt;
            this.enabled = enabled;
        }
    }

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey keyCropGrade;
    private final Map<String, CropSpec> crops = new LinkedHashMap<>();
    private final Map<String, CropSpec> seedToCrop = new LinkedHashMap<>();
    private final Map<String, GradeSpec> grades = new LinkedHashMap<>();
    private final Map<String, FertilizerSpec> fertilizers = new LinkedHashMap<>();
    private final Map<String, SprinklerSpec> sprinklers = new LinkedHashMap<>();
    private CompostSpec compostSpec;

    private final Map<UUID, FarmingStats> statsCache = new ConcurrentHashMap<>();
    private final Map<String, PlantedCrop> cropsById = new ConcurrentHashMap<>();
    private final Map<String, PlantedCrop> cropsByBlockKey = new ConcurrentHashMap<>();
    private final Map<UUID, PlantedCrop> cropInteractionIndex = new ConcurrentHashMap<>();

    private final Map<String, FarmMachine> machinesById = new ConcurrentHashMap<>();
    private final Map<String, FarmMachine> machinesByBlockKey = new ConcurrentHashMap<>();
    private final Map<UUID, FarmMachine> machineInteractionIndex = new ConcurrentHashMap<>();

    private final Map<UUID, Long> cooldownMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastEntityInteractMs = new ConcurrentHashMap<>();
    private BukkitTask batchTask;

    private boolean enabled = true;
    private int maxLevel = 10;
    private long waterDurationMs = 1_800_000L;
    private int batchIntervalSeconds = 30;
    private int maxCropsPerPlayer = 80;
    private int maxCropsPerChunk = 48;
    private int maxMachinesPerPlayer = 20;
    private int maxMachinesPerChunk = 8;

    public FarmingManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.keyCropGrade = new NamespacedKey(plugin, "et_crop_grade");
        reload();
        loadAllFromDb();
        restartTask();
    }

    public synchronized void reload() {
        crops.clear();
        seedToCrop.clear();
        grades.clear();
        fertilizers.clear();
        sprinklers.clear();

        YamlConfiguration cropCfg = plugin.getConfigManager().getFarmingCrops();
        if (cropCfg != null) {
            enabled = cropCfg.getBoolean("settings.enabled", true);
            maxLevel = Math.max(1, cropCfg.getInt("settings.max-level", 10));
            waterDurationMs = Math.max(60L, cropCfg.getLong("settings.water-duration-seconds", 1800L)) * 1000L;
            batchIntervalSeconds = Math.max(10, cropCfg.getInt("settings.batch-interval-seconds", 30));
            maxCropsPerPlayer = Math.max(1, cropCfg.getInt("settings.max-crops-per-player", 80));
            maxCropsPerChunk = Math.max(1, cropCfg.getInt("settings.max-crops-per-chunk", 48));

            ConfigurationSection gSec = cropCfg.getConfigurationSection("grades");
            if (gSec != null) {
                for (String gid : gSec.getKeys(false)) {
                    grades.put(gid.toUpperCase(Locale.ROOT), new GradeSpec(
                            gid.toUpperCase(Locale.ROOT),
                            gSec.getString(gid + ".display-name", gid),
                            gSec.getString(gid + ".color", "<white>"),
                            gSec.getDouble(gid + ".price-multiplier", 1.0)
                    ));
                }
            }

            ConfigurationSection fSec = cropCfg.getConfigurationSection("fertilizers");
            if (fSec != null) {
                for (String fid : fSec.getKeys(false)) {
                    String key = fid.toLowerCase(Locale.ROOT);
                    fertilizers.put(key, new FertilizerSpec(
                            key,
                            fSec.getString(fid + ".display-name", fid),
                            fSec.getDouble(fid + ".growth-speed-bonus", 0.2),
                            fSec.getDouble(fid + ".quality-bonus", 0.1)
                    ));
                }
            }

            ConfigurationSection cSec = cropCfg.getConfigurationSection("crops");
            if (cSec != null) {
                for (String cid : cSec.getKeys(false)) {
                    String seedId = cSec.getString(cid + ".seed-item-id", "et_seed_" + cid).toLowerCase(Locale.ROOT);
                    CropSpec spec = new CropSpec(
                            cid.toLowerCase(Locale.ROOT),
                            cSec.getString(cid + ".display-name", cid),
                            seedId,
                            cSec.getString(cid + ".produce-item-id", "et_crop_" + cid).toLowerCase(Locale.ROOT),
                            cSec.getString(cid + ".stage-model-prefix", "et_crop_stage_" + cid + "_s"),
                            Math.max(1, cSec.getInt(cid + ".required-farming-level", 1)),
                            Math.max(30L, cSec.getLong(cid + ".base-growth-seconds", 360L)),
                            cSec.getString(cid + ".water-group", "NORMAL_WATER").toUpperCase(Locale.ROOT),
                            cSec.getBoolean(cid + ".night-only", false),
                            Math.max(0, cSec.getInt(cid + ".regrow-max-harvests", 0)),
                            Math.max(0, Math.min(3, cSec.getInt(cid + ".regrow-stage", 2))),
                            Math.max(1, cSec.getInt(cid + ".min-yield", 1)),
                            Math.max(1, cSec.getInt(cid + ".max-yield", 2)),
                            Math.max(1, cSec.getInt(cid + ".xp-reward", 12)),
                            Math.max(1.0, cSec.getDouble(cid + ".base-value", 25.0)),
                            cSec.getStringList(cid + ".cooking-tags")
                    );
                    crops.put(spec.id(), spec);
                    seedToCrop.put(spec.seedItemId(), spec);
                }
            }
        }

        YamlConfiguration macCfg = plugin.getConfigManager().getFarmingMachines();
        if (macCfg != null) {
            maxMachinesPerPlayer = Math.max(1, macCfg.getInt("limits.max-machines-per-player", 20));
            maxMachinesPerChunk = Math.max(1, macCfg.getInt("limits.max-machines-per-chunk", 8));
            ConfigurationSection sSec = macCfg.getConfigurationSection("sprinklers");
            if (sSec != null) {
                for (String sid : sSec.getKeys(false)) {
                    String key = sid.toLowerCase(Locale.ROOT);
                    sprinklers.put(key, new SprinklerSpec(
                            key,
                            sSec.getString(sid + ".display-name", sid),
                            Math.max(1, sSec.getInt(sid + ".tier", 1)),
                            Math.max(1, sSec.getInt(sid + ".required-farming-level", 1)),
                            Math.max(1, sSec.getInt(sid + ".radius", 2)),
                            Math.max(10, sSec.getInt(sid + ".max-water", 40)),
                            Math.max(1, sSec.getInt(sid + ".water-per-crop", 1))
                    ));
                }
            }
            ConfigurationSection cb = macCfg.getConfigurationSection("compost-bin");
            if (cb != null) {
                Set<Material> wl = new LinkedHashSet<>();
                for (String mName : cb.getStringList("whitelist")) {
                    Material m = Material.matchMaterial(mName);
                    if (m != null) wl.add(m);
                }
                compostSpec = new CompostSpec(
                        cb.getString("item-id", "et_compost_bin").toLowerCase(Locale.ROOT),
                        cb.getString("display-name", "Thùng Ủ Phân Hữu Cơ"),
                        Math.max(1, cb.getInt("required-farming-level", 1)),
                        Math.max(1, cb.getInt("input-needed", 8)),
                        Math.max(15L, cb.getLong("process-seconds", 120L)),
                        cb.getString("output-basic", "et_fertilizer_basic").toLowerCase(Locale.ROOT),
                        cb.getString("output-rich", "et_fertilizer_rich").toLowerCase(Locale.ROOT),
                        Math.max(0.0, Math.min(1.0, cb.getDouble("rich-chance", 0.25))),
                        Set.copyOf(wl)
                );
            }
        }
        plugin.getLogger().info("[Farming] Đã nạp " + crops.size() + " giống cây & " + sprinklers.size() + " máy tưới.");
    }

    public void restartTask() {
        if (batchTask != null) {
            batchTask.cancel();
            batchTask = null;
        }
        if (!enabled) return;
        long periodTicks = batchIntervalSeconds * 20L;
        batchTask = Bukkit.getScheduler().runTaskTimer(plugin, this::runBatchCycle, periodTicks, periodTicks);
    }

    // =========================================================================
    // Pure Helpers (Unit-Testable)
    // =========================================================================

    public static int computeXpForNextLevel(int currentLevel) {
        int lvl = Math.max(1, currentLevel);
        return 80 + (lvl - 1) * 65 + (lvl - 1) * (lvl - 1) * 18;
    }

    public static int computeStage(long nowMs, long plantedAtMs, long baseGrowthSeconds,
                                   boolean watered, double fertilizerSpeedBonus,
                                   int regrowStage, boolean regrown) {
        if (baseGrowthSeconds <= 0) return 4;
        long elapsedMs = Math.max(0L, nowMs - plantedAtMs);
        double speedMult = (watered ? 1.0 : 0.45) * (1.0 + Math.max(0.0, fertilizerSpeedBonus));
        double effectiveSec = (elapsedMs / 1000.0) * speedMult;
        double progress = Math.max(0.0, Math.min(1.0, effectiveSec / (double) baseGrowthSeconds));
        int stage = Math.min(4, (int) Math.floor(progress * 4.0 + 1e-6));
        if (regrown && regrowStage > 0) {
            return Math.max(Math.min(3, regrowStage), stage);
        }
        return stage;
    }

    public static double computeProgressPercent(long nowMs, long plantedAtMs, long baseGrowthSeconds,
                                                boolean watered, double fertilizerSpeedBonus) {
        if (baseGrowthSeconds <= 0) return 100.0;
        long elapsedMs = Math.max(0L, nowMs - plantedAtMs);
        double speedMult = (watered ? 1.0 : 0.45) * (1.0 + Math.max(0.0, fertilizerSpeedBonus));
        double effectiveSec = (elapsedMs / 1000.0) * speedMult;
        return Math.max(0.0, Math.min(100.0, (effectiveSec / (double) baseGrowthSeconds) * 100.0));
    }

    public static String rollCropGrade(boolean watered, boolean optimalCondition, double fertilizerQualityBonus,
                                       int farmingLevel, Random rng) {
        Random r = rng != null ? rng : ThreadLocalRandom.current();
        double score = r.nextDouble()
                + (watered ? 0.12 : -0.22)
                + (optimalCondition ? 0.08 : -0.10)
                + Math.max(0.0, fertilizerQualityBonus)
                + Math.min(10, Math.max(1, farmingLevel) - 1) * 0.025;
        if (score >= 1.18) return "PERFECT";
        if (score >= 0.92) return "EXCELLENT";
        if (score >= 0.65) return "FINE";
        if (score >= 0.28) return "COMMON";
        return "WILTED";
    }

    public static boolean isWithinSprinklerRadius(int mx, int mz, int cx, int cz, int radius) {
        return Math.abs(mx - cx) <= radius && Math.abs(mz - cz) <= radius;
    }

    public static boolean isValidSoilForWaterGroup(Material soilBlock, String waterGroup) {
        if (soilBlock == null) return false;
        if ("AQUATIC".equalsIgnoreCase(waterGroup)) {
            return soilBlock == Material.WATER;
        }
        return soilBlock == Material.FARMLAND;
    }

    public static String blockKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public static String blockKey(Block b) {
        return blockKey(b.getWorld().getName(), b.getX(), b.getY(), b.getZ());
    }

    public boolean isCropWatered(PlantedCrop c, long nowMs) {
        if (c == null) return false;
        CropSpec spec = crops.get(c.cropType);
        if (spec != null && "AQUATIC".equals(spec.waterGroup())) return true;
        if (spec != null && "LOW_WATER".equals(spec.waterGroup())) {
            return c.lastWateredAt > 0L && (nowMs - c.lastWateredAt) <= waterDurationMs * 2L;
        }
        return c.lastWateredAt > 0L && (nowMs - c.lastWateredAt) <= waterDurationMs;
    }

    public int getEffectiveStage(PlantedCrop c, long nowMs) {
        CropSpec spec = crops.get(c.cropType);
        if (spec == null) return 0;
        double fertBonus = 0.0;
        if (!c.fertilizerId.isEmpty()) {
            FertilizerSpec f = fertilizers.get(c.fertilizerId.toLowerCase(Locale.ROOT));
            if (f != null) fertBonus = f.growthSpeedBonus();
        }
        return computeStage(nowMs, c.plantedAt, spec.baseGrowthSeconds(),
                isCropWatered(c, nowMs), fertBonus, spec.regrowStage(), c.regrowCount > 0);
    }

    public boolean isFarmBlock(Block b) {
        if (b == null) return false;
        String k = blockKey(b);
        return cropsByBlockKey.containsKey(k) || machinesByBlockKey.containsKey(k);
    }

    public boolean isSupportingBlock(Block b) {
        if (b == null) return false;
        String above = blockKey(b.getWorld().getName(), b.getX(), b.getY() + 1, b.getZ());
        return cropsByBlockKey.containsKey(above) || machinesByBlockKey.containsKey(above);
    }

    // =========================================================================
    // Stats & Registry Getters
    // =========================================================================

    public FarmingStats getStats(UUID uuid) {
        return statsCache.computeIfAbsent(uuid, this::loadOrCreateStats);
    }

    public Map<String, CropSpec> getAllCrops() { return Collections.unmodifiableMap(crops); }
    public CropSpec getCrop(String id) { return id == null ? null : crops.get(id.toLowerCase(Locale.ROOT)); }
    public CropSpec getCropBySeed(String seedId) { return seedId == null ? null : seedToCrop.get(seedId.toLowerCase(Locale.ROOT)); }
    public Map<String, GradeSpec> getAllGrades() { return Collections.unmodifiableMap(grades); }
    public Map<String, SprinklerSpec> getAllSprinklers() { return Collections.unmodifiableMap(sprinklers); }
    public CompostSpec getCompostSpec() { return compostSpec; }
    public int getMaxLevel() { return maxLevel; }
    public FarmMachine getMachine(String machineId) { return machinesById.get(machineId); }

    public int countPlayerCrops(UUID uuid) {
        int c = 0;
        for (PlantedCrop pc : cropsById.values()) {
            if (pc.ownerUuid.equals(uuid)) c++;
        }
        return c;
    }

    public int countReadyPlayerCrops(UUID uuid) {
        long now = System.currentTimeMillis();
        int c = 0;
        for (PlantedCrop pc : cropsById.values()) {
            if (pc.ownerUuid.equals(uuid) && getEffectiveStage(pc, now) >= 4) c++;
        }
        return c;
    }

    public int countPlayerMachines(UUID uuid) {
        int c = 0;
        for (FarmMachine m : machinesById.values()) {
            if (m.ownerUuid.equals(uuid)) c++;
        }
        return c;
    }

    public void addFarmingXp(Player player, int amount) {
        if (player == null || amount <= 0) return;
        FarmingStats st = getStats(player.getUniqueId());
        st.farmingXp += amount;
        boolean leveled = false;
        while (st.farmingLevel < maxLevel) {
            int need = computeXpForNextLevel(st.farmingLevel);
            if (st.farmingXp < need) break;
            st.farmingXp -= need;
            st.farmingLevel++;
            leveled = true;
        }
        if (st.farmingLevel >= maxLevel) {
            st.farmingXp = Math.min(st.farmingXp, computeXpForNextLevel(maxLevel));
        }
        saveStatsSync(st);
        if (leveled) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.85f, 1.25f);
            plugin.getMessages().sendRaw(player, "<gold>🌾 <bold>Thăng Cấp Nông Nghiệp!</bold> Bạn đã đạt <yellow>Farming Lv."
                    + st.farmingLevel + "</yellow>!</gold>");
        }
    }

    // =========================================================================
    // Planting Crops & Placing Machines
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!enabled) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) return;

        String itemId = plugin.getOraxenHook().getCustomItemId(hand);
        if (itemId == null) return;
        String lowerId = itemId.toLowerCase(Locale.ROOT);

        CropSpec cropBySeed = seedToCrop.get(lowerId);
        if (cropBySeed != null) {
            event.setCancelled(true);
            handlePlantCrop(player, event.getClickedBlock(), event.getBlockFace(), hand, cropBySeed);
            return;
        }

        boolean isSprinkler = sprinklers.containsKey(lowerId);
        boolean isCompost = compostSpec != null && compostSpec.itemId().equals(lowerId);
        if (isSprinkler || isCompost) {
            event.setCancelled(true);
            handlePlaceMachine(player, event.getClickedBlock(), event.getBlockFace(), hand, lowerId);
        }
    }

    private void handlePlantCrop(Player player, Block clicked, BlockFace face, ItemStack hand, CropSpec spec) {
        if (clicked == null) return;
        if (!player.hasPermission("endlesstraveler.farm.plant")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền gieo trồng.");
            return;
        }
        Long prev = cooldownMs.get(player.getUniqueId());
        long now = System.currentTimeMillis();
        if (prev != null && now - prev < 180L) return;
        cooldownMs.put(player.getUniqueId(), now);

        FarmingStats st = getStats(player.getUniqueId());
        if (st.farmingLevel < spec.requiredLevel()) {
            plugin.getMessages().sendRaw(player, "<red>Cần <yellow>Farming Lv." + spec.requiredLevel()
                    + "</yellow> để trồng <aqua>" + spec.displayName() + "</aqua>!");
            return;
        }

        Block soilBlock;
        Block target;
        if ("AQUATIC".equals(spec.waterGroup())) {
            // Player can click either water block directly or solid block adjacent below water
            if (clicked.getType() == Material.WATER) {
                soilBlock = clicked;
                target = clicked.getRelative(BlockFace.UP);
            } else {
                Block up = clicked.getRelative(BlockFace.UP);
                if (up.getType() == Material.WATER) {
                    soilBlock = up;
                    target = up.getRelative(BlockFace.UP);
                } else {
                    plugin.getMessages().sendRaw(player, "<aqua>" + spec.displayName() + " là cây thủy sinh — hãy chuột phải lên mặt Nước!</aqua>");
                    return;
                }
            }
        } else {
            if (clicked.getType() != Material.FARMLAND || face != BlockFace.UP) {
                plugin.getMessages().sendRaw(player, "<yellow>Hãy dùng Cuốc xới đất thành Đất Cày (Farmland) rồi gieo hạt lên trên!</yellow>");
                return;
            }
            soilBlock = clicked;
            target = clicked.getRelative(BlockFace.UP);
        }

        if (!isValidSoilForWaterGroup(soilBlock.getType(), spec.waterGroup())) {
            plugin.getMessages().sendRaw(player, "<red>Đất trồng không phù hợp với giống cây này!");
            return;
        }
        if (!target.getType().isAir()) {
            plugin.getMessages().sendRaw(player, "<red>Ô phía trên đang có vật cản!");
            return;
        }

        String bKey = blockKey(target);
        if (cropsByBlockKey.containsKey(bKey) || machinesByBlockKey.containsKey(bKey)) {
            plugin.getMessages().sendRaw(player, "<red>Ô này đã có cây hoặc máy nông trại rồi!");
            return;
        }

        if (countPlayerCrops(player.getUniqueId()) >= maxCropsPerPlayer && !player.hasPermission("endlesstraveler.farm.admin")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn đã đạt giới hạn <yellow>" + maxCropsPerPlayer + "</yellow> cây trồng cùng lúc.");
            return;
        }
        int inChunk = countCropsInChunk(target.getWorld().getName(), target.getX() >> 4, target.getZ() >> 4);
        if (inChunk >= maxCropsPerChunk) {
            plugin.getMessages().sendRaw(player, "<red>Chunk này đã đạt tối đa <yellow>" + maxCropsPerChunk + "</yellow> cây trồng.");
            return;
        }

        // Initial moisture if farmland is vanilla hydrated
        long wateredAt = 0L;
        if (soilBlock.getType() == Material.FARMLAND && soilBlock.getBlockData() instanceof org.bukkit.block.data.type.Farmland fl && fl.getMoisture() > 0) {
            wateredAt = now;
        }

        String cropId = "crp_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        PlantedCrop pc = new PlantedCrop(cropId, target.getWorld().getName(), target.getX(), target.getY(), target.getZ(),
                spec.id(), player.getUniqueId(), now, wateredAt, 0L, "", 0, "");
        if (!insertCropSync(pc)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi lưu cây trồng vào SQLite!");
            return;
        }

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);

        cropsById.put(pc.cropId, pc);
        cropsByBlockKey.put(bKey, pc);
        spawnCropDisplays(pc);

        // 1. Planting crop progress
        if (plugin.getQuestManager() != null) {
            plugin.getQuestManager().handleProgress(player, vn.endlesstraveler.model.QuestType.FARM_PLANT, "ANY", 1);
        }

        Location loc = target.getLocation().add(0.5, 0.25, 0.5);
        target.getWorld().playSound(loc, Sound.ITEM_CROP_PLANT, 0.9f, 1.1f);
        target.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc, 5, 0.2, 0.1, 0.2, 0.02);
    }

    private void handlePlaceMachine(Player player, Block clicked, BlockFace face, ItemStack hand, String machineItemId) {
        if (clicked == null || face != BlockFace.UP) return;
        if (!player.hasPermission("endlesstraveler.farm.machine")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền đặt thiết bị nông trại.");
            return;
        }
        Long prev = cooldownMs.get(player.getUniqueId());
        long now = System.currentTimeMillis();
        if (prev != null && now - prev < 200L) return;
        cooldownMs.put(player.getUniqueId(), now);

        int reqLvl = 1;
        String displayName = machineItemId;
        int tier = 1;
        if (sprinklers.containsKey(machineItemId)) {
            SprinklerSpec sp = sprinklers.get(machineItemId);
            reqLvl = sp.requiredLevel();
            displayName = sp.displayName();
            tier = sp.tier();
        } else if (compostSpec != null && compostSpec.itemId().equals(machineItemId)) {
            reqLvl = compostSpec.requiredLevel();
            displayName = compostSpec.displayName();
        }

        FarmingStats st = getStats(player.getUniqueId());
        if (st.farmingLevel < reqLvl) {
            plugin.getMessages().sendRaw(player, "<red>Cần <yellow>Farming Lv." + reqLvl + "</yellow> để sử dụng <gold>" + displayName + "</gold>!");
            return;
        }

        if (!clicked.getType().isSolid() || clicked.isLiquid()) {
            plugin.getMessages().sendRaw(player, "<red>Chỉ có thể đặt thiết bị lên mặt khối rắn!");
            return;
        }
        Block target = clicked.getRelative(BlockFace.UP);
        if (!target.getType().isAir()) {
            plugin.getMessages().sendRaw(player, "<red>Vị trí phía trên đang có vật cản!");
            return;
        }
        String bKey = blockKey(target);
        if (cropsByBlockKey.containsKey(bKey) || machinesByBlockKey.containsKey(bKey)) {
            plugin.getMessages().sendRaw(player, "<red>Ô này đã có công trình hoặc cây trồng!");
            return;
        }
        if (countPlayerMachines(player.getUniqueId()) >= maxMachinesPerPlayer && !player.hasPermission("endlesstraveler.farm.admin")) {
            plugin.getMessages().sendRaw(player, "<red>Bạn đã đạt tối đa <yellow>" + maxMachinesPerPlayer + "</yellow> máy nông trại.");
            return;
        }
        int inChunk = countMachinesInChunk(target.getWorld().getName(), target.getX() >> 4, target.getZ() >> 4);
        if (inChunk >= maxMachinesPerChunk) {
            plugin.getMessages().sendRaw(player, "<red>Chunk này đã đạt tối đa <yellow>" + maxMachinesPerChunk + "</yellow> máy nông trại.");
            return;
        }

        String mid = "fmc_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        FarmMachine fm = new FarmMachine(mid, player.getUniqueId(), player.getName(), target.getWorld().getName(),
                target.getX(), target.getY(), target.getZ(), machineItemId, tier, 0, 0, 0L, "", now, true);
        if (!insertMachineSync(fm)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi lưu thiết bị vào SQLite!");
            return;
        }

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);

        machinesById.put(fm.machineId, fm);
        machinesByBlockKey.put(bKey, fm);
        spawnMachineDisplays(fm);

        if (sprinklers.containsKey(machineItemId) && plugin.getQuestManager() != null) {
            plugin.getQuestManager().handleProgress(player, vn.endlesstraveler.model.QuestType.FARM_MACHINE, "SPRINKLER", 1);
        }

        target.getWorld().playSound(target.getLocation().add(0.5, 0.5, 0.5), Sound.BLOCK_WOOD_PLACE, 0.9f, 1.05f);
        plugin.getMessages().sendRaw(player, "<green>✔ Đã đặt <gold>" + displayName + "</gold>! Chuột phải để mở bảng điều khiển.");
    }

    // =========================================================================
    // Entity Interactions (Harvest, Water, Fertilize, Machine GUI)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (handleInteractionEntity(event.getPlayer(), event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (handleInteractionEntity(event.getPlayer(), event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    private boolean handleInteractionEntity(Player player, Entity entity) {
        PlantedCrop crop = cropInteractionIndex.get(entity.getUniqueId());
        FarmMachine machine = crop == null ? machineInteractionIndex.get(entity.getUniqueId()) : null;
        if (crop == null && machine == null) return false;

        long now = System.currentTimeMillis();
        Long last = lastEntityInteractMs.get(player.getUniqueId());
        if (last != null && now - last < 180L) return true;
        lastEntityInteractMs.put(player.getUniqueId(), now);

        if (crop != null) {
            handleCropInteract(player, crop, now);
            return true;
        }
        handleMachineInteract(player, machine);
        return true;
    }

    private void handleCropInteract(Player player, PlantedCrop crop, long now) {
        if (!crop.busy.compareAndSet(false, true)) return;
        try {
            CropSpec spec = crops.get(crop.cropType);
            if (spec == null) return;
            ItemStack hand = player.getInventory().getItemInMainHand();
            String handId = hand.getType().isAir() ? null : plugin.getOraxenHook().getCustomItemId(hand);

            // 1. Apply Fertilizer?
            if (handId != null && fertilizers.containsKey(handId.toLowerCase(Locale.ROOT))) {
                if (!canModifyCrop(player, crop)) {
                    plugin.getMessages().sendRaw(player, "<red>Đây là cây trồng của người khác!");
                    return;
                }
                if (!crop.fertilizerId.isEmpty()) {
                    plugin.getMessages().sendRaw(player, "<yellow>Cây này đã được bón phân trước đó rồi!");
                    return;
                }
                String fid = handId.toLowerCase(Locale.ROOT);
                crop.fertilizerId = fid;
                if (!updateCropSync(crop)) {
                    crop.fertilizerId = "";
                    return;
                }
                hand.setAmount(hand.getAmount() - 1);
                if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);
                player.playSound(player.getLocation(), Sound.ITEM_BONE_MEAL_USE, 0.9f, 1.1f);
                spawnCropDisplays(crop);
                plugin.getMessages().sendRaw(player, "<green>✔ Đã bón <gold>" + fertilizers.get(fid).displayName() + "</gold> cho " + spec.displayName() + "!");
                return;
            }

            // 2. Watering with Bucket or Water Bottle?
            if (isWaterSourceItem(hand)) {
                crop.lastWateredAt = now;
                updateCropSync(crop);
                if (hand.getType() == Material.WATER_BUCKET) {
                    hand.setAmount(hand.getAmount() - 1);
                    if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(new ItemStack(Material.BUCKET));
                    else InventoryUtil.giveOrDrop(plugin, player, new ItemStack(Material.BUCKET));
                }
                World w = Bukkit.getWorld(crop.worldName);
                if (w != null) {
                    Location pLoc = new Location(w, crop.x + 0.5, crop.y + 0.4, crop.z + 0.5);
                    w.playSound(pLoc, Sound.ITEM_BUCKET_EMPTY, 0.7f, 1.3f);
                    w.spawnParticle(Particle.SPLASH, pLoc, 10, 0.25, 0.15, 0.25, 0.05);
                }
                plugin.getMessages().sendRaw(player, "<aqua>💧 Đã tưới ẩm cho <white>" + spec.displayName() + "</white>!</aqua>");
                return;
            }

            int stage = getEffectiveStage(crop, now);
            // 3. Ready to Harvest (Stage 4)!
            if (stage >= 4) {
                if (!player.hasPermission("endlesstraveler.farm.harvest")) {
                    plugin.getMessages().sendRaw(player, "<red>Bạn không có quyền thu hoạch.");
                    return;
                }
                if (!canModifyCrop(player, crop)) {
                    plugin.getMessages().sendRaw(player, "<red>Bạn không thể thu hoạch cây trồng của người khác!");
                    return;
                }
                harvestCrop(player, crop, spec, now);
                return;
            }

            // 4. Sneak right-click immature crop to safely uproot
            if (player.isSneaking() && canModifyCrop(player, crop)) {
                if (!deleteCropSync(crop.cropId)) return;
                cropsById.remove(crop.cropId);
                cropsByBlockKey.remove(blockKey(crop.worldName, crop.x, crop.y, crop.z));
                despawnCropDisplays(crop);
                if (stage == 0) {
                    ItemStack seed = plugin.getOraxenHook().createItem(spec.seedItemId(), 1);
                    if (seed != null) InventoryUtil.giveOrDrop(plugin, player, seed);
                }
                player.playSound(player.getLocation(), Sound.BLOCK_CROP_BREAK, 0.8f, 1.0f);
                plugin.getMessages().sendRaw(player, "<yellow>✔ Đã nhổ bỏ <white>" + spec.displayName() + "</white> (Giai đoạn " + stage + "/4).");
                return;
            }

            // 5. Inspect crop status
            boolean watered = isCropWatered(crop, now);
            double fertSpeed = 0.0;
            String fertName = "Chưa bón";
            if (!crop.fertilizerId.isEmpty() && fertilizers.containsKey(crop.fertilizerId)) {
                FertilizerSpec fs = fertilizers.get(crop.fertilizerId);
                fertSpeed = fs.growthSpeedBonus();
                fertName = fs.displayName();
            }
            double pct = computeProgressPercent(now, crop.plantedAt, spec.baseGrowthSeconds(), watered, fertSpeed);
            plugin.getMessages().sendRaw(player, String.format(Locale.US,
                    "<green>🌱 %s</green> <gray>· GĐ <yellow>%d/4</yellow> (%.0f%%) · Nước: %s <gray>· Phân: <aqua>%s</aqua></gray>",
                    spec.displayName(), stage, pct,
                    watered ? "<aqua>Đủ ẩm</aqua>" : "<red>Đang khô (cầm Xô Nước chuột phải để tưới)</red>",
                    fertName));
        } finally {
            crop.busy.set(false);
        }
    }

    private void harvestCrop(Player player, PlantedCrop crop, CropSpec spec, long now) {
        FarmingStats st = getStats(player.getUniqueId());
        boolean watered = isCropWatered(crop, now);
        World w = Bukkit.getWorld(crop.worldName);
        boolean optimal = true;
        if (spec.nightOnly() && w != null) {
            long time = w.getTime() % 24000L;
            optimal = (time >= 12500L);
        }
        double qualBonus = 0.0;
        if (!crop.fertilizerId.isEmpty() && fertilizers.containsKey(crop.fertilizerId)) {
            qualBonus = fertilizers.get(crop.fertilizerId).qualityBonus();
        }
        String gradeId = !crop.finalizedGrade.isEmpty()
                ? crop.finalizedGrade
                : rollCropGrade(watered, optimal, qualBonus, st.farmingLevel, ThreadLocalRandom.current());
        GradeSpec gSpec = grades.getOrDefault(gradeId, new GradeSpec(gradeId, gradeId, "<white>", 1.0));

        int yield = spec.minYield() >= spec.maxYield()
                ? spec.minYield()
                : ThreadLocalRandom.current().nextInt(spec.minYield(), spec.maxYield() + 1);
        ItemStack produce = plugin.getOraxenHook().createItem(spec.produceItemId(), yield);
        if (produce == null) return;
        applyGradeMetadata(produce, gSpec, spec.baseValue());

        if (!InventoryUtil.canFit(player, List.of(produce))) {
            plugin.getMessages().sendRaw(player, "<red>Túi đồ đã đầy! Hãy dọn ít nhất 1 ô rồi thu hoạch.");
            return;
        }

        boolean shouldRegrow = spec.regrowMaxHarvests() > 0 && crop.regrowCount < spec.regrowMaxHarvests();
        if (shouldRegrow) {
            long prevPlanted = crop.plantedAt;
            long prevHarvest = crop.lastHarvestAt;
            int prevCount = crop.regrowCount;
            double ratio = Math.max(0.25, Math.min(0.75, spec.regrowStage() / 4.0));
            crop.plantedAt = now - (long) (spec.baseGrowthSeconds() * 1000.0 * ratio);
            crop.lastHarvestAt = now;
            crop.regrowCount = prevCount + 1;
            crop.finalizedGrade = "";
            if (!updateCropSync(crop)) {
                crop.plantedAt = prevPlanted;
                crop.lastHarvestAt = prevHarvest;
                crop.regrowCount = prevCount;
                return;
            }
            spawnCropDisplays(crop);
        } else {
            if (!deleteCropSync(crop.cropId)) {
                plugin.getMessages().sendRaw(player, "<red>Lỗi cập nhật SQLite khi thu hoạch!");
                return;
            }
            cropsById.remove(crop.cropId);
            cropsByBlockKey.remove(blockKey(crop.worldName, crop.x, crop.y, crop.z));
            despawnCropDisplays(crop);
        }

        InventoryUtil.giveOrDrop(plugin, player, produce);
        st.totalHarvested++;
        addFarmingXp(player, spec.xpReward());

        if (plugin.getQuestManager() != null) {
            plugin.getQuestManager().handleProgress(player, vn.endlesstraveler.model.QuestType.FARM_HARVEST, "ANY", 1);
            if ("EXCELLENT".equals(gradeId) || "PERFECT".equals(gradeId)) {
                plugin.getQuestManager().handleProgress(player, vn.endlesstraveler.model.QuestType.FARM_HARVEST, "EXCELLENT", 1);
            }
        }
        if (plugin.getCookingManager() != null) {
            plugin.getCookingManager().checkFarmingHiddenDiscovery(player, spec.produceItemId(), gradeId, st.farmingLevel);
        }

        if (w != null) {
            Location pLoc = new Location(w, crop.x + 0.5, crop.y + 0.4, crop.z + 0.5);
            w.playSound(pLoc, Sound.BLOCK_CROP_BREAK, 0.9f, 1.25f);
            w.spawnParticle(Particle.HAPPY_VILLAGER, pLoc, 10, 0.3, 0.25, 0.3, 0.05);
        }
        plugin.getMessages().sendRaw(player, "<green>🌾 Thu hoạch <white>" + yield + "x " + spec.displayName()
                + "</white> " + gSpec.color() + "[" + gSpec.displayName() + "]</reset> <gray>(+" + spec.xpReward() + " Farming XP)</gray>");
    }

    private void handleMachineInteract(Player player, FarmMachine m) {
        if (!m.busy.compareAndSet(false, true)) return;
        try {
            if (sprinklers.containsKey(m.machineType)) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand.getType() == Material.WATER_BUCKET) {
                    SprinklerSpec sp = sprinklers.get(m.machineType);
                    if (m.storedWater >= sp.maxWater()) {
                        plugin.getMessages().sendRaw(player, "<aqua>Bình nước của máy tưới đã đầy (" + m.storedWater + "/" + sp.maxWater() + ")!</aqua>");
                        return;
                    }
                    int nextWater = Math.min(sp.maxWater(), m.storedWater + 25);
                    m.storedWater = nextWater;
                    updateMachineSync(m);
                    hand.setAmount(hand.getAmount() - 1);
                    if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(new ItemStack(Material.BUCKET));
                    else InventoryUtil.giveOrDrop(plugin, player, new ItemStack(Material.BUCKET));
                    player.playSound(player.getLocation(), Sound.ITEM_BUCKET_EMPTY, 0.85f, 1.2f);
                    updateMachineHologram(m);
                    plugin.getMessages().sendRaw(player, "<aqua>💧 Đã nạp +25 nước cho " + sp.displayName() + " (" + m.storedWater + "/" + sp.maxWater() + ")!</aqua>");
                    return;
                }
                FarmGui.openSprinklerGui(plugin, player, m.machineId);
                return;
            }

            if (compostSpec != null && compostSpec.itemId().equals(m.machineType)) {
                FarmGui.openCompostGui(plugin, player, m.machineId);
            }
        } finally {
            m.busy.set(false);
        }
    }

    public void refillSprinklerFromGui(Player player, FarmMachine m) {
        if (m == null || !sprinklers.containsKey(m.machineType)) return;
        SprinklerSpec sp = sprinklers.get(m.machineType);
        if (m.storedWater >= sp.maxWater()) {
            plugin.getMessages().sendRaw(player, "<aqua>Máy tưới đã đầy nước rồi!</aqua>");
            return;
        }
        int bucketSlot = -1;
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s != null && s.getType() == Material.WATER_BUCKET) {
                bucketSlot = i;
                break;
            }
        }
        if (bucketSlot < 0) {
            plugin.getMessages().sendRaw(player, "<red>Bạn cần có ít nhất 1 Xô Nước (WATER_BUCKET) trong túi đồ!");
            return;
        }
        m.storedWater = Math.min(sp.maxWater(), m.storedWater + 25);
        updateMachineSync(m);
        player.getInventory().setItem(bucketSlot, new ItemStack(Material.BUCKET));
        updateMachineHologram(m);
        player.playSound(player.getLocation(), Sound.ITEM_BUCKET_EMPTY, 0.85f, 1.2f);
        FarmGui.openSprinklerGui(plugin, player, m.machineId);
    }

    public void toggleSprinklerFromGui(Player player, FarmMachine m) {
        if (m == null || !canModifyMachine(player, m)) return;
        m.enabled = !m.enabled;
        updateMachineSync(m);
        updateMachineHologram(m);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
        FarmGui.openSprinklerGui(plugin, player, m.machineId);
    }

    public void depositCompostFromGui(Player player, FarmMachine m, boolean allItems) {
        if (m == null || compostSpec == null || !compostSpec.itemId().equals(m.machineType)) return;
        if (!m.compostReadyItem.isEmpty()) {
            plugin.getMessages().sendRaw(player, "<yellow>Hãy thu nhận phân bón đã ủ xong trước khi nạp mẻ mới!");
            return;
        }
        int need = compostSpec.inputNeeded() - m.compostCount;
        if (need <= 0) {
            plugin.getMessages().sendRaw(player, "<yellow>Thùng ủ đã đủ nguyên liệu và đang tiến hành ủ phân!");
            return;
        }
        int added = 0;
        for (int i = 0; i < player.getInventory().getSize() && need > 0; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s == null || s.getType().isAir()) continue;
            if (plugin.getOraxenHook().getCustomItemId(s) != null) continue; // protect custom items!
            if (!compostSpec.whitelist().contains(s.getType())) continue;

            int take = allItems ? Math.min(need, s.getAmount()) : 1;
            s.setAmount(s.getAmount() - take);
            if (s.getAmount() <= 0) player.getInventory().setItem(i, null);
            added += take;
            need -= take;
            if (!allItems) break;
        }
        if (added == 0) {
            plugin.getMessages().sendRaw(player, "<red>Không có nguyên liệu hữu cơ hợp lệ (Hạt giống, Cà rốt, Khoai tây, Táo, Dưa hấu, Lá sồi...).");
            return;
        }
        m.compostCount += added;
        if (m.compostCount >= compostSpec.inputNeeded() && m.compostStartAt <= 0L) {
            m.compostStartAt = System.currentTimeMillis();
        }
        updateMachineSync(m);
        updateMachineHologram(m);
        player.playSound(player.getLocation(), Sound.BLOCK_COMPOSTER_FILL_SUCCESS, 0.9f, 1.1f);
        FarmGui.openCompostGui(plugin, player, m.machineId);
    }

    public void collectCompostFromGui(Player player, FarmMachine m) {
        if (m == null || compostSpec == null || !compostSpec.itemId().equals(m.machineType)) return;
        advanceCompostState(m, System.currentTimeMillis());
        if (m.compostReadyItem.isEmpty()) {
            plugin.getMessages().sendRaw(player, "<yellow>Phân bón vẫn chưa ủ xong!");
            return;
        }
        ItemStack out = plugin.getOraxenHook().createItem(m.compostReadyItem, 2);
        if (out == null || !InventoryUtil.canFit(player, List.of(out))) {
            plugin.getMessages().sendRaw(player, "<red>Túi đồ đầy! Không thể nhận phân bón.");
            return;
        }
        String prevReady = m.compostReadyItem;
        m.compostReadyItem = "";
        m.compostCount = 0;
        m.compostStartAt = 0L;
        if (!updateMachineSync(m)) {
            m.compostReadyItem = prevReady;
            return;
        }
        InventoryUtil.giveOrDrop(plugin, player, out);
        addFarmingXp(player, 12);
        updateMachineHologram(m);
        player.playSound(player.getLocation(), Sound.BLOCK_COMPOSTER_READY, 0.9f, 1.2f);
        FarmGui.openCompostGui(plugin, player, m.machineId);
    }

    public boolean pickupMachine(Player player, FarmMachine m) {
        if (m == null || !canModifyMachine(player, m)) {
            plugin.getMessages().sendRaw(player, "<red>Chỉ chủ sở hữu hoặc Admin mới được tháo thiết bị này!");
            return false;
        }
        ItemStack item = plugin.getOraxenHook().createItem(m.machineType, 1);
        if (item == null || !InventoryUtil.canFit(player, List.of(item))) {
            plugin.getMessages().sendRaw(player, "<red>Túi đồ đầy! Hãy dọn trống ít nhất 1 ô.");
            return false;
        }
        if (!deleteMachineSync(m.machineId)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi cập nhật SQLite khi tháo máy!");
            return false;
        }
        machinesById.remove(m.machineId);
        machinesByBlockKey.remove(blockKey(m.worldName, m.x, m.y, m.z));
        despawnMachineDisplays(m);
        InventoryUtil.giveOrDrop(plugin, player, item);
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.BLOCK_WOOD_BREAK, 0.9f, 1.0f);
        plugin.getMessages().sendRaw(player, "<yellow>✔ Đã tháo và thu hồi thiết bị vào túi đồ.");
        return true;
    }

    public boolean adminRemoveMachine(String machineId) {
        FarmMachine m = machinesById.remove(machineId);
        if (m == null) return false;
        machinesByBlockKey.remove(blockKey(m.worldName, m.x, m.y, m.z));
        despawnMachineDisplays(m);
        deleteMachineSync(machineId);
        return true;
    }

    // =========================================================================
    // Batch Scheduler (Loaded Chunks Only - Zero Per-Block Tick Loop)
    // =========================================================================

    private void runBatchCycle() {
        long now = System.currentTimeMillis();

        // 1. Run all active machines in loaded chunks
        for (FarmMachine m : machinesById.values()) {
            World w = Bukkit.getWorld(m.worldName);
            if (w == null || !w.isChunkLoaded(m.x >> 4, m.z >> 4)) continue;

            if (sprinklers.containsKey(m.machineType)) {
                SprinklerSpec sp = sprinklers.get(m.machineType);
                if (m.enabled && m.storedWater > 0) {
                    int hydrated = 0;
                    for (PlantedCrop c : cropsById.values()) {
                        if (!c.worldName.equals(m.worldName) || Math.abs(c.y - m.y) > 2) continue;
                        if (!isWithinSprinklerRadius(m.x, m.z, c.x, c.z, sp.radius())) continue;
                        if (isCropWatered(c, now)) continue;
                        if (m.storedWater < sp.waterPerCrop()) break;
                        m.storedWater -= sp.waterPerCrop();
                        c.lastWateredAt = now;
                        updateCropSync(c);
                        hydrated++;
                    }
                    if (hydrated > 0) {
                        m.lastCycleAt = now;
                        updateMachineSync(m);
                        w.spawnParticle(Particle.SPLASH, new Location(w, m.x + 0.5, m.y + 1.0, m.z + 0.5),
                                12, sp.radius() * 0.4, 0.15, sp.radius() * 0.4, 0.04);
                    }
                }
                updateMachineHologram(m);
            } else if (compostSpec != null && compostSpec.itemId().equals(m.machineType)) {
                if (advanceCompostState(m, now)) {
                    updateMachineSync(m);
                }
                updateMachineHologram(m);
            }
        }

        // 2. Refresh visible crop stage displays in loaded chunks
        for (PlantedCrop c : cropsById.values()) {
            World w = Bukkit.getWorld(c.worldName);
            if (w == null || !w.isChunkLoaded(c.x >> 4, c.z >> 4)) continue;
            int newStage = getEffectiveStage(c, now);
            if (newStage != c.lastRenderedStage) {
                spawnCropDisplays(c);
            }
        }
    }

    private boolean advanceCompostState(FarmMachine m, long now) {
        if (compostSpec == null || !m.compostReadyItem.isEmpty()) return false;
        if (m.compostCount >= compostSpec.inputNeeded() && m.compostStartAt > 0L) {
            if (now - m.compostStartAt >= compostSpec.processSeconds() * 1000L) {
                boolean isRich = ThreadLocalRandom.current().nextDouble() < compostSpec.richChance();
                m.compostReadyItem = isRich ? compostSpec.outputRich() : compostSpec.outputBasic();
                return true;
            }
        }
        return false;
    }

    public int countManagedCropsForSprinkler(FarmMachine m) {
        SprinklerSpec sp = sprinklers.get(m.machineType);
        if (sp == null) return 0;
        int cnt = 0;
        for (PlantedCrop c : cropsById.values()) {
            if (c.worldName.equals(m.worldName) && Math.abs(c.y - m.y) <= 2
                    && isWithinSprinklerRadius(m.x, m.z, c.x, c.z, sp.radius())) {
                cnt++;
            }
        }
        return cnt;
    }

    // =========================================================================
    // Protection Listeners & Chunk-Driven Display Entities
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isFarmBlock(event.getBlock())) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(), "<red>Vị trí này đang có cây trồng hoặc thiết bị nông trại!");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSupportBreak(BlockBreakEvent event) {
        if (isSupportingBlock(event.getBlock())) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(), "<red>Khối này đang đỡ cây trồng hoặc máy nông trại! Hãy thu hồi trước.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamageInteraction(EntityDamageByEntityEvent event) {
        if (cropInteractionIndex.containsKey(event.getEntity().getUniqueId())
                || machineInteractionIndex.containsKey(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(b -> isFarmBlock(b) || isSupportingBlock(b));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(b -> isFarmBlock(b) || isSupportingBlock(b));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        for (Block b : event.getBlocks()) {
            if (isFarmBlock(b) || isSupportingBlock(b)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        for (Block b : event.getBlocks()) {
            if (isFarmBlock(b) || isSupportingBlock(b)) {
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
        for (PlantedCrop c : cropsById.values()) {
            if (c.worldName.equals(w) && (c.x >> 4) == cx && (c.z >> 4) == cz) spawnCropDisplays(c);
        }
        for (FarmMachine m : machinesById.values()) {
            if (m.worldName.equals(w) && (m.x >> 4) == cx && (m.z >> 4) == cz) spawnMachineDisplays(m);
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk ch = event.getChunk();
        String w = ch.getWorld().getName();
        int cx = ch.getX(), cz = ch.getZ();
        for (PlantedCrop c : cropsById.values()) {
            if (c.worldName.equals(w) && (c.x >> 4) == cx && (c.z >> 4) == cz) despawnCropDisplays(c);
        }
        for (FarmMachine m : machinesById.values()) {
            if (m.worldName.equals(w) && (m.x >> 4) == cx && (m.z >> 4) == cz) despawnMachineDisplays(m);
        }
    }

    private void spawnCropDisplays(PlantedCrop c) {
        World w = Bukkit.getWorld(c.worldName);
        if (w == null || !w.isChunkLoaded(c.x >> 4, c.z >> 4)) return;
        CropSpec spec = crops.get(c.cropType);
        if (spec == null) return;

        despawnCropDisplays(c);
        int stage = getEffectiveStage(c, System.currentTimeMillis());
        c.lastRenderedStage = stage;
        ItemStack visual = plugin.getOraxenHook().createItem(spec.stageItemId(stage), 1);
        double yBase = "AQUATIC".equals(spec.waterGroup()) ? c.y + 0.501 - 0.12 : c.y + 0.501;

        ItemDisplay disp = w.spawn(new Location(w, c.x + 0.5, yBase, c.z + 0.5), ItemDisplay.class, d -> {
            d.setPersistent(false);
            if (visual != null) d.setItemStack(visual);
            d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            d.setTransformation(new Transformation(new Vector3f(0f, 0f, 0f), new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(1f, 1f, 1f), new AxisAngle4f(0f, 0f, 1f, 0f)));
            d.setViewRange(0.55f);
        });
        c.itemDisplayUuid = disp.getUniqueId();

        Interaction box = w.spawn(new Location(w, c.x + 0.5, c.y, c.z + 0.5), Interaction.class, it -> {
            it.setPersistent(false);
            it.setInteractionWidth(0.88f);
            it.setInteractionHeight(stage >= 3 ? 0.90f : 0.65f);
            it.setResponsive(true);
        });
        c.interactionUuid = box.getUniqueId();
        cropInteractionIndex.put(box.getUniqueId(), c);
    }

    private void despawnCropDisplays(PlantedCrop c) {
        if (c.itemDisplayUuid != null) {
            Entity e = Bukkit.getEntity(c.itemDisplayUuid);
            if (e != null) e.remove();
            c.itemDisplayUuid = null;
        }
        if (c.interactionUuid != null) {
            cropInteractionIndex.remove(c.interactionUuid);
            Entity e = Bukkit.getEntity(c.interactionUuid);
            if (e != null) e.remove();
            c.interactionUuid = null;
        }
    }

    private void spawnMachineDisplays(FarmMachine m) {
        World w = Bukkit.getWorld(m.worldName);
        if (w == null || !w.isChunkLoaded(m.x >> 4, m.z >> 4)) return;
        despawnMachineDisplays(m);

        ItemStack visual = plugin.getOraxenHook().createItem(m.machineType, 1);
        ItemDisplay disp = w.spawn(new Location(w, m.x + 0.5, m.y + 0.501, m.z + 0.5), ItemDisplay.class, d -> {
            d.setPersistent(false);
            if (visual != null) d.setItemStack(visual);
            d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            d.setTransformation(new Transformation(new Vector3f(0f, 0f, 0f), new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(1f, 1f, 1f), new AxisAngle4f(0f, 0f, 1f, 0f)));
            d.setViewRange(0.65f);
        });
        m.itemDisplayUuid = disp.getUniqueId();

        Interaction box = w.spawn(new Location(w, m.x + 0.5, m.y, m.z + 0.5), Interaction.class, it -> {
            it.setPersistent(false);
            it.setInteractionWidth(0.92f);
            it.setInteractionHeight(1.0f);
            it.setResponsive(true);
        });
        m.interactionUuid = box.getUniqueId();
        machineInteractionIndex.put(box.getUniqueId(), m);

        TextDisplay td = w.spawn(new Location(w, m.x + 0.5, m.y + 1.28, m.z + 0.5), TextDisplay.class, t -> {
            t.setPersistent(false);
            t.setBillboard(Display.Billboard.CENTER);
            t.setBackgroundColor(Color.fromARGB(135, 16, 18, 28));
            t.setShadowed(true);
            t.setViewRange(0.22f);
            t.setTransformation(new Transformation(new Vector3f(0f, 0f, 0f), new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.68f, 0.68f, 0.68f), new AxisAngle4f(0f, 0f, 1f, 0f)));
        });
        m.textDisplayUuid = td.getUniqueId();
        updateMachineHologram(m);
    }

    private void updateMachineHologram(FarmMachine m) {
        if (m.textDisplayUuid == null) return;
        Entity e = Bukkit.getEntity(m.textDisplayUuid);
        if (!(e instanceof TextDisplay td) || !td.isValid()) return;
        if (sprinklers.containsKey(m.machineType)) {
            SprinklerSpec sp = sprinklers.get(m.machineType);
            String st = !m.enabled ? "<red>TẮT</red>" : (m.storedWater <= 0 ? "<yellow>HẾT NƯỚC</yellow>" : "<green>ĐANG TƯỚI</green>");
            td.text(plugin.getMessages().parse("<gold><bold>" + sp.displayName() + "</bold></gold>\n"
                    + "<aqua>💧 " + m.storedWater + "/" + sp.maxWater() + "</aqua> <dark_gray>·</dark_gray> " + st));
        } else if (compostSpec != null && compostSpec.itemId().equals(m.machineType)) {
            String st;
            if (!m.compostReadyItem.isEmpty()) {
                st = "<green>✔ Đã ủ xong! Chuột phải để nhận</green>";
            } else if (m.compostCount >= compostSpec.inputNeeded()) {
                long rem = Math.max(0L, (compostSpec.processSeconds() * 1000L - (System.currentTimeMillis() - m.compostStartAt)) / 1000L);
                st = "<yellow>⏳ Đang ủ (" + rem + "s)</yellow>";
            } else {
                st = "<gray>Nguyên liệu: <white>" + m.compostCount + "/" + compostSpec.inputNeeded() + "</white></gray>";
            }
            td.text(plugin.getMessages().parse("<green><bold>" + compostSpec.displayName() + "</bold></green>\n" + st));
        }
    }

    private void despawnMachineDisplays(FarmMachine m) {
        if (m.itemDisplayUuid != null) {
            Entity e = Bukkit.getEntity(m.itemDisplayUuid);
            if (e != null) e.remove();
            m.itemDisplayUuid = null;
        }
        if (m.textDisplayUuid != null) {
            Entity e = Bukkit.getEntity(m.textDisplayUuid);
            if (e != null) e.remove();
            m.textDisplayUuid = null;
        }
        if (m.interactionUuid != null) {
            machineInteractionIndex.remove(m.interactionUuid);
            Entity e = Bukkit.getEntity(m.interactionUuid);
            if (e != null) e.remove();
            m.interactionUuid = null;
        }
    }

    private boolean isWaterSourceItem(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        if (item.getType() == Material.WATER_BUCKET) return true;
        if (item.getType() == Material.POTION && item.getItemMeta() instanceof PotionMeta pm) {
            return pm.getBasePotionType() == PotionType.WATER;
        }
        return false;
    }

    private void applyGradeMetadata(ItemStack item, GradeSpec gSpec, double baseValue) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(keyCropGrade, PersistentDataType.STRING, gSpec.id());
        List<net.kyori.adventure.text.Component> lore = meta.hasLore() && meta.lore() != null
                ? new ArrayList<>(meta.lore())
                : new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gray>Phẩm chất nông sản: " + gSpec.color() + "<bold>" + gSpec.displayName() + "</bold>"));
        lore.add(plugin.getMessages().parse(String.format(Locale.US, "<yellow>• Giá trị ước tính: <gold>%.1f Vault</gold> (×%.2f)",
                baseValue * gSpec.priceMultiplier(), gSpec.priceMultiplier())));
        meta.lore(lore);
        item.setItemMeta(meta);
    }

    public String getCropGrade(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return "COMMON";
        String g = item.getItemMeta().getPersistentDataContainer().get(keyCropGrade, PersistentDataType.STRING);
        return (g == null || g.isBlank()) ? "COMMON" : g;
    }

    private boolean canModifyCrop(Player p, PlantedCrop c) {
        return p.hasPermission("endlesstraveler.farm.admin") || c.ownerUuid.equals(p.getUniqueId());
    }

    private boolean canModifyMachine(Player p, FarmMachine m) {
        return p.hasPermission("endlesstraveler.farm.admin") || m.ownerUuid.equals(p.getUniqueId());
    }

    private int countCropsInChunk(String world, int cx, int cz) {
        int cnt = 0;
        for (PlantedCrop c : cropsById.values()) {
            if (c.worldName.equals(world) && (c.x >> 4) == cx && (c.z >> 4) == cz) cnt++;
        }
        return cnt;
    }

    private int countMachinesInChunk(String world, int cx, int cz) {
        int cnt = 0;
        for (FarmMachine m : machinesById.values()) {
            if (m.worldName.equals(world) && (m.x >> 4) == cx && (m.z >> 4) == cz) cnt++;
        }
        return cnt;
    }

    // =========================================================================
    // SQLite Persistence
    // =========================================================================

    private Connection conn() {
        return plugin.getDatabaseManager().getConnection();
    }

    private FarmingStats loadOrCreateStats(UUID uuid) {
        Connection c = conn();
        if (c == null) return new FarmingStats(uuid, 0, 1, 0, 1, 0);
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT farming_xp, farming_level, ranching_xp, ranching_level, total_harvested FROM player_farming_progress WHERE player_uuid = ?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FarmingStats(uuid, rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4), rs.getInt(5));
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[Farming] Lỗi đọc player_farming_progress: " + e.getMessage());
        }
        FarmingStats created = new FarmingStats(uuid, 0, 1, 0, 1, 0);
        saveStatsSync(created);
        return created;
    }

    private void saveStatsSync(FarmingStats st) {
        Connection c = conn();
        if (c == null) return;
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO player_farming_progress (player_uuid, farming_xp, farming_level, ranching_xp, ranching_level, total_harvested, data_version)
                VALUES (?, ?, ?, ?, ?, ?, 1)
                ON CONFLICT(player_uuid) DO UPDATE SET
                    farming_xp = excluded.farming_xp,
                    farming_level = excluded.farming_level,
                    ranching_xp = excluded.ranching_xp,
                    ranching_level = excluded.ranching_level,
                    total_harvested = excluded.total_harvested
                """)) {
            ps.setString(1, st.playerUuid.toString());
            ps.setInt(2, st.farmingXp);
            ps.setInt(3, st.farmingLevel);
            ps.setInt(4, st.ranchingXp);
            ps.setInt(5, st.ranchingLevel);
            ps.setInt(6, st.totalHarvested);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("[Farming] Lỗi lưu player_farming_progress: " + e.getMessage());
        }
    }

    private void loadAllFromDb() {
        Connection c = conn();
        if (c == null) return;
        try (Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT crop_id, world_name, block_x, block_y, block_z, crop_type, owner_uuid, planted_at, last_watered_at, last_harvest_at, fertilizer_id, regrow_count, finalized_grade FROM farm_crops")) {
                while (rs.next()) {
                    PlantedCrop pc = new PlantedCrop(
                            rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getInt(5),
                            rs.getString(6), UUID.fromString(rs.getString(7)),
                            rs.getLong(8), rs.getLong(9), rs.getLong(10),
                            rs.getString(11), rs.getInt(12), rs.getString(13)
                    );
                    cropsById.put(pc.cropId, pc);
                    cropsByBlockKey.put(blockKey(pc.worldName, pc.x, pc.y, pc.z), pc);
                    World w = Bukkit.getWorld(pc.worldName);
                    if (w != null && w.isChunkLoaded(pc.x >> 4, pc.z >> 4)) spawnCropDisplays(pc);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT machine_id, owner_uuid, owner_name, world_name, block_x, block_y, block_z, machine_type, machine_level, stored_water, stored_items, last_cycle_at, enabled FROM farm_machines")) {
                while (rs.next()) {
                    String storedItems = rs.getString(11);
                    int cCount = 0;
                    long cStart = 0L;
                    String cReady = "";
                    if (storedItems != null && !storedItems.isEmpty()) {
                        String[] parts = storedItems.split("\\|", -1);
                        if (parts.length >= 1) cCount = parseIntSafe(parts[0]);
                        if (parts.length >= 2) cStart = parseLongSafe(parts[1]);
                        if (parts.length >= 3) cReady = parts[2];
                    }
                    FarmMachine fm = new FarmMachine(
                            rs.getString(1), UUID.fromString(rs.getString(2)), rs.getString(3),
                            rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getInt(7),
                            rs.getString(8), rs.getInt(9), rs.getInt(10),
                            cCount, cStart, cReady, rs.getLong(12), rs.getInt(13) == 1
                    );
                    machinesById.put(fm.machineId, fm);
                    machinesByBlockKey.put(blockKey(fm.worldName, fm.x, fm.y, fm.z), fm);
                    World w = Bukkit.getWorld(fm.worldName);
                    if (w != null && w.isChunkLoaded(fm.x >> 4, fm.z >> 4)) spawnMachineDisplays(fm);
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[Farming] Lỗi nạp dữ liệu Farming từ SQLite: " + e.getMessage());
        }
    }

    private boolean insertCropSync(PlantedCrop pc) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO farm_crops (crop_id, world_name, block_x, block_y, block_z, crop_type, owner_uuid, planted_at, last_watered_at, last_harvest_at, fertilizer_id, regrow_count, finalized_grade, data_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                """)) {
            ps.setString(1, pc.cropId);
            ps.setString(2, pc.worldName);
            ps.setInt(3, pc.x);
            ps.setInt(4, pc.y);
            ps.setInt(5, pc.z);
            ps.setString(6, pc.cropType);
            ps.setString(7, pc.ownerUuid.toString());
            ps.setLong(8, pc.plantedAt);
            ps.setLong(9, pc.lastWateredAt);
            ps.setLong(10, pc.lastHarvestAt);
            ps.setString(11, pc.fertilizerId);
            ps.setInt(12, pc.regrowCount);
            ps.setString(13, pc.finalizedGrade);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("[Farming] Lỗi thêm farm_crops: " + e.getMessage());
            return false;
        }
    }

    private boolean updateCropSync(PlantedCrop pc) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                UPDATE farm_crops SET planted_at = ?, last_watered_at = ?, last_harvest_at = ?, fertilizer_id = ?, regrow_count = ?, finalized_grade = ?
                WHERE crop_id = ?
                """)) {
            ps.setLong(1, pc.plantedAt);
            ps.setLong(2, pc.lastWateredAt);
            ps.setLong(3, pc.lastHarvestAt);
            ps.setString(4, pc.fertilizerId);
            ps.setInt(5, pc.regrowCount);
            ps.setString(6, pc.finalizedGrade);
            ps.setString(7, pc.cropId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean deleteCropSync(String cropId) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM farm_crops WHERE crop_id = ?")) {
            ps.setString(1, cropId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean insertMachineSync(FarmMachine m) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                INSERT INTO farm_machines (machine_id, owner_uuid, owner_name, world_name, block_x, block_y, block_z, machine_type, machine_level, stored_water, stored_items, last_cycle_at, enabled, data_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                """)) {
            ps.setString(1, m.machineId);
            ps.setString(2, m.ownerUuid.toString());
            ps.setString(3, m.ownerName);
            ps.setString(4, m.worldName);
            ps.setInt(5, m.x);
            ps.setInt(6, m.y);
            ps.setInt(7, m.z);
            ps.setString(8, m.machineType);
            ps.setInt(9, m.machineLevel);
            ps.setInt(10, m.storedWater);
            ps.setString(11, m.compostCount + "|" + m.compostStartAt + "|" + m.compostReadyItem);
            ps.setLong(12, m.lastCycleAt);
            ps.setInt(13, m.enabled ? 1 : 0);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean updateMachineSync(FarmMachine m) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("""
                UPDATE farm_machines SET stored_water = ?, stored_items = ?, last_cycle_at = ?, enabled = ?
                WHERE machine_id = ?
                """)) {
            ps.setInt(1, m.storedWater);
            ps.setString(2, m.compostCount + "|" + m.compostStartAt + "|" + m.compostReadyItem);
            ps.setLong(3, m.lastCycleAt);
            ps.setInt(4, m.enabled ? 1 : 0);
            ps.setString(5, m.machineId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean deleteMachineSync(String machineId) {
        Connection c = conn();
        if (c == null) return false;
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM farm_machines WHERE machine_id = ?")) {
            ps.setString(1, machineId);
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
        for (PlantedCrop c : cropsById.values()) despawnCropDisplays(c);
        for (FarmMachine m : machinesById.values()) despawnMachineDisplays(m);
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private static long parseLongSafe(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return 0L; }
    }
}
