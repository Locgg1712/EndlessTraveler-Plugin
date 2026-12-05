package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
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
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.CookingManager.CookingRecipe;
import vn.endlesstraveler.manager.CookingManager.QualityTierSpec;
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
 * Đặt các món đại tiệc 3D xuống bàn/nền nhà giống Bánh Kem (4 phần ăn).
 * Ngồi Shift + Chuột phải để đặt; Chuột phải vào món để ăn từng phần nhận đầy đủ buff RPG.
 */
public class FeastDisplayManager implements Listener {

    public static final int DEFAULT_SERVINGS = 4;

    public static final Set<String> PLACEABLE_FEAST_IDS = Set.of(
            "et_food_star_feast_secret",
            "et_food_twilight_banquet_secret",
            "et_food_galaxy_banquet_secret",
            "et_food_abyss_dragonfish_secret",
            "et_honey_cake"
    );

    public static class PlacedFeast {
        public final String feastId;
        public final String worldName;
        public final int x, y, z;
        public final BlockFace facing;
        public final String itemId;
        public final String recipeId;
        public final String qualityId;
        public final String buffId;
        public volatile int servings;
        public final int maxServings;
        public final UUID ownerUuid;
        public final String ownerName;
        public final long createdAt;

        public UUID itemDisplayUuid;
        public UUID textDisplayUuid;
        public UUID interactionUuid;
        public final AtomicBoolean busy = new AtomicBoolean(false);

        public PlacedFeast(String feastId, String worldName, int x, int y, int z, BlockFace facing,
                           String itemId, String recipeId, String qualityId, String buffId,
                           int servings, int maxServings, UUID ownerUuid, String ownerName, long createdAt) {
            this.feastId = feastId;
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.facing = facing != null ? facing : BlockFace.NORTH;
            this.itemId = itemId;
            this.recipeId = recipeId != null ? recipeId : "";
            this.qualityId = qualityId != null ? qualityId : "NORMAL";
            this.buffId = buffId != null ? buffId : "";
            this.servings = Math.max(1, servings);
            this.maxServings = Math.max(1, maxServings);
            this.ownerUuid = ownerUuid;
            this.ownerName = ownerName != null ? ownerName : "";
            this.createdAt = createdAt;
        }
    }

    private final EndlessTravelerPlugin plugin;
    private final Map<String, PlacedFeast> feastsById = new ConcurrentHashMap<>();
    private final Map<String, PlacedFeast> feastsByBlockKey = new ConcurrentHashMap<>();
    private final Map<UUID, PlacedFeast> interactionIndex = new ConcurrentHashMap<>();
    private final Map<UUID, Long> cooldownMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastEntityInteractMs = new ConcurrentHashMap<>();

