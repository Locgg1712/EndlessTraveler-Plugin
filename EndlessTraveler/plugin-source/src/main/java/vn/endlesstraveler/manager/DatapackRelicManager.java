package vn.endlesstraveler.manager;

import com.google.common.collect.Multimap;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 18-slot persistent "Rương Cổ Vật Datapack" accessible inside /et acc.
 * Lets players store passive inventory/offhand datapack trinkets (Stellarity Void Pendants,
 * Dragon's Eye, Soaring Insignia, Life Crystal, Decayed Clover, Enderman Hand, Incendium Charms,
 * and any datapack item with passive AttributeModifiers) while actively mirroring their effects!
 */
public class DatapackRelicManager implements Listener {
    public static final int RELIC_POUCH_SIZE = 18;

    private static final Set<Attribute> MIRRORED_ATTRIBUTES = Set.of(
            Attribute.LUCK,
            Attribute.BLOCK_INTERACTION_RANGE,
            Attribute.ENTITY_INTERACTION_RANGE,
            Attribute.MAX_HEALTH,
            Attribute.ARMOR,
            Attribute.ARMOR_TOUGHNESS,
            Attribute.MOVEMENT_SPEED,
            Attribute.ATTACK_DAMAGE,
            Attribute.ATTACK_SPEED,
            Attribute.MINING_EFFICIENCY,
            Attribute.BLOCK_BREAK_SPEED,
            Attribute.SWEEPING_DAMAGE_RATIO,
            Attribute.JUMP_STRENGTH,
            Attribute.MOVEMENT_EFFICIENCY
    );

    public static class RelicPouchHolder implements InventoryHolder {
        private final UUID ownerUuid;
        private Inventory inventory;

        public RelicPouchHolder(UUID ownerUuid) {
            this.ownerUuid = ownerUuid;
        }

        public UUID getOwnerUuid() { return ownerUuid; }
        public void setInventory(Inventory inventory) { this.inventory = inventory; }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }

    private record ActiveRelicProfile(
            int itemCount,
            Set<String> activeEffects,
            Map<Attribute, Double> addNumberTotals,
            Map<Attribute, Double> addScalarTotals,
            boolean hasAmethystPendant,
            boolean hasCopperPendant,
            boolean hasLapisPendant,
            boolean hasDragonsEye,
            boolean hasSoaringInsignia,
            boolean hasLifeCrystal,
            boolean hasIncendiumCharm
    ) {
        static final ActiveRelicProfile EMPTY = new ActiveRelicProfile(
                0, Set.of(), Map.of(), Map.of(),
                false, false, false, false, false, false, false
        );
    }

    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, ActiveRelicProfile> activeCache = new ConcurrentHashMap<>();
    private final Map<UUID, Long> amethystGlowCooldown = new ConcurrentHashMap<>();
    private final NamespacedKey soaringGravityKey;
    private final NamespacedKey soaringFallKey;
    private BukkitTask passiveTask;
    private int tickCounter = 0;

