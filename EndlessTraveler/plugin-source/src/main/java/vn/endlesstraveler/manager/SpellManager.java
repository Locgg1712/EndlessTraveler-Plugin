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
    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();
    private final NamespacedKey selectedSpellKey;
    private final Map<String, List<SpellDef>> spellbooks = new LinkedHashMap<>();
    private BukkitTask manaTask;

    public record SpellDef(String id, String displayName, double manaCost, int cooldownSeconds,
                           BiConsumer<Player, Double> effect) {}

    public SpellManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.selectedSpellKey = new NamespacedKey(plugin, "et_selected_spell");
        registerSpellbooks();
        startManaAndHudTask();
    }

    private void registerSpellbooks() {
        spellbooks.put("et_spellbook_fire", List.of(
                new SpellDef("fire_barrage", "<gold>Hỏa Cầu Liên Hoàn</gold>", 22, 3, (p, mult) -> {
                    Location eye = p.getEyeLocation();
                    Vector dir = eye.getDirection().normalize();
                    p.playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);
                    for (int i = -1; i <= 1; i++) {
                        Vector spread = dir.clone().rotateAroundY(i * 0.14);
                        SmallFireball fb = p.launchProjectile(SmallFireball.class, spread.multiply(1.4));
                        fb.setYield(0f);
                        fb.setIsIncendiary(false);
                    }
                }),
                new SpellDef("fire_ring", "<red>Vòng Lửa Hủy Diệt</red>", 35, 5, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 0.9f, 1.1f);
                    for (int i = 0; i < 24; i++) {
                        double a = (2 * Math.PI * i) / 24.0;
                        p.getWorld().spawnParticle(Particle.FLAME, c.clone().add(Math.cos(a) * 4.5, 0.8, Math.sin(a) * 4.5), 4, 0.1, 0.2, 0.1, 0.03);
                    }
                    damageNearbyEnemies(p, c, 5.5, 11.0 * mult, null, true);
                }),
                new SpellDef("fire_meteor", "<dark_red>Thiên Thạch Rực Cháy</dark_red>", 55, 8, (p, mult) -> {
                    Block target = p.getTargetBlockExact(26);
                    Location hit = target != null ? target.getLocation().add(0.5, 1.0, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(12));
                    hit.getWorld().playSound(hit, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.85f);
                    hit.getWorld().spawnParticle(Particle.EXPLOSION, hit, 6, 1.5, 1.0, 1.5, 0.05);
                    hit.getWorld().spawnParticle(Particle.FLAME, hit, 90, 2.5, 1.5, 2.5, 0.1);
                    damageNearbyEnemies(p, hit, 5.0, 18.0 * mult, null, true);
                })
        ));

        spellbooks.put("et_spellbook_frost", List.of(
                new SpellDef("frost_lance", "<aqua>Băng Thương</aqua>", 20, 3, (p, mult) -> {
                    Location origin = p.getEyeLocation();
                    Vector dir = origin.getDirection().normalize();
                    p.playSound(origin, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.4f);
                    for (int i = 1; i <= 12; i++) {
                        Location pt = origin.clone().add(dir.clone().multiply(i * 0.9));
                        p.getWorld().spawnParticle(Particle.SNOWFLAKE, pt, 8, 0.25, 0.25, 0.25, 0.01);
                        damageNearbyEnemies(p, pt, 1.8, 9.5 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 80, 1), false);
                    }
                }),
                new SpellDef("frost_nova_book", "<aqua>Bão Tuyết Cực Hàn</aqua>", 38, 6, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.65f);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, c.clone().add(0, 1.0, 0), 110, 5.0, 1.5, 5.0, 0.05);
                    damageNearbyEnemies(p, c, 6.5, 13.5 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 120, 2), false);
                }),
                new SpellDef("frost_aegis", "<white>Giáp Băng Hộ Thân</white>", 40, 9, (p, mult) -> {
                    p.playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.1f, 1.3f);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, p.getLocation().add(0, 1.0, 0), 45, 0.8, 1.0, 0.8, 0.04);
                    int amp = mult >= 1.25 ? 2 : 1;
                    p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 240, amp));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0));
                })
        ));

        spellbooks.put("et_spellbook_lightning", List.of(
                new SpellDef("thunder_bolt", "<yellow>Tia Sét Nhanh</yellow>", 24, 3, (p, mult) -> {
                    Block b = p.getTargetBlockExact(26);
                    Location strike = b != null ? b.getLocation().add(0.5, 1.0, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(12));
                    strike.getWorld().strikeLightningEffect(strike);
                    strike.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, strike, 30, 1.0, 1.0, 1.0, 0.1);
                    damageNearbyEnemies(p, strike, 3.8, 13.0 * mult, null, false);
                }),
                new SpellDef("thunder_step", "<gold>Lôi Bộ Xung Kích</gold>", 28, 4, (p, mult) -> {
                    Vector dash = p.getLocation().getDirection().setY(0.18).normalize().multiply(1.45);
                    p.setVelocity(dash);
                    p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.6f);
                    p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, p.getLocation().add(0, 1, 0), 35, 0.6, 0.6, 0.6, 0.15);
                    damageNearbyEnemies(p, p.getLocation(), 3.8, 10.0 * mult, null, false);
                }),
                new SpellDef("thunder_storm", "<light_purple>Thiên Lôi Cuồng Bạo</light_purple>", 55, 8, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.9f);
                    for (Entity e : c.getWorld().getNearbyEntities(c, 9.0, 5.0, 9.0)) {
                        if (isValidEnemy(p, e) && e instanceof LivingEntity le) {
                            le.getWorld().strikeLightningEffect(le.getLocation());
                            le.damage(16.5 * mult, p);
                        }
                    }
                })
        ));

        spellbooks.put("et_spellbook_void", List.of(
                new SpellDef("void_blink", "<light_purple>Dịch Chuyển Bóng Tối</light_purple>", 22, 4, (p, mult) -> {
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
                    center.getWorld().spawnParticle(Particle.PORTAL, center, 90, 2.0, 1.5, 2.0, 0.3);
                    for (Entity e : center.getWorld().getNearbyEntities(center, 7.5, 5.0, 7.5)) {
                        if (isValidEnemy(p, e) && e instanceof LivingEntity le) {
                            Vector pull = center.toVector().subtract(le.getLocation().toVector()).normalize().multiply(1.1);
                            le.setVelocity(pull);
                            le.damage(13.0 * mult, p);
                            le.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 1));
                        }
                    }
                }),
                new SpellDef("void_slash", "<blue>Sóng Âm Viễn Cổ</blue>", 40, 5, (p, mult) -> {
                    Location origin = p.getEyeLocation();
                    Vector dir = origin.getDirection().normalize();
                    p.playSound(origin, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.9f, 1.2f);
                    for (int i = 1; i <= 14; i++) {
                        Location pt = origin.clone().add(dir.clone().multiply(i));
                        p.getWorld().spawnParticle(Particle.SONIC_BOOM, pt, 1, 0, 0, 0, 0);
                        damageNearbyEnemies(p, pt, 2.2, 14.0 * mult, new PotionEffect(PotionEffectType.WEAKNESS, 80, 0), false);
                    }
                })
        ));

        spellbooks.put("et_spellbook_holy", List.of(
                new SpellDef("holy_heal", "<green>Thánh Quang Chữa Lành</green>", 25, 4, (p, mult) -> {
                    double maxHp = p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH) != null
                            ? p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue() : 20.0;
                    p.setHealth(Math.min(maxHp, p.getHealth() + 7.0 * mult));
                    p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);
                    p.getWorld().spawnParticle(Particle.HEART, p.getLocation().add(0, 1.5, 0), 12, 0.6, 0.5, 0.6, 0.05);
                }),
                new SpellDef("holy_circle", "<yellow>Vòng Tròn Ban Phước</yellow>", 42, 7, (p, mult) -> {
                    Location c = p.getLocation();
                    p.playSound(c, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.4f);
                    p.getWorld().spawnParticle(Particle.END_ROD, c.clone().add(0, 0.6, 0), 75, 4.0, 0.6, 4.0, 0.04);
                    for (Entity e : c.getWorld().getNearbyEntities(c, 6.0, 4.0, 6.0)) {
                        if (e instanceof Player ally) {
                            ally.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 1));
                            ally.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 0));
                        } else if (isValidEnemy(p, e) && e instanceof LivingEntity enemy) {
                            enemy.damage(10.0 * mult, p);
                        }
                    }
                }),
                new SpellDef("holy_judgement", "<aqua>Ánh Sáng Phán Quyết</aqua>", 52, 8, (p, mult) -> {
                    Block b = p.getTargetBlockExact(24);
                    Location hit = b != null ? b.getLocation().add(0.5, 0.5, 0.5)
                            : p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(10));
                    hit.getWorld().playSound(hit, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.2f, 1.3f);
                    hit.getWorld().spawnParticle(Particle.END_ROD, hit.clone().add(0, 2.0, 0), 100, 2.0, 2.5, 2.0, 0.08);
                    damageNearbyEnemies(p, hit, 5.5, 17.5 * mult, new PotionEffect(PotionEffectType.GLOWING, 120, 0), false);
                })
        ));
    }

    public void restartTask() {
        if (manaTask != null) {
            manaTask.cancel();
        }
        startManaAndHudTask();
    }

    private void startManaAndHudTask() {
        long period = Math.max(5L, plugin.getConfigManager().getConfig().getLong("mana.hud-update-ticks", 10L));
        this.manaTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double baseRegen = plugin.getConfigManager().getConfig().getDouble("mana.regen-per-second", 4.5);
            double scale = period / 20.0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                double bonusRegen = plugin.getAccessoryManager().getBonusManaRegen(profile)
                        + plugin.getCompanionManager().getBonusManaRegen(profile)
                        + plugin.getElementManager().getBonusManaRegen(player, profile)
                        + profile.getActiveFoodManaBonus();
                double regenStep = (baseRegen + bonusRegen) * scale;
                if (profile.getMana() < profile.getMaxMana()) {
                    profile.setMana(profile.getMana() + regenStep);
                }
                if (profile.isHudEnabled()) {
                    sendManaActionBar(player, profile);
                }
            }
        }, period, period);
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
        player.sendActionBar(plugin.getMessages().parse(formatManaBar(profile))
                .font(Key.key("endlesstraveler", "mana_hud")));
    }

    public void clearActionBar(Player player) {
        player.sendActionBar(Component.empty());
    }

    public boolean isSpellbook(String itemId) {
        return itemId != null && spellbooks.containsKey(itemId);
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
        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        Component newLine = plugin.getMessages().parse("<yellow>▸ Phép đang chọn: " + selected.displayName()
                + " <dark_gray>(" + (int) selected.manaCost() + " Mana | " + selected.cooldownSeconds() + "s)");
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

        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.4f);
        plugin.getMessages().send(player, "spellbook-switched", Map.of(
                "spell", selected.displayName(),
                "mana", String.valueOf((int) selected.manaCost()),
                "cd", String.valueOf(selected.cooldownSeconds())
        ));
        return true;
    }

    public boolean castSpellbook(Player player, ItemStack item, String itemId) {
        List<SpellDef> list = spellbooks.get(itemId);
        if (list == null || list.isEmpty()) return false;
        ItemMeta meta = item.getItemMeta();
        int idx = meta != null ? meta.getPersistentDataContainer().getOrDefault(selectedSpellKey, PersistentDataType.INTEGER, 0) : 0;
        idx = Math.max(0, Math.min(list.size() - 1, idx));
        SpellDef spell = list.get(idx);
        double powerMult = getSpellPowerMultiplier(player, item);
        return cast(player, spell.id(), spell.manaCost(), spell.cooldownSeconds(), () -> spell.effect().accept(player, powerMult));
    }

    public double getSpellPowerMultiplier(Player player, ItemStack item) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        int enhanceLevel = plugin.getForgeManager().getEnhanceLevel(item);
        double forgeMult = 1.0 + (enhanceLevel * 0.08);
        double accMult = plugin.getAccessoryManager().getSpellPowerMultiplier(profile);
        return forgeMult * accMult;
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
        if (!plugin.getMythicMobsHook().isAvailable()) {
            plugin.getMessages().send(player, "summon-no-mythicmobs");
            return false;
        }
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
        double mult = getSpellPowerMultiplier(player, item);
        return switch (itemId) {
            case "et_blade_twilight" -> cast(player, "twilight_slash", 25, 4, () -> castTwilightSlash(player, mult));
            case "et_staff_lich" -> cast(player, "lich_firebolt", 30, 3, () -> castLichFirebolt(player));
            case "et_staff_frost" -> cast(player, "frost_nova", 35, 5, () -> castFrostNova(player, mult));
            case "et_blade_echo" -> cast(player, "sonic_echo", 40, 5, () -> castSonicEcho(player, mult));
            case "et_spear_valkyrie" -> cast(player, "valkyrie_lightning", 45, 6, () -> castValkyrieLightning(player, mult));
            case "et_greatsword_endless" -> cast(player, "endless_cataclysm", 60, 8, () -> castEndlessCataclysm(player, mult));
            case "et_scythe_reaper" -> cast(player, "reaper_whirl", 35, 5, () -> castReaperWhirl(player, mult));
            case "et_greatsword_surtr" -> cast(player, "surtr_inferno", 45, 6, () -> castSurtrInferno(player, mult));
            case "et_trident_aegir" -> cast(player, "aegir_maelstrom", 40, 5, () -> castAegirMaelstrom(player, mult));
            case "et_hammer_mjolnir" -> cast(player, "mjolnir_thunder", 45, 6, () -> castMjolnirThunder(player, mult));
            case "et_dagger_shadow" -> cast(player, "shadow_ambush", 25, 4, () -> castShadowAmbush(player, mult));
            case "et_staff_snake" -> cast(player, "snake_venom", 30, 4, () -> castSnakeVenom(player, mult));
            case "et_gauntlet_titan" -> cast(player, "titan_quake", 35, 5, () -> castTitanQuake(player, mult));
            case "et_staff_anubis" -> cast(player, "anubis_beam", 40, 6, () -> castAnubisBeam(player, mult));
            default -> false;
        };
    }

    private boolean cast(Player player, String spellKey, double manaCost, int cooldownSeconds, Runnable effect) {
        long now = System.currentTimeMillis();
        Map<String, Long> map = cooldowns.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>());
        long readyAt = map.getOrDefault(spellKey, 0L);
        if (now < readyAt) {
            long rem = Math.max(1L, (readyAt - now + 999) / 1000);
            plugin.getMessages().send(player, "spell-cooldown", Map.of("seconds", String.valueOf(rem)));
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
        map.put(spellKey, now + cooldownSeconds * 1000L);
        effect.run();
        sendManaActionBar(player, profile);
        return true;
    }

    private void castTwilightSlash(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.1f, 0.8f);
        for (int i = 1; i <= 10; i++) {
            Location point = origin.clone().add(dir.clone().multiply(i * 0.9));
            player.getWorld().spawnParticle(Particle.WITCH, point, 8, 0.35, 0.35, 0.35, 0.02);
            damageNearbyEnemies(player, point, 2.0, 9.0 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 60, 1), false);
        }
    }

    private void castLichFirebolt(Player player) {
        Location origin = player.getEyeLocation();
        SmallFireball fb = player.launchProjectile(SmallFireball.class, origin.getDirection().multiply(1.45));
        fb.setYield(0f);
        fb.setIsIncendiary(false);
        player.playSound(origin, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.9f);
        player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, origin, 15, 0.3, 0.3, 0.3, 0.04);
    }

    private void castFrostNova(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.7f);
        player.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 1, 0), 90, 4.5, 1.2, 4.5, 0.05);
        damageNearbyEnemies(player, center, 6.0, 11.0 * mult, new PotionEffect(PotionEffectType.SLOWNESS, 100, 2), false);
    }

    private void castSonicEcho(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.15f);
        for (int i = 1; i <= 14; i++) {
            Location point = origin.clone().add(dir.clone().multiply(i));
            player.getWorld().spawnParticle(Particle.SONIC_BOOM, point, 1, 0, 0, 0, 0);
            damageNearbyEnemies(player, point, 2.2, 13.5 * mult, new PotionEffect(PotionEffectType.WEAKNESS, 80, 0), false);
        }
    }

    private void castValkyrieLightning(Player player, double mult) {
        var targetBlock = player.getTargetBlockExact(28);
        Location strike = targetBlock != null
                ? targetBlock.getLocation().add(0.5, 1.0, 0.5)
                : player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(14));
        strike.getWorld().strikeLightningEffect(strike);
        strike.getWorld().spawnParticle(Particle.END_ROD, strike, 40, 1.5, 1.5, 1.5, 0.1);
        damageNearbyEnemies(player, strike, 4.5, 16.0 * mult, null, false);
    }

    private void castEndlessCataclysm(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.9f, 1.4f);
        player.getWorld().spawnParticle(Particle.DRAGON_BREATH, center.clone().add(0, 1.2, 0), 120, 5.5, 1.5, 5.5, 0.08);
        player.getWorld().spawnParticle(Particle.END_ROD, center.clone().add(0, 1.2, 0), 50, 4.5, 1.5, 4.5, 0.1);
        damageNearbyEnemies(player, center, 7.5, 22.0 * mult, new PotionEffect(PotionEffectType.WITHER, 80, 1), false);
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 1));
    }

    private void castReaperWhirl(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.1f, 0.65f);
        player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, center.clone().add(0, 1.0, 0), 8, 2.5, 0.3, 2.5, 0);
        player.getWorld().spawnParticle(Particle.CRIMSON_SPORE, center.clone().add(0, 1.0, 0), 65, 3.5, 0.8, 3.5, 0.05);
        damageNearbyEnemies(player, center, 5.0, 14.0 * mult, new PotionEffect(PotionEffectType.WITHER, 80, 1), false);
        var maxHp = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if (maxHp != null) {
            player.setHealth(Math.min(maxHp.getValue(), player.getHealth() + 4.0 * mult));
        }
    }

    private void castSurtrInferno(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1.0f, 0.9f);
        for (int i = 1; i <= 11; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i * 0.9));
            player.getWorld().spawnParticle(Particle.FLAME, pt, 16, 0.5, 0.4, 0.5, 0.04);
            damageNearbyEnemies(player, pt, 2.5, 14.5 * mult, null, true);
        }
    }

    private void castAegirMaelstrom(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ITEM_TRIDENT_RIPTIDE_3, 1.0f, 1.0f);
        player.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 1.0, 0), 80, 4.5, 1.2, 4.5, 0.06);
        for (Entity e : center.getWorld().getNearbyEntities(center, 6.5, 4.0, 6.5)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity le) {
                Vector pull = center.toVector().subtract(le.getLocation().toVector()).normalize().multiply(0.95);
                le.setVelocity(pull);
                le.damage(13.5 * mult, player);
                le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 2));
            }
        }
    }

    private void castMjolnirThunder(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.05f);
        for (Entity e : center.getWorld().getNearbyEntities(center, 7.5, 4.5, 7.5)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity le) {
                le.getWorld().strikeLightningEffect(le.getLocation());
                le.damage(16.0 * mult, player);
                Vector kb = le.getLocation().toVector().subtract(center.toVector()).setY(0.35).normalize().multiply(1.0);
                le.setVelocity(kb);
            }
        }
    }

    private void castShadowAmbush(Player player, double mult) {
        Vector dash = player.getLocation().getDirection().setY(0.15).normalize().multiply(1.55);
        player.setVelocity(dash);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 40, 0, true, false));
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.4f);
        player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1.0, 0), 30, 0.5, 0.6, 0.5, 0.05);
        damageNearbyEnemies(player, player.getLocation(), 4.2, 12.0 * mult, null, false);
    }

    private void castSnakeVenom(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 1.2f);
        for (int i = 1; i <= 11; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i * 0.9));
            player.getWorld().spawnParticle(Particle.ITEM_SLIME, pt, 10, 0.35, 0.35, 0.35, 0.02);
            damageNearbyEnemies(player, pt, 2.2, 10.5 * mult, new PotionEffect(PotionEffectType.POISON, 100, 1), false);
        }
    }

    private void castTitanQuake(Player player, double mult) {
        Location center = player.getLocation();
        player.playSound(center, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.3f, 0.65f);
        player.getWorld().spawnParticle(Particle.EXPLOSION, center.clone().add(0, 0.5, 0), 4, 2.5, 0.3, 2.5, 0.02);
        for (Entity e : center.getWorld().getNearbyEntities(center, 6.0, 3.5, 6.0)) {
            if (isValidEnemy(player, e) && e instanceof LivingEntity le) {
                le.damage(14.5 * mult, player);
                Vector up = le.getLocation().toVector().subtract(center.toVector()).setY(0.65).normalize().multiply(1.1);
                le.setVelocity(up);
            }
        }
    }

    private void castAnubisBeam(Player player, double mult) {
        Location origin = player.getEyeLocation();
        Vector dir = origin.getDirection().normalize();
        player.playSound(origin, Sound.BLOCK_BEACON_ACTIVATE, 1.1f, 1.35f);
        for (int i = 1; i <= 13; i++) {
            Location pt = origin.clone().add(dir.clone().multiply(i));
            player.getWorld().spawnParticle(Particle.END_ROD, pt, 5, 0.2, 0.2, 0.2, 0.01);
            damageNearbyEnemies(player, pt, 2.2, 13.5 * mult, new PotionEffect(PotionEffectType.WITHER, 80, 0), false);
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 160, 0));
    }

    private boolean isValidEnemy(Player caster, Entity e) {
        if (!(e instanceof LivingEntity) || e instanceof Player || e.equals(caster)) return false;
        return !plugin.getCompanionManager().isCompanionEntity(e);
    }

    private void damageNearbyEnemies(Player caster, Location center, double radius, double damage, PotionEffect debuff, boolean ignite) {
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (isValidEnemy(caster, e) && e instanceof LivingEntity target) {
                target.damage(damage, caster);
                if (debuff != null) {
                    target.addPotionEffect(debuff);
                }
                if (ignite) {
                    target.setFireTicks(Math.max(target.getFireTicks(), 80));
                }
            }
        }
    }
}
