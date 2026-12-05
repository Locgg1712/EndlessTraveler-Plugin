package vn.endlesstraveler.manager;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;
import java.util.function.BiConsumer;

public class SpellManager {
    public static final double MAX_COOLDOWN_REDUCTION = 0.50;
    private static final EnumSet<EntityType> UNDEAD_TYPES = EnumSet.of(
            EntityType.ZOMBIE, EntityType.ZOMBIE_VILLAGER, EntityType.HUSK, EntityType.DROWNED,
            EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED, EntityType.WITHER_SKELETON,
            EntityType.WITHER, EntityType.PHANTOM, EntityType.ZOMBIFIED_PIGLIN, EntityType.ZOGLIN,
            EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE
    );

    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();
    private final Map<UUID, String> lastHudBar = new HashMap<>();
    private final Map<UUID, Component> lastHudComponent = new HashMap<>();
    private final Map<UUID, Integer> fullManaCycles = new HashMap<>();
    private final NamespacedKey selectedSpellKey;
    private final NamespacedKey spellProjDmgKey;
    private final NamespacedKey spellProjWitherKey;
    private final Map<String, List<SpellDef>> spellbooks = new LinkedHashMap<>();
    private BukkitTask manaTask;

    public record SpellDef(String id, String displayName, double manaCost, int cooldownSeconds,
                           BiConsumer<Player, Double> effect) {}

