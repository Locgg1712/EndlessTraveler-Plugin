package vn.endlesstraveler.manager;

import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class OriginManager implements Listener {
    private static final EnumSet<Material> MEATS = EnumSet.of(
            Material.BEEF, Material.COOKED_BEEF,
            Material.PORKCHOP, Material.COOKED_PORKCHOP,
            Material.CHICKEN, Material.COOKED_CHICKEN,
            Material.MUTTON, Material.COOKED_MUTTON,
            Material.RABBIT, Material.COOKED_RABBIT,
            Material.COD, Material.COOKED_COD,
            Material.SALMON, Material.COOKED_SALMON,
            Material.TROPICAL_FISH, Material.PUFFERFISH,
            Material.ROTTEN_FLESH, Material.SPIDER_EYE, Material.RABBIT_STEW
    );
    private static final EnumSet<Material> PLANT_FOODS = EnumSet.of(
            Material.APPLE, Material.GOLDEN_APPLE, Material.ENCHANTED_GOLDEN_APPLE,
            Material.BREAD, Material.BAKED_POTATO, Material.POTATO, Material.CARROT,
            Material.GOLDEN_CARROT, Material.MELON_SLICE, Material.SWEET_BERRIES,
            Material.GLOW_BERRIES, Material.BEETROOT, Material.BEETROOT_SOUP,
            Material.MUSHROOM_STEW, Material.SUSPICIOUS_STEW, Material.PUMPKIN_PIE,
            Material.COOKIE, Material.DRIED_KELP, Material.CHORUS_FRUIT
    );

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey hpKey;
    private final NamespacedKey speedKey;
    private final NamespacedKey armorKey;
    private final NamespacedKey kbKey;
    private final NamespacedKey reachEntityKey;
    private final NamespacedKey reachBlockKey;
    private final NamespacedKey pearlKey;
    private final NamespacedKey recipeKey;

    private final Map<UUID, Long> activeCooldowns = new HashMap<>();
    private final Map<UUID, Long> phantomGhostUntil = new HashMap<>();
    private BukkitTask passiveTask;
    private int tickCounter = 0;

    public OriginManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.hpKey = new NamespacedKey(plugin, "et_origin_hp");
        this.speedKey = new NamespacedKey(plugin, "et_origin_spd");
        this.armorKey = new NamespacedKey(plugin, "et_origin_armor");
        this.kbKey = new NamespacedKey(plugin, "et_origin_kb");
        this.reachEntityKey = new NamespacedKey(plugin, "et_origin_reach_entity");
        this.reachBlockKey = new NamespacedKey(plugin, "et_origin_reach_block");
        this.pearlKey = new NamespacedKey(plugin, "et_origin_pearl");
        this.recipeKey = new NamespacedKey(plugin, "et_orb_rebirth_recipe");
        startPassiveTask();
    }

    public void registerRebirthRecipe() {
        try {
            Bukkit.removeRecipe(recipeKey);
            ItemStack result = plugin.getOraxenHook().createItem("et_orb_rebirth", 1);
            if (result == null) return;
            ShapedRecipe recipe = new ShapedRecipe(recipeKey, result);
            recipe.shape("ADA", "BEB", "ADA");
            recipe.setIngredient('A', Material.AMETHYST_SHARD);
            recipe.setIngredient('D', Material.DIAMOND);
            recipe.setIngredient('B', Material.BLAZE_POWDER);
            recipe.setIngredient('E', Material.ENDER_EYE);
            Bukkit.addRecipe(recipe);
        } catch (Throwable e) {
            plugin.getLogger().warning("Không thể đăng ký công thức Ngọc Luân Hồi: " + e.getMessage());
        }
    }

    public void selectOrigin(Player player, PlayerProfile profile, OriginType origin, boolean consumeOrb) {
        if (origin == null) return;
        if (consumeOrb && !consumeRebirthOrb(player)) {
            plugin.getMessages().send(player, "rebirth-missing-orb");
            return;
        }
        profile.setOriginType(origin.name());
        applyOriginStats(player, profile);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.15f);
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1.2, 0), 36, 0.7, 0.8, 0.7, 0.05);
        player.showTitle(Title.title(
                plugin.getMessages().parse(origin.coloredName()),
                plugin.getMessages().parse("<gray>Kỹ năng kích hoạt (<yellow>Shift+F</yellow>): " + origin.activeName() + "</gray>"),
                Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(2600), Duration.ofMillis(600))
        ));
        plugin.getMessages().send(player, "origin-chosen", Map.of(
                "origin", origin.coloredName(),
                "active", origin.activeName()
        ));
    }

    public void applyOriginStats(Player player, PlayerProfile profile) {
        OriginType origin = OriginType.fromString(profile.getOriginType());
        double hpDelta = 0.0;
        double spdDelta = 0.0;
        double armorDelta = 0.0;
        double kbDelta = 0.0;
        double reachEnt = 0.0;
        double reachBlk = 0.0;

        if (origin != null) {
            switch (origin) {
                case AVIAN, FELINE -> {
                    hpDelta = -2.0;
                    if (origin == OriginType.AVIAN) spdDelta = 0.12;
                }
                case ENDERIAN -> {
                    hpDelta = 2.0;
                    reachEnt = 1.0;
                    reachBlk = 1.0;
                }
                case ARACHNID, PHANTOM -> hpDelta = -4.0;
                case SHULK -> {
                    armorDelta = 6.0;
                    kbDelta = 0.30;
                    spdDelta = -0.10;
                }
                default -> {}
            }
        }

        applyAttr(player.getAttribute(Attribute.MAX_HEALTH), hpKey, hpDelta, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.MOVEMENT_SPEED), speedKey, spdDelta, AttributeModifier.Operation.ADD_SCALAR);
        applyAttr(player.getAttribute(Attribute.ARMOR), armorKey, armorDelta, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.KNOCKBACK_RESISTANCE), kbKey, kbDelta, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE), reachEntityKey, reachEnt, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE), reachBlockKey, reachBlk, AttributeModifier.Operation.ADD_NUMBER);

        AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null && player.getHealth() > maxHpAttr.getValue()) {
            player.setHealth(Math.max(1.0, maxHpAttr.getValue()));
        }
    }

    private void applyAttr(AttributeInstance attr, NamespacedKey key, double amount, AttributeModifier.Operation op) {
        if (attr == null) return;
        attr.removeModifier(key);
        if (Math.abs(amount) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(key, amount, op));
        }
    }

    public double getXpMultiplier(PlayerProfile profile) {
        OriginType origin = OriginType.fromString(profile.getOriginType());
        return origin == OriginType.HUMAN ? 1.10 : 1.0;
    }

    public int getBonusQuestCoins(PlayerProfile profile) {
        OriginType origin = OriginType.fromString(profile.getOriginType());
        return origin == OriginType.HUMAN ? 1 : 0;
    }

    public boolean hasRebirthOrb(Player player) {
        return plugin.getQuestManager().countMatchingItems(player, "et_orb_rebirth") > 0;
    }

    public boolean consumeRebirthOrb(Player player) {
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (plugin.getOraxenHook().matchesId(st, "et_orb_rebirth")) {
                if (st.getAmount() <= 1) {
                    player.getInventory().setItem(i, null);
                } else {
                    st.setAmount(st.getAmount() - 1);
                }
                return true;
            }
        }
        return false;
    }

    public boolean isInGhostPhase(Player player) {
        return phantomGhostUntil.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis();
    }

    private void startPassiveTask() {
        this.passiveTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            tickCounter++;
            boolean waterBurnTick = (tickCounter % 2 == 0);
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isDead()) continue;
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                OriginType origin = OriginType.fromString(profile.getOriginType());
                if (origin == null) continue;

                boolean survivalLike = player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE;
                switch (origin) {
                    case AVIAN -> {
                        if (!player.isOnGround() && !player.isFlying() && !player.isGliding()
                                && player.getVelocity().getY() < -0.10 && !player.isSneaking()) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 30, 0, true, false, false));
                        }
                    }
                    case BLAZEBORN -> {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false, false));
                        if (survivalLike && waterBurnTick && (player.isInWater() || player.isInRain())) {
                            player.damage(1.5);
                            player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1, 0), 8, 0.3, 0.4, 0.3, 0.02);
                        }
                    }
                    case ENDERIAN -> {
                        if (survivalLike && waterBurnTick && (player.isInWater() || player.isInRain())) {
                            player.damage(1.5);
                            player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation().add(0, 1, 0), 10, 0.3, 0.4, 0.3, 0.05);
                        }
                    }
                    case MERLING -> {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 80, 0, true, false, false));
                        if (player.isInWater()) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 60, 0, true, false, false));
                            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false, false));
                        } else if (isHotDryPlace(player)) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 0, true, false, false));
                        }
                    }
                    case FELINE -> {
                        if (player.isSprinting()) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 35, 0, true, false, false));
                        }
                        if (player.getLocation().getBlock().getLightLevel() <= 6) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false, false));
                        }
                    }
                    case ARACHNID -> {
                        if (!player.isFlying() && isFacingClimbableWall(player)) {
                            if (player.getLocation().getPitch() < -15f || player.isSneaking()) {
                                Vector vel = player.getVelocity();
                                player.setVelocity(new Vector(vel.getX() * 0.6, 0.28, vel.getZ() * 0.6));
                                player.setFallDistance(0f);
                            }
                        }
                    }
                    case SHULK -> player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 60, 0, true, false, false));
                    case PHANTOM -> {
                        if (survivalLike && !isInGhostPhase(player) && isExposedToDaylight(player)) {
                            ItemStack helm = player.getInventory().getHelmet();
                            if (helm == null || helm.getType() == Material.AIR) {
                                player.setFireTicks(40);
                            }
                        }
                    }
                    default -> {}
                }
            }
        }, 15L, 15L);
    }

    private boolean isHotDryPlace(Player player) {
        World w = player.getWorld();
        if (w.getEnvironment() == World.Environment.NETHER) return true;
        String bio = player.getLocation().getBlock().getBiome().getKey().getKey().toLowerCase(Locale.ROOT);
        return !player.isInRain() && (bio.contains("desert") || bio.contains("badlands") || bio.contains("savanna"));
    }

    private boolean isFacingClimbableWall(Player player) {
        Location loc = player.getLocation();
        Block body = loc.clone().add(0, 0.9, 0).getBlock();
        for (BlockFace face : new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST}) {
            Block adj = body.getRelative(face);
            if (adj.getType().isSolid()) {
                // Verify player is very close to that wall block
                double dx = (adj.getX() + 0.5) - loc.getX();
                double dz = (adj.getZ() + 0.5) - loc.getZ();
                if (dx * dx + dz * dz <= 0.95 * 0.95) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isExposedToDaylight(Player player) {
        World w = player.getWorld();
        if (w.getEnvironment() != World.Environment.NORMAL) return false;
        long time = w.getTime() % 24000L;
        if (time >= 12300L) return false;
        if (w.hasStorm() || player.isInWater()) return false;
        int topY = w.getHighestBlockYAt(player.getLocation());
        return player.getLocation().getY() >= topY;
    }

    public void triggerActivePower(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        OriginType origin = OriginType.fromString(profile.getOriginType());
        if (origin == null) {
            vn.endlesstraveler.gui.OriginGui.openPicker(plugin, player, false);
            return;
        }

        long now = System.currentTimeMillis();
        long until = activeCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < until) {
            long sec = Math.max(1L, (until - now + 999L) / 1000L);
            plugin.getMessages().send(player, "origin-power-cooldown", Map.of("seconds", String.valueOf(sec)));
            return;
        }

        if (origin.activeManaCost() > 0 && profile.getMana() < origin.activeManaCost()) {
            plugin.getMessages().send(player, "mana-not-enough", Map.of(
                    "cost", String.valueOf(origin.activeManaCost()),
                    "current", String.valueOf((int) profile.getMana())
            ));
            return;
        }

        if (origin.activeManaCost() > 0) {
            profile.setMana(profile.getMana() - origin.activeManaCost());
            plugin.getSpellManager().sendManaActionBar(player, profile);
        }
        activeCooldowns.put(player.getUniqueId(), now + origin.activeCooldownSec() * 1000L);

        Location loc = player.getLocation();
        Vector dir = loc.getDirection().normalize();
        switch (origin) {
            case HUMAN -> {
                profile.setMana(profile.getMana() + 25.0);
                plugin.getSpellManager().sendManaActionBar(player, profile);
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0));
                player.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.4f);
                player.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0.04);
            }
            case AVIAN -> {
                player.setFallDistance(0f);
                player.setVelocity(dir.clone().multiply(0.85).setY(0.95));
                player.playSound(loc, Sound.ENTITY_BREEZE_JUMP, 1.0f, 1.1f);
                player.getWorld().spawnParticle(Particle.CLOUD, loc, 24, 0.5, 0.2, 0.5, 0.08);
            }
            case BLAZEBORN -> {
                player.playSound(loc, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.8f);
                player.getWorld().spawnParticle(Particle.FLAME, loc.clone().add(0, 0.8, 0), 65, 2.5, 0.6, 2.5, 0.08);
                for (Entity e : player.getWorld().getNearbyEntities(loc, 5.0, 3.5, 5.0)) {
                    if (e instanceof LivingEntity le && !e.equals(player)
                            && !(e instanceof Player p2 && p2.getGameMode() == GameMode.CREATIVE)
                            && !plugin.getCompanionManager().isCompanionEntity(le)) {
                        le.damage(10.0, player);
                        le.setFireTicks(80);
                    }
                }
            }
            case ENDERIAN -> {
                EnderPearl pearl = player.launchProjectile(EnderPearl.class);
                pearl.getPersistentDataContainer().set(pearlKey, PersistentDataType.BYTE, (byte) 1);
                player.playSound(loc, Sound.ENTITY_ENDER_PEARL_THROW, 1.0f, 1.1f);
            }
            case MERLING -> {
                player.setVelocity(dir.clone().multiply(1.45).add(new Vector(0, 0.18, 0)));
                player.playSound(loc, Sound.ITEM_TRIDENT_RIPTIDE_3, 1.0f, 1.1f);
                player.getWorld().spawnParticle(Particle.SPLASH, loc.clone().add(0, 1, 0), 40, 0.8, 0.6, 0.8, 0.15);
                for (Entity e : player.getWorld().getNearbyEntities(loc, 4.0, 3.0, 4.0)) {
                    if (e instanceof LivingEntity le && !e.equals(player) && !plugin.getCompanionManager().isCompanionEntity(le)) {
                        le.damage(8.0, player);
                        le.setVelocity(dir.clone().multiply(0.9).setY(0.25));
                    }
                }
            }
            case FELINE -> {
                player.setFallDistance(0f);
                player.setVelocity(dir.clone().multiply(1.1).setY(0.45));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 1));
                player.playSound(loc, Sound.ENTITY_CAT_AMBIENT, 1.0f, 1.2f);
                player.getWorld().spawnParticle(Particle.CRIT, loc.clone().add(0, 0.8, 0), 18, 0.4, 0.4, 0.4, 0.08);
            }
            case ARACHNID -> {
                player.playSound(loc, Sound.ENTITY_SPIDER_AMBIENT, 1.0f, 0.8f);
                RayTraceResult rt = player.getWorld().rayTraceEntities(player.getEyeLocation(), dir, 12.0,
                        e -> e instanceof LivingEntity && !e.equals(player) && !plugin.getCompanionManager().isCompanionEntity(e));
                Location targetLoc = rt != null && rt.getHitEntity() != null
                        ? rt.getHitEntity().getLocation().add(0, 1, 0)
                        : player.getEyeLocation().add(dir.clone().multiply(8));
                player.getWorld().spawnParticle(Particle.CLOUD, targetLoc, 30, 0.7, 0.5, 0.7, 0.04);
                if (rt != null && rt.getHitEntity() instanceof LivingEntity hit) {
                    hit.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 3));
                    hit.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0));
                    hit.damage(6.0, player);
                }
            }
            case SHULK -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 120, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 120, 1));
                player.playSound(loc, Sound.ENTITY_SHULKER_CLOSE, 1.0f, 0.9f);
                player.getWorld().spawnParticle(Particle.PORTAL, loc.clone().add(0, 1, 0), 30, 0.5, 0.6, 0.5, 0.08);
            }
            case PHANTOM -> {
                phantomGhostUntil.put(player.getUniqueId(), now + 7000L);
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 140, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 140, 1));
                player.playSound(loc, Sound.ENTITY_PHANTOM_FLAP, 1.0f, 0.85f);
                player.getWorld().spawnParticle(Particle.ASH, loc.clone().add(0, 1, 0), 35, 0.5, 0.7, 0.5, 0.05);
            }
        }
    }

    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        if (!event.getPlayer().isSneaking()) return;
        event.setCancelled(true);
        triggerActivePower(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPearlTeleport(PlayerTeleportEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL) return;
        Player p = event.getPlayer();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(p.getUniqueId(), p.getName());
        if (OriginType.fromString(profile.getOriginType()) == OriginType.ENDERIAN) {
            // Cancel vanilla pearl self-damage by absorbing fall/pearl damage via immediate brief resistance/fall reset
            p.setFallDistance(0f);
            p.setNoDamageTicks(10);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamageSelf(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        OriginType origin = OriginType.fromString(profile.getOriginType());
        if (origin == null) return;

        EntityDamageEvent.DamageCause cause = event.getCause();
        if (origin == OriginType.BLAZEBORN && (cause == EntityDamageEvent.DamageCause.FIRE
                || cause == EntityDamageEvent.DamageCause.FIRE_TICK
                || cause == EntityDamageEvent.DamageCause.LAVA
                || cause == EntityDamageEvent.DamageCause.HOT_FLOOR)) {
            event.setCancelled(true);
            player.setFireTicks(0);
            return;
        }
        if (cause == EntityDamageEvent.DamageCause.FALL) {
            if (origin == OriginType.FELINE
                    || (origin == OriginType.AVIAN && !player.isSneaking())
                    || (origin == OriginType.PHANTOM && isInGhostPhase(player))) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onOriginAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (plugin.getCompanionManager().isCompanionEntity(target)) return;

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(attacker.getUniqueId(), attacker.getName());
        OriginType origin = OriginType.fromString(profile.getOriginType());
        if (origin == null) return;

        switch (origin) {
            case BLAZEBORN -> {
                if (attacker.getFireTicks() > 0 || attacker.getWorld().getEnvironment() == World.Environment.NETHER) {
                    event.setDamage(event.getDamage() * 1.20);
                }
            }
            case MERLING -> {
                if (attacker.isInWater() || attacker.isInRain()) {
                    event.setDamage(event.getDamage() * 1.15);
                }
            }
            case ARACHNID -> {
                if (ThreadLocalRandom.current().nextDouble() < 0.25) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
                    target.getWorld().spawnParticle(Particle.CLOUD, target.getLocation().add(0, 0.8, 0), 10, 0.3, 0.3, 0.3, 0.02);
                }
            }
            default -> {}
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getTarget() instanceof Player player)) return;
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        OriginType origin = OriginType.fromString(profile.getOriginType());
        if (origin == null) return;

        EntityType et = event.getEntityType();
        if (origin == OriginType.FELINE && et == EntityType.CREEPER) {
            event.setCancelled(true);
        } else if (origin == OriginType.PHANTOM && isInGhostPhase(player)
                && (et == EntityType.SKELETON || et == EntityType.ZOMBIE || et == EntityType.STRAY || et == EntityType.BOGGED)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        OriginType origin = OriginType.fromString(profile.getOriginType());
        if (origin == null) return;

        Material mat = event.getItem().getType();
        if (origin == OriginType.AVIAN && MEATS.contains(mat)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 140, 0));
            plugin.getMessages().send(player, "origin-diet-avian");
        } else if (origin == OriginType.ARACHNID && PLANT_FOODS.contains(mat)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 100, 0));
            plugin.getMessages().send(player, "origin-diet-arachnid");
        }
    }

    @EventHandler
    public void onBedLeave(PlayerBedLeaveEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (OriginType.fromString(profile.getOriginType()) == OriginType.AVIAN && player.getLocation().getY() >= 86.0) {
            AttributeInstance maxHp = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHp != null) player.setHealth(maxHp.getValue());
            profile.setMana(profile.getMaxMana());
            plugin.getSpellManager().sendManaActionBar(player, profile);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.5f);
        }
    }

    public void cleanup(UUID uuid) {
        activeCooldowns.remove(uuid);
        phantomGhostUntil.remove(uuid);
    }

    public void shutdown() {
        if (passiveTask != null) {
            passiveTask.cancel();
            passiveTask = null;
        }
    }
}
