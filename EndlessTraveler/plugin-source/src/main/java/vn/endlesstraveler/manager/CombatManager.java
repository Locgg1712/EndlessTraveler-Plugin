package vn.endlesstraveler.manager;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;

public class CombatManager implements Listener {
    private final EndlessTravelerPlugin plugin;
    private final Map<UUID, Integer> comboStep = new HashMap<>();
    private final Map<UUID, Long> lastComboTime = new HashMap<>();
    private final Map<UUID, Long> lastShieldRaise = new HashMap<>();
    private final Set<UUID> inComboSweep = new HashSet<>();

    public CombatManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onShieldRaise(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        if (main.getType() == Material.SHIELD || off.getType() == Material.SHIELD) {
            lastShieldRaise.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onCompanionTarget(EntityTargetLivingEntityEvent event) {
        if (plugin.getCompanionManager().isCompanionEntity(event.getEntity())
                && event.getTarget() instanceof Player) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        // Parry check when player blocks with shield
        if (event.getEntity() instanceof Player defender && defender.isBlocking()) {
            long raisedAt = lastShieldRaise.getOrDefault(defender.getUniqueId(), 0L);
            if (System.currentTimeMillis() - raisedAt <= 1000L && event.getDamager() instanceof LivingEntity attacker) {
                event.setDamage(event.getDamage() * 0.15);
                boolean hasAetherShield = plugin.getOraxenHook().matchesId(defender.getInventory().getItemInOffHand(), "et_shield_aether")
                        || plugin.getOraxenHook().matchesId(defender.getInventory().getItemInMainHand(), "et_shield_aether");
                boolean hasMedusaShield = plugin.getOraxenHook().matchesId(defender.getInventory().getItemInOffHand(), "et_shield_medusa")
                        || plugin.getOraxenHook().matchesId(defender.getInventory().getItemInMainHand(), "et_shield_medusa");
                double reflectDmg = hasAetherShield ? 10.0 : (hasMedusaShield ? 8.0 : 5.5);
                attacker.damage(reflectDmg, defender);
                if (hasMedusaShield) {
                    attacker.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.SLOWNESS, 80, 3));
                    attacker.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.WEAKNESS, 80, 1));
                }
                Vector kb = attacker.getLocation().toVector().subtract(defender.getLocation().toVector()).setY(0.25).normalize().multiply(0.95);
                attacker.setVelocity(kb);

                PlayerProfile defProfile = plugin.getDatabaseManager().getOrLoad(defender.getUniqueId(), defender.getName());
                defProfile.setMana(defProfile.getMana() + 15.0);
                plugin.getSpellManager().sendManaActionBar(defender, defProfile);

                defender.playSound(defender.getLocation(), hasMedusaShield ? Sound.BLOCK_STONE_HIT : Sound.BLOCK_ANVIL_LAND, 0.8f, 1.6f);
                defender.getWorld().spawnParticle(Particle.END_ROD, defender.getLocation().add(0, 1.2, 0), 16, 0.5, 0.4, 0.5, 0.08);
                plugin.getMessages().send(defender, "combat-parry");
                return;
            }
        }

        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (inComboSweep.contains(attacker.getUniqueId())) return;

        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        int enhanceLvl = plugin.getForgeManager().getEnhanceLevel(weapon);
        double damage = event.getDamage() + plugin.getForgeManager().getBonusMeleeDamage(enhanceLvl);

        // Better Combat style 3-hit combo on full/near-full swing
        if (isMeleeWeapon(weapon) && attacker.getAttackCooldown() >= 0.75f) {
            long now = System.currentTimeMillis();
            long prev = lastComboTime.getOrDefault(attacker.getUniqueId(), 0L);
            int step = (now - prev <= 2600L) ? (comboStep.getOrDefault(attacker.getUniqueId(), 0) % 3) + 1 : 1;
            comboStep.put(attacker.getUniqueId(), step);
            lastComboTime.put(attacker.getUniqueId(), now);

            Location hitLoc = target.getLocation().add(0, 1.0, 0);
            if (step == 1) {
                attacker.getWorld().spawnParticle(Particle.SWEEP_ATTACK, hitLoc, 1, 0.1, 0.1, 0.1, 0);
            } else if (step == 2) {
                damage *= 1.15;
                attacker.getWorld().spawnParticle(Particle.CRIT, hitLoc, 14, 0.4, 0.4, 0.4, 0.1);
                attacker.playSound(hitLoc, Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.9f, 1.2f);
            } else {
                damage *= 1.35;
                attacker.getWorld().spawnParticle(Particle.SWEEP_ATTACK, hitLoc, 3, 0.8, 0.2, 0.8, 0);
                attacker.getWorld().spawnParticle(Particle.END_ROD, hitLoc, 18, 1.2, 0.3, 1.2, 0.05);
                attacker.playSound(hitLoc, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.8f);

                // Sweep AOE around target
                double sweepDmg = damage * 0.6;
                inComboSweep.add(attacker.getUniqueId());
                try {
                    for (Entity e : hitLoc.getWorld().getNearbyEntities(hitLoc, 3.2, 2.2, 3.2)) {
                        if (e instanceof LivingEntity other && !other.equals(target)
                                && !(other instanceof Player)
                                && !plugin.getCompanionManager().isCompanionEntity(other)) {
                            other.damage(sweepDmg, attacker);
                        }
                    }
                } finally {
                    inComboSweep.remove(attacker.getUniqueId());
                }
            }
        }

        event.setDamage(damage);

        // Vampiric ring lifesteal
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(attacker.getUniqueId(), attacker.getName());
        if (plugin.getAccessoryManager().hasAccessory(profile, "et_ring_vampiric")) {
            double heal = Math.min(4.0, damage * 0.08);
            AttributeInstance maxHp = attacker.getAttribute(Attribute.MAX_HEALTH);
            if (maxHp != null && heal > 0.1) {
                attacker.setHealth(Math.min(maxHp.getValue(), attacker.getHealth() + heal));
            }
        }
    }

    private boolean isMeleeWeapon(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        String id = plugin.getOraxenHook().getItemId(item);
        if (id != null && (id.startsWith("et_blade_") || id.startsWith("et_spear_")
                || id.startsWith("et_greatsword_") || id.startsWith("et_staff_")
                || id.startsWith("et_scythe_") || id.startsWith("et_trident_")
                || id.startsWith("et_hammer_") || id.startsWith("et_dagger_")
                || id.startsWith("et_gauntlet_"))) {
            return true;
        }
        String mat = item.getType().name();
        return mat.endsWith("_SWORD") || mat.endsWith("_AXE")
                || item.getType() == Material.TRIDENT || item.getType() == Material.MACE;
    }

    public void cleanup(UUID uuid) {
        comboStep.remove(uuid);
        lastComboTime.remove(uuid);
        lastShieldRaise.remove(uuid);
        inComboSweep.remove(uuid);
    }
}
