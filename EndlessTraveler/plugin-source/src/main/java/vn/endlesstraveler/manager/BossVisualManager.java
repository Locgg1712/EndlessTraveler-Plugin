package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.BossVisualSpec;

import java.util.*;

public class BossVisualManager {
    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey bossIdKey;
    private final Map<String, BossVisualSpec> specsByBoss = new LinkedHashMap<>();
    private final Map<String, BossVisualSpec> specsBySummonItem = new LinkedHashMap<>();

    public BossVisualManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.bossIdKey = new NamespacedKey(plugin, "et_boss_id");
        reload();
    }

    public void reload() {
        specsByBoss.clear();
        specsBySummonItem.clear();
        YamlConfiguration cfg = plugin.getConfigManager().getBosses();
        ConfigurationSection sec = cfg.getConfigurationSection("bosses");
        if (sec == null) return;

        for (String bossId : sec.getKeys(false)) {
            ConfigurationSection b = sec.getConfigurationSection(bossId);
            if (b == null) continue;
            Particle particle = Particle.FLAME;
            String pName = b.getString("aura-particle", "FLAME");
            try {
                particle = Particle.valueOf(pName.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
            BossVisualSpec spec = new BossVisualSpec(
                    bossId,
                    b.getString("display-name", bossId),
                    b.getDouble("scale", 1.0),
                    b.getString("helmet-oraxen-id", ""),
                    b.getString("mainhand-oraxen-id", ""),
                    b.getBoolean("glowing", false),
                    particle,
                    b.getString("summon-item-id", "")
            );
            specsByBoss.put(bossId, spec);
            if (!spec.summonItemId().isEmpty()) {
                specsBySummonItem.put(spec.summonItemId(), spec);
            }
        }
    }

    public BossVisualSpec getByBossId(String bossId) {
        return specsByBoss.get(bossId);
    }

    public BossVisualSpec getBySummonItem(String itemId) {
        return specsBySummonItem.get(itemId);
    }

    public Collection<String> getBossIds() {
        return specsByBoss.keySet();
    }

    public String getBossId(Entity entity) {
        if (entity == null) return null;
        return entity.getPersistentDataContainer().get(bossIdKey, PersistentDataType.STRING);
    }

    /**
     * Áp dụng ngoại hình 100% Offline-Mode Safe cho Boss MythicMobs:
     * Scale + Glowing + Vương Miện/Mặt Nạ 3D Oraxen + Vũ khí Oraxen + Aura Particle.
     */
    public void applyBossVisuals(String mythicId, Entity entity) {
        if (entity != null && mythicId != null) {
            entity.getPersistentDataContainer().set(bossIdKey, PersistentDataType.STRING, mythicId);
        }
        BossVisualSpec spec = specsByBoss.get(mythicId);
        if (spec == null || !(entity instanceof LivingEntity living)) return;

        if (spec.scale() != 1.0) {
            AttributeInstance scaleAttr = living.getAttribute(Attribute.SCALE);
            if (scaleAttr != null) {
                scaleAttr.setBaseValue(spec.scale());
            }
        }
        if (spec.glowing()) {
            living.setGlowing(true);
        }

        EntityEquipment equip = living.getEquipment();
        if (equip != null) {
            if (!spec.helmetOraxenId().isEmpty()) {
                ItemStack helmet = plugin.getOraxenHook().createItem(spec.helmetOraxenId(), 1);
                if (helmet != null) {
                    equip.setHelmet(helmet);
                    equip.setHelmetDropChance(0.0f);
                }
            }
            if (!spec.mainHandOraxenId().isEmpty()) {
                ItemStack weapon = plugin.getOraxenHook().createItem(spec.mainHandOraxenId(), 1);
                if (weapon != null) {
                    equip.setItemInMainHand(weapon);
                    equip.setItemInMainHandDropChance(0.0f);
                }
            }
        }

        // Lightweight aura effect while boss is alive
        final Particle aura = spec.auraParticle();
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (!living.isValid() || living.isDead()) {
                task.cancel();
                return;
            }
            living.getWorld().spawnParticle(aura, living.getLocation().add(0, 1.3, 0), 6, 0.45, 0.55, 0.45, 0.02);
        }, 10L, 12L);
    }
}