    public FeastDisplayManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        loadAllFromDb();
    }

    // =========================================================================
    // Pure Geometry & Helpers (Unit-Testable)
    // =========================================================================

    public static boolean isPlaceableFeast(String itemId) {
        return itemId != null && PLACEABLE_FEAST_IDS.contains(itemId.toLowerCase(Locale.ROOT));
    }

    public static float scaleForServings(int servings, int maxServings) {
        if (maxServings <= 0) return 1.0f;
        float ratio = Math.max(0.0f, Math.min(1.0f, servings / (float) maxServings));
        return 0.70f + 0.30f * ratio;
    }

    public static double displayYOffset(int servings, int maxServings) {
        return 0.5 * scaleForServings(servings, maxServings) + 0.001;
    }

    public static String blockKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public static String blockKey(Block block) {
        return blockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    public boolean isFeastBlock(Block block) {
        return block != null && feastsByBlockKey.containsKey(blockKey(block));
    }

    public boolean isFeastInteraction(Entity entity) {
        return entity != null && interactionIndex.containsKey(entity.getUniqueId());
    }

    // =========================================================================
    // Placement (Shift + Right-Click Top of Solid Block)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlaceFeast(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;
        if (event.getBlockFace() != BlockFace.UP) return;
        if (System.currentTimeMillis() - lastEntityInteractMs.getOrDefault(player.getUniqueId(), 0L) <= 120L) {
            return;
        }

        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() == Material.AIR) return;
        String customId = plugin.getOraxenHook().getCustomItemId(hand);
        if (!isPlaceableFeast(customId)) return;

        Block clicked = event.getClickedBlock();
        if (clicked == null || !clicked.getType().isSolid()) return;

        event.setCancelled(true);
        Block target = clicked.getRelative(BlockFace.UP);
        if (!target.getType().isAir() && !target.isReplaceable()) {
            plugin.getMessages().sendRaw(player, "<red>Vị trí đặt đĩa thức ăn đang bị chắn!");
            return;
        }

        String bKey = blockKey(target);
        if (feastsByBlockKey.containsKey(bKey)
                || (plugin.getCookingStationManager() != null && plugin.getCookingStationManager().isStationBlock(target))
                || (plugin.getFishTrophyManager() != null && plugin.getFishTrophyManager().isTrophyBlock(target))) {
            plugin.getMessages().sendRaw(player, "<red>Vị trí này đã có vật trang trí hoặc trạm bếp!");
            return;
        }

        if (!target.getType().isAir()) {
            target.setType(Material.AIR, false);
        }

        CookingManager cm = plugin.getCookingManager();
        String normId = customId.toLowerCase(Locale.ROOT);
        String recipeId = cm != null ? cm.getFoodRecipeId(hand, normId) : "";
        String qualityId = cm != null ? cm.getFoodQualityId(hand) : "NORMAL";
        String buffId = cm != null ? cm.getFoodBuffId(hand, normId) : "";
        BlockFace facing = FishTrophyManager.cardinalFromPlayerYaw(player.getLocation().getYaw());

        String feastId = "fst_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        PlacedFeast feast = new PlacedFeast(
                feastId, target.getWorld().getName(),
                target.getX(), target.getY(), target.getZ(), facing,
                normId, recipeId, qualityId, buffId,
                DEFAULT_SERVINGS, DEFAULT_SERVINGS,
                player.getUniqueId(), player.getName(), System.currentTimeMillis()
        );

        if (!insertFeastSync(feast)) {
            plugin.getMessages().sendRaw(player, "<red>Không thể lưu đĩa thức ăn vào database!");
            return;
        }

        feastsById.put(feast.feastId, feast);
        feastsByBlockKey.put(bKey, feast);
        spawnDisplays(feast);

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) {
            player.getInventory().setItemInMainHand(null);
        }

        player.playSound(target.getLocation(), Sound.BLOCK_WOOD_PLACE, 0.9f, 1.2f);
        String fname = plugin.getOraxenHook().friendlyName(normId);
        plugin.getMessages().sendRaw(player,
                "<green>🍽 Đã đặt <gold>" + fname + "</gold> lên bàn! <gray>(Chuột phải để cùng nhau thưởng thức "
                        + DEFAULT_SERVINGS + " phần ăn)</gray>");
    }

    // =========================================================================
    // Eating a Serving & Breaking/Picking Up Feast
    // =========================================================================

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        PlacedFeast feast = interactionIndex.get(event.getRightClicked().getUniqueId());
        if (feast == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        lastEntityInteractMs.put(player.getUniqueId(), now);

        if (event instanceof PlayerInteractAtEntityEvent) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (now - cooldownMs.getOrDefault(player.getUniqueId(), 0L) < 250L) return;
        cooldownMs.put(player.getUniqueId(), now);

        consumeOneServing(player, feast);
    }

    private void consumeOneServing(Player player, PlacedFeast feast) {
        if (!feast.busy.compareAndSet(false, true)) return;
        try {
            synchronized (feast) {
                if (feast.servings <= 0) return;

                if (player.getFoodLevel() >= 20 && player.getSaturation() >= 18f) {
                    // Allow eating even when full so RPG buffs still apply cleanly!
                }

                int nextServings = feast.servings - 1;
                if (nextServings <= 0) {
                    if (!deleteFeastSync(feast.feastId)) return;
                    feast.servings = 0;
                    feastsById.remove(feast.feastId);
                    feastsByBlockKey.remove(blockKey(feast.worldName, feast.x, feast.y, feast.z));
                    despawnDisplays(feast);
                } else {
                    if (!updateServingsSync(feast.feastId, nextServings)) return;
                    feast.servings = nextServings;
                    refreshScaleAndText(feast);
                }

                if (plugin.getCookingManager() != null) {
                    plugin.getCookingManager().applyFeastServingBuff(player, feast.itemId, feast.buffId, feast.qualityId);
                }

                World w = Bukkit.getWorld(feast.worldName);
                if (w != null) {
                    Location fx = new Location(w, feast.x + 0.5, feast.y + 0.35, feast.z + 0.5);
                    w.playSound(fx, Sound.ENTITY_GENERIC_EAT, 0.9f, 1.05f);
                    w.spawnParticle(Particle.HAPPY_VILLAGER, fx, 8, 0.2, 0.15, 0.2, 0.02);
                }

                String fname = plugin.getOraxenHook().friendlyName(feast.itemId);
                if (nextServings <= 0) {
                    plugin.getMessages().sendRaw(player, "<gold>✨ Đã thưởng thức hết phần cuối của <yellow>" + fname + "</yellow>!</gold>");
                } else {
                    player.sendActionBar(plugin.getMessages().parse(
                            "<gold>🍽 Đã dùng 1 phần " + fname + " <gray>(Còn " + nextServings + "/" + feast.maxServings + " phần)</gray></gold>"));
                }
            }
        } finally {
            feast.busy.set(false);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onAttackEntity(EntityDamageByEntityEvent event) {
        PlacedFeast feast = interactionIndex.get(event.getEntity().getUniqueId());
        if (feast == null) return;

        event.setCancelled(true);
        if (!(event.getDamager() instanceof Player player)) return;

        if (!feast.busy.compareAndSet(false, true)) return;
        try {
            synchronized (feast) {
                boolean isAdmin = player.hasPermission("endlesstraveler.admin");
                if (!isAdmin && feast.ownerUuid != null && !feast.ownerUuid.equals(player.getUniqueId())) {
                    plugin.getMessages().sendRaw(player, "<red>Đĩa thức ăn do <yellow>" + feast.ownerName + "</yellow> bày lên — hãy chuột phải để thưởng thức!");
                    return;
                }

                ItemStack returnItem = null;
                if (feast.servings >= feast.maxServings) {
                    returnItem = reconstructDishItem(feast);
                }

                if (!deleteFeastSync(feast.feastId)) return;
                feastsById.remove(feast.feastId);
                feastsByBlockKey.remove(blockKey(feast.worldName, feast.x, feast.y, feast.z));
                despawnDisplays(feast);

                if (returnItem != null) {
                    InventoryUtil.giveOrDrop(plugin, player, returnItem);
                    plugin.getMessages().sendRaw(player, "<yellow>Đã thu hồi nguyên vẹn đĩa <gold>" + plugin.getOraxenHook().friendlyName(feast.itemId) + "</gold>.");
                } else {
                    plugin.getMessages().sendRaw(player, "<gray>Đã dọn dẹp đĩa thức ăn đang dùng dở.");
                }
                player.playSound(player.getLocation(), Sound.BLOCK_WOOD_BREAK, 0.8f, 1.2f);
            }
        } finally {
            feast.busy.set(false);
        }
    }

    private ItemStack reconstructDishItem(PlacedFeast f) {
        CookingManager cm = plugin.getCookingManager();
        if (cm != null) {
            CookingRecipe r = !f.recipeId.isEmpty() ? cm.getRecipe(f.recipeId) : cm.getRecipeByResult(f.itemId);
            QualityTierSpec q = cm.getQuality(f.qualityId);
            if (r != null && q != null) {
                ItemStack exact = cm.createCookedDishItem(r, q);
                if (exact != null) {
                    exact.setAmount(1);
                    return exact;
                }
            }
        }
        return plugin.getOraxenHook().createItem(f.itemId, 1);
    }

    // =========================================================================
    // World Protection & Chunk Display Lifecycle
    // =========================================================================

    private boolean isSupportingBlock(Block block) {
        if (block == null) return false;
        Block above = block.getRelative(BlockFace.UP);
        return isFeastBlock(above);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isFeastBlock(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSupportBreak(BlockBreakEvent event) {
        if (isSupportingBlock(event.getBlock())) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(), "<red>Hãy dọn đĩa thức ăn phía trên trước khi đập mặt bàn!");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(b -> isFeastBlock(b) || isSupportingBlock(b));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(b -> isFeastBlock(b) || isSupportingBlock(b));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        for (Block b : event.getBlocks()) {
            if (isFeastBlock(b) || isSupportingBlock(b)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        for (Block b : event.getBlocks()) {
            if (isFeastBlock(b) || isSupportingBlock(b)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        String w = chunk.getWorld().getName();
        int cx = chunk.getX(), cz = chunk.getZ();
        for (PlacedFeast f : feastsById.values()) {
            if (f.worldName.equals(w) && (f.x >> 4) == cx && (f.z >> 4) == cz) {
                spawnDisplays(f);
            }
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        String w = chunk.getWorld().getName();
        int cx = chunk.getX(), cz = chunk.getZ();
        for (PlacedFeast f : feastsById.values()) {
            if (f.worldName.equals(w) && (f.x >> 4) == cx && (f.z >> 4) == cz) {
                despawnDisplays(f);
            }
        }
    }

    private void spawnDisplays(PlacedFeast f) {
        World w = Bukkit.getWorld(f.worldName);
        if (w == null || !w.isChunkLoaded(f.x >> 4, f.z >> 4)) return;
        despawnDisplays(f);

        ItemStack visual = plugin.getOraxenHook().createItem(f.itemId, 1);
        float scale = scaleForServings(f.servings, f.maxServings);
        double yOff = displayYOffset(f.servings, f.maxServings);
        float yaw = FishTrophyManager.facingYawDegrees(f.facing);

        Location itemLoc = new Location(w, f.x + 0.5, f.y + yOff, f.z + 0.5, yaw, 0f);
        ItemDisplay itemDisp = w.spawn(itemLoc, ItemDisplay.class, d -> {
            d.setPersistent(false);
            if (visual != null) d.setItemStack(visual);
            d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            d.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            d.setViewRange(0.55f);
        });
        f.itemDisplayUuid = itemDisp.getUniqueId();

        Location hitLoc = new Location(w, f.x + 0.5, f.y, f.z + 0.5);
        Interaction hitbox = w.spawn(hitLoc, Interaction.class, hit -> {
            hit.setPersistent(false);
            hit.setResponsive(true);
            hit.setInteractionWidth(0.82f);
            hit.setInteractionHeight(0.45f);
        });
        f.interactionUuid = hitbox.getUniqueId();
        interactionIndex.put(f.interactionUuid, f);

        Location textLoc = new Location(w, f.x + 0.5, f.y + 0.88, f.z + 0.5);
        TextDisplay textDisp = w.spawn(textLoc, TextDisplay.class, td -> {
            td.setPersistent(false);
            td.setBillboard(Display.Billboard.CENTER);
            td.setBackgroundColor(Color.fromARGB(130, 16, 18, 28));
            td.setSeeThrough(false);
            td.setShadowed(true);
            td.setViewRange(0.22f);
            td.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.70f, 0.70f, 0.70f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });
        f.textDisplayUuid = textDisp.getUniqueId();
        refreshScaleAndText(f);
    }

    private void refreshScaleAndText(PlacedFeast f) {
        if (f.itemDisplayUuid != null) {
            Entity e = Bukkit.getEntity(f.itemDisplayUuid);
            if (e instanceof ItemDisplay idisp && idisp.isValid()) {
                float scale = scaleForServings(f.servings, f.maxServings);
                Location cur = idisp.getLocation();
                cur.setY(f.y + displayYOffset(f.servings, f.maxServings));
                idisp.teleport(cur);
                idisp.setTransformation(new Transformation(
                        new Vector3f(0f, 0f, 0f),
                        new AxisAngle4f(0f, 0f, 1f, 0f),
                        new Vector3f(scale, scale, scale),
                        new AxisAngle4f(0f, 0f, 1f, 0f)
                ));
            }
        }
        if (f.textDisplayUuid != null) {
            Entity e = Bukkit.getEntity(f.textDisplayUuid);
            if (e instanceof TextDisplay td && td.isValid()) {
                String fname = plugin.getOraxenHook().friendlyName(f.itemId);
                CookingManager cm = plugin.getCookingManager();
                QualityTierSpec qSpec = cm != null ? cm.getQuality(f.qualityId) : null;
                String qLabel = qSpec != null ? qSpec.displayName() : f.qualityId;
                td.text(plugin.getMessages().parse(
                        "<gold><bold>🍽 " + fname + "</bold></gold> <dark_gray>[</dark_gray>" + qLabel + "<dark_gray>]</dark_gray>"
                                + "\n<aqua>Còn: <yellow>" + f.servings + "/" + f.maxServings + " phần</yellow> <gray>· Chuột phải để ăn</gray></aqua>"
                ));
            }
        }
    }

    private void despawnDisplays(PlacedFeast f) {
        if (f.itemDisplayUuid != null) {
            Entity e = Bukkit.getEntity(f.itemDisplayUuid);
            if (e != null) e.remove();
            f.itemDisplayUuid = null;
        }
        if (f.textDisplayUuid != null) {
            Entity e = Bukkit.getEntity(f.textDisplayUuid);
            if (e != null) e.remove();
            f.textDisplayUuid = null;
        }
        if (f.interactionUuid != null) {
            interactionIndex.remove(f.interactionUuid);
            Entity e = Bukkit.getEntity(f.interactionUuid);
            if (e != null) e.remove();
            f.interactionUuid = null;
        }
    }

    // =========================================================================
    // SQLite Persistence
    // =========================================================================

    private void loadAllFromDb() {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM et_placed_feasts")) {
            while (rs.next()) {
                String id = rs.getString("feast_id");
                String world = rs.getString("world_name");
                int x = rs.getInt("block_x"), y = rs.getInt("block_y"), z = rs.getInt("block_z");
                BlockFace face = parseFacing(rs.getString("facing"));
                String itemId = rs.getString("item_id");
                String recipeId = rs.getString("recipe_id");
                String qualityId = rs.getString("quality_id");
                String buffId = rs.getString("buff_id");
                int serv = rs.getInt("servings");
                int maxServ = rs.getInt("max_servings");
                UUID owner = parseUuid(rs.getString("owner_uuid"));
                String ownerName = rs.getString("owner_name");
                long createdAt = rs.getLong("created_at");

                PlacedFeast pf = new PlacedFeast(id, world, x, y, z, face, itemId, recipeId, qualityId, buffId,
                        serv, maxServ, owner, ownerName, createdAt);
                feastsById.put(id, pf);
                feastsByBlockKey.put(blockKey(world, x, y, z), pf);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[FeastDisplay] Lỗi tải đĩa thức ăn: " + e.getMessage());
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (PlacedFeast f : feastsById.values()) {
                spawnDisplays(f);
            }
        }, 20L);
    }

    private synchronized boolean insertFeastSync(PlacedFeast f) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        String sql = "INSERT INTO et_placed_feasts (feast_id, world_name, block_x, block_y, block_z, facing, item_id, recipe_id, quality_id, buff_id, servings, max_servings, owner_uuid, owner_name, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.feastId);
            ps.setString(2, f.worldName);
            ps.setInt(3, f.x);
            ps.setInt(4, f.y);
            ps.setInt(5, f.z);
            ps.setString(6, f.facing.name());
            ps.setString(7, f.itemId);
            ps.setString(8, f.recipeId);
            ps.setString(9, f.qualityId);
            ps.setString(10, f.buffId);
            ps.setInt(11, f.servings);
            ps.setInt(12, f.maxServings);
            ps.setString(13, f.ownerUuid != null ? f.ownerUuid.toString() : "");
            ps.setString(14, f.ownerName);
            ps.setLong(15, f.createdAt);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            plugin.getLogger().warning("[FeastDisplay] Lỗi lưu đĩa thức ăn: " + e.getMessage());
            return false;
        }
    }

    private synchronized boolean updateServingsSync(String feastId, int servings) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement("UPDATE et_placed_feasts SET servings = ? WHERE feast_id = ?")) {
            ps.setInt(1, servings);
            ps.setString(2, feastId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private synchronized boolean deleteFeastSync(String feastId) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM et_placed_feasts WHERE feast_id = ?")) {
            ps.setString(1, feastId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static BlockFace parseFacing(String raw) {
        if (raw == null || raw.isBlank()) return BlockFace.NORTH;
        try {
            BlockFace f = BlockFace.valueOf(raw.trim().toUpperCase(Locale.ROOT));
            return FishTrophyManager.isHorizontalFace(f) ? f : BlockFace.NORTH;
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
        for (PlacedFeast f : feastsById.values()) {
            despawnDisplays(f);
        }
    }
}
