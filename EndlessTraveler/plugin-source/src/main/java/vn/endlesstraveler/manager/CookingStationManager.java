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
import org.bukkit.block.data.Lightable;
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
import org.bukkit.event.block.BlockPhysicsEvent;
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
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.CookingManager.*;
import vn.endlesstraveler.model.QuestType;
import vn.endlesstraveler.util.InventoryUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class CookingStationManager implements Listener {

    public static class PlacedStation {
        public final String id;
        public final String worldName;
        public final int x, y, z;
        public final StationType type;
        public final UUID ownerUuid;
        public boolean hasWater;
        public final List<CookingInput> ingredients = new ArrayList<>();
        public boolean cooking;
        public int elapsedSeconds;
        public int stirCount;
        public String activeRecipeId = "";
        public UUID activeChefUuid;
        public UUID itemDisplayUuid;
        public UUID textDisplayUuid;
        public UUID interactionUuid;

        public PlacedStation(String id, String worldName, int x, int y, int z, StationType type, UUID ownerUuid) {
            this.id = id;
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.type = type;
            this.ownerUuid = ownerUuid;
        }
    }

    private final EndlessTravelerPlugin plugin;
    private final Map<String, PlacedStation> stations = new ConcurrentHashMap<>();
    private final Map<UUID, PlacedStation> interactionIndex = new ConcurrentHashMap<>();
    private final Map<UUID, Long> interactCooldownMs = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastEntityActionMs = new ConcurrentHashMap<>();
    private BukkitTask cookTickTask;

    public CookingStationManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        loadAllFromDb();
        startCookTickTask();
    }

    public static String blockKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public static String blockKey(Block block) {
        return blockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    public boolean isStationBlock(Block block) {
        return block != null && stations.containsKey(blockKey(block));
    }

    public PlacedStation getStation(Block block) {
        return block == null ? null : stations.get(blockKey(block));
    }

    public PlacedStation getStationByInteraction(UUID entityUuid) {
        return entityUuid == null ? null : interactionIndex.get(entityUuid);
    }

    public boolean isStationInteraction(Entity entity) {
        return entity != null && interactionIndex.containsKey(entity.getUniqueId());
    }

    public static float stationDisplayScale(StationType type) {
        return 1.0f;
    }

    public static double stationDisplayYOffset(StationType type) {
        // ItemDisplay (FIXED) centers model cube [0..16] at y=8 (0.5 blocks),
        // so model y=0 renders at (entityY - 0.5 * scale). Adding 0.001 avoids bottom Z-fighting.
        return 0.5 * stationDisplayScale(type) + 0.001;
    }

    public static double stationTextYOffset(StationType type) {
        if (type == null) return 1.12;
        return switch (type) {
            case CUTTING_BOARD -> 0.58;
            case GRILL -> 0.78;
            case COOKING_POT -> 1.15;
        };
    }

    public static float stationHitboxWidth(StationType type) {
        if (type == null) return 0.85f;
        return switch (type) {
            case CUTTING_BOARD -> 0.90f;
            case GRILL -> 0.90f;
            case COOKING_POT -> 0.82f;
        };
    }

    public static float stationHitboxHeight(StationType type) {
        if (type == null) return 0.35f;
        return switch (type) {
            case CUTTING_BOARD -> 0.16f;
            case GRILL -> 0.30f;
            case COOKING_POT -> 0.72f;
        };
    }

    private static boolean isLegacyAnchorMaterial(Material mat) {
        return mat == Material.OAK_PRESSURE_PLATE || mat == Material.POLISHED_BLACKSTONE_PRESSURE_PLATE;
    }

    // =========================================================================
    // Heat Detection
    // =========================================================================

    public static HeatLevel detectHeatBelow(Block stationBlock) {
        if (stationBlock == null) return HeatLevel.NONE;
        Block below = stationBlock.getRelative(BlockFace.DOWN);
        Material mat = below.getType();
        if (mat == Material.MAGMA_BLOCK || mat == Material.LAVA || mat == Material.FIRE || mat == Material.SOUL_FIRE) {
            return HeatLevel.HIGH;
        }
        if (mat == Material.SOUL_CAMPFIRE) {
            return isLit(below) ? HeatLevel.HIGH : HeatLevel.NONE;
        }
        if (mat == Material.BLAST_FURNACE) {
            return isLit(below) ? HeatLevel.HIGH : HeatLevel.NONE;
        }
        if (mat == Material.CAMPFIRE || mat == Material.FURNACE || mat == Material.SMOKER) {
            return isLit(below) ? HeatLevel.MEDIUM : HeatLevel.NONE;
        }
        if (mat == Material.TORCH || mat == Material.WALL_TORCH || mat == Material.SOUL_TORCH
                || mat == Material.SOUL_WALL_TORCH || mat == Material.LANTERN || mat == Material.SOUL_LANTERN) {
            return HeatLevel.LOW;
        }
        if (mat.name().endsWith("CANDLE")) {
            return isLit(below) ? HeatLevel.LOW : HeatLevel.NONE;
        }
        return HeatLevel.NONE;
    }

    private static boolean isLit(Block block) {
        if (block.getBlockData() instanceof Lightable lightable) {
            return lightable.isLit();
        }
        return true;
    }

    // =========================================================================
    // Placement & Interaction Events
    // =========================================================================

    @EventHandler(priority = EventPriority.LOW)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        Entity target = event.getRightClicked();
        PlacedStation st = getStationByInteraction(target.getUniqueId());
        if (st == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        lastEntityActionMs.put(player.getUniqueId(), now);

        if (event instanceof PlayerInteractAtEntityEvent) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (now - interactCooldownMs.getOrDefault(player.getUniqueId(), 0L) < 180L) return;
        interactCooldownMs.put(player.getUniqueId(), now);

        World w = Bukkit.getWorld(st.worldName);
        if (w == null) return;
        Block block = w.getBlockAt(st.x, st.y, st.z);
        handleStationInteract(player, block, st, player.getInventory().getItemInMainHand());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteractionAttack(EntityDamageByEntityEvent event) {
        Entity target = event.getEntity();
        PlacedStation st = getStationByInteraction(target.getUniqueId());
        if (st == null) return;

        event.setCancelled(true);
        if (!(event.getDamager() instanceof Player player)) return;
        long now = System.currentTimeMillis();
        if (now - interactCooldownMs.getOrDefault(player.getUniqueId(), 0L) < 200L) return;
        interactCooldownMs.put(player.getUniqueId(), now);

        World w = Bukkit.getWorld(st.worldName);
        if (w == null) return;
        Block block = w.getBlockAt(st.x, st.y, st.z);
        Sound breakSound = st.type == StationType.CUTTING_BOARD ? Sound.BLOCK_WOOD_BREAK : Sound.BLOCK_METAL_BREAK;
        w.playSound(block.getLocation(), breakSound, 0.85f, 1.0f);
        removeStationAndDrop(block, st, player);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL) {
            Block b = event.getClickedBlock();
            if (b != null && isStationBlock(b)) {
                event.setCancelled(true);
            }
            return;
        }
        Player player = event.getPlayer();
        if (System.currentTimeMillis() - lastEntityActionMs.getOrDefault(player.getUniqueId(), 0L) <= 120L) {
            event.setCancelled(true);
            return;
        }
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        // 1. Check if clicking an existing cooking station
        PlacedStation station = getStation(clicked);
        if (station != null) {
            event.setCancelled(true);
            long now = System.currentTimeMillis();
            if (now - interactCooldownMs.getOrDefault(player.getUniqueId(), 0L) < 180L) return;
            interactCooldownMs.put(player.getUniqueId(), now);
            handleStationInteract(player, clicked, station, event.getItem());
            return;
        }

        // 2. Check if placing a new cooking station item
        ItemStack hand = event.getItem();
        if (hand == null || hand.getType() == Material.AIR) return;
        String customId = plugin.getOraxenHook().getCustomItemId(hand);
        if (customId == null) return;
        StationType placeType = plugin.getCookingManager().getStationTypeForItem(customId);
        if (placeType == null) return;

        event.setCancelled(true);
        Block target = clicked.getRelative(event.getBlockFace());
        if (!target.getType().isAir() && !target.isReplaceable()) {
            plugin.getMessages().sendRaw(player, "<red>Không thể đặt trạm nấu vào vị trí bị chắn!");
            return;
        }
        String key = blockKey(target);
        if (stations.containsKey(key)) return;

        if (!target.getType().isAir()) {
            target.setType(Material.AIR, false);
        }

        PlacedStation created = new PlacedStation(key, target.getWorld().getName(),
                target.getX(), target.getY(), target.getZ(), placeType, player.getUniqueId());
        stations.put(key, created);
        saveStationAsync(created);
        spawnDisplays(created);

        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) {
            player.getInventory().setItemInMainHand(null);
        }

        Sound placeSound = placeType == StationType.CUTTING_BOARD ? Sound.BLOCK_WOOD_PLACE : Sound.BLOCK_METAL_PLACE;
        player.playSound(target.getLocation(), placeSound, 0.9f, 1.1f);
        HeatLevel heat = detectHeatBelow(target);
        if (placeType == StationType.CUTTING_BOARD) {
            plugin.getMessages().sendRaw(player,
                    "<green>✔ Đã đặt <gold>Thớt Sơ Chế</gold>! <gray>(Chuột phải đặt nguyên liệu → dùng Dao Bếp để sơ chế)</gray>");
        } else {
            plugin.getMessages().sendRaw(player,
                    "<green>✔ Đã đặt <gold>" + placeType.displayName() + "</gold>! Nguồn nhiệt bên dưới: " + heat.displayName()
                            + (heat == HeatLevel.NONE ? " <gray>(Hãy đặt trên Đuốc, Lửa Trại hoặc Khối Magma!)</gray>" : ""));
        }
    }

    private void handleStationInteract(Player player, Block block, PlacedStation st, ItemStack hand) {
        CookingManager cm = plugin.getCookingManager();
        boolean emptyHand = (hand == null || hand.getType() == Material.AIR);
        String handId = emptyHand ? null : plugin.getOraxenHook().getItemId(hand);

        // Shift + Empty hand: pop last ingredient or pick up empty station
        if (player.isSneaking() && emptyHand) {
            if (st.cooking) {
                plugin.getMessages().sendRaw(player, "<yellow>Trạm đang nấu! Hãy thu món hoặc phá trạm nếu muốn hủy.");
                return;
            }
            if (!st.ingredients.isEmpty()) {
                CookingInput removed = st.ingredients.remove(st.ingredients.size() - 1);
                ItemStack back = plugin.getOraxenHook().createItem(removed.itemId(), 1);
                if (back != null) {
                    if (Math.abs(removed.qualityScoreBonus()) > 0.01) {
                        cm.tagPreppedIngredientQuality(back, removed.qualityScoreBonus());
                    }
                    InventoryUtil.giveOrDrop(plugin, player, back);
                }
                player.playSound(block.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.7f, 1.2f);
                updateTextDisplay(st);
                saveStationAsync(st);
                return;
            }
            // Empty idle station -> pick up cleanly
            pickupStation(player, block, st);
            return;
        }

        // Branch by station type
        switch (st.type) {
            case CUTTING_BOARD -> handleCuttingBoardInteract(player, block, st, hand, handId);
            case COOKING_POT -> handleCookingPotInteract(player, block, st, hand, handId);
            case GRILL -> handleGrillInteract(player, block, st, hand, handId);
        }
    }

    private void handleCuttingBoardInteract(Player player, Block block, PlacedStation st, ItemStack hand, String handId) {
        CookingManager cm = plugin.getCookingManager();
        if (hand != null && cm.isKnife(handId)) {
            if (st.ingredients.isEmpty()) {
                plugin.getMessages().sendRaw(player, "<yellow>Hãy đặt nguyên liệu lên Thớt trước khi dùng Dao Bếp! <gray>(Xem /et cook)</gray>");
                return;
            }
            CookingRecipe recipe = cm.matchRecipe(StationType.CUTTING_BOARD, st.ingredients);
            if (recipe == null) {
                plugin.getMessages().sendRaw(player, "<red>Nguyên liệu trên Thớt không khớp công thức sơ chế nào! <gray>(Shift+Chuột phải tay không để lấy lại)</gray>");
                player.playSound(block.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return;
            }
            double avgQuality = 0.0;
            for (CookingInput in : st.ingredients) avgQuality += in.qualityScoreBonus();
            avgQuality /= st.ingredients.size();

            st.ingredients.clear();
            ItemStack output = plugin.getOraxenHook().createItem(recipe.resultItemId(), recipe.resultAmount());
            if (output != null) {
                if (Math.abs(avgQuality) > 0.01) {
                    cm.tagPreppedIngredientQuality(output, avgQuality);
                }
                InventoryUtil.giveOrDrop(plugin, player, output);
            }
            QualityTierSpec norm = cm.getQuality("NORMAL");
            int xp = cm.awardCookingXp(player, recipe, norm != null ? norm : cm.resolveQualityTier(55.0));
            int coins = CookingManager.computeCookCoinReward("NORMAL", true);
            if (coins > 0) {
                plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName()).addCoins(coins);
            }

            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_WOOD_HIT, 0.9f, 1.4f);
            block.getWorld().spawnParticle(Particle.CRIT, block.getLocation().add(0.5, 0.35, 0.5), 10, 0.2, 0.1, 0.2, 0.05);
            plugin.getMessages().sendRaw(player, "<green>🔪 Đã sơ chế thành công <yellow>" + recipe.resultAmount() + "x "
                    + recipe.displayName() + "</yellow> <aqua>(+" + xp + " Cooking XP · <gold>+" + coins + " Xu</gold>)</aqua>!");
            updateTextDisplay(st);
            saveStationAsync(st);
            return;
        }

        if (hand == null || hand.getType() == Material.AIR) {
            plugin.getMessages().sendRaw(player, "<aqua>🪵 Thớt Sơ Chế: <gray>Chuột phải bằng nguyên liệu để đặt lên, dùng <yellow>Dao Bếp</yellow> để cắt, hoặc <yellow>Shift+Chuột phải</yellow> để lấy lại.");
            return;
        }
        addIngredientToStation(player, block, st, hand, handId, 4);
    }

    private void handleCookingPotInteract(Player player, Block block, PlacedStation st, ItemStack hand, String handId) {
        CookingManager cm = plugin.getCookingManager();

        // 1. Add water while idle
        if (!st.cooking && hand != null && isWaterContainer(hand)) {
            if (st.hasWater) {
                plugin.getMessages().sendRaw(player, "<aqua>Nồi đã có đầy nước sẵn rồi!");
                return;
            }
            st.hasWater = true;
            consumeWaterContainer(player, hand);
            block.getWorld().playSound(block.getLocation(), Sound.ITEM_BUCKET_EMPTY, 0.9f, 1.15f);
            block.getWorld().spawnParticle(Particle.SPLASH, block.getLocation().add(0.5, 0.55, 0.5), 14, 0.2, 0.15, 0.2, 0.05);
            plugin.getMessages().sendRaw(player, "<aqua>💧 Đã đổ nước vào Nồi Nấu!");
            updateTextDisplay(st);
            saveStationAsync(st);
            return;
        }

        // 2. While actively cooking: stir with Ladle OR harvest with Bowl
        if (st.cooking) {
            if (hand != null && cm.isLadle(handId)) {
                st.stirCount++;
                block.getWorld().playSound(block.getLocation(), Sound.ENTITY_GENERIC_SPLASH, 0.7f, 1.35f);
                block.getWorld().spawnParticle(Particle.BUBBLE_POP, block.getLocation().add(0.5, 0.65, 0.5), 10, 0.2, 0.15, 0.2, 0.02);
                CookingRecipe active = cm.getRecipe(st.activeRecipeId);
                String targetStr = active != null ? (" (" + st.stirCount + "/" + active.stirCount() + ")") : "";
                player.sendActionBar(plugin.getMessages().parse("<aqua>🥄 Đã khuấy Nồi Nấu" + targetStr + "!</aqua>"));
                updateTextDisplay(st);
                saveStationAsync(st);
                return;
            }
            if (hand != null && hand.getType() == Material.BOWL) {
                hand.setAmount(hand.getAmount() - 1);
                if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);
                finishCookingStation(player, block, st);
                return;
            }
            plugin.getMessages().sendRaw(player, "<yellow>🍲 Nồi đang đun (" + st.elapsedSeconds + "s)! Dùng <aqua>Muôi Bếp</aqua> để khuấy, hoặc cầm <gold>Bát Gỗ (BOWL)</gold> chuột phải để múc món!");
            return;
        }

        // 3. Idle + Empty hand or Ladle -> Start cooking!
        if (hand == null || hand.getType() == Material.AIR || cm.isLadle(handId)) {
            startCookingStation(player, block, st);
            return;
        }

        // 4. Otherwise add ingredient
        addIngredientToStation(player, block, st, hand, handId, 5);
    }

    private void handleGrillInteract(Player player, Block block, PlacedStation st, ItemStack hand, String handId) {
        CookingManager cm = plugin.getCookingManager();

        if (st.cooking) {
            if (hand != null && cm.isLadle(handId)) {
                st.stirCount++;
                block.getWorld().playSound(block.getLocation(), Sound.BLOCK_CAMPFIRE_CRACKLE, 0.9f, 1.4f);
                block.getWorld().spawnParticle(Particle.FLAME, block.getLocation().add(0.5, 0.45, 0.5), 8, 0.2, 0.1, 0.2, 0.02);
                CookingRecipe active = cm.getRecipe(st.activeRecipeId);
                String targetStr = active != null ? (" (" + st.stirCount + "/" + active.stirCount() + ")") : "";
                player.sendActionBar(plugin.getMessages().parse("<gold>🔄 Đã lật món trên Vỉ Nướng" + targetStr + "!</gold>"));
                updateTextDisplay(st);
                saveStationAsync(st);
                return;
            }
            if (hand == null || hand.getType() == Material.AIR) {
                finishCookingStation(player, block, st);
                return;
            }
            plugin.getMessages().sendRaw(player, "<yellow>🔥 Vỉ đang nướng (" + st.elapsedSeconds + "s)! Dùng <aqua>Muôi Bếp</aqua> để lật, hoặc <gold>tay không chuột phải</gold> để lấy món!");
            return;
        }

        if (hand == null || hand.getType() == Material.AIR || cm.isLadle(handId)) {
            startCookingStation(player, block, st);
            return;
        }

        addIngredientToStation(player, block, st, hand, handId, 4);
    }

    private void addIngredientToStation(Player player, Block block, PlacedStation st, ItemStack hand, String handId, int maxSlots) {
        CookingManager cm = plugin.getCookingManager();
        if (cm.getStationTypeForItem(handId) != null || cm.isKnife(handId) || cm.isLadle(handId)) {
            return;
        }
        if (st.ingredients.size() >= maxSlots) {
            plugin.getMessages().sendRaw(player, "<red>Trạm đã đầy nguyên liệu (" + maxSlots + "/" + maxSlots + ")! Hãy bắt đầu chế biến hoặc Shift+Chuột phải để lấy bớt.");
            return;
        }
        double qualBonus = cm.extractIngredientQualityBonus(hand);
        boolean spoiled = cm.isSpoiledItem(handId);

        // Consume 1 atomically before adding to station state
        hand.setAmount(hand.getAmount() - 1);
        if (hand.getAmount() <= 0) {
            player.getInventory().setItemInMainHand(null);
        }

        st.ingredients.add(new CookingInput(handId, qualBonus, spoiled));
        block.getWorld().playSound(block.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.7f, 1.15f);
        block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.55, 0.5), 4, 0.15, 0.1, 0.15, 0.01);
        plugin.getMessages().sendRaw(player, "<green>+ Đã thả <yellow>" + plugin.getOraxenHook().friendlyName(handId)
                + "</yellow> vào " + st.type.displayName() + " <gray>(" + st.ingredients.size() + "/" + maxSlots + ")</gray>");
        updateTextDisplay(st);
        saveStationAsync(st);
    }

    private void startCookingStation(Player player, Block block, PlacedStation st) {
        CookingManager cm = plugin.getCookingManager();
        if (st.ingredients.isEmpty()) {
            plugin.getMessages().sendRaw(player, "<yellow>Hãy cho nguyên liệu vào " + st.type.displayName() + " trước! <gray>(Xem công thức tại /et cook)</gray>");
            return;
        }
        HeatLevel heat = detectHeatBelow(block);
        if (heat == HeatLevel.NONE) {
            plugin.getMessages().sendRaw(player, "<red>🔥 Không có nguồn nhiệt bên dưới " + st.type.displayName()
                    + "! Hãy đặt trên <yellow>Đuốc/Đèn Lồng</yellow> (Nhỏ), <gold>Lửa Trại</gold> (Vừa) hoặc <red>Lửa Linh Hồn/Magma</red> (Cao).");
            player.playSound(block.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }
        CookingRecipe matched = cm.matchRecipe(st.type, st.ingredients);
        if (matched == null) {
            plugin.getMessages().sendRaw(player, "<red>Tổ hợp nguyên liệu không khớp công thức " + st.type.displayName()
                    + " nào! <gray>(Nguyên liệu không bị mất — Shift+Chuột phải tay không để lấy lại)</gray>");
            player.playSound(block.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }
        if (cm.isHiddenRecipe(matched.id()) && !cm.isRecipeUnlockedForPlayer(player.getUniqueId(), matched)) {
            plugin.getMessages().sendRaw(player,
                    "<light_purple>🔒 Bạn chưa khám phá công thức bí mật này! <gray>(Đạt cấp Đầu Bếp và câu đúng loài cá mục tiêu để khai mở trong /et cook)</gray>");
            player.playSound(block.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 0.9f);
            return;
        }
        if (matched.needsWater() && !st.hasWater) {
            plugin.getMessages().sendRaw(player, "<aqua>💧 Món " + matched.displayName()
                    + " <aqua>cần có nước! Hãy chuột phải Nồi bằng Xô Nước hoặc Chai Nước trước.");
            player.playSound(block.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }

        st.cooking = true;
        st.elapsedSeconds = 0;
        st.stirCount = 0;
        st.activeRecipeId = matched.id();
        st.activeChefUuid = player.getUniqueId();

        block.getWorld().playSound(block.getLocation(), Sound.ITEM_FLINTANDSTEEL_USE, 0.9f, 1.1f);
        block.getWorld().spawnParticle(Particle.FLAME, block.getLocation().add(0.5, 0.35, 0.5), 12, 0.25, 0.1, 0.25, 0.02);
        String heatWarn = heat != matched.heat()
                ? " <red>(Cảnh báo: món hợp " + matched.heat().displayName() + ", hiện đang là " + heat.displayName() + ")</red>"
                : " <green>(Nhiệt chuẩn: " + heat.displayName() + ")</green>";
        plugin.getMessages().sendRaw(player,
                "<gold>🍲 Bắt đầu chế biến " + matched.displayName() + "<gold>!" + heatWarn
                        + " <gray>Canh " + matched.minTime() + "–" + matched.maxTime() + "s · "
                        + (st.type == StationType.COOKING_POT ? "Khuấy " : "Lật ") + matched.stirCount() + " lần bằng Muôi Bếp.</gray>");
        updateTextDisplay(st);
        saveStationAsync(st);
    }

    private void finishCookingStation(Player player, Block block, PlacedStation st) {
        CookingManager cm = plugin.getCookingManager();
        CookingRecipe recipe = cm.getRecipe(st.activeRecipeId);
        HeatLevel heat = detectHeatBelow(block);
        List<CookingInput> snapshotInputs = new ArrayList<>(st.ingredients);
        int elapsed = st.elapsedSeconds;
        int stirs = st.stirCount;

        // Reset station state atomically before awarding output
        st.cooking = false;
        st.elapsedSeconds = 0;
        st.stirCount = 0;
        st.activeRecipeId = "";
        st.activeChefUuid = null;
        st.hasWater = false;
        st.ingredients.clear();
        updateTextDisplay(st);
        saveStationAsync(st);

        if (recipe == null) {
            plugin.getMessages().sendRaw(player, "<gray>Món ăn không xác định đã bị bỏ đi.");
            return;
        }

        PlayerCookingStats stats = cm.getStats(player.getUniqueId());
        boolean hasChefHat = plugin.getCrownManager() != null && plugin.getCrownManager().hasChefHat(player);
        QualityEvaluation eval = cm.evaluateQuality(recipe, snapshotInputs, heat, elapsed, stirs,
                stats.cookingLevel, hasChefHat, ThreadLocalRandom.current());

        ItemStack dish = cm.createCookedDishItem(recipe, eval.tier());
        if (dish != null) {
            InventoryUtil.giveOrDrop(plugin, player, dish);
        }

        int xp = cm.awardCookingXp(player, recipe, eval.tier());
        int coins = CookingManager.computeCookCoinReward(eval.tier().id(), false);
        if (coins > 0) {
            plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName()).addCoins(coins);
        }
        plugin.getQuestManager().handleProgress(player, QuestType.COOK_DISH, recipe.resultItemId(), 1);

        if ("BURNT".equals(eval.tier().id())) {
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 0.9f, 0.8f);
            block.getWorld().spawnParticle(Particle.LARGE_SMOKE, block.getLocation().add(0.5, 0.6, 0.5), 14, 0.25, 0.2, 0.25, 0.02);
        } else if ("LEGENDARY".equals(eval.tier().id()) || "EXCELLENT".equals(eval.tier().id())) {
            block.getWorld().playSound(block.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.85f, 1.3f);
            block.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, block.getLocation().add(0.5, 0.7, 0.5), 16, 0.3, 0.3, 0.3, 0.05);
        } else {
            block.getWorld().playSound(block.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.25f);
            block.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.65, 0.5), 10, 0.25, 0.2, 0.25, 0.02);
        }

        String coinTag = coins > 0 ? " · <gold>+" + coins + " Xu</gold>" : "";
        String feedback = String.format(Locale.US,
                "<green>🍲 Hoàn thành %s <dark_gray>[</dark_gray>%s<dark_gray>]</dark_gray> <gray>(Điểm: %.0f · +%d Cooking XP%s)</gray>",
                recipe.displayName(), eval.tier().displayName(), eval.score(), xp, coinTag);
        plugin.getMessages().sendRaw(player, feedback);
        if (!eval.heatExact() || !eval.timeInWindow() || !eval.orderExact() || !eval.actionsExact()) {
            List<String> tips = new ArrayList<>();
            if (!eval.heatExact()) tips.add("Sai mức lửa");
            if (!eval.timeInWindow()) tips.add(elapsed < recipe.minTime() ? "Lấy sớm (chưa chín)" : "Quá giờ (cháy)");
            if (!eval.orderExact()) tips.add("Sai thứ tự nguyên liệu");
            if (!eval.actionsExact()) tips.add("Chưa đủ số lần khuấy/lật");
            plugin.getMessages().sendRaw(player, "<gray>  ↳ Ghi chú bếp: <yellow>" + String.join(" · ", tips) + "</yellow>");
        }
    }

    // =========================================================================
    // Active Cooking Timer (Ticks ONLY for stations currently cooking)
    // =========================================================================

    private void startCookTickTask() {
        this.cookTickTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (PlacedStation st : stations.values()) {
                if (!st.cooking) continue;
                World w = Bukkit.getWorld(st.worldName);
                if (w == null || !w.isChunkLoaded(st.x >> 4, st.z >> 4)) continue;

                Block block = w.getBlockAt(st.x, st.y, st.z);
                HeatLevel heat = detectHeatBelow(block);
                if (heat == HeatLevel.NONE) {
                    // Pauses timer if heat extinguished
                    updateTextDisplay(st);
                    continue;
                }

                st.elapsedSeconds++;
                CookingRecipe recipe = plugin.getCookingManager().getRecipe(st.activeRecipeId);
                Location fx = block.getLocation().add(0.5, 0.65, 0.5);

                if (recipe != null && st.elapsedSeconds > recipe.maxTime()) {
                    w.spawnParticle(Particle.LARGE_SMOKE, fx, 4, 0.15, 0.2, 0.15, 0.02);
                    if (st.elapsedSeconds % 3 == 0) {
                        w.playSound(fx, Sound.BLOCK_FIRE_EXTINGUISH, 0.45f, 0.9f);
                    }
                } else {
                    if (st.type == StationType.COOKING_POT) {
                        w.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, fx, 2, 0.12, 0.15, 0.12, 0.01);
                        if (st.elapsedSeconds % 2 == 0) {
                            w.spawnParticle(Particle.BUBBLE_POP, fx, 3, 0.18, 0.05, 0.18, 0.01);
                        }
                    } else {
                        w.spawnParticle(Particle.SMOKE, fx, 3, 0.18, 0.08, 0.18, 0.01);
                        if (st.elapsedSeconds % 2 == 0) {
                            w.playSound(fx, Sound.BLOCK_CAMPFIRE_CRACKLE, 0.4f, 1.3f);
                        }
                    }
                }

                // Notify chef at halfway stir/flip cue and ideal completion cue
                if (recipe != null && st.activeChefUuid != null) {
                    Player chef = Bukkit.getPlayer(st.activeChefUuid);
                    if (chef != null && chef.isOnline() && chef.getWorld().equals(w)
                            && chef.getLocation().distanceSquared(fx) <= 256.0) {
                        int mid = Math.max(5, recipe.idealTime() / 2);
                        if (recipe.stirCount() > 0 && st.elapsedSeconds == mid && st.stirCount < recipe.stirCount()) {
                            chef.playSound(chef.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.7f, 1.4f);
                            chef.sendActionBar(plugin.getMessages().parse(
                                    "<gold>🥄 Đến lúc " + (st.type == StationType.COOKING_POT ? "KHUẤY NỒI" : "LẬT MÓN")
                                            + " bằng Muôi Bếp!</gold>"));
                        } else if (st.elapsedSeconds == recipe.idealTime()) {
                            chef.playSound(chef.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8f, 1.5f);
                            chef.sendActionBar(plugin.getMessages().parse(
                                    "<green><bold>✦ MÓN ĐÃ CHÍN TỚI! Thu món ngay để đạt phẩm chất cao nhất!</bold></green>"));
                        }
                    }
                }
                updateTextDisplay(st);
            }
        }, 20L, 20L);
    }

    // =========================================================================
    // Protection & Break Handling (Zero Item Loss / Zero Dupe)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isStationBlock(event.getBlock())) {
            event.setCancelled(true);
            plugin.getMessages().sendRaw(event.getPlayer(),
                    "<red>Vị trí này đang có trạm nấu ăn! <gray>(Đập trạm hoặc Shift+Chuột phải tay không để thu hồi)</gray>");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        PlacedStation st = getStation(block);
        if (st == null) return;
        event.setDropItems(false);
        removeStationAndDrop(block, st, event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPhysics(BlockPhysicsEvent event) {
        if (isStationBlock(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(this::isStationBlock);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(this::isStationBlock);
    }

    private void pickupStation(Player player, Block block, PlacedStation st) {
        block.setType(Material.AIR, false);
        removeStationRecords(st);
        String itemId = plugin.getCookingManager().getStationItemId(st.type);
        ItemStack stack = plugin.getOraxenHook().createItem(itemId, 1);
        if (stack != null) InventoryUtil.giveOrDrop(plugin, player, stack);
        player.playSound(block.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8f, 1.1f);
        plugin.getMessages().sendRaw(player, "<yellow>Đã thu hồi <gold>" + st.type.displayName() + "</gold> vào túi đồ.");
    }

    private void removeStationAndDrop(Block block, PlacedStation st, Player breaker) {
        Location dropLoc = block.getLocation().add(0.5, 0.4, 0.5);
        List<CookingInput> toReturn = st.cooking ? List.of() : new ArrayList<>(st.ingredients);
        removeStationRecords(st);

        String itemId = plugin.getCookingManager().getStationItemId(st.type);
        ItemStack stItem = plugin.getOraxenHook().createItem(itemId, 1);
        if (stItem != null) {
            block.getWorld().dropItemNaturally(dropLoc, stItem);
        }
        for (CookingInput in : toReturn) {
            ItemStack ing = plugin.getOraxenHook().createItem(in.itemId(), 1);
            if (ing != null) {
                if (Math.abs(in.qualityScoreBonus()) > 0.01) {
                    plugin.getCookingManager().tagPreppedIngredientQuality(ing, in.qualityScoreBonus());
                }
                block.getWorld().dropItemNaturally(dropLoc, ing);
            }
        }
        if (breaker != null) {
            plugin.getMessages().sendRaw(breaker, "<yellow>Đã tháo <gold>" + st.type.displayName() + "</gold>"
                    + (!toReturn.isEmpty() ? " và hoàn trả " + toReturn.size() + " nguyên liệu." : "."));
        }
    }

    private void removeStationRecords(PlacedStation st) {
        stations.remove(st.id);
        despawnDisplays(st);
        deleteStationAsync(st.id);
    }

    // =========================================================================
    // Display Entities (Paper 26.3 Native ItemDisplay + TextDisplay)
    // =========================================================================

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        String wName = chunk.getWorld().getName();
        int cx = chunk.getX(), cz = chunk.getZ();
        for (PlacedStation st : stations.values()) {
            if (st.worldName.equals(wName) && (st.x >> 4) == cx && (st.z >> 4) == cz) {
                spawnDisplays(st);
            }
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        String wName = chunk.getWorld().getName();
        int cx = chunk.getX(), cz = chunk.getZ();
        for (PlacedStation st : stations.values()) {
            if (st.worldName.equals(wName) && (st.x >> 4) == cx && (st.z >> 4) == cz) {
                despawnDisplays(st);
            }
        }
    }

    private void spawnDisplays(PlacedStation st) {
        World w = Bukkit.getWorld(st.worldName);
        if (w == null || !w.isChunkLoaded(st.x >> 4, st.z >> 4)) return;
        despawnDisplays(st);

        // Auto-migrate legacy stations that previously placed visible pressure plates
        Block anchorBlock = w.getBlockAt(st.x, st.y, st.z);
        if (isLegacyAnchorMaterial(anchorBlock.getType())) {
            anchorBlock.setType(Material.AIR, false);
        }

        String itemId = plugin.getCookingManager().getStationItemId(st.type);
        ItemStack visualItem = plugin.getOraxenHook().createItem(itemId, 1);

        float scale = stationDisplayScale(st.type);
        double yOff = stationDisplayYOffset(st.type);
        Location itemLoc = new Location(w, st.x + 0.5, st.y + yOff, st.z + 0.5);
        ItemDisplay itemDisp = w.spawn(itemLoc, ItemDisplay.class, d -> {
            d.setPersistent(false);
            if (visualItem != null) d.setItemStack(visualItem);
            d.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            d.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            d.setViewRange(0.65f);
        });
        st.itemDisplayUuid = itemDisp.getUniqueId();

        // Invisible Interaction hitbox so player clicks the 3D station directly with zero vanilla block underneath
        Location hitLoc = new Location(w, st.x + 0.5, st.y, st.z + 0.5);
        Interaction hitbox = w.spawn(hitLoc, Interaction.class, hit -> {
            hit.setPersistent(false);
            hit.setResponsive(true);
            hit.setInteractionWidth(stationHitboxWidth(st.type));
            hit.setInteractionHeight(stationHitboxHeight(st.type));
        });
        st.interactionUuid = hitbox.getUniqueId();
        interactionIndex.put(st.interactionUuid, st);

        Location textLoc = new Location(w, st.x + 0.5, st.y + stationTextYOffset(st.type), st.z + 0.5);
        TextDisplay textDisp = w.spawn(textLoc, TextDisplay.class, td -> {
            td.setPersistent(false);
            td.setBillboard(Display.Billboard.CENTER);
            td.setBackgroundColor(Color.fromARGB(135, 16, 18, 28));
            td.setSeeThrough(false);
            td.setShadowed(true);
            td.setViewRange(0.25f);
            td.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.75f, 0.75f, 0.75f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });
        st.textDisplayUuid = textDisp.getUniqueId();
        updateTextDisplay(st);
    }

    private void updateTextDisplay(PlacedStation st) {
        if (st.textDisplayUuid == null) return;
        var entity = Bukkit.getEntity(st.textDisplayUuid);
        if (!(entity instanceof TextDisplay td) || !td.isValid()) return;
        World w = Bukkit.getWorld(st.worldName);
        if (w == null) return;
        Block b = w.getBlockAt(st.x, st.y, st.z);
        HeatLevel heat = detectHeatBelow(b);

        StringBuilder sb = new StringBuilder();
        sb.append("<gold><bold>").append(st.type.displayName()).append("</bold></gold>");

        if (st.type == StationType.CUTTING_BOARD) {
            if (st.ingredients.isEmpty()) {
                sb.append("\n<gray>Trống · Chuột phải đặt nguyên liệu</gray>");
            } else {
                sb.append("\n<aqua>Nguyên liệu (").append(st.ingredients.size()).append("): </aqua><white>")
                        .append(summarizeIngredients(st.ingredients)).append("</white>");
                sb.append("\n<yellow>Dùng Dao Bếp chuột phải để cắt</yellow>");
            }
        } else if (st.cooking) {
            CookingRecipe r = plugin.getCookingManager().getRecipe(st.activeRecipeId);
            String rName = r != null ? r.displayName() : "Món Ăn";
            sb.append("\n").append(rName);
            if (heat == HeatLevel.NONE) {
                sb.append("\n<red>❄ TẮT LỬA — Đang tạm dừng!</red>");
            } else if (r != null) {
                String timeColor = st.elapsedSeconds < r.minTime() ? "<yellow>"
                        : (st.elapsedSeconds <= r.maxTime() ? "<green>" : "<red>");
                sb.append("\n").append(timeColor).append("⏱ ").append(st.elapsedSeconds)
                        .append("s / ").append(r.idealTime()).append("s</").append(timeColor.substring(1))
                        .append(" <dark_gray>·</dark_gray> ").append(heat.displayName());
                if (st.stirCount < r.stirCount()) {
                    sb.append("\n<aqua>🥄 ")
                            .append(st.type == StationType.COOKING_POT ? "Khuấy" : "Lật")
                            .append(": ").append(st.stirCount).append("/").append(r.stirCount()).append("</aqua>");
                } else if (st.elapsedSeconds >= r.minTime() && st.elapsedSeconds <= r.maxTime()) {
                    sb.append("\n<green><bold>✔ CHÍN TỚI! ")
                            .append(st.type == StationType.COOKING_POT ? "Dùng Bát múc ngay!" : "Tay không lấy món!")
                            .append("</bold></green>");
                } else if (st.elapsedSeconds > r.maxTime()) {
                    sb.append("\n<red><bold>⚠ SẮP CHÁY KHÉT!</bold></red>");
                }
            }
        } else {
            sb.append("\n").append(heat.displayName());
            if (st.type == StationType.COOKING_POT) {
                sb.append(" <dark_gray>·</dark_gray> ").append(st.hasWater ? "<aqua>💧 Có nước</aqua>" : "<gray>Chưa có nước</gray>");
            }
            if (st.ingredients.isEmpty()) {
                sb.append("\n<gray>Thả nguyên liệu theo thứ tự (/et cook)</gray>");
            } else {
                sb.append("\n<white>").append(summarizeIngredients(st.ingredients)).append("</white>");
                sb.append("\n<yellow>Tay không chuột phải để ĐUN!</yellow>");
            }
        }

        td.text(plugin.getMessages().parse(sb.toString()));
    }

    private String summarizeIngredients(List<CookingInput> inputs) {
        List<String> names = new ArrayList<>();
        for (CookingInput in : inputs) {
            names.add(plugin.getOraxenHook().friendlyName(in.itemId()));
        }
        return String.join(", ", names);
    }

    private void despawnDisplays(PlacedStation st) {
        if (st.itemDisplayUuid != null) {
            var e = Bukkit.getEntity(st.itemDisplayUuid);
            if (e != null) e.remove();
            st.itemDisplayUuid = null;
        }
        if (st.textDisplayUuid != null) {
            var e = Bukkit.getEntity(st.textDisplayUuid);
            if (e != null) e.remove();
            st.textDisplayUuid = null;
        }
        if (st.interactionUuid != null) {
            interactionIndex.remove(st.interactionUuid);
            var e = Bukkit.getEntity(st.interactionUuid);
            if (e != null) e.remove();
            st.interactionUuid = null;
        }
    }

    // =========================================================================
    // Water Container Helpers
    // =========================================================================

    private static boolean isWaterContainer(ItemStack hand) {
        if (hand.getType() == Material.WATER_BUCKET) return true;
        if (hand.getType() == Material.POTION && hand.getItemMeta() instanceof PotionMeta pm) {
            return pm.getBasePotionType() == PotionType.WATER;
        }
        return false;
    }

    private void consumeWaterContainer(Player player, ItemStack hand) {
        if (hand.getType() == Material.WATER_BUCKET) {
            hand.setType(Material.BUCKET);
        } else if (hand.getType() == Material.POTION) {
            hand.setAmount(hand.getAmount() - 1);
            if (hand.getAmount() <= 0) player.getInventory().setItemInMainHand(null);
            InventoryUtil.giveOrDrop(plugin, player, new ItemStack(Material.GLASS_BOTTLE));
        }
    }

    // =========================================================================
    // SQLite Station Persistence
    // =========================================================================

    private void loadAllFromDb() {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM et_cooking_stations")) {
            while (rs.next()) {
                String id = rs.getString("id");
                String world = rs.getString("world");
                int x = rs.getInt("x"), y = rs.getInt("y"), z = rs.getInt("z");
                StationType type = StationType.fromString(rs.getString("station_type"));
                UUID owner = parseUuid(rs.getString("owner_uuid"));
                PlacedStation ps = new PlacedStation(id, world, x, y, z, type, owner);
                ps.hasWater = rs.getInt("has_water") == 1;
                decodeState(ps, rs.getString("state_data"));
                stations.put(id, ps);
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("[CookingStation] Lỗi tải trạm nấu từ SQLite: " + e.getMessage());
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (PlacedStation st : stations.values()) {
                spawnDisplays(st);
            }
        }, 20L);
    }

    private void saveStationAsync(PlacedStation ps) {
        String id = ps.id, world = ps.worldName, type = ps.type.name();
        int x = ps.x, y = ps.y, z = ps.z;
        String owner = ps.ownerUuid != null ? ps.ownerUuid.toString() : "";
        int water = ps.hasWater ? 1 : 0;
        String encoded = encodeState(ps);
        long now = System.currentTimeMillis();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> saveStationSync(id, world, x, y, z, type, owner, water, encoded, now));
    }

    private synchronized void saveStationSync(String id, String world, int x, int y, int z, String type,
                                              String owner, int water, String stateData, long updatedAt) {
        Connection conn = plugin.getDatabaseManager().getConnection();
        if (conn == null) return;
        String sql = """
            INSERT INTO et_cooking_stations (id, world, x, y, z, station_type, owner_uuid, has_water, state_data, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                has_water = excluded.has_water,
                state_data = excluded.state_data,
                updated_at = excluded.updated_at
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, world);
            ps.setInt(3, x);
            ps.setInt(4, y);
            ps.setInt(5, z);
            ps.setString(6, type);
            ps.setString(7, owner);
            ps.setInt(8, water);
            ps.setString(9, stateData);
            ps.setLong(10, updatedAt);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("[CookingStation] Lỗi lưu trạm nấu: " + e.getMessage());
        }
    }

    private void deleteStationAsync(String id) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Connection conn = plugin.getDatabaseManager().getConnection();
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM et_cooking_stations WHERE id = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            } catch (SQLException ignored) {
            }
        });
    }

    private static String encodeState(PlacedStation ps) {
        StringBuilder sb = new StringBuilder();
        sb.append(ps.cooking ? "1" : "0").append('|')
                .append(ps.elapsedSeconds).append('|')
                .append(ps.stirCount).append('|')
                .append(ps.activeRecipeId == null ? "" : ps.activeRecipeId).append('|')
                .append(ps.activeChefUuid != null ? ps.activeChefUuid.toString() : "");
        for (CookingInput in : ps.ingredients) {
            sb.append('\n').append(in.itemId()).append(';').append(in.qualityScoreBonus()).append(';').append(in.spoiled() ? "1" : "0");
        }
        return sb.toString();
    }

    private static void decodeState(PlacedStation ps, String raw) {
        if (raw == null || raw.isEmpty()) return;
        String[] lines = raw.split("\n");
        if (lines.length > 0) {
            String[] hdr = lines[0].split("\\|", -1);
            if (hdr.length >= 5) {
                ps.cooking = "1".equals(hdr[0]);
                try { ps.elapsedSeconds = Integer.parseInt(hdr[1]); } catch (NumberFormatException ignored) {}
                try { ps.stirCount = Integer.parseInt(hdr[2]); } catch (NumberFormatException ignored) {}
                ps.activeRecipeId = hdr[3];
                ps.activeChefUuid = parseUuid(hdr[4]);
            }
        }
        for (int i = 1; i < lines.length; i++) {
            String[] parts = lines[i].split(";", -1);
            if (parts.length >= 3 && !parts[0].isEmpty()) {
                double q = 0.0;
                try { q = Double.parseDouble(parts[1]); } catch (NumberFormatException ignored) {}
                ps.ingredients.add(new CookingInput(parts[0], q, "1".equals(parts[2])));
            }
        }
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try { return UUID.fromString(raw.trim()); } catch (IllegalArgumentException e) { return null; }
    }

    public void shutdown() {
        if (cookTickTask != null) {
            cookTickTask.cancel();
            cookTickTask = null;
        }
        for (PlacedStation st : stations.values()) {
            saveStationSync(st.id, st.worldName, st.x, st.y, st.z, st.type.name(),
                    st.ownerUuid != null ? st.ownerUuid.toString() : "",
                    st.hasWater ? 1 : 0, encodeState(st), System.currentTimeMillis());
            despawnDisplays(st);
        }
    }
}
