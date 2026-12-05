package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.CommandSender;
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
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.FishingManager.FishQualitySpec;
import vn.endlesstraveler.manager.FishingManager.FishSpec;
import vn.endlesstraveler.manager.FishingManager.RaritySpec;
import vn.endlesstraveler.util.InventoryUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Hệ thống Giá Trưng Bày Cá (Fish Trophy Display) — Đặt Sàn & Treo Tường.
 * SQLite là nguồn dữ liệu gốc duy nhất; Display/Interaction Entities chỉ trình bày theo chunk đang tải.
 */
public class FishTrophyManager implements Listener {

    public enum StandType {
        FLOOR("Giá Đặt Sàn"),
        WALL("Khung Treo Tường");

        private final String displayName;
        StandType(String displayName) { this.displayName = displayName; }
        public String displayName() { return displayName; }
        public static StandType fromString(String s) {
            if ("WALL".equalsIgnoreCase(s)) return WALL;
            return FLOOR;
        }
    }

    public record EasterEggModelSpec(
            String fishId,
            String displayModel,
            float scaleDisplay,
            float rotationFloor,
            float rotationWall
    ) {}

    public record TrophyContent(
            String fishId,
            double weightKg,
            String rarityId,
            String qualityId,
            UUID catcherUuid,
            String catcherName,
            long caughtAt,
            boolean isRecord,
            String serializedMetadata
    ) {}

    public static class TrophyStand {
        public final String standId;
        public final String worldName;
        public final int x, y, z;
        public final BlockFace facing;
        public final StandType type;
        public final UUID ownerUuid;
        public final String ownerName;
        public final long createdAt;
        public volatile TrophyContent content;

        public UUID standDisplayUuid;
        public UUID fishDisplayUuid;
        public UUID textDisplayUuid;
        public UUID interactionUuid;
        public final AtomicBoolean busy = new AtomicBoolean(false);

        public TrophyStand(String standId, String worldName, int x, int y, int z,
                           BlockFace facing, StandType type, UUID ownerUuid, String ownerName, long createdAt) {
            this.standId = standId;
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.facing = facing != null ? facing : BlockFace.NORTH;
            this.type = type != null ? type : StandType.FLOOR;
            this.ownerUuid = ownerUuid;
            this.ownerName = ownerName != null ? ownerName : "";
            this.createdAt = createdAt;
        }
    }

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey keyTrophyEntityId;
    private final Map<String, TrophyStand> standsById = new ConcurrentHashMap<>();
    private final Map<String, TrophyStand> standsByBlockKey = new ConcurrentHashMap<>();
    private final Map<UUID, TrophyStand> interactionIndex = new ConcurrentHashMap<>();
    private final Map<UUID, Long> cooldownMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastEntityInteractMs = new ConcurrentHashMap<>();
    private final Map<String, EasterEggModelSpec> easterEggModels = new LinkedHashMap<>();

    private boolean enabled = true;
    private boolean floorEnabled = true;
    private boolean wallEnabled = true;
    private String floorItemId = "et_fish_trophy_stand";
    private String wallItemId = "et_fish_trophy_wall";
    private boolean ownerOnlyRemove = true;
    private boolean allowAdminRemove = true;
    private boolean dropOnFullInventory = false;
    private boolean showFishName = true;
    private boolean showCatcher = true;
    private boolean showWeight = true;
    private boolean showRarity = true;
    private boolean showQuality = true;
    private boolean showCaughtDate = true;
    private boolean showRecordLabel = true;
    private boolean preventExplosion = true;
    private boolean preventPiston = true;
    private boolean protectContainedFish = true;
    private int maxStandsPerPlayer = 30;
    private int maxDisplaysPerChunk = 40;