    public SpellManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.selectedSpellKey = new NamespacedKey(plugin, "et_selected_spell");
        this.spellProjDmgKey = new NamespacedKey(plugin, "et_spell_dmg");
        this.spellProjWitherKey = new NamespacedKey(plugin, "et_spell_wither");
        registerSpellbooks();
        startManaAndHudTask();
    }

    private void registerSpellbooks() {
        spellbooks.put("et_spellbook_fire", List.of(
                new SpellDef("fire_barrage", "<gold>Hỏa Cầu Liên Hoàn</gold>", 20, 3, (p, mult) -> {
                    Location eye = p.getEyeLocation();
                    Vector dir = eye.getDirection().normalize();
                    p.playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);
                    for (int i = -1; i <= 1; i++) {
                        Vector spread = dir.clone().rotateAroundY(i * 0.14);
                        SmallFireball fb = p.launchProjectile(SmallFireball.class, spread.multiply(1.4));
                        fb.setYield(0f);
                        fb.setIsIncendiary(false);
                        fb.getPersistentDataContainer().set(spellProjDmgKey, PersistentDataType.DOUBLE, 3.0 * mult);
                    }
                }),
                new SpellDef("fire_ring", "<red>Vòng Lửa Hủy Diệt</red>", 35, 5, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 0.9f, 1.1f);
                    for (int i = 0; i < 24; i++) {
                        double a = (2 * Math.PI * i) / 24.0;
                        p.getWorld().spawnParticle(Particle.FLAME, c.clone().add(Math.cos(a) * 4.0, 0.8, Math.sin(a) * 4.0), 4, 0.1, 0.2, 0.1, 0.03);
                    }
                    damageNearbyEnemies(p, c, 4.0, 10.0 * mult, null, 60);
                }),
                new SpellDef("fire_meteor", "<dark_red>Thiên Thạch Rực Cháy</dark_red>", 60, 15, (p, mult) -> {
                    Block target = p.getTargetBlockExact(26);
                    Location hit = target != null ? target.getLocation().add(0.5, 1.0, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(12));
                    hit.getWorld().playSound(hit, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.85f);
                    hit.getWorld().spawnParticle(Particle.EXPLOSION, hit, 6, 1.5, 1.0, 1.5, 0.05);
                    hit.getWorld().spawnParticle(Particle.FLAME, hit, 90, 2.5, 1.5, 2.5, 0.1);
                    damageNearbyEnemies(p, hit, 6.0, 18.0 * mult, null, 80);
                })
        ));

        spellbooks.put("et_spellbook_frost", List.of(
                new SpellDef("frost_lance", "<aqua>Băng Thương</aqua>", 20, 3, (p, mult) -> {
                    Location origin = p.getEyeLocation();
                    Vector dir = origin.getDirection().normalize();
                    p.playSound(origin, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.4f);
                    Set<UUID> hit = new HashSet<>();
                    for (int i = 1; i <= 12; i++) {
                        Location pt = origin.clone().add(dir.clone().multiply(i * 0.9));
                        p.getWorld().spawnParticle(Particle.SNOWFLAKE, pt, 8, 0.25, 0.25, 0.25, 0.01);
                        damageNearbyUnique(p, pt, 1.8, 8.0 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 60, 0), 0, hit);
                    }
                }),
                new SpellDef("frost_nova_book", "<aqua>Bão Tuyết Cực Hàn</aqua>", 40, 6, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.65f);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, c.clone().add(0, 1.0, 0), 110, 5.0, 1.5, 5.0, 0.05);
                    damageNearbyEnemies(p, c, 5.0, 12.0 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 100, 1), 0);
                }),
                new SpellDef("frost_aegis", "<white>Giáp Băng Hộ Thân</white>", 30, 9, (p, mult) -> {
                    p.playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.1f, 1.3f);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, p.getLocation().add(0, 1.0, 0), 45, 0.8, 1.0, 0.8, 0.04);
                    p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 160, 0));
                    p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), 6.0 * mult));
                })
        ));

        spellbooks.put("et_spellbook_lightning", List.of(
                new SpellDef("thunder_bolt", "<yellow>Tia Sét Nhanh</yellow>", 15, 3, (p, mult) -> {
                    Block b = p.getTargetBlockExact(26);
                    Location strike = b != null ? b.getLocation().add(0.5, 1.0, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(12));
                    strike.getWorld().strikeLightningEffect(strike);
                    strike.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, strike, 30, 1.0, 1.0, 1.0, 0.1);
                    damageNearbyEnemies(p, strike, 3.5, 7.0 * mult, null, 0);
                }),
                new SpellDef("thunder_step", "<gold>Lôi Bộ Xung Kích</gold>", 35, 4, (p, mult) -> {
                    Vector dash = p.getLocation().getDirection().setY(0.18).normalize().multiply(1.45);
                    p.setVelocity(dash);
                    p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.6f);
                    p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, p.getLocation().add(0, 1, 0), 35, 0.6, 0.6, 0.6, 0.15);
                    Location origin = p.getLocation();
                    Vector dir = origin.getDirection().setY(0).normalize();
                    Set<UUID> hit = new HashSet<>();
                    for (int i = 0; i <= 6; i++) {
                        damageNearbyUnique(p, origin.clone().add(dir.clone().multiply(i)), 2.2, 10.0 * mult, null, 0, hit);
                    }
                }),
                new SpellDef("thunder_storm", "<light_purple>Thiên Lôi Cuồng Bạo</light_purple>", 60, 8, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.9f);
                    List<LivingEntity> targets = new ArrayList<>();
                    for (Entity e : c.getWorld().getNearbyEntities(c, 9.0, 5.0, 9.0)) {
                        if (isValidEnemy(p, e) && e instanceof LivingEntity le) {
                            targets.add(le);
                        }
                    }
                    targets.sort(Comparator.comparingDouble(le -> le.getLocation().distanceSquared(c)));
                    int limit = Math.min(3, targets.size());
                    for (int i = 0; i < limit; i++) {
                        LivingEntity le = targets.get(i);
                        le.getWorld().strikeLightningEffect(le.getLocation());
                        le.damage(20.0 * mult, p);
                    }
                })
        ));

        spellbooks.put("et_spellbook_void", List.of(
                new SpellDef("void_blink", "<light_purple>Dịch Chuyển Bóng Tối</light_purple>", 20, 4, (p, mult) -> {
                    Location origin = p.getLocation();
                    Vector dir = origin.getDirection().normalize();
                    Location best = origin.clone();
                    for (int step = 1; step <= 8; step++) {
                        Location cand = origin.clone().add(dir.clone().multiply(step));
                        Block feet = cand.getBlock();
                        Block head = cand.clone().add(0, 1, 0).getBlock();
                        if (feet.isPassable() && head.isPassable() && !feet.isLiquid()) {
                            best = cand;
                        } else {
                            break;
                        }
                    }
                    best.setYaw(origin.getYaw());
                    best.setPitch(origin.getPitch());
                    p.getWorld().spawnParticle(Particle.PORTAL, origin.clone().add(0, 1, 0), 35, 0.5, 0.8, 0.5, 0.1);
                    p.setFallDistance(0f);
                    p.teleport(best);
                    p.playSound(best, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.15f);
                    p.getWorld().spawnParticle(Particle.PORTAL, best.clone().add(0, 1, 0), 35, 0.5, 0.8, 0.5, 0.1);
                }),
                new SpellDef("void_hole", "<dark_purple>Hố Đen Hư Vô</dark_purple>", 45, 7, (p, mult) -> {
                    Block b = p.getTargetBlockExact(22);
                    Location center = b != null ? b.getLocation().add(0.5, 1.2, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(9));
                    center.getWorld().playSound(center, Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.0f, 0.7f);
                    double tickDmg = (8.0 * mult) / 3.0;
                    for (int wave = 0; wave < 3; wave++) {
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (!plugin.getCombatManager().isSafeToHeal(p)) return;
                            center.getWorld().spawnParticle(Particle.PORTAL, center, 60, 2.0, 1.2, 2.0, 0.25);
                            for (Entity e : center.getWorld().getNearbyEntities(center, 7.0, 5.0, 7.0)) {
                                if (isValidEnemy(p, e) && e instanceof LivingEntity le) {
                                    Vector pull = center.toVector().subtract(le.getLocation().toVector());
                                    if (pull.lengthSquared() > 0.05) {
                                        le.setVelocity(pull.normalize().multiply(0.85));
                                    }
                                    le.damage(tickDmg, p);
                                    le.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 40, 0));
                                }
                            }
                        }, wave * 20L);
                    }
                }),
                new SpellDef("void_slash", "<blue>Sóng Âm Viễn Cổ</blue>", 50, 5, (p, mult) -> {
                    Location origin = p.getEyeLocation();
                    Vector dir = origin.getDirection().normalize();
                    p.playSound(origin, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.9f, 1.2f);
                    Set<UUID> hit = new HashSet<>();
                    for (int i = 1; i <= 14; i++) {
                        Location pt = origin.clone().add(dir.clone().multiply(i));
                        p.getWorld().spawnParticle(Particle.SONIC_BOOM, pt, 1, 0, 0, 0, 0);
                        damageNearbyUnique(p, pt, 2.2, 14.0 * mult, new PotionEffect(PotionEffectType.WEAKNESS, 80, 0), 0, hit);
                    }
                })
        ));

        spellbooks.put("et_spellbook_holy", List.of(
                new SpellDef("holy_heal", "<green>Thánh Quang Chữa Lành</green>", 35, 4, (p, mult) -> {
                    if (!plugin.getCombatManager().isSafeToHeal(p)) return;
                    var maxAttr = p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
                    double maxHp = maxAttr != null ? maxAttr.getValue() : 20.0;
                    p.setHealth(Math.min(maxHp, p.getHealth() + 6.0 * mult));
                    p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);
                    p.getWorld().spawnParticle(Particle.HEART, p.getLocation().add(0, 1.5, 0), 12, 0.6, 0.5, 0.6, 0.05);
                }),
                new SpellDef("holy_circle", "<yellow>Vòng Tròn Ban Phước</yellow>", 50, 7, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.4f);
                    p.getWorld().spawnParticle(Particle.END_ROD, c.clone().add(0, 0.6, 0), 75, 4.0, 0.6, 4.0, 0.04);
                    for (Entity e : c.getWorld().getNearbyEntities(c, 6.0, 4.0, 6.0)) {
                        if (e instanceof Player ally) {
                            ally.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 1));
                        } else if (isValidEnemy(p, e) && e instanceof LivingEntity enemy) {
                            enemy.damage(8.0 * mult, p);
                        }
                    }
                }),
                new SpellDef("holy_judgement", "<aqua>Ánh Sáng Phán Quyết</aqua>", 60, 8, (p, mult) -> {
                    Block b = p.getTargetBlockExact(24);
                    Location hit = b != null ? b.getLocation().add(0.5, 0.5, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(10));
                    hit.getWorld().playSound(hit, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.2f, 1.3f);
                    hit.getWorld().spawnParticle(Particle.END_ROD, hit.clone().add(0, 2.0, 0), 100, 2.0, 2.5, 2.0, 0.08);
                    for (Entity e : hit.getWorld().getNearbyEntities(hit, 5.5, 5.5, 5.5)) {
                        if (isValidEnemy(p, e) && e instanceof LivingEntity target) {
                            double dmg = 16.0 * mult * (UNDEAD_TYPES.contains(target.getType()) ? 1.5 : 1.0);
                            target.damage(dmg, p);
                            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 120, 0));
                        }
                    }
                })
        ));
    }

    public void restartTask() {
        if (manaTask != null) {
            manaTask.cancel();
        }
        lastHudBar.clear();
        lastHudComponent.clear();
        fullManaCycles.clear();
        startManaAndHudTask();
    }

    public void cleanup(UUID uuid) {
        cooldowns.remove(uuid);
        lastHudBar.remove(uuid);
        lastHudComponent.remove(uuid);
        fullManaCycles.remove(uuid);
    }

    private void startManaAndHudTask() {
        long period = Math.max(5L, plugin.getConfigManager().getConfig().getLong("mana.hud-update-ticks", 10L));
        this.manaTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double baseRegen = plugin.getConfigManager().getConfig().getDouble("mana.regen-per-second", 4.5);
            double scale = period / 20.0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                boolean wasBelowMax = profile.getMana() < profile.getMaxMana() - 0.0001;
                if (wasBelowMax) {
                    double foodMana = profile.getActiveFoodManaBonus();
                    if (plugin.getCookingManager() != null) {
                        foodMana = Math.max(foodMana, plugin.getCookingManager().getActiveFoodManaBonus(player.getUniqueId()));
                    }
                    double bonusRegen = plugin.getAccessoryManager().getBonusManaRegen(profile)
                            + plugin.getCompanionManager().getBonusManaRegen(profile)
                            + plugin.getElementManager().getBonusManaRegen(player, profile)
                            + plugin.getCrownManager().getBonusManaRegen(player)
                            + foodMana;
                    double regenStep = (baseRegen + bonusRegen) * scale;
                    profile.setMana(profile.getMana() + regenStep);
                    fullManaCycles.remove(player.getUniqueId());
                }
                if (profile.isHudEnabled()) {
                    sendPeriodicManaHud(player, profile);
                }
            }
        }, period, period);
    }

    private void sendPeriodicManaHud(Player player, PlayerProfile profile) {
        UUID uuid = player.getUniqueId();
        boolean isFull = profile.getMana() >= profile.getMaxMana() - 0.0001;
        String bar = formatManaBar(profile);
        String prev = lastHudBar.get(uuid);

        if (isFull && bar.equals(prev)) {
            int cycles = fullManaCycles.getOrDefault(uuid, 0) + 1;
            fullManaCycles.put(uuid, cycles);
            if (cycles > 2) {
                return;
            }
        } else if (!isFull) {
            fullManaCycles.remove(uuid);
        }

        Component comp = bar.equals(prev) ? lastHudComponent.get(uuid) : null;
        if (comp == null) {
            comp = plugin.getMessages().parse(bar).font(Key.key("endlesstraveler", "mana_hud"));
            lastHudBar.put(uuid, bar);
            lastHudComponent.put(uuid, comp);
        }
        player.sendActionBar(comp);
    }

    public String formatManaBar(PlayerProfile profile) {
        int segments = Math.max(5, plugin.getConfigManager().getConfig().getInt("mana.bar-segments", 8));
        double max = Math.max(1.0, profile.getMaxMana());
        double cur = Math.max(0.0, Math.min(max, profile.getMana()));
        int filled = (int) Math.round((cur / max) * segments);
        filled = Math.max(0, Math.min(segments, filled));
        String fullSeg = "▮".repeat(filled);
        String emptySeg = "▯".repeat(segments - filled);
        return "<aqua>✦</aqua> <gradient:#00F5D4:#00BBF9>"
                + fullSeg + "</gradient><dark_gray>" + emptySeg + "</dark_gray> <white>"
                + (int) Math.floor(cur) + "</white><gray>/</gray><aqua>" + (int) Math.ceil(max) + "</aqua>";
    }

    public void sendManaActionBar(Player player, PlayerProfile profile) {
        if (!profile.isHudEnabled()) return;
        UUID uuid = player.getUniqueId();
        fullManaCycles.remove(uuid);
        String bar = formatManaBar(profile);
        Component comp = bar.equals(lastHudBar.get(uuid)) ? lastHudComponent.get(uuid) : null;
        if (comp == null) {
            comp = plugin.getMessages().parse(bar).font(Key.key("endlesstraveler", "mana_hud"));
            lastHudBar.put(uuid, bar);
            lastHudComponent.put(uuid, comp);
        }
        player.sendActionBar(comp);
    }

    public void clearActionBar(Player player) {
        UUID uuid = player.getUniqueId();
        lastHudBar.remove(uuid);
        lastHudComponent.remove(uuid);
        fullManaCycles.remove(uuid);
        player.sendActionBar(Component.empty());
    }

    public boolean isSpellbook(String itemId) {
        return itemId != null && spellbooks.containsKey(itemId);
    }

    public List<String> getSpellbookSummaries(String itemId) {
        List<SpellDef> list = itemId != null ? spellbooks.get(itemId) : null;
        if (list == null || list.isEmpty()) return List.of();
        List<String> out = new ArrayList<>();
        for (SpellDef s : list) {
            out.add("  <gold>• " + s.displayName() + " <dark_gray>(" + (int) s.manaCost() + " Mana · Hồi " + s.cooldownSeconds() + "s)</dark_gray>");
        }
        return out;
    }

    public boolean cycleSpellbook(Player player, ItemStack item, String itemId) {
        List<SpellDef> list = spellbooks.get(itemId);
        if (list == null || list.isEmpty()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        int current = meta.getPersistentDataContainer().getOrDefault(selectedSpellKey, PersistentDataType.INTEGER, 0);
        int next = (current + 1) % list.size();
        meta.getPersistentDataContainer().set(selectedSpellKey, PersistentDataType.INTEGER, next);

        SpellDef selected = list.get(next);
        double totalCdr = getTotalCooldownReduction(player, item);
        long effCdMs = computeEffectiveCooldownMs(selected.cooldownSeconds(), totalCdr);
        String cdLabel = formatCooldownLabel(effCdMs);
        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        Component newLine = plugin.getMessages().parse("<yellow>▸ Phép đang chọn: " + selected.displayName()
                + " <dark_gray>(" + (int) selected.manaCost() + " Mana | " + cdLabel + "s)");
        boolean replaced = false;
        String plainPrefix = "▸ Phép đang chọn:";
        for (int i = 0; i < lore.size(); i++) {
            String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(lore.get(i));
            if (plain.contains(plainPrefix)) {
                lore.set(i, newLine);
                replaced = true;
                break;
            }
        }
        if (!replaced) lore.add(newLine);
        meta.lore(lore);
        item.setItemMeta(meta);
        if (plugin.getForgeManager() != null) {
            plugin.getForgeManager().refreshMagicEnhanceLore(item);
        }

        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.4f);
        plugin.getMessages().send(player, "spellbook-switched", Map.of(
                "spell", selected.displayName(),
                "mana", String.valueOf((int) selected.manaCost()),
                "cd", cdLabel
        ));
        return true;
    }

    public boolean castSpellbook(Player player, ItemStack item, String itemId) {
        if (!plugin.getCombatManager().checkWeaponChapterUnlocked(player, itemId, true)) {
            return true;
        }
        List<SpellDef> list = spellbooks.get(itemId);
        if (list == null || list.isEmpty()) return false;
        ItemMeta meta = item.getItemMeta();
        int idx = meta != null ? meta.getPersistentDataContainer().getOrDefault(selectedSpellKey, PersistentDataType.INTEGER, 0) : 0;
        idx = Math.max(0, Math.min(list.size() - 1, idx));
        SpellDef spell = list.get(idx);
        double powerMult = getSpellPowerMultiplier(player, item);
        return cast(player, spell.id(), spell.manaCost(), spell.cooldownSeconds(), item, () -> spell.effect().accept(player, powerMult));
    }

    public static long computeEffectiveCooldownMs(int baseCooldownSeconds, double totalCdr) {
        if (baseCooldownSeconds <= 0) return 0L;
        double clamped = Math.max(0.0, Math.min(MAX_COOLDOWN_REDUCTION, totalCdr));
        return Math.max(500L, Math.round(baseCooldownSeconds * 1000.0 * (1.0 - clamped)));
    }

    public static String formatCooldownLabel(long cooldownMs) {
        double sec = cooldownMs / 1000.0;
        if (Math.abs(sec - Math.rint(sec)) < 0.05) {
            return String.valueOf((long) Math.rint(sec));
        }
        return String.format(Locale.US, "%.1f", sec);
    }

    public double getTotalCooldownReduction(Player player, ItemStack castingItem) {
        double crownCdr = plugin.getCrownManager() != null ? plugin.getCrownManager().getCooldownReduction(player) : 0.0;
        double forgeCdr = (plugin.getForgeManager() != null && castingItem != null)
                ? plugin.getForgeManager().getCooldownReduction(castingItem)
                : 0.0;
        return Math.max(0.0, Math.min(MAX_COOLDOWN_REDUCTION, crownCdr + forgeCdr));
    }

    public double getSpellPowerMultiplier(Player player, ItemStack item) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int enhanceLevel = plugin.getForgeManager().getEnhanceLevel(item);
        double forgeMult = plugin.getForgeManager().getDamageMultiplier(enhanceLevel);
        double accMult = plugin.getAccessoryManager().getSpellPowerMultiplier(profile);
        double crownMult = 1.0 + plugin.getCrownManager().getBonusSpellPower(player);
        return forgeMult * accMult * crownMult;
    }

    public boolean tryUseManaElixir(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        double restore = plugin.getConfigManager().getConfig().getDouble("mana.elixir-restore-amount", 60.0);
        profile.setMana(profile.getMana() + restore);
        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.2f);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1.0, 0), 18, 0.5, 0.5, 0.5, 0.05);
        plugin.getMessages().send(player, "elixir-used", Map.of("amount", String.valueOf((int) restore)));
        sendManaActionBar(player, profile);
        return true;
    }

    public boolean trySummonBoss(Player player, BossVisualSpec spec) {
        return trySummonBoss(player, spec, false, null);
    }

    public boolean trySummonBoss(Player player, BossVisualSpec spec, boolean bypassRestrictions) {
        return trySummonBoss(player, spec, bypassRestrictions, null);
    }

    public boolean trySummonBoss(Player player, BossVisualSpec spec, boolean bypassRestrictions, String preValidatedInstanceKey) {
        if (!plugin.getMythicMobsHook().isAvailable()) {
            plugin.getMessages().send(player, "summon-no-mythicmobs");
            return false;
        }
        String instanceKey = preValidatedInstanceKey;
        if (instanceKey == null && !bypassRestrictions) {
            instanceKey = plugin.getDungeonBossManager().validateManualSummon(player, spec.mythicId());
            if (instanceKey == null) {
                return false;
            }
        }
        final String resolvedInstanceKey = instanceKey == null ? "" : instanceKey;

        int warmup = plugin.getConfigManager().getConfig().getInt("summon-ritual.warmup-seconds", 3);
        Location spawnLoc = player.getLocation().add(player.getLocation().getDirection().setY(0).normalize().multiply(4));
        spawnLoc.setY(player.getLocation().getY() + 0.5);

        plugin.getMessages().send(player, "summon-started", Map.of(
                "boss", spec.displayName(),
                "seconds", String.valueOf(warmup)
        ));

        final int totalTicks = Math.max(1, warmup) * 20;
        final int[] elapsed = {0};
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (!player.isOnline()) {
                task.cancel();
                return;
            }
            for (int i = 0; i < 16; i++) {
                double angle = (2 * Math.PI * i) / 16.0 + (elapsed[0] * 0.15);
                Location ring = spawnLoc.clone().add(Math.cos(angle) * 2.3, 0.2, Math.sin(angle) * 2.3);
                spawnLoc.getWorld().spawnParticle(spec.auraParticle(), ring, 2, 0, 0.1, 0, 0.01);
            }
            elapsed[0] += 5;
            if (elapsed[0] >= totalTicks) {
                task.cancel();
                Entity spawned = plugin.getMythicMobsHook().spawnMob(spec.mythicId(), spawnLoc);
                if (spawned != null) {
                    plugin.getBossVisualManager().applyBossVisuals(spec.mythicId(), spawned);
                    plugin.getDungeonBossManager().registerActiveBoss(spawned, spec.mythicId(), resolvedInstanceKey, player.getUniqueId());
                    spawnLoc.getWorld().playSound(spawnLoc, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.9f);
                    if (plugin.getConfigManager().getConfig().getBoolean("summon-ritual.broadcast-spawn", true)) {
                        Component msg = plugin.getMessages().parse(
                                plugin.getMessages().format("summon-broadcast", Map.of(
                                        "player", player.getName(),
                                        "boss", spec.displayName()
                                )));
                        Bukkit.broadcast(msg);
                    }
                }
            }
        }, 0L, 5L);
        return true;
    }

    public boolean tryCastWeaponSpell(Player player, ItemStack item, String itemId) {
        if (!plugin.getCombatManager().checkWeaponChapterUnlocked(player, itemId, true)) {
            return true;
        }
        double mult = getSpellPowerMultiplier(player, item);
        return switch (itemId) {
            case "et_blade_twilight" -> cast(player, "twilight_slash", 25, 4, item, () -> castTwilightSlash(player, mult));
            case "et_staff_lich" -> cast(player, "lich_firebolt", 20, 3, item, () -> castLichFirebolt(player, mult));
            case "et_scythe_reaper" -> cast(player, "reaper_whirl", 35, 5, item, () -> castReaperWhirl(player, mult));
            case "et_dagger_shadow" -> cast(player, "shadow_ambush", 25, 4, item, () -> castShadowAmbush(player));
            case "et_trident_aegir" -> cast(player, "aegir_maelstrom", 40, 5, item, () -> castAegirMaelstrom(player, mult));
            case "et_spear_valkyrie" -> cast(player, "valkyrie_lightning", 40, 5, item, () -> castValkyrieSpear(player, mult));
            case "et_greatsword_surtr" -> cast(player, "surtr_inferno", 45, 6, item, () -> castSurtrInferno(player, mult));
            case "et_hammer_mjolnir" -> cast(player, "mjolnir_thunder", 45, 6, item, () -> castMjolnirThunder(player, mult));
            case "et_greatsword_endless" -> cast(player, "endless_cataclysm", 50, 7, item, () -> castEndlessCataclysm(player, mult));
            // Retired legacy weapons (capped modest skills for existing owners)
            case "et_staff_frost" -> cast(player, "frost_nova", 35, 5, item, () -> castFrostNova(player, mult));
            case "et_blade_echo" -> cast(player, "sonic_echo", 40, 5, item, () -> castSonicEcho(player, mult));
            case "et_staff_snake" -> cast(player, "snake_venom", 30, 4, item, () -> castSnakeVenom(player, mult));
            case "et_gauntlet_titan" -> cast(player, "titan_quake", 35, 5, item, () -> castTitanQuake(player, mult));
            case "et_staff_anubis" -> cast(player, "anubis_beam", 40, 6, item, () -> castAnubisBeam(player, mult));
            default -> false;
        };
    }

    private boolean cast(Player player, String spellKey, double manaCost, int cooldownSeconds, ItemStack castingItem, Runnable effect) {
        long now = System.currentTimeMillis();
        Map<String, Long> map = cooldowns.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());
        long readyAt = map.getOrDefault(spellKey, 0L);
        if (now < readyAt) {
            long remMs = readyAt - now;
            String remText = remMs < 5000L
                    ? String.format(Locale.US, "%.1f", Math.max(0.1, remMs / 1000.0))
                    : String.valueOf(Math.max(1L, (remMs + 999) / 1000));
            plugin.getMessages().send(player, "spell-cooldown", Map.of("seconds", remText));
            return true;
        }

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (profile.getMana() < manaCost) {
            plugin.getMessages().send(player, "mana-not-enough", Map.of(
                    "cost", String.valueOf((int) manaCost),
                    "current", String.valueOf((int) profile.getMana())
            ));
            return true;
        }

        profile.setMana(profile.getMana() - manaCost);
        long effectiveCdMs = computeEffectiveCooldownMs(cooldownSeconds, getTotalCooldownReduction(player, castingItem));
        map.put(spellKey, now + effectiveCdMs);
        effect.run();
        sendManaActionBar(player, profile);
        return true;
    }

    private void castTwilightSlash(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.1f, 0.8f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 4; i++) {
            Location point = origin.clone().add(dir.clone().multiply(i * 0.85));
            player.getWorld().spawnParticle(Particle.WITCH, point, 8, 0.35, 0.35, 0.35, 0.02);
            damageNearbyUnique(player, point, 2.0, 8.0 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 20, 0), 0, hit);
        }
    }

    private void castLichFirebolt(Player player, double mult) {
        Location origin = player.getEyeLocation();
        SmallFireball fb = player.launchProjectile(SmallFireball.class, origin.getDirection().multiply(1.45));
        fb.setYield(0f);
        fb.setIsIncendiary(false);
        fb.getPersistentDataContainer().set(spellProjDmgKey, PersistentDataType.DOUBLE, 9.0 * mult);
        fb.getPersistentDataContainer().set(spellProjWitherKey, PersistentDataType.INTEGER, 60);
        player.playSound(origin, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.9f);
        player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, origin, 15, 0.3, 0.3, 0.3, 0.04);
    }

    private void castReaperWhirl(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.1f, 0.65f);
        player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, center.clone().add(0, 1.0, 0), 8, 2.5, 0.3, 2.5, 0);
        player.getWorld().spawnParticle(Particle.CRIMSON_SPORE, center.clone().add(0, 1.0, 0), 65, 3.5, 0.8, 3.5, 0.05);
        double totalDealt = 0.0;
        for (Entity e : center.getWorld().getNearbyEntities(center, 4.5, 3.5, 4.5)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity target) {
                double before = target.getHealth();
                target.damage(10.0 * mult, player);
                double dealt = Math.max(0.0, before - target.getHealth());
                totalDealt += dealt;
            }
        }
        double healAmt = Math.min(6.0 * mult, totalDealt * 0.25);
        var maxHp = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if (maxHp != null && healAmt > 0.1 && plugin.getCombatManager().isSafeToHeal(player)) {
            player.setHealth(Math.min(maxHp.getValue(), player.getHealth() + healAmt));
        }
    }

    private void castShadowAmbush(Player player) {
        Vector dash = player.getLocation().getDirection().setY(0.15).normalize().multiply(1.55);
        player.setVelocity(dash);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 60, 0, true, false));
        plugin.getCombatManager().grantShadowAmbush(player.getUniqueId(), 4500L);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.4f);
        player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1.0, 0), 30, 0.5, 0.6, 0.5, 0.05);
    }

    private void castAegirMaelstrom(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ITEM_TRIDENT_RIPTIDE_3, 1.0f, 1.0f);
        player.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 1.0, 0), 80, 4.0, 1.2, 4.0, 0.06);
        for (Entity e : center.getWorld().getNearbyEntities(center, 4.0, 3.5, 4.0)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity le) {
                Vector pull = center.toVector().subtract(le.getLocation().toVector());
                if (pull.lengthSquared() > 0.05) {
                    le.setVelocity(pull.normalize().multiply(0.9));
                }
                le.damage(8.0 * mult, player);
                le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
            }
        }
    }

    private void castValkyrieSpear(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ITEM_TRIDENT_THROW, 1.1f, 1.1f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 8; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i));
            player.getWorld().spawnParticle(Particle.END_ROD, pt, 6, 0.25, 0.25, 0.25, 0.02);
            damageNearbyUnique(player, pt, 1.8, 12.0 * mult, null, 0, hit);
        }
    }

    private void castSurtrInferno(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1.0f, 0.9f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 9; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i * 0.9));
            player.getWorld().spawnParticle(Particle.FLAME, pt, 16, 0.5, 0.4, 0.5, 0.04);
            damageNearbyUnique(player, pt, 2.3, 12.0 * mult, null, 60, hit);
        }
    }

    private void castMjolnirThunder(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.05f);
        for (Entity e : center.getWorld().getNearbyEntities(center, 5.0, 4.0, 5.0)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity le) {
                le.getWorld().strikeLightningEffect(le.getLocation());
                le.damage(12.0 * mult, player);
                le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, 4));
                le.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 20, 1));
                Vector kb = le.getLocation().toVector().subtract(center.toVector());
                if (kb.lengthSquared() > 0.01) {
                    le.setVelocity(kb.setY(0).normalize().multiply(0.95).setY(0.3));
                }
            }
        }
    }

    private void castEndlessCataclysm(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.9f, 1.4f);
        player.getWorld().spawnParticle(Particle.DRAGON_BREATH, center.clone().add(0, 1.2, 0), 120, 5.5, 1.5, 5.5, 0.08);
        player.getWorld().spawnParticle(Particle.END_ROD, center.clone().add(0, 1.2, 0), 50, 4.5, 1.5, 4.5, 0.1);
        int hitCount = 0;
        for (Entity e : center.getWorld().getNearbyEntities(center, 6.0, 4.0, 6.0)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity target) {
                target.damage(18.0 * mult, player);
                hitCount++;
            }
        }
        if (hitCount > 0 && plugin.getCombatManager().isSafeToHeal(player)) {
            var maxHp = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
            if (maxHp != null) {
                player.setHealth(Math.min(maxHp.getValue(), player.getHealth() + Math.min(6.0, hitCount * 1.0)));
            }
        }
    }

    // --- Retired legacy weapon skills (capped) ---
    private void castFrostNova(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.7f);
        player.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 1, 0), 75, 4.0, 1.2, 4.0, 0.05);
        damageNearbyEnemies(player, center, 5.0, 8.0 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 60, 1), 0);
    }

    private void castSonicEcho(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.9f, 1.15f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 10; i++) {
            Location point = origin.clone().add(dir.clone().multiply(i));
            player.getWorld().spawnParticle(Particle.SONIC_BOOM, point, 1, 0, 0, 0, 0);
            damageNearbyUnique(player, point, 2.0, 9.0 * mult, new PotionEffect(PotionEffectType.WEAKNESS, 60, 0), 0, hit);
        }
    }

    private void castSnakeVenom(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 1.2f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 9; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i * 0.9));
            player.getWorld().spawnParticle(Particle.ITEM_SLIME, pt, 10, 0.35, 0.35, 0.35, 0.02);
            damageNearbyUnique(player, pt, 2.0, 7.5 * mult, new PotionEffect(PotionEffectType.POISON, 60, 1), 0, hit);
        }
    }

    private void castTitanQuake(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.2f, 0.65f);
        player.getWorld().spawnParticle(Particle.EXPLOSION, center.clone().add(0, 0.5, 0), 4, 2.5, 0.3, 2.5, 0.02);
        for (Entity e : center.getWorld().getNearbyEntities(center, 5.0, 3.5, 5.0)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity le) {
                le.damage(9.0 * mult, player);
                Vector up = le.getLocation().toVector().subtract(center.toVector());
                if (up.lengthSquared() > 0.01) {
                    le.setVelocity(up.setY(0).normalize().multiply(0.95).setY(0.45));
                }
            }
        }
    }

    private void castAnubisBeam(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.35f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 10; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i));
            player.getWorld().spawnParticle(Particle.END_ROD, pt, 5, 0.2, 0.2, 0.2, 0.01);
            damageNearbyUnique(player, pt, 2.0, 8.5 * mult, new PotionEffect(PotionEffectType.WITHER, 60, 0), 0, hit);
        }
    }

    public static boolean isProtectedVillager(Entity e) {
        return e instanceof AbstractVillager || (e != null && isProtectedVillagerType(e.getType()));
    }

    public static boolean isProtectedVillagerType(EntityType type) {
        return type == EntityType.VILLAGER || type == EntityType.WANDERING_TRADER;
    }

    private boolean isValidEnemy(Player caster, Entity e) {
        if (!(e instanceof LivingEntity) || e instanceof Player || e.equals(caster)) return false;
        if (isProtectedVillager(e)) return false;
        return !plugin.getCompanionManager().isCompanionEntity(e);
    }

    private void damageNearbyUnique(Player caster, Location center, double radius, double damage, PotionEffect debuff, int igniteTicks, Set<UUID> alreadyHit) {
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (isValidEnemy(caster, e) && e instanceof LivingEntity target && alreadyHit.add(target.getUniqueId())) {
                target.damage(damage, caster);
                if (debuff != null) target.addPotionEffect(debuff);
                if (igniteTicks > 0) target.setFireTicks(Math.max(target.getFireTicks(), igniteTicks));
            }
        }
    }

    private void damageNearbyEnemies(Player caster, Location center, double radius, double damage, PotionEffect debuff, int igniteTicks) {
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (isValidEnemy(caster, e) && e instanceof LivingEntity target) {
                target.damage(damage, caster);
                if (debuff != null) {
                    target.addPotionEffect(debuff);
                }
                if (igniteTicks > 0) {
                    target.setFireTicks(Math.max(target.getFireTicks(), igniteTicks));
                }
            }
        }
    }
}
