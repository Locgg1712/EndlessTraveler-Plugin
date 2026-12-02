package vn.endlesstraveler.manager;

import net.kyori.adventure.title.Title;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.PlayerProfile;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class ElementManager implements Listener {
    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey elemArmorKey;
    private final NamespacedKey elemSpeedKey;
    private final Map<String, ElementType> bossElements = new HashMap<>();
    private final Map<UUID, Long> hintCooldown = new HashMap<>();

    public ElementManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.elemArmorKey = new NamespacedKey(plugin, "et_elem_armor");
        this.elemSpeedKey = new NamespacedKey(plugin, "et_elem_spd");
        registerBossElements();
    }

    private void registerBossElements() {
        bossElements.put("ET_FireDragon", ElementType.FIRE);
        bossElements.put("ET_SunSpirit", ElementType.FIRE);
        bossElements.put("ET_FrostfireLord", ElementType.FIRE);
        bossElements.put("ET_HoneyQueen", ElementType.FIRE);

        bossElements.put("ET_FrostDragon", ElementType.WATER);
        bossElements.put("ET_SnowQueen", ElementType.WATER);
        bossElements.put("ET_KingSlime", ElementType.WATER);

        bossElements.put("ET_ForestGuardian", ElementType.EARTH);
        bossElements.put("ET_TwilightNaga", ElementType.EARTH);
        bossElements.put("ET_Wroughtnaut", ElementType.EARTH);
        bossElements.put("ET_ForgottenGuardian", ElementType.EARTH);

        bossElements.put("ET_ValkyrieQueen", ElementType.WIND);
        bossElements.put("ET_StarlightGolem", ElementType.WIND);

        bossElements.put("ET_TwilightLich", ElementType.DARKNESS);
        bossElements.put("ET_AncientEcho", ElementType.DARKNESS);
        bossElements.put("ET_CellWarden", ElementType.DARKNESS);
        bossElements.put("ET_PumpkinLord", ElementType.DARKNESS);
        bossElements.put("ET_EndlessOverlord", ElementType.DARKNESS);
    }

    public ElementType ensureAssigned(Player player, PlayerProfile profile, boolean announce) {
        ElementType current = ElementType.fromString(profile.getElementType());
        if (current.isPlayable()) {
            return current;
        }
        ElementType rolled = ElementType.randomPlayable();
        profile.setElementType(rolled.name());
        applyPassiveStats(player, profile);
        if (announce && player.isOnline()) {
            player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.2f);
            plugin.getMessages().send(player, "element-assigned", Map.of(
                    "element", rolled.coloredName(),
                    "passive", rolled.passiveSummary()
            ));
        }
        return rolled;
    }

    public ElementType rerollRandom(Player player, PlayerProfile profile) {
        ElementType current = ElementType.fromString(profile.getElementType());
        ElementType[] pool = ElementType.playableValues();
        List<ElementType> candidates = new ArrayList<>();
        for (ElementType t : pool) {
            if (t != current) candidates.add(t);
        }
        ElementType next = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        setElement(player, profile, next);
        return next;
    }

    public void setElement(Player player, PlayerProfile profile, ElementType target) {
        if (target == null || !target.isPlayable()) return;
        profile.setElementType(target.name());
        applyPassiveStats(player, profile);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.2f);
        player.getWorld().spawnParticle(target.particle(), player.getLocation().add(0, 1.2, 0), 32, 0.6, 0.7, 0.6, 0.06);
        player.showTitle(Title.title(
                plugin.getMessages().parse(target.coloredName()),
                plugin.getMessages().parse("<gray>" + target.passiveSummary() + "</gray>"),
                Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(2200), Duration.ofMillis(500))
        ));
        plugin.getMessages().send(player, "element-changed", Map.of(
                "element", target.coloredName(),
                "passive", target.passiveSummary()
        ));
    }

    public void applyPassiveStats(Player player, PlayerProfile profile) {
        ElementType elem = ElementType.fromString(profile.getElementType());
        applyAttribute(player.getAttribute(Attribute.ARMOR), elemArmorKey,
                elem == ElementType.EARTH ? 2.0 : 0.0, AttributeModifier.Operation.ADD_NUMBER);
        applyAttribute(player.getAttribute(Attribute.MOVEMENT_SPEED), elemSpeedKey,
                elem == ElementType.WIND ? 0.06 : 0.0, AttributeModifier.Operation.ADD_SCALAR);
    }

    private void applyAttribute(AttributeInstance attr, NamespacedKey key, double val, AttributeModifier.Operation op) {
        if (attr == null) return;
        attr.removeModifier(key);
        if (Math.abs(val) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(key, val, op));
        }
    }

    public double getBonusManaRegen(Player player, PlayerProfile profile) {
        ElementType elem = ElementType.fromString(profile.getElementType());
        if (elem == ElementType.WATER && (player.isInWater() || player.isInRain())) {
            return 1.2;
        }
        return 0.0;
    }

    public ElementType getEntityElement(LivingEntity entity) {
        if (entity == null) return ElementType.NONE;
        if (entity instanceof Player p) {
            PlayerProfile prof = plugin.getDatabaseManager().getOrLoad(p.getUniqueId(), p.getName());
            return ensureAssigned(p, prof, false);
        }
        String bossId = plugin.getBossVisualManager().getBossId(entity);
        if (bossId != null) {
            return bossElements.getOrDefault(bossId, ElementType.DARKNESS);
        }
        return mapVanillaMobElement(entity.getType());
    }

    private ElementType mapVanillaMobElement(EntityType type) {
        return switch (type) {
            case BLAZE, MAGMA_CUBE, GHAST, PIGLIN, PIGLIN_BRUTE, ZOMBIFIED_PIGLIN, HOGLIN, ZOGLIN, STRIDER -> ElementType.FIRE;
            case DROWNED, GUARDIAN, ELDER_GUARDIAN, SLIME, SQUID, GLOW_SQUID, DOLPHIN, TURTLE, AXOLOTL, STRAY, SNOW_GOLEM, POLAR_BEAR -> ElementType.WATER;
            case IRON_GOLEM, SPIDER, CAVE_SPIDER, CREEPER, SILVERFISH, RAVAGER, SNIFFER -> ElementType.EARTH;
            case PHANTOM, BREEZE, VEX, BEE, PARROT, ALLAY, BAT -> ElementType.WIND;
            case ZOMBIE, ZOMBIE_VILLAGER, HUSK, SKELETON, WITHER_SKELETON, WITHER, ENDERMAN, ENDERMITE, SHULKER, ENDER_DRAGON, WARDEN, WITCH, BOGGED, CREAKING -> ElementType.DARKNESS;
            default -> ElementType.NONE;
        };
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity defender)) return;
        if (plugin.getCompanionManager().isCompanionEntity(defender)) return;

        LivingEntity attacker = null;
        if (event.getDamager() instanceof LivingEntity le) {
            attacker = le;
        } else if (event.getDamager() instanceof Projectile proj && proj.getShooter() instanceof LivingEntity le) {
            attacker = le;
        }
        if (attacker == null || attacker.equals(defender)) return;
        if (plugin.getCompanionManager().isCompanionEntity(attacker)) return;

        ElementType atkElem = getEntityElement(attacker);
        ElementType defElem = getEntityElement(defender);
        double mult = atkElem.damageMultiplierAgainst(defElem);

        if (attacker instanceof Player player) {
            if (atkElem == ElementType.FIRE && defender.getFireTicks() > 0) {
                mult *= 1.06;
            } else if (atkElem == ElementType.DARKNESS && player.getLocation().getBlock().getLightLevel() <= 7) {
                mult *= 1.10;
            }
        }

        if (defender instanceof Player defPlayer && plugin.getBossVisualManager().getBossId(attacker) != null) {
            mult = Math.min(mult, 1.10);
            PlayerProfile defProfile = plugin.getDatabaseManager().getOrLoad(defPlayer.getUniqueId(), defPlayer.getName());
            if (plugin.getAccessoryManager().hasChronicleRelic(defProfile)) {
                mult = Math.min(mult, 1.00);
            }
        }

        if (Math.abs(mult - 1.0) > 0.001) {
            event.setDamage(event.getDamage() * mult);
        }

        if (mult >= 1.15 && atkElem.isPlayable()) {
            defender.getWorld().spawnParticle(atkElem.particle(), defender.getLocation().add(0, 1.0, 0), 8, 0.3, 0.35, 0.3, 0.02);
        }

        // Throttled chat hint only for meaningful fights (Bosses or PvP), never touching ActionBar
        if (attacker instanceof Player p && (defender instanceof Player || plugin.getBossVisualManager().getBossId(defender) != null)) {
            if (mult >= 1.15 || mult <= 0.85) {
                long now = System.currentTimeMillis();
                long last = hintCooldown.getOrDefault(p.getUniqueId(), 0L);
                if (now - last >= 12000L) {
                    hintCooldown.put(p.getUniqueId(), now);
                    String pct = Math.round(mult * 100) + "%";
                    plugin.getMessages().send(p, mult >= 1.15 ? "element-advantage" : "element-disadvantage", Map.of(
                            "atk", atkElem.coloredName(),
                            "def", defElem.coloredName(),
                            "pct", pct
                    ));
                }
            }
        }
    }

    public void cleanup(UUID uuid) {
        hintCooldown.remove(uuid);
    }
}