    public FishTrophyManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.keyTrophyEntityId = new NamespacedKey(plugin, "et_trophy_stand_id");
        reload();
        loadAllFromDb();
    }

    public synchronized void reload() {
        YamlConfiguration cfg = plugin.getConfigManager().getFishingTrophy();
        easterEggModels.clear();
        if (cfg == null) return;

        enabled = cfg.getBoolean("fish-trophy.enabled", true);
        floorEnabled = cfg.getBoolean("fish-trophy.stands.floor.enabled", true);
        wallEnabled = cfg.getBoolean("fish-trophy.stands.wall.enabled", true);
        floorItemId = cfg.getString("fish-trophy.stands.floor.item-id", "et_fish_trophy_stand").toLowerCase(Locale.ROOT);
        wallItemId = cfg.getString("fish-trophy.stands.wall.item-id", "et_fish_trophy_wall").toLowerCase(Locale.ROOT);

        ownerOnlyRemove = cfg.getBoolean("fish-trophy.interaction.owner-only-remove", true);
        allowAdminRemove = cfg.getBoolean("fish-trophy.interaction.allow-admin-remove", true);
        dropOnFullInventory = cfg.getBoolean("fish-trophy.interaction.drop-on-full-inventory", false);

        showFishName = cfg.getBoolean("fish-trophy.display.show-fish-name", true);
        showCatcher = cfg.getBoolean("fish-trophy.display.show-catcher", true);
        showWeight = cfg.getBoolean("fish-trophy.display.show-weight", true);
        showRarity = cfg.getBoolean("fish-trophy.display.show-rarity", true);
        showQuality = cfg.getBoolean("fish-trophy.display.show-quality", true);
        showCaughtDate = cfg.getBoolean("fish-trophy.display.show-caught-date", true);
        showRecordLabel = cfg.getBoolean("fish-trophy.display.show-record-label", true);

        preventExplosion = cfg.getBoolean("fish-trophy.protection.prevent-explosion-damage", true);
        preventPiston = cfg.getBoolean("fish-trophy.protection.prevent-piston-movement", true);
        protectContainedFish = cfg.getBoolean("fish-trophy.protection.protect-contained-fish", true);

        maxStandsPerPlayer = Math.max(1, cfg.getInt("fish-trophy.limits.max-stands-per-player", 30));
        maxDisplaysPerChunk = Math.max(1, cfg.getInt("fish-trophy.limits.max-displays-per-chunk", 40));

        if (cfg.getBoolean("easter-egg-fish-models.enabled", true)) {
            ConfigurationSection fSec = cfg.getConfigurationSection("easter-egg-fish-models.fish");
            if (fSec != null) {
                for (String fid : fSec.getKeys(false)) {
                    ConfigurationSection s = fSec.getConfigurationSection(fid);
                    if (s == null) continue;
                    easterEggModels.put(fid.toLowerCase(Locale.ROOT), new EasterEggModelSpec(
                            fid.toLowerCase(Locale.ROOT),
                            s.getString("display-model", ""),
                            (float) s.getDouble("scale-display", 1.15),
                            (float) s.getDouble("rotation-floor", 0.0),
                            (float) s.getDouble("rotation-wall", 0.0)
                    ));
                }
            }
        }
        plugin.getLogger().info("[FishTrophy] Đã nạp cấu hình trưng bày cá (" + (enabled ? "BẬT" : "TẮT") + ").");
    }

    // =========================================================================
    // Pure Geometry, Permission & Serialization Helpers (Unit-Testable)
    // =========================================================================

    public static String blockKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public static String blockKey(Block block) {
        return blockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    public static double standDisplayYOffset(StandType type) {
        // ItemDisplay (FIXED) centers model cube [0..16] at y=0.5; pedestal rests flush at y=0
        return 0.501;
    }

    public static double fishDisplayYOffset(StandType type) {
        return type == StandType.WALL ? 0.52 : 0.68;
    }

    public static float facingYawDegrees(BlockFace face) {
        if (face == null) return 0f;
        return switch (face) {
            case SOUTH -> 0f;
            case WEST -> 90f;
            case NORTH -> 180f;
            case EAST -> -90f;
            default -> 0f;
        };
    }

    public static double[] wallMountCenterOffset(BlockFace facing) {
        if (facing == null) return new double[]{0.5, 0.5, 0.5};
        // Mounted toward the supporting wall block (which sits at facing.getOppositeFace())
        return switch (facing) {
            case NORTH -> new double[]{0.5, 0.52, 0.84};
            case SOUTH -> new double[]{0.5, 0.52, 0.16};
            case EAST -> new double[]{0.16, 0.52, 0.5};
            case WEST -> new double[]{0.84, 0.52, 0.5};
            default -> new double[]{0.5, 0.52, 0.5};
        };
    }

    public static boolean isHorizontalFace(BlockFace face) {
        return face == BlockFace.NORTH || face == BlockFace.SOUTH
                || face == BlockFace.EAST || face == BlockFace.WEST;
    }

    public static BlockFace cardinalFromPlayerYaw(float yaw) {
        float norm = ((yaw % 360f) + 360f) % 360f;
        // Player faces toward block -> stand fronts toward player (opposite of look direction)
        if (norm >= 315f || norm < 45f) return BlockFace.NORTH;
        if (norm < 135f) return BlockFace.EAST;
        if (norm < 225f) return BlockFace.SOUTH;
        return BlockFace.WEST;
    }

    public static boolean canModifyStand(TrophyStand stand, UUID actorUuid, boolean hasAdminPerm,
                                         boolean ownerOnlyRule, boolean allowAdminRule) {
        if (stand == null || actorUuid == null) return false;
        if (stand.ownerUuid != null && stand.ownerUuid.equals(actorUuid)) return true;
        if (hasAdminPerm && allowAdminRule) return true;
        return !ownerOnlyRule;
    }

    public static String serializeMetadata(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return "";
        try {
            ItemStack single = item.clone();
            single.setAmount(1);
            byte[] bytes = ItemStack.serializeItemsAsBytes(new ItemStack[]{single});
            return "v1|" + Base64.getEncoder().encodeToString(bytes);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static ItemStack deserializeMetadata(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            String b64 = raw.startsWith("v1|") ? raw.substring(3) : raw;
            byte[] bytes = Base64.getDecoder().decode(b64);
            ItemStack[] items = ItemStack.deserializeItemsFromBytes(bytes);
            if (items.length > 0 && items[0] != null && items[0].getType() != Material.AIR) {
                items[0].setAmount(1);
                return items[0];
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // =========================================================================
    // Lookup Helpers
    // =========================================================================

    public boolean isEnabled() { return enabled; }

    public boolean isTrophyBlock(Block block) {
        return block != null && standsByBlockKey.containsKey(blockKey(block));
    }

    public boolean isTrophyInteraction(Entity entity) {
        return entity != null && interactionIndex.containsKey(entity.getUniqueId());
    }

    public TrophyStand getStand(String standId) {
        return standId == null ? null : standsById.get(standId);
    }

    public TrophyStand getStandAt(Block block) {
        return block == null ? null : standsByBlockKey.get(blockKey(block));
    }

    public Collection<TrophyStand> getAllStands() {
        return Collections.unmodifiableCollection(standsById.values());
    }

    public List<TrophyStand> getStandsByOwner(UUID ownerUuid) {
        if (ownerUuid == null) return List.of();
        List<TrophyStand> out = new ArrayList<>();
        for (TrophyStand st : standsById.values()) {
            if (ownerUuid.equals(st.ownerUuid)) out.add(st);
        }
        return out;
    }

    public int countStandsInChunk(String worldName, int cx, int cz) {
        int count = 0;
        for (TrophyStand st : standsById.values()) {
            if (st.worldName.equals(worldName) && (st.x >> 4) == cx && (st.z >> 4) == cz) {
                count++;
            }
        }
        return count;
    }

    public StandType getStandTypeForItem(String itemId) {
        if (itemId == null) return null;
        if (itemId.equalsIgnoreCase(floorItemId)) return StandType.FLOOR;
        if (itemId.equalsIgnoreCase(wallItemId)) return StandType.WALL;
        return null;
    }

    public String getStandItemId(StandType type) {
        return type == StandType.WALL ? wallItemId : floorItemId;
    }

    // =========================================================================
    // Placement Event (Respects external WorldGuard/protection via ignoreCancelled=true)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlaceInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (System.currentTimeMillis() - lastEntityInteractMs.getOrDefault(player.getUniqueId(), 0L) <= 120L) {
            return;
        }

        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() == Material.AIR) return;
        String customId = plugin.getOraxenHook().getCustomItemId(hand);
        StandType placeType = getStandTypeForItem(customId);
        if (placeType == null) return;

        event.setCancelled(true);
        if (!enabled) {
            plugin.getMessages().sendRaw(player, "<yellow>Hệ thống Giá Trưng Bày Cá hiện đang tắt.");
            return;
        }
        if (placeType == StandType.FLOOR && !floorEnabled || placeType == StandType.WALL && !wallEnabled) {
            plugin.getMessages().sendRaw(player, "<yellow>Loại giá trưng bày này hiện đang tạm tắt.");
            return;
        }
        if (!player.hasPermission("endlesstraveler.trophy.place")) {
            plugin.getMessages().send(player, "no-permission");
            return;
        }

        Block clicked = event.getClickedBlock();
        if (clicked == null) return;
        BlockFace clickedFace = event.getBlockFace();
        Block target = clicked.getRelative(clickedFace);

        if (placeType == StandType.WALL) {
            if (!isHorizontalFace(clickedFace) || !clicked.getType().isSolid()) {
                plugin.getMessages().sendRaw(player, "<red>Khung Treo Cá Tường phải gắn vào mặt bên của một khối tường cứng!");
                return;
            }
        } else {
            Block below = target.getRelative(BlockFace.DOWN);
            if (clickedFace != BlockFace.UP || !below.getType().isSolid()) {
                plugin.getMessages().sendRaw(player, "<red>Giá Trưng Bày Cá (Đặt Sàn) phải đặt lên mặt trên của khối đất/bàn cứng!");
                return;
            }
        }

        if (!target.getType().isAir() && !target.isReplaceable()) {
            plugin.getMessages().sendRaw(player, "<red>Vị trí này đã bị khối khác chặn!");
            return;
        }
        String bKey = blockKey(target);
        if (standsByBlockKey.containsKey(bKey)
                || (plugin.getCookingStationManager() != null && plugin.getCookingStationManager().isStationBlock(target))) {
            plugin.getMessages().sendRaw(player, "<red>Vị trí này đã có vật trưng bày hoặc trạm bếp!");
            return;
        }

        boolean isAdmin = player.hasPermission("endlesstraveler.trophy.admin") || player.hasPermission("endlesstraveler.admin");
        if (!isAdmin && getStandsByOwner(player.getUniqueId()).size() >= maxStandsPerPlayer) {
            plugin.getMessages().sendRaw(player, "<red>Bạn đã đạt giới hạn tối đa <yellow>" + maxStandsPerPlayer + "</yellow> giá trưng bày cá!");
            return;
        }
        if (countStandsInChunk(target.getWorld().getName(), target.getX() >> 4, target.getZ() >> 4) >= maxDisplaysPerChunk) {
            plugin.getMessages().sendRaw(player, "<red>Khu vực chunk này đã đạt giới hạn giá trưng bày (<yellow>" + maxDisplaysPerChunk + "</yellow>)!");
            return;
        }

        if (!target.getType().isAir()) {
            target.setType(Material.AIR, false);
        }

        BlockFace facing = (placeType == StandType.WALL)
                ? clickedFace
                : cardinalFromPlayerYaw(player.getLocation().getYaw());

        String standId = "trp_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        TrophyStand stand = new TrophyStand(
                standId, target.getWorld().getName(),
                target.getX(), target.getY(), target.getZ(),
                facing, placeType, player.getUniqueId(), player.getName(), System.currentTimeMillis()
        );

        if (!insertStandSync(stand)) {
            plugin.getMessages().sendRaw(player, "<red>Không thể lưu giá trưng bày vào cơ sở dữ liệu, vui lòng thử lại.");
            return;
        }

        standsById.put(stand.standId, stand);
        standsByBlockKey.put(bKey, stand);
        spawnDisplays(stand);

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) {
            player.getInventory().setItemInMainHand(null);
        }

        player.playSound(target.getLocation(), Sound.BLOCK_WOOD_PLACE, 0.9f, 1.05f);
        plugin.getMessages().sendRaw(player,
                "<green>✔ Đã đặt <gold>" + placeType.displayName() + "</gold>! "
                        + "<gray>(Cầm cá chuột phải để trưng bày · Xem danh sách tại /et fish trophy)</gray>");
    }

    // =========================================================================
    // Entity Interactions (Mount / View / Atomic Remove / Pick Up)
    // =========================================================================

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        TrophyStand stand = interactionIndex.get(event.getRightClicked().getUniqueId());
        if (stand == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        lastEntityInteractMs.put(player.getUniqueId(), now);

        if (event instanceof PlayerInteractAtEntityEvent) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (now - cooldownMs.getOrDefault(player.getUniqueId(), 0L) < 200L) return;
        cooldownMs.put(player.getUniqueId(), now);

        if (!enabled) {
            plugin.getMessages().sendRaw(player, "<yellow>Hệ thống Giá Trưng Bày Cá hiện đang tạm bảo trì.");
            return;
        }
        if (!player.hasPermission("endlesstraveler.trophy.use")) {
            plugin.getMessages().send(player, "no-permission");
            return;
        }

        handleStandRightClick(player, stand, player.getInventory().getItemInMainHand());
    }

    private void handleStandRightClick(Player player, TrophyStand stand, ItemStack hand) {
        if (!stand.busy.compareAndSet(false, true)) return;
        try {
            synchronized (stand) {
                boolean isAdmin = player.hasPermission("endlesstraveler.trophy.admin") || player.hasPermission("endlesstraveler.admin");
                boolean canModify = canModifyStand(stand, player.getUniqueId(), isAdmin, ownerOnlyRemove, allowAdminRemove);
                boolean emptyHand = hand == null || hand.getType() == Material.AIR;

                // 1. Stand ALREADY holds a fish
                if (stand.content != null) {
                    if (!canModify) {
                        sendTrophyInspectionCard(player, stand);
                        return;
                    }
                    // Owner/admin with empty hand (or Shift+Right-Click) removes fish atomically
                    if ((emptyHand || player.isSneaking()) && player.hasPermission("endlesstraveler.trophy.remove")) {
                        removeFishToPlayer(player, stand);
                    } else {
                        sendTrophyInspectionCard(player, stand);
                        plugin.getMessages().sendRaw(player, "<gray>  ↳ <yellow>Chuột phải bằng tay không</yellow> để lấy cá xuống.</gray>");
                    }
                    return;
                }

                // 2. Empty stand + Shift + Empty hand -> Pick up stand cleanly
                if (player.isSneaking() && emptyHand) {
                    if (!canModify) {
                        plugin.getMessages().sendRaw(player, "<red>Đây là giá trưng bày của <yellow>" + stand.ownerName + "</yellow>, bạn không có quyền thu hồi!");
                        return;
                    }
                    pickupEmptyStand(player, stand);
                    return;
                }

                // 3. Empty stand + Holding a valid fish -> Mount fish!
                FishingManager fm = plugin.getFishingManager();
                FishSpec fishSpec = fm != null ? fm.getFishSpecFromItem(hand) : null;
                if (fishSpec != null) {
                    if (!canModify) {
                        plugin.getMessages().sendRaw(player, "<red>Bạn chỉ được đặt cá lên giá trưng bày của chính mình!");
                        return;
                    }
                    mountFishOnStand(player, stand, hand, fishSpec);
                    return;
                }

                plugin.getMessages().sendRaw(player, "<aqua>🏆 " + stand.type.displayName()
                        + ": <gray>Cầm một con cá EndlessTraveler trên tay chính và chuột phải để trưng bày"
                        + (canModify ? " <dark_gray>(hoặc Shift+Chuột phải tay không để tháo giá)</dark_gray>" : "") + "</gray>");
            }
        } finally {
            stand.busy.set(false);
        }
    }

    private void mountFishOnStand(Player player, TrophyStand stand, ItemStack hand, FishSpec fishSpec) {
        FishingManager fm = plugin.getFishingManager();
        double weight = fm.getFishWeightKg(hand, (fishSpec.minWeight() + fishSpec.maxWeight()) / 2.0);
        String rarity = fm.getFishRarityId(hand, fishSpec);
        String quality = fm.getFishQualityId(hand);
        UUID catcherUuid = fm.getFishCatcherUuid(hand);
        String catcherName = fm.getFishCatcherName(hand);
        if (catcherName.isBlank()) {
            catcherName = fm.isFishCaughtValid(hand) ? player.getName() : "Không rõ";
        }
        long caughtAt = fm.getFishCaughtAt(hand);
        boolean isRecord = fm.isFishPersonalRecord(hand);
        String metadata = serializeMetadata(hand);

        TrophyContent content = new TrophyContent(
                fishSpec.id(), weight, rarity, quality,
                catcherUuid != null ? catcherUuid : new UUID(0L, 0L),
                catcherName, caughtAt, isRecord, metadata
        );

        // Storage FIRST before consuming player's item!
        if (!upsertContentSync(stand.standId, content)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi lưu dữ liệu cá vào SQLite, cá của bạn vẫn được giữ nguyên.");
            return;
        }

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) {
            player.getInventory().setItemInMainHand(null);
        }
        stand.content = content;
        refreshFishAndTextDisplays(stand);

        player.playSound(new Location(Bukkit.getWorld(stand.worldName), stand.x + 0.5, stand.y + 0.5, stand.z + 0.5),
                Sound.ENTITY_ITEM_FRAME_ADD_ITEM, 0.9f, 1.15f);
        plugin.getMessages().sendRaw(player, String.format(Locale.US,
                "<green>🏆 Đã trưng bày <yellow>%s</yellow> <gray>(%.2f kg · %s)</gray>!",
                fishSpec.displayName(), weight, quality));
    }

    private void removeFishToPlayer(Player player, TrophyStand stand) {
        TrophyContent content = stand.content;
        if (content == null) return;

        ItemStack restored = reconstructFishItem(content);
        if (restored == null) {
            plugin.getMessages().sendRaw(player, "<red>Không thể tái tạo vật phẩm cá (" + content.fishId()
                    + "). Vui lòng liên hệ Admin dùng /et admin trophy restore!");
            return;
        }

        if (!dropOnFullInventory && !InventoryUtil.canFit(player, List.of(restored))) {
            plugin.getMessages().sendRaw(player, "<red>Túi đồ của bạn đã đầy! Hãy dọn trống ít nhất 1 ô rồi mới tháo cá.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }

        // Delete content from SQLite FIRST before granting item (zero dupe guarantee!)
        if (!deleteContentSync(stand.standId)) {
            plugin.getMessages().sendRaw(player, "<red>Lỗi cập nhật SQLite khi tháo cá, giữ nguyên cá trên giá để đảm bảo an toàn.");
            return;
        }

        stand.content = null;
        InventoryUtil.giveOrDrop(plugin, player, restored);
        refreshFishAndTextDisplays(stand);

        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 0.9f, 1.1f);
        String fname = plugin.getFishingManager() != null && plugin.getFishingManager().getFish(content.fishId()) != null
                ? plugin.getFishingManager().getFish(content.fishId()).displayName()
                : plugin.getOraxenHook().friendlyName(content.fishId());
        plugin.getMessages().sendRaw(player, "<yellow>✔ Đã tháo <gold>" + fname + "</gold> cùng nguyên vẹn thông tin lần câu!");
    }

    public ItemStack reconstructFishItem(TrophyContent c) {
        if (c == null) return null;
        ItemStack fromMeta = deserializeMetadata(c.serializedMetadata());
        if (fromMeta != null) return fromMeta;

        FishingManager fm = plugin.getFishingManager();
        if (fm == null) return plugin.getOraxenHook().createItem(c.fishId(), 1);
        FishSpec spec = fm.getFish(c.fishId());
        if (spec == null) {
            plugin.getLogger().warning("[FishTrophy] Thiếu fish spec cho ID: " + c.fishId());
            return plugin.getOraxenHook().createItem(c.fishId(), 1);
        }
        FishQualitySpec qSpec = fm.getAllQualities().getOrDefault(c.qualityId(),
                new FishQualitySpec("NORMAL", "<white>Thường</white>", 48.0, 1.0, 0.0));
        return fm.createFishItem(spec, c.weightKg(), qSpec, true,
                c.catcherUuid(), c.catcherName(), c.caughtAt(), c.isRecord());
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteractionAttack(EntityDamageByEntityEvent event) {
        TrophyStand stand = interactionIndex.get(event.getEntity().getUniqueId());
        if (stand == null) return;

        event.setCancelled(true);
        if (!(event.getDamager() instanceof Player player)) return;
        long now = System.currentTimeMillis();
        if (now - cooldownMs.getOrDefault(player.getUniqueId(), 0L) < 200L) return;
        cooldownMs.put(player.getUniqueId(), now);

        if (!stand.busy.compareAndSet(false, true)) return;
        try {
            synchronized (stand) {
                boolean isAdmin = player.hasPermission("endlesstraveler.trophy.admin") || player.hasPermission("endlesstraveler.admin");
                if (!canModifyStand(stand, player.getUniqueId(), isAdmin, ownerOnlyRemove, allowAdminRemove)) {
                    plugin.getMessages().sendRaw(player, "<red>🛡 Giá trưng bày thuộc sở hữu của <yellow>" + stand.ownerName + "</yellow>, không thể phá!");
                    return;
                }
                if (stand.content != null && protectContainedFish) {
                    plugin.getMessages().sendRaw(player, "<yellow>Hãy <gold>chuột phải tay không</gold> để lấy cá ra trước khi tháo giá trưng bày!");
                    return;
                }
                if (stand.content != null) {
                    ItemStack restored = reconstructFishItem(stand.content);
                    if (restored != null) {
                        InventoryUtil.giveOrDrop(plugin, player, restored);
                    }
                }
                pickupEmptyStand(player, stand);
            }
        } finally {
            stand.busy.set(false);
        }
    }

    private void pickupEmptyStand(Player player, TrophyStand stand) {
        if (!deleteStandSync(stand.standId)) {
            plugin.getMessages().sendRaw(player, "<red>Không thể xóa giá khỏi database, vui lòng thử lại.");
            return;
        }
        standsById.remove(stand.standId);
        standsByBlockKey.remove(blockKey(stand.worldName, stand.x, stand.y, stand.z));
        despawnDisplays(stand);

        ItemStack standItem = plugin.getOraxenHook().createItem(getStandItemId(stand.type), 1);
        if (standItem != null) {
            InventoryUtil.giveOrDrop(plugin, player, standItem);
        }
        player.playSound(player.getLocation(), Sound.BLOCK_WOOD_BREAK, 0.85f, 1.1f);
        plugin.getMessages().sendRaw(player, "<yellow>Đã thu hồi <gold>" + stand.type.displayName() + "</gold> vào túi đồ.");
    }

    // =========================================================================
    // Inspection Card & Hologram Formatting
    // =========================================================================

    private void sendTrophyInspectionCard(Player player, TrophyStand stand) {
        TrophyContent c = stand.content;
        if (c == null) return;
        FishingManager fm = plugin.getFishingManager();
        FishSpec fish = fm != null ? fm.getFish(c.fishId()) : null;
        RaritySpec rSpec = fm != null ? fm.getRarity(c.rarityId()) : null;
        FishQualitySpec qSpec = fm != null ? fm.getAllQualities().get(c.qualityId()) : null;

        String name = fish != null ? fish.displayName() : plugin.getOraxenHook().friendlyName(c.fishId());
        String rarityText = rSpec != null ? rSpec.displayName() : c.rarityId();
        String qualText = qSpec != null ? qSpec.displayName() : c.qualityId();
        String catcher = !c.catcherName().isBlank() ? c.catcherName() : (!stand.ownerName.isBlank() ? stand.ownerName : "Không rõ");
        String dateStr = c.caughtAt() > 0L ? DATE_FMT.format(Instant.ofEpochMilli(c.caughtAt())) : "Không rõ";

        plugin.getMessages().sendRaw(player, "<gold><bold>🏆 Chiến Lợi Phẩm Trưng Bày</bold></gold> <gray>(" + stand.type.displayName() + ")</gray>");
        if (showFishName) plugin.getMessages().sendRaw(player, "  <gray>• Loài cá: <aqua><bold>" + name + "</bold></aqua>"
                + (showRecordLabel && c.isRecord() ? " <gold>★ Kỷ Lục</gold>" : ""));
        if (showWeight) plugin.getMessages().sendRaw(player, String.format(Locale.US, "  <gray>• Cân nặng: <yellow>%.2f kg</yellow>", c.weightKg()));
        if (showRarity) plugin.getMessages().sendRaw(player, "  <gray>• Độ hiếm: " + rarityText);
        if (showQuality) plugin.getMessages().sendRaw(player, "  <gray>• Phẩm chất: " + qualText);
        if (showCatcher) plugin.getMessages().sendRaw(player, "  <gray>• Người câu: <white>" + catcher + "</white> <dark_gray>(Chủ giá: " + stand.ownerName + ")</dark_gray>");
        if (showCaughtDate) plugin.getMessages().sendRaw(player, "  <gray>• Thời điểm câu: <white>" + dateStr + "</white>");
    }

    // =========================================================================
    // World Protection (Explosions, Pistons, Block Place, Support Blocks)
    // =========================================================================

    private boolean isSupportingBlock(Block block) {
        if (block == null) return false;
        String w = block.getWorld().getName();
        int x = block.getX(), y = block.getY(), z = block.getZ();
        for (TrophyStand st : standsById.values()) {
            if (!st.worldName.equals(w)) continue;
            if (st.type == StandType.FLOOR && st.x == x && st.z == z && st.y - 1 == y) return true;
            if (st.type == StandType.WALL) {
                BlockFace back = st.facing.getOppositeFace();
                if (st.x + back.getModX() == x && st.y + back.getModY() == y && st.z + back.getModZ() == z) return true;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isTrophyBlock(event.getBlock())) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(), "<red>Vị trí này đang đặt Giá Trưng Bày Cá!");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSupportBlockBreak(BlockBreakEvent event) {
        if (isSupportingBlock(event.getBlock())) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(),
                    "<red>Khối này đang đỡ Giá Trưng Bày Cá! Hãy tháo giá trưng bày trước khi đập khối này.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (!preventExplosion) return;
        event.blockList().removeIf(b -> isTrophyBlock(b) || isSupportingBlock(b));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (!preventExplosion) return;
        event.blockList().removeIf(b -> isTrophyBlock(b) || isSupportingBlock(b));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (!preventPiston) return;
        for (Block b : event.getBlocks()) {
            if (isTrophyBlock(b) || isSupportingBlock(b)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (!preventPiston) return;
        for (Block b : event.getBlocks()) {
            if (isTrophyBlock(b) || isSupportingBlock(b)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    // =========================================================================
    // Chunk-Driven Paper Display Entities (Zero per-tick tasks, zero force-load)
    // =========================================================================

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        String w = chunk.getWorld().getName();
        int cx = chunk.getX(), cz = chunk.getZ();
        for (TrophyStand st : standsById.values()) {
            if (st.worldName.equals(w) && (st.x >> 4) == cx && (st.z >> 4) == cz) {
                spawnDisplays(st);
            }
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        String w = chunk.getWorld().getName();
        int cx = chunk.getX(), cz = chunk.getZ();
        for (TrophyStand st : standsById.values()) {
            if (st.worldName.equals(w) && (st.x >> 4) == cx && (st.z >> 4) == cz) {
                despawnDisplays(st);
            }
        }
    }

    public void spawnDisplays(TrophyStand st) {
        if (!enabled) {
            despawnDisplays(st);
            return;
        }
        World w = Bukkit.getWorld(st.worldName);
        if (w == null || !w.isChunkLoaded(st.x >> 4, st.z >> 4)) return;
        despawnDisplays(st);

        ItemStack standItem = plugin.getOraxenHook().createItem(getStandItemId(st.type), 1);
        float yaw = facingYawDegrees(st.facing);

        Location standLoc = st.type == StandType.WALL
                ? new Location(w, st.x + 0.5, st.y + 0.5, st.z + 0.5, yaw, 0f)
                : new Location(w, st.x + 0.5, st.y + standDisplayYOffset(st.type), st.z + 0.5, yaw, 0f);
        ItemDisplay standDisp = w.spawn(standLoc, ItemDisplay.class, d -> {
            d.setPersistent(false);
            if (standItem != null) d.setItemStack(standItem);
            d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            d.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(1f, 1f, 1f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            d.setViewRange(0.65f);
            d.getPersistentDataContainer().set(keyTrophyEntityId, PersistentDataType.STRING, st.standId);
        });
        st.standDisplayUuid = standDisp.getUniqueId();

        Location hitLoc = st.type == StandType.WALL
                ? new Location(w, st.x + wallMountCenterOffset(st.facing)[0], st.y + 0.12, st.z + wallMountCenterOffset(st.facing)[2])
                : new Location(w, st.x + 0.5, st.y, st.z + 0.5);
        Interaction hitbox = w.spawn(hitLoc, Interaction.class, hit -> {
            hit.setPersistent(false);
            hit.setResponsive(true);
            hit.setInteractionWidth(st.type == StandType.WALL ? 0.80f : 0.85f);
            hit.setInteractionHeight(st.type == StandType.WALL ? 0.78f : 0.82f);
            hit.getPersistentDataContainer().set(keyTrophyEntityId, PersistentDataType.STRING, st.standId);
        });
        st.interactionUuid = hitbox.getUniqueId();
        interactionIndex.put(st.interactionUuid, st);

        Location textLoc = st.type == StandType.WALL
                ? new Location(w, st.x + wallMountCenterOffset(st.facing)[0], st.y + 1.02, st.z + wallMountCenterOffset(st.facing)[2])
                : new Location(w, st.x + 0.5, st.y + 1.25, st.z + 0.5);
        TextDisplay textDisp = w.spawn(textLoc, TextDisplay.class, td -> {
            td.setPersistent(false);
            td.setBillboard(Display.Billboard.CENTER);
            td.setBackgroundColor(Color.fromARGB(135, 16, 18, 28));
            td.setSeeThrough(false);
            td.setShadowed(true);
            td.setViewRange(0.24f);
            td.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.72f, 0.72f, 0.72f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });
        st.textDisplayUuid = textDisp.getUniqueId();

        refreshFishAndTextDisplays(st);
    }

    private void refreshFishAndTextDisplays(TrophyStand st) {
        if (st.fishDisplayUuid != null) {
            Entity oldFish = Bukkit.getEntity(st.fishDisplayUuid);
            if (oldFish != null) oldFish.remove();
            st.fishDisplayUuid = null;
        }

        World w = Bukkit.getWorld(st.worldName);
        if (w != null && w.isChunkLoaded(st.x >> 4, st.z >> 4) && st.content != null) {
            ItemStack fishVisual = reconstructFishItem(st.content);
            if (fishVisual != null) {
                EasterEggModelSpec ee = easterEggModels.get(st.content.fishId().toLowerCase(Locale.ROOT));
                float scale = ee != null ? ee.scaleDisplay() : 0.72f;
                float extraRotDeg = ee != null
                        ? (st.type == StandType.WALL ? ee.rotationWall() : ee.rotationFloor())
                        : 0f;
                float yaw = facingYawDegrees(st.facing) + extraRotDeg;

                Location fishLoc;
                if (st.type == StandType.WALL) {
                    double[] off = wallMountCenterOffset(st.facing);
                    fishLoc = new Location(w, st.x + off[0], st.y + off[1], st.z + off[2], yaw, 0f);
                } else {
                    fishLoc = new Location(w, st.x + 0.5, st.y + fishDisplayYOffset(StandType.FLOOR), st.z + 0.5, yaw, 0f);
                }

                ItemDisplay fishDisp = w.spawn(fishLoc, ItemDisplay.class, fd -> {
                    fd.setPersistent(false);
                    fd.setItemStack(fishVisual);
                    fd.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
                    fd.setTransformation(new Transformation(
                            new Vector3f(0f, 0f, 0f),
                            new AxisAngle4f(0f, 0f, 1f, 0f),
                            new Vector3f(scale, scale, scale),
                            new AxisAngle4f(0f, 0f, 1f, 0f)
                    ));
                    fd.setViewRange(0.55f);
                });
                st.fishDisplayUuid = fishDisp.getUniqueId();
            }
        }

        updateTextDisplay(st);
    }

    private void updateTextDisplay(TrophyStand st) {
        if (st.textDisplayUuid == null) return;
        Entity e = Bukkit.getEntity(st.textDisplayUuid);
        if (!(e instanceof TextDisplay td) || !td.isValid()) return;

        StringBuilder sb = new StringBuilder();
        if (st.content == null) {
            sb.append("<gold><bold>🏆 ").append(st.type.displayName()).append("</bold></gold>");
            sb.append("\n<gray>Trống · Cầm cá chuột phải để trưng bày</gray>");
        } else {
            TrophyContent c = st.content;
            FishingManager fm = plugin.getFishingManager();
            FishSpec fish = fm != null ? fm.getFish(c.fishId()) : null;
            RaritySpec rSpec = fm != null ? fm.getRarity(c.rarityId()) : null;
            FishQualitySpec qSpec = fm != null ? fm.getAllQualities().get(c.qualityId()) : null;

            String name = fish != null ? fish.displayName() : plugin.getOraxenHook().friendlyName(c.fishId());
            String rColor = rSpec != null ? rSpec.color() : "<aqua>";

            if (showFishName) {
                sb.append(rColor).append("<bold>").append(name).append("</bold>");
                if (showRecordLabel && c.isRecord()) sb.append(" <gold>★ Kỷ Lục</gold>");
            } else {
                sb.append("<gold><bold>Chiến Lợi Phẩm</bold></gold>");
            }
            if (showWeight || showQuality) {
                sb.append("\n");
                if (showWeight) sb.append(String.format(Locale.US, "<yellow>%.2f kg</yellow>", c.weightKg()));
                if (showWeight && showQuality) sb.append(" <dark_gray>·</dark_gray> ");
                if (showQuality) sb.append(qSpec != null ? qSpec.displayName() : c.qualityId());
            }
            if (showRarity && rSpec != null) {
                sb.append("\n").append(rSpec.displayName());
            }
            if (showCatcher && !c.catcherName().isBlank()) {
                sb.append("\n<gray>Người câu: <white>").append(c.catcherName()).append("</white></gray>");
            }
            if (showCaughtDate && c.caughtAt() > 0L) {
                sb.append("\n<dark_gray>").append(DATE_FMT.format(Instant.ofEpochMilli(c.caughtAt()))).append("</dark_gray>");
            }
        }
        td.text(plugin.getMessages().parse(sb.toString()));
    }

    public void despawnDisplays(TrophyStand st) {
        if (st.standDisplayUuid != null) {
            Entity e = Bukkit.getEntity(st.standDisplayUuid);
            if (e != null) e.remove();
            st.standDisplayUuid = null;
        }
        if (st.fishDisplayUuid != null) {
            Entity e = Bukkit.getEntity(st.fishDisplayUuid);
            if (e != null) e.remove();
            st.fishDisplayUuid = null;
        }
        if (st.textDisplayUuid != null) {
            Entity e = Bukkit.getEntity(st.textDisplayUuid);
            if (e != null) e.remove();
            st.textDisplayUuid = null;
        }
        if (st.interactionUuid != null) {
            interactionIndex.remove(st.interactionUuid);
            Entity e = Bukkit.getEntity(st.interactionUuid);
            if (e != null) e.remove();
            st.interactionUuid = null;
        }
    }

    // =========================================================================
    // Admin Controls (Safe Recovery / Restore / Remove)
    // =========================================================================

    public boolean adminRemoveStand(CommandSender sender, String standId) {
        TrophyStand st = standsById.get(standId);
        if (st == null) return false;
        synchronized (st) {
            ItemStack restoredFish = st.content != null ? reconstructFishItem(st.content) : null;
            if (!deleteStandSync(st.standId)) return false;

            standsById.remove(st.standId);
            standsByBlockKey.remove(blockKey(st.worldName, st.x, st.y, st.z));
            despawnDisplays(st);

            ItemStack standItem = plugin.getOraxenHook().createItem(getStandItemId(st.type), 1);
            if (sender instanceof Player adminPlayer) {
                if (restoredFish != null) InventoryUtil.giveOrDrop(plugin, adminPlayer, restoredFish);
                if (standItem != null) InventoryUtil.giveOrDrop(plugin, adminPlayer, standItem);
            } else {
                World w = Bukkit.getWorld(st.worldName);
                if (w != null) {
                    Location dropLoc = new Location(w, st.x + 0.5, st.y + 0.5, st.z + 0.5);
                    if (restoredFish != null) w.dropItemNaturally(dropLoc, restoredFish);
                    if (standItem != null) w.dropItemNaturally(dropLoc, standItem);
                }
            }
            return true;
        }
    }

    public boolean adminRestoreStand(String standId) {
        TrophyStand st = standsById.get(standId);
        if (st == null) return false;
        spawnDisplays(st);
        return true;
    }

    // =========================================================================
    // SQLite Storage & Lifecycle
    // =========================================================================

    private void loadAllFromDb() {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT s.*, c.fish_id, c.fish_weight, c.fish_rarity, c.fish_quality, "
                             + "c.catcher_uuid, c.catcher_name, c.caught_at, c.is_record, c.fish_metadata "
                             + "FROM fish_trophy_stands s "
                             + "LEFT JOIN fish_trophy_contents c ON s.stand_id = c.stand_id")) {
            while (rs.next()) {
                String id = rs.getString("stand_id");
                String world = rs.getString("world_name");
                int x = rs.getInt("block_x"), y = rs.getInt("block_y"), z = rs.getInt("block_z");
                BlockFace face = parseFacing(rs.getString("facing"));
                StandType type = StandType.fromString(rs.getString("stand_type"));
                UUID owner = parseUuid(rs.getString("owner_uuid"));
                String ownerName = rs.getString("owner_name");
                long createdAt = rs.getLong("created_at");

                TrophyStand ts = new TrophyStand(id, world, x, y, z, face, type, owner, ownerName, createdAt);
                String fishId = rs.getString("fish_id");
                if (fishId != null && !fishId.isBlank()) {
                    ts.content = new TrophyContent(
                            fishId,
                            rs.getDouble("fish_weight"),
                            rs.getString("fish_rarity"),
                            rs.getString("fish_quality"),
                            parseUuid(rs.getString("catcher_uuid")),
                            rs.getString("catcher_name"),
                            rs.getLong("caught_at"),
                            rs.getInt("is_record") == 1,
                            rs.getString("fish_metadata")
                    );
                }
                standsById.put(id, ts);
                standsByBlockKey.put(blockKey(world, x, y, z), ts);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[FishTrophy] Lỗi tải trophy stands từ SQLite: " + e.getMessage());
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (TrophyStand ts : standsById.values()) {
                spawnDisplays(ts);
            }
        }, 20L);
    }

    private synchronized boolean insertStandSync(TrophyStand st) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        String sql = "INSERT INTO fish_trophy_stands (stand_id, world_name, block_x, block_y, block_z, facing, stand_type, owner_uuid, owner_name, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st.standId);
            ps.setString(2, st.worldName);
            ps.setInt(3, st.x);
            ps.setInt(4, st.y);
            ps.setInt(5, st.z);
            ps.setString(6, st.facing.name());
            ps.setString(7, st.type.name());
            ps.setString(8, st.ownerUuid != null ? st.ownerUuid.toString() : "");
            ps.setString(9, st.ownerName);
            ps.setLong(10, st.createdAt);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("[FishTrophy] Lỗi lưu stand " + st.standId + ": " + e.getMessage());
            return false;
        }
    }

    private synchronized boolean upsertContentSync(String standId, TrophyContent c) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        String sql = """
            INSERT INTO fish_trophy_contents
            (stand_id, fish_id, fish_weight, fish_rarity, fish_quality, catcher_uuid, catcher_name, caught_at, is_record, fish_metadata)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(stand_id) DO UPDATE SET
                fish_id = excluded.fish_id,
                fish_weight = excluded.fish_weight,
                fish_rarity = excluded.fish_rarity,
                fish_quality = excluded.fish_quality,
                catcher_uuid = excluded.catcher_uuid,
                catcher_name = excluded.catcher_name,
                caught_at = excluded.caught_at,
                is_record = excluded.is_record,
                fish_metadata = excluded.fish_metadata
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, standId);
            ps.setString(2, c.fishId());
            ps.setDouble(3, c.weightKg());
            ps.setString(4, c.rarityId());
            ps.setString(5, c.qualityId());
            ps.setString(6, c.catcherUuid() != null ? c.catcherUuid().toString() : "");
            ps.setString(7, c.catcherName() != null ? c.catcherName() : "");
            ps.setLong(8, c.caughtAt());
            ps.setInt(9, c.isRecord() ? 1 : 0);
            ps.setString(10, c.serializedMetadata() != null ? c.serializedMetadata() : "");
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("[FishTrophy] Lỗi lưu fish_trophy_contents cho " + standId + ": " + e.getMessage());
            return false;
        }
    }

    private synchronized boolean deleteContentSync(String standId) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM fish_trophy_contents WHERE stand_id = ?")) {
            ps.setString(1, standId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("[FishTrophy] Lỗi xóa content cho " + standId + ": " + e.getMessage());
            return false;
        }
    }

    private synchronized boolean deleteStandSync(String standId) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        try {
            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM fish_trophy_contents WHERE stand_id = ?")) {
                ps1.setString(1, standId);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM fish_trophy_stands WHERE stand_id = ?")) {
                ps2.setString(1, standId);
                ps2.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("[FishTrophy] Lỗi xóa stand " + standId + ": " + e.getMessage());
            return false;
        }
    }

    private static BlockFace parseFacing(String raw) {
        if (raw == null || raw.isBlank()) return BlockFace.NORTH;
        try {
            BlockFace f = BlockFace.valueOf(raw.trim().toUpperCase(Locale.ROOT));
            return isHorizontalFace(f) ? f : BlockFace.NORTH;
        } catch (IllegalArgumentException e) {
            return BlockFace.NORTH;
        }
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void shutdown() {
        for (TrophyStand st : standsById.values()) {
            despawnDisplays(st);
        }
    }
}