    public DatapackRelicManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.soaringGravityKey = new NamespacedKey(plugin, "et_relic_soaring_grav");
        this.soaringFallKey = new NamespacedKey(plugin, "et_relic_soaring_fall");
        startTask();
    }

    public static boolean isBlockedContainerItem(ItemStack stack, EndlessTravelerPlugin plugin) {
        if (stack == null || stack.getType().isAir()) return false;
        String matName = stack.getType().name();
        if (matName.endsWith("SHULKER_BOX") || matName.equals("BUNDLE")) return true;
        if (plugin != null && plugin.getOraxenHook() != null) {
            String id = plugin.getOraxenHook().getCustomItemId(stack);
            if ("et_backpack".equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    public ItemStack[] loadPouchItems(PlayerProfile profile) {
        ItemStack[] result = new ItemStack[RELIC_POUCH_SIZE];
        if (profile == null) return result;
        String raw = profile.getRelicPouchData();
        if (raw == null || raw.isEmpty()) return result;
        try {
            ItemStack[] decoded = ItemStack.deserializeItemsFromBytes(Base64.getDecoder().decode(raw));
            for (int i = 0; i < Math.min(RELIC_POUCH_SIZE, decoded.length); i++) {
                result[i] = decoded[i];
            }
        } catch (Throwable e) {
            plugin.getLogger().warning("Không thể đọc Rương Cổ Vật của " + profile.getPlayerName() + ": " + e.getMessage());
        }
        return result;
    }

    public int countStoredItems(PlayerProfile profile) {
        ItemStack[] items = loadPouchItems(profile);
        int count = 0;
        for (ItemStack it : items) {
            if (it != null && !it.getType().isAir()) count++;
        }
        return count;
    }

    public int countActiveEffects(UUID uuid) {
        ActiveRelicProfile prof = activeCache.get(uuid);
        return prof != null ? prof.activeEffects().size() : 0;
    }

    public void open(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        RelicPouchHolder holder = new RelicPouchHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, RELIC_POUCH_SIZE,
                plugin.getMessages().parse("<aqua><bold>🧰 Rương Cổ Vật Datapack (18 Ô)</bold></aqua>"));
        holder.setInventory(inv);

        ItemStack[] items = loadPouchItems(profile);
        for (int i = 0; i < RELIC_POUCH_SIZE; i++) {
            if (items[i] != null && !items[i].getType().isAir()) {
                inv.setItem(i, items[i]);
            }
        }
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.8f, 1.15f);
        player.openInventory(inv);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPouchClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof RelicPouchHolder)) return;
        ItemStack moving = event.isShiftClick() ? event.getCurrentItem() : event.getCursor();
        if (isBlockedContainerItem(moving, plugin)) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player p) {
                plugin.getMessages().sendRaw(p, "<red>Không thể cất Shulker Box, Bundle hoặc Ba Lô vào Rương Cổ Vật!");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPouchDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof RelicPouchHolder)) return;
        if (isBlockedContainerItem(event.getOldCursor(), plugin)) {
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot < RELIC_POUCH_SIZE) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onPouchClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof RelicPouchHolder holder)) return;
        if (!(event.getPlayer() instanceof Player player)) return;

        ItemStack[] contents = new ItemStack[RELIC_POUCH_SIZE];
        for (int i = 0; i < RELIC_POUCH_SIZE; i++) {
            ItemStack item = event.getInventory().getItem(i);
            contents[i] = (item != null && !item.getType().isAir()) ? item : null;
        }

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(holder.getOwnerUuid(), player.getName());
        try {
            byte[] bytes = ItemStack.serializeItemsAsBytes(contents);
            profile.setRelicPouchData(Base64.getEncoder().encodeToString(bytes));
        } catch (Throwable e) {
            plugin.getLogger().warning("Không thể lưu Rương Cổ Vật của " + player.getName() + ": " + e.getMessage());
        }

        refreshPlayerRelics(player, profile);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_CLOSE, 0.7f, 1.2f);
        int active = countActiveEffects(player.getUniqueId());
        if (active > 0) {
            plugin.getMessages().sendRaw(player, "<aqua>🧰 Rương Cổ Vật đã lưu! Đang kích hoạt <gold>" + active + "</gold> hiệu ứng cổ vật.");
        }
    }

    public void refreshPlayerRelics(Player player, PlayerProfile profile) {
        if (player == null || !player.isOnline()) return;
        ItemStack[] items = loadPouchItems(profile);
        ActiveRelicProfile computed = analyzeItems(items);
        activeCache.put(player.getUniqueId(), computed);
        applyAttributeModifiers(player, computed);
    }

    private ActiveRelicProfile analyzeItems(ItemStack[] items) {
        if (items == null) return ActiveRelicProfile.EMPTY;
        int itemCount = 0;
        Set<String> seenKeys = new LinkedHashSet<>();
        Map<Attribute, Double> addNum = new HashMap<>();
        Map<Attribute, Double> addScalar = new HashMap<>();
        boolean amethyst = false, copper = false, lapis = false;
        boolean dragonsEye = false, soaring = false, lifeCrystal = false, incendiumCharm = false;

        for (ItemStack item : items) {
            if (item == null || item.getType().isAir()) continue;
            itemCount++;

            // 1. Stellarity Void Pendant variants (detected by _technical/void_pendant/<mineral> enchantment)
            for (Enchantment ench : item.getEnchantments().keySet()) {
                String k = ench.getKey().asString().toLowerCase(Locale.ROOT);
                if (k.contains("void_pendant/amethyst") && seenKeys.add("vp_amethyst")) {
                    amethyst = true;
                } else if (k.contains("void_pendant/copper") && seenKeys.add("vp_copper")) {
                    copper = true;
                } else if (k.contains("void_pendant/diamond") && seenKeys.add("vp_diamond")) {
                    addScalar.merge(Attribute.ATTACK_SPEED, 0.06, Double::sum);
                } else if (k.contains("void_pendant/emerald") && seenKeys.add("vp_emerald")) {
                    addNum.merge(Attribute.LUCK, 1.0, Double::sum);
                } else if (k.contains("void_pendant/gold") && seenKeys.add("vp_gold")) {
                    addScalar.merge(Attribute.BLOCK_BREAK_SPEED, 0.15, Double::sum);
                    addNum.merge(Attribute.MINING_EFFICIENCY, 5.0, Double::sum);
                } else if (k.contains("void_pendant/iron") && seenKeys.add("vp_iron")) {
                    addNum.merge(Attribute.ARMOR_TOUGHNESS, 1.0, Double::sum);
                } else if (k.contains("void_pendant/lapis") && seenKeys.add("vp_lapis")) {
                    lapis = true;
                } else if (k.contains("void_pendant/netherite") && seenKeys.add("vp_netherite")) {
                    addNum.merge(Attribute.ATTACK_DAMAGE, 2.0, Double::sum);
                    addNum.merge(Attribute.SWEEPING_DAMAGE_RATIO, 0.35, Double::sum);
                } else if (k.contains("void_pendant/quartz") && seenKeys.add("vp_quartz")) {
                    addScalar.merge(Attribute.MOVEMENT_SPEED, 0.04, Double::sum);
                    addScalar.merge(Attribute.JUMP_STRENGTH, 0.04, Double::sum);
                    addNum.merge(Attribute.MOVEMENT_EFFICIENCY, 0.04, Double::sum);
                }
            }

            // 2. Incendium Fire Charm (Netherite Scrap with Unbreaking >= 10)
            if (item.getType() == Material.NETHERITE_SCRAP
                    && item.getEnchantmentLevel(Enchantment.UNBREAKING) >= 10
                    && seenKeys.add("incendium_charm")) {
                incendiumCharm = true;
            }

            // 3. Stellarity Trinkets detected by item_model or display name
            String modelHint = extractModelOrNameHint(item);
            if (modelHint.contains("dragons_eye") && seenKeys.add("dragons_eye")) {
                dragonsEye = true;
            }
            if (modelHint.contains("soaring_insignia") && seenKeys.add("soaring_insignia")) {
                soaring = true;
            }
            if (modelHint.contains("life_crystal") && seenKeys.add("life_crystal")) {
                lifeCrystal = true;
            }

            // 4. Generic Attribute Modifiers on any datapack trinket (e.g. Decayed Clover, Enderman Hand, etc.)
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasAttributeModifiers()) {
                Multimap<Attribute, AttributeModifier> mods = meta.getAttributeModifiers();
                if (mods != null && !mods.isEmpty()) {
                    String dedupKey = "attr_" + (modelHint.isEmpty() ? item.getType().name() : modelHint);
                    if (seenKeys.add(dedupKey)) {
                        for (Map.Entry<Attribute, AttributeModifier> e : mods.entries()) {
                            Attribute attr = e.getKey();
                            if (!MIRRORED_ATTRIBUTES.contains(attr)) continue;
                            AttributeModifier mod = e.getValue();
                            if (mod.getOperation() == AttributeModifier.Operation.ADD_NUMBER) {
                                addNum.merge(attr, mod.getAmount(), Double::sum);
                            } else if (mod.getOperation() == AttributeModifier.Operation.ADD_SCALAR
                                    || mod.getOperation() == AttributeModifier.Operation.MULTIPLY_SCALAR_1) {
                                addScalar.merge(attr, mod.getAmount(), Double::sum);
                            }
                        }
                    }
                }
            }
        }

        return new ActiveRelicProfile(itemCount, seenKeys, addNum, addScalar,
                amethyst, copper, lapis, dragonsEye, soaring, lifeCrystal, incendiumCharm);
    }

    private static String extractModelOrNameHint(ItemStack item) {
        StringBuilder sb = new StringBuilder();
        try {
            if (item.hasData(DataComponentTypes.ITEM_MODEL)) {
                var key = item.getData(DataComponentTypes.ITEM_MODEL);
                if (key != null) sb.append(key.asString().toLowerCase(Locale.ROOT)).append(' ');
            }
        } catch (Throwable ignored) {
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasDisplayName() && meta.displayName() != null) {
            sb.append(PlainTextComponentSerializer.plainText().serialize(meta.displayName()).toLowerCase(Locale.ROOT));
        }
        return sb.toString().trim();
    }

    private void applyAttributeModifiers(Player player, ActiveRelicProfile prof) {
        for (Attribute attr : MIRRORED_ATTRIBUTES) {
            AttributeInstance inst = player.getAttribute(attr);
            if (inst == null) continue;
            NamespacedKey numKey = new NamespacedKey(plugin, "et_relic_num_" + attr.getKey().getKey());
            NamespacedKey sclKey = new NamespacedKey(plugin, "et_relic_scl_" + attr.getKey().getKey());
            inst.removeModifier(numKey);
            inst.removeModifier(sclKey);

            double numVal = clampAttributeAdd(attr, prof.addNumberTotals().getOrDefault(attr, 0.0));
            if (Math.abs(numVal) > 0.0001) {
                inst.addTransientModifier(new AttributeModifier(numKey, numVal, AttributeModifier.Operation.ADD_NUMBER));
            }
            double sclVal = Math.max(-0.5, Math.min(0.5, prof.addScalarTotals().getOrDefault(attr, 0.0)));
            if (Math.abs(sclVal) > 0.0001) {
                inst.addTransientModifier(new AttributeModifier(sclKey, sclVal, AttributeModifier.Operation.ADD_SCALAR));
            }
        }
    }

    private static double clampAttributeAdd(Attribute attr, double val) {
        if (attr == Attribute.MAX_HEALTH) return Math.max(-6.0, Math.min(12.0, val));
        if (attr == Attribute.ATTACK_DAMAGE) return Math.max(-4.0, Math.min(6.0, val));
        if (attr == Attribute.ARMOR) return Math.max(-4.0, Math.min(8.0, val));
        if (attr == Attribute.ARMOR_TOUGHNESS) return Math.max(-4.0, Math.min(6.0, val));
        if (attr == Attribute.LUCK) return Math.max(-5.0, Math.min(6.0, val));
        if (attr == Attribute.BLOCK_INTERACTION_RANGE || attr == Attribute.ENTITY_INTERACTION_RANGE) {
            return Math.max(-2.0, Math.min(3.0, val));
        }
        return Math.max(-10.0, Math.min(10.0, val));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRelicAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (attacker.equals(target)) return;
        ActiveRelicProfile prof = activeCache.get(attacker.getUniqueId());
        if (prof == null || !prof.hasCopperPendant()) return;

        if (ThreadLocalRandom.current().nextDouble() < 0.15) {
            Location loc = target.getLocation().add(0, 1.0, 0);
            target.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc, 10, 0.3, 0.3, 0.3, 0.1);
            target.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.45f, 1.9f);
            target.setNoDamageTicks(0);
            target.damage(4.0, attacker);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRelicHurt(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ActiveRelicProfile prof = activeCache.get(player.getUniqueId());
        if (prof == null || !prof.hasLapisPendant()) return;

        if (ThreadLocalRandom.current().nextDouble() < 0.05) {
            player.getWorld().spawn(player.getLocation(), ExperienceOrb.class, orb -> orb.setExperience(5));
        }
    }

    private void startTask() {
        this.passiveTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            tickCounter++;
            long now = System.currentTimeMillis();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!plugin.getCombatManager().isSafeToHeal(player)) continue;
                ActiveRelicProfile prof = activeCache.get(player.getUniqueId());
                if (prof == null) continue;

                // Amethyst Void Pendant: Night Vision + Sneak Glowing pulse (45s CD)
                if (prof.hasAmethystPendant()) {
                    if (tickCounter % 4 == 0) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 300, 0, true, false, false));
                    }
                    if (player.isSneaking() && now >= amethystGlowCooldown.getOrDefault(player.getUniqueId(), 0L)) {
                        amethystGlowCooldown.put(player.getUniqueId(), now + 45_000L);
                        for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), 15.0, 15.0, 15.0)) {
                            if (e instanceof LivingEntity le && !e.equals(player)) {
                                le.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, true, false, false));
                            }
                        }
                        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8f, 1.3f);
                    }
                }

                // Dragon's Eye: Immunity to Weakness
                if (prof.hasDragonsEye() && player.hasPotionEffect(PotionEffectType.WEAKNESS)) {
                    player.removePotionEffect(PotionEffectType.WEAKNESS);
                }

                // Life Crystal: Gentle Regeneration I every 4s when hurt
                if (prof.hasLifeCrystal() && tickCounter % 4 == 0) {
                    AttributeInstance maxHp = player.getAttribute(Attribute.MAX_HEALTH);
                    if (maxHp != null && player.getHealth() < maxHp.getValue() - 0.5) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0, true, false, false));
                    }
                }

                // Incendium Fire Charm: Fire Resistance I
                if (prof.hasIncendiumCharm() && tickCounter % 2 == 0) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 80, 0, true, false, false));
                }

                // Soaring Insignia: Sneak in mid-air -> zero fall damage + hover
                AttributeInstance grav = player.getAttribute(Attribute.GRAVITY);
                AttributeInstance fall = player.getAttribute(Attribute.FALL_DAMAGE_MULTIPLIER);
                if (prof.hasSoaringInsignia() && player.isSneaking() && !player.isOnGround() && !player.isInWater() && !player.isInLava()) {
                    if (grav != null && grav.getModifier(soaringGravityKey) == null) {
                        grav.addTransientModifier(new AttributeModifier(soaringGravityKey, -0.75, AttributeModifier.Operation.ADD_SCALAR));
                    }
                    if (fall != null && fall.getModifier(soaringFallKey) == null) {
                        fall.addTransientModifier(new AttributeModifier(soaringFallKey, -1.0, AttributeModifier.Operation.ADD_SCALAR));
                    }
                } else {
                    if (grav != null) grav.removeModifier(soaringGravityKey);
                    if (fall != null) fall.removeModifier(soaringFallKey);
                }
            }
        }, 10L, 10L);
    }

    public void cleanup(Player player) {
        if (player == null) return;
        UUID uuid = player.getUniqueId();
        activeCache.remove(uuid);
        amethystGlowCooldown.remove(uuid);
        applyAttributeModifiers(player, ActiveRelicProfile.EMPTY);
        AttributeInstance grav = player.getAttribute(Attribute.GRAVITY);
        if (grav != null) grav.removeModifier(soaringGravityKey);
        AttributeInstance fall = player.getAttribute(Attribute.FALL_DAMAGE_MULTIPLIER);
        if (fall != null) fall.removeModifier(soaringFallKey);
    }

    public void shutdown() {
        if (passiveTask != null) {
            passiveTask.cancel();
            passiveTask = null;
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            cleanup(p);
        }
        activeCache.clear();
        amethystGlowCooldown.clear();
    }
}
