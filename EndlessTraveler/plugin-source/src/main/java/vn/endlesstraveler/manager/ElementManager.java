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
import vn.endlesstraveler.model.OriginType;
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

    public boolean isDualElementEligible(PlayerProfile profile) {
        return profile != null && OriginType.fromString(profile.getOriginType()) == OriginType.HUMAN;
    }

    public ElementType getSecondaryElement(PlayerProfile profile) {
        if (!isDualElementEligible(profile)) return ElementType.NONE;
        ElementType primary = ElementType.fromString(profile.getElementType());
        ElementType secondary = ElementType.fromString(profile.getSecondaryElementType());
        if (!secondary.isPlayable() || secondary == primary) return ElementType.NONE;
        return secondary;
    }

    public List<ElementType> getActiveElements(Player player, PlayerProfile profile) {
        ElementType primary = ensureAssigned(player, profile, false);
        ElementType secondary = getSecondaryElement(profile);
        if (secondary.isPlayable() && secondary != primary) {
            return List.of(primary, secondary);
        }
        return List.of(primary);
    }

    public String formatElementsDisplay(Player player, PlayerProfile profile) {
        ElementType primary = ensureAssigned(player, profile, false);
        ElementType secondary = getSecondaryElement(profile);
        if (secondary.isPlayable()) {
            return primary.coloredName() + " <gray>+</gray> " + secondary.coloredName();
        }
        return primary.coloredName();
    }

    public String formatElementsPlain(Player player, PlayerProfile profile) {
        ElementType primary = player != null ? ensureAssigned(player, profile, false) : ElementType.fromString(profile.getElementType());
        ElementType secondary = getSecondaryElement(profile);
        if (secondary.isPlayable()) {
            return primary.plainName() + " + " + secondary.plainName();
        }
        return primary.plainName();
    }

    public ElementType ensureAssigned(Player player, PlayerProfile profile, boolean announce) {
        ElementType current = ElementType.fromString(profile.getElementType());
        if (current.isPlayable()) {
            return current;
        }
        ElementType rolled = ElementType.randomPlayable();
        profile.setElementType(rolled.name());
        applyPassiveStats(player, profile);
        if (announce && player != null && player.isOnline()) {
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
        plugin.getMessages().showScaledBanner(
                player,
                profile,
                target.coloredName() + " <dark_gray>·</dark_gray> <gray>" + target.passiveSummary() + "</gray>",
                false,
                Duration.ofMillis(300), Duration.ofMillis(2200), Duration.ofMillis(500)
        );
        plugin.getMessages().send(player, "element-changed", Map.of(
                "element", target.coloredName(),
                "passive", target.passiveSummary()
        ));
    }

    public void setSecondaryElement(Player player, PlayerProfile profile, ElementType target) {
        if (!isDualElementEligible(profile) || target == null || !target.isPlayable()) return;
        ElementType primary = ensureAssigned(player, profile, false);
        if (target == primary) return;
        profile.setSecondaryElementType(target.name());
        applyPassiveStats(player, profile);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.3f);
        player.getWorld().spawnParticle(target.particle(), player.getLocation().add(0, 1.2, 0), 32, 0.6, 0.7, 0.6, 0.06);
        plugin.getMessages().showScaledBanner(
                player,
                profile,
                formatElementsDisplay(player, profile) + " <dark_gray>·</dark_gray> <gold>Song Hệ Nhân Loại</gold>",
                false,
                Duration.ofMillis(300), Duration.ofMillis(2400), Duration.ofMillis(500)
        );
        plugin.getMessages().send(player, "element-secondary-changed", Map.of(
                "element", target.coloredName(),
                "passive", target.passiveSummary()
        ));
    }

    public void setElementForHuman(Player player, PlayerProfile profile, ElementType newPrimary) {
        if (newPrimary == null || !newPrimary.isPlayable()) return;
        if (!isDualElementEligible(profile)) {
            setElement(player, profile, newPrimary);
            return;
        }
        ElementType oldSec = getSecondaryElement(profile);
        profile.setElementType(newPrimary.name());
        if (!oldSec.isPlayable() || oldSec == newPrimary) {
            List<ElementType> others = new ArrayList<>();
            for (ElementType t : ElementType.playableValues()) {
                if (t != newPrimary) others.add(t);
            }
            oldSec = others.get(ThreadLocalRandom.current().nextInt(others.size()));
            profile.setSecondaryElementType(oldSec.name());
        }
        applyPassiveStats(player, profile);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.95f, 1.25f);
        player.getWorld().spawnParticle(newPrimary.particle(), player.getLocation().add(0, 1.2, 0), 24, 0.6, 0.7, 0.6, 0.06);
        player.getWorld().spawnParticle(oldSec.particle(), player.getLocation().add(0, 1.2, 0), 24, 0.6, 0.7, 0.6, 0.06);
        String combined = formatElementsDisplay(player, profile);
        plugin.getMessages().showScaledBanner(
                player,
                profile,
                combined + " <dark_gray>·</dark_gray> <gold>Song Hệ Nhân Loại</gold>",
                false,
                Duration.ofMillis(300), Duration.ofMillis(2500), Duration.ofMillis(500)
        );
        plugin.getMessages().send(player, "element-dual-changed", Map.of("elements", combined));
    }

    public static ElementType rollDistinctElement(ElementType... excluded) {
        Set<ElementType> skip = new HashSet<>();
        if (excluded != null) {
            for (ElementType e : excluded) {
                if (e != null && e.isPlayable()) skip.add(e);
            }
        }
        List<ElementType> candidates = new ArrayList<>();
        for (ElementType t : ElementType.playableValues()) {
            if (!skip.contains(t)) {
                candidates.add(t);
            }
        }
        if (candidates.isEmpty()) {
            ElementType firstExcl = (excluded != null && excluded.length > 0) ? excluded[0] : ElementType.NONE;
            for (ElementType t : ElementType.playableValues()) {
                if (t != firstExcl) candidates.add(t);
            }
        }
        if (candidates.isEmpty()) {
            return ElementType.randomPlayable();
        }
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    public void awakenRandomSecondary(Player player, PlayerProfile profile) {
        if (!isDualElementEligible(profile)) return;
        ElementType primary = ensureAssigned(player, profile, false);
        ElementType rolled = rollDistinctElement(primary);
        profile.setSecondaryElementType(rolled.name());
        announceDualChange(player, profile, primary, rolled);
    }

    public void rerollPrimaryForHuman(Player player, PlayerProfile profile) {
        if (!isDualElementEligible(profile)) {
            rerollRandom(player, profile);
            return;
        }
        ElementType primary = ensureAssigned(player, profile, false);
        ElementType secondary = getSecondaryElement(profile);
        if (!secondary.isPlayable()) {
            awakenRandomSecondary(player, profile);
            return;
        }
        ElementType nextPrimary = rollDistinctElement(primary, secondary);
        profile.setElementType(nextPrimary.name());
        announceDualChange(player, profile, nextPrimary, secondary);
    }

    public void rerollSecondaryForHuman(Player player, PlayerProfile profile) {
        if (!isDualElementEligible(profile)) return;
        ElementType primary = ensureAssigned(player, profile, false);
        ElementType secondary = getSecondaryElement(profile);
        if (!secondary.isPlayable()) {
            awakenRandomSecondary(player, profile);
            return;
        }
        ElementType nextSecondary = rollDistinctElement(secondary, primary);
        profile.setSecondaryElementType(nextSecondary.name());
        announceDualChange(player, profile, primary, nextSecondary);
    }

    public void rerollDualRandom(Player player, PlayerProfile profile) {
        if (!isDualElementEligible(profile)) {
            rerollRandom(player, profile);
            return;
        }
        ElementType cur1 = ElementType.fromString(profile.getElementType());
        ElementType cur2 = getSecondaryElement(profile);
        List<ElementType> pool = new ArrayList<>(Arrays.asList(ElementType.playableValues()));
        Collections.shuffle(pool, ThreadLocalRandom.current());
        ElementType first = pool.get(0);
        ElementType second = pool.get(1);
        if ((first == cur1 && second == cur2) || (first == cur2 && second == cur1)) {
            second = pool.get(2);
        }
        profile.setElementType(first.name());
        profile.setSecondaryElementType(second.name());
        announceDualChange(player, profile, first, second);
    }

    private void announceDualChange(Player player, PlayerProfile profile, ElementType first, ElementType second) {
        applyPassiveStats(player, profile);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.95f, 1.25f);
        player.getWorld().spawnParticle(first.particle(), player.getLocation().add(0, 1.2, 0), 24, 0.6, 0.7, 0.6, 0.06);
        player.getWorld().spawnParticle(second.particle(), player.getLocation().add(0, 1.2, 0), 24, 0.6, 0.7, 0.6, 0.06);
        String combined = formatElementsDisplay(player, profile);
        plugin.getMessages().showScaledBanner(
                player,
                profile,
                combined + " <dark_gray>·</dark_gray> <gold>Song Hệ Nhân Loại</gold>",
                false,
                Duration.ofMillis(300), Duration.ofMillis(2500), Duration.ofMillis(500)
        );
        plugin.getMessages().send(player, "element-dual-changed", Map.of("elements", combined));
    }

    public void applyPassiveStats(Player player, PlayerProfile profile) {
        if (player == null || profile == null) return;
        List<ElementType> active = getActiveElements(player, profile);
        boolean hasEarth = active.contains(ElementType.EARTH);
        boolean hasWind = active.contains(ElementType.WIND);
        applyAttribute(player.getAttribute(Attribute.ARMOR), elemArmorKey,
                hasEarth ? 2.0 : 0.0, AttributeModifier.Operation.ADD_NUMBER);
        applyAttribute(player.getAttribute(Attribute.MOVEMENT_SPEED), elemSpeedKey,
                hasWind ? 0.06 : 0.0, AttributeModifier.Operation.ADD_SCALAR);
    }

    private void applyAttribute(AttributeInstance attr, NamespacedKey key, double val, AttributeModifier.Operation op) {
        if (attr == null) return;
        attr.removeModifier(key);
        if (Math.abs(val) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(key, val, op));
        }
    }

    public double getBonusManaRegen(Player player, PlayerProfile profile) {
        List<ElementType> active = getActiveElements(player, profile);
        if (active.contains(ElementType.WATER) && (player.isInWater() || player.isInRain())) {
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

    private List<ElementType> getEntityElements(LivingEntity entity) {
        if (entity instanceof Player p) {
            PlayerProfile prof = plugin.getDatabaseManager().getOrLoad(p.getUniqueId(), p.getName());
            return getActiveElements(p, prof);
        }
        return List.of(getEntityElement(entity));
    }

    public static double computeMultiElementMultiplier(List<ElementType> atkElems, List<ElementType> defElems,
                                                       boolean targetBurning, boolean darkArea) {
        double bestMult = 0.0;
        for (ElementType atk : atkElems) {
            double againstDef = Double.MAX_VALUE;
            for (ElementType def : defElems) {
                againstDef = Math.min(againstDef, atk.damageMultiplierAgainst(def));
            }
            if (againstDef == Double.MAX_VALUE) againstDef = 1.0;
            if (atk == ElementType.FIRE && targetBurning) {
                againstDef *= 1.06;
            } else if (atk == ElementType.DARKNESS && darkArea) {
                againstDef *= 1.10;
            }
            if (againstDef > bestMult) {
                bestMult = againstDef;
            }
        }
        return bestMult > 0.0 ? bestMult : 1.0;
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

        List<ElementType> atkElems = getEntityElements(attacker);
        List<ElementType> defElems = getEntityElements(defender);

        boolean burning = attacker instanceof Player && defender.getFireTicks() > 0;
        boolean dark = attacker instanceof Player pAtk && pAtk.getLocation().getBlock().getLightLevel() <= 7;

        ElementType bestAtkElem = atkElems.get(0);
        double bestMult = -1.0;
        for (ElementType atk : atkElems) {
            double m = computeMultiElementMultiplier(List.of(atk), defElems, burning, dark);
            if (m > bestMult) {
                bestMult = m;
                bestAtkElem = atk;
            }
        }
        double mult = bestMult > 0.0 ? bestMult : 1.0;

        if (defender instanceof Player defP && plugin.getCookingManager() != null) {
            double foodElemRes = plugin.getCookingManager().getActiveElementalResistPct(defP.getUniqueId());
            if (foodElemRes > 0.001) {
                mult *= (1.0 - Math.min(0.15, foodElemRes));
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

        if (mult >= 1.15 && bestAtkElem.isPlayable()) {
            defender.getWorld().spawnParticle(bestAtkElem.particle(), defender.getLocation().add(0, 1.0, 0), 8, 0.3, 0.35, 0.3, 0.02);
        }

        ElementType primaryDef = defElems.get(0);
        if (attacker instanceof Player p && (defender instanceof Player || plugin.getBossVisualManager().getBossId(defender) != null)) {
            if (mult >= 1.15 || mult <= 0.85) {
                long now = System.currentTimeMillis();
                long last = hintCooldown.getOrDefault(p.getUniqueId(), 0L);
                if (now - last >= 12000L) {
                    hintCooldown.put(p.getUniqueId(), now);
                    String pct = Math.round(mult * 100) + "%";
                    plugin.getMessages().send(p, mult >= 1.15 ? "element-advantage" : "element-disadvantage", Map.of(
                            "atk", bestAtkElem.coloredName(),
                            "def", primaryDef.coloredName(),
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
