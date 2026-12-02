package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.util.*;

public class CompanionManager implements Listener {
    public enum PetType {
        ALLAY("Tiên Linh Hộ Mệnh", "<aqua><bold>Tiên Linh (Allay)</bold></aqua>", Material.AMETHYST_SHARD,
                EntityType.ALLAY, "Tự nhặt vật phẩm rơi + hồi HP nhẹ cho chủ nhân.", 1500.0, 5, 30.0, 8.0),
        WOLF("Chiến Lang Bóng Đêm", "<red><bold>Chiến Lang (Wolf)</bold></red>", Material.BONE,
                EntityType.WOLF, "Cắn kẻ địch lân cận + tăng tốc độ di chuyển.", 2800.0, 8, 45.0, 12.0),
        FOX("Linh Hồ Cửu Vĩ", "<gold><bold>Linh Hồ (Fox)</bold></gold>", Material.SWEET_BERRIES,
                EntityType.FOX, "Tăng tốc độ hồi Mana mỗi giây cho chủ nhân.", 2000.0, 6, 32.0, 8.0),
        BREEZE("Phong Linh Pháp Sư", "<light_purple><bold>Phong Linh (Breeze)</bold></light_purple>", Material.WIND_CHARGE,
                EntityType.BREEZE, "Bắn luồng gió phép đẩy lùi và gây sát thương quái.", 3500.0, 10, 40.0, 10.0);

        private final String plainName;
        private final String coloredName;
        private final Material icon;
        private final EntityType entityType;
        private final String summary;
        private final double buyVault;
        private final int buyCoins;
        private final double baseHp;
        private final double hpPerLevel;

        PetType(String plainName, String coloredName, Material icon, EntityType entityType, String summary,
                double buyVault, int buyCoins, double baseHp, double hpPerLevel) {
            this.plainName = plainName;
            this.coloredName = coloredName;
            this.icon = icon;
            this.entityType = entityType;
            this.summary = summary;
            this.buyVault = buyVault;
            this.buyCoins = buyCoins;
            this.baseHp = baseHp;
            this.hpPerLevel = hpPerLevel;
        }

        public String plainName() { return plainName; }
        public String coloredName() { return coloredName; }
        public Material icon() { return icon; }
        public EntityType entityType() { return entityType; }
        public String summary() { return summary; }
        public double buyVault() { return buyVault; }
        public int buyCoins() { return buyCoins; }
        public double baseHp() { return baseHp; }
        public double hpPerLevel() { return hpPerLevel; }

        public double maxHealthForLevel(int level) {
            return baseHp + Math.max(0, level - 1) * hpPerLevel;
        }
    }

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey ownerKey;
    private final Map<UUID, UUID> activePets = new HashMap<>();
    private final Map<UUID, Long> petLastDamaged = new HashMap<>();
    private final Map<UUID, String> lastPetNameState = new HashMap<>();
    private BukkitTask companionTask;

    public CompanionManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "et_companion_owner");
        startTask();
    }

    public boolean isCompanionEntity(Entity entity) {
        if (entity == null) return false;
        return entity.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
    }

    public UUID getCompanionOwner(Entity entity) {
        if (entity == null) return null;
        String raw = entity.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
        if (raw == null || raw.isEmpty()) return null;
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public long getRemainingReviveSeconds(PlayerProfile profile) {
        if (profile == null) return 0L;
        long diff = profile.getPetReviveAt() - System.currentTimeMillis();
        return diff <= 0L ? 0L : (diff + 999L) / 1000L;
    }

    public LivingEntity getActivePetLiving(UUID playerUuid) {
        UUID entId = activePets.get(playerUuid);
        if (entId == null) return null;
        Entity e = Bukkit.getEntity(entId);
        if (e instanceof LivingEntity le && le.isValid() && !le.isDead()) {
            return le;
        }
        return null;
    }

    public double getBonusManaRegen(PlayerProfile profile) {
        if (!profile.isPetActive() || !"FOX".equalsIgnoreCase(profile.getPetType())) return 0.0;
        if (getRemainingReviveSeconds(profile) > 0) return 0.0;
        return 0.6 * profile.getPetLevel();
    }

    public boolean buyOrSelectAndSpawn(Player player, PetType type) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());

        if (!profile.getOwnedPets().contains(type.name())) {
            boolean vaultAvail = plugin.getVaultHook().isAvailable();
            if (vaultAvail && type.buyVault() > 0 && !plugin.getVaultHook().has(player, type.buyVault())) {
                plugin.getMessages().send(player, "shop-not-enough-money",
                        Map.of("price", plugin.getVaultHook().format(type.buyVault())));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return false;
            }
            if (profile.getCoins() < type.buyCoins()) {
                plugin.getMessages().send(player, "shop-not-enough-coins",
                        Map.of("coins", String.valueOf(type.buyCoins())));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return false;
            }

            if (vaultAvail && type.buyVault() > 0) {
                plugin.getVaultHook().withdraw(player, type.buyVault());
            }
            if (type.buyCoins() > 0) {
                profile.addCoins(-type.buyCoins());
            }
            profile.getOwnedPets().add(type.name());
            profile.markDirty();
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.9f, 1.3f);
            plugin.getMessages().send(player, "pet-bought", Map.of("pet", type.coloredName()));
        }

        long rem = getRemainingReviveSeconds(profile);
        if (rem > 0) {
            plugin.getMessages().send(player, "pet-cooldown", Map.of("seconds", String.valueOf(rem)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        profile.setPetType(type.name());
        profile.setPetActive(true);
        spawnOrRespawn(player, profile);
        player.playSound(player.getLocation(), Sound.ENTITY_ALLAY_AMBIENT_WITH_ITEM, 1.0f, 1.2f);
        plugin.getMessages().send(player, "pet-summoned", Map.of(
                "pet", type.coloredName(),
                "level", String.valueOf(profile.getPetLevel())
        ));
        return true;
    }

    public void dismiss(Player player, boolean saveOff) {
        UUID entId = activePets.remove(player.getUniqueId());
        if (entId != null) {
            petLastDamaged.remove(entId);
            lastPetNameState.remove(entId);
            Entity ent = Bukkit.getEntity(entId);
            if (ent != null) ent.remove();
        }
        if (saveOff) {
            PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
            profile.setPetActive(false);
            plugin.getMessages().send(player, "pet-dismissed");
        }
    }

    public void spawnOrRespawn(Player player, PlayerProfile profile) {
        dismiss(player, false);
        if (!profile.isPetActive() || profile.getPetType().isEmpty()) return;
        if (getRemainingReviveSeconds(profile) > 0) return;

        PetType type;
        try {
            type = PetType.valueOf(profile.getPetType().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return;
        }
        if (!profile.getOwnedPets().contains(type.name())) return;

        Location loc = player.getLocation().add(1.2, 0.5, 1.2);
        Entity entity = player.getWorld().spawnEntity(loc, type.entityType());
        entity.setInvulnerable(false);
        entity.setPersistent(false);
        entity.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());

        if (entity instanceof LivingEntity living) {
            living.setRemoveWhenFarAway(false);
            living.setCollidable(false);
            double maxHp = type.maxHealthForLevel(profile.getPetLevel());
            AttributeInstance maxHpAttr = living.getAttribute(Attribute.MAX_HEALTH);
            if (maxHpAttr != null) {
                maxHpAttr.setBaseValue(maxHp);
            }
            living.setHealth(maxHp);
            updatePetName(living, type, profile.getPetLevel());
        } else {
            entity.customName(plugin.getMessages().parse(type.coloredName() + " <yellow>[Lv." + profile.getPetLevel() + "]</yellow>"));
        }
        entity.setCustomNameVisible(true);
        if (entity instanceof Allay allay) {
            allay.setCanDuplicate(false);
        }
        activePets.put(player.getUniqueId(), entity.getUniqueId());
    }

    private void updatePetName(LivingEntity living, PetType type, int lvl) {
        AttributeInstance maxAttr = living.getAttribute(Attribute.MAX_HEALTH);
        double maxHp = maxAttr != null ? maxAttr.getValue() : type.maxHealthForLevel(lvl);
        int cur = (int) Math.ceil(Math.max(0.0, living.getHealth()));
        int max = (int) Math.ceil(maxHp);
        String state = type.name() + ":" + lvl + ":" + cur + ":" + max;
        if (state.equals(lastPetNameState.get(living.getUniqueId()))) {
            return;
        }
        lastPetNameState.put(living.getUniqueId(), state);
        living.customName(plugin.getMessages().parse(
                type.coloredName() + " <yellow>[Lv." + lvl + "]</yellow> <red>❤ " + cur + "/" + max + "</red>"
        ));
    }

    public boolean upgradePet(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (profile.getPetType().isEmpty()) {
            plugin.getMessages().send(player, "pet-none-selected");
            return false;
        }
        int cur = profile.getPetLevel();
        if (cur >= 5) {
            plugin.getMessages().send(player, "pet-max-level");
            return false;
        }
        int cakeNeed = cur + 1;
        int coinNeed = cur * 2;
        if (plugin.getQuestManager().countMatchingItems(player, "et_honey_cake") < cakeNeed) {
            plugin.getMessages().send(player, "pet-need-cake", Map.of("amount", String.valueOf(cakeNeed)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (profile.getCoins() < coinNeed) {
            plugin.getMessages().send(player, "shop-not-enough-coins", Map.of("coins", String.valueOf(coinNeed)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        consumeCakes(player, cakeNeed);
        profile.addCoins(-coinNeed);
        profile.setPetLevel(cur + 1);
        if (profile.isPetActive() && getRemainingReviveSeconds(profile) <= 0) {
            spawnOrRespawn(player, profile);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.35f);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 15, 0.6, 0.5, 0.6, 0.05);
        plugin.getMessages().send(player, "pet-upgraded", Map.of("level", String.valueOf(profile.getPetLevel())));
        plugin.getQuestManager().handleProgress(player, QuestType.UPGRADE_PET, "ANY", 1);
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPetDamaged(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity pet) || !isCompanionEntity(pet)) return;

        UUID ownerId = getCompanionOwner(pet);
        if (event instanceof EntityDamageByEntityEvent dbe) {
            Entity damager = dbe.getDamager();
            if (damager instanceof Projectile proj && proj.getShooter() instanceof Entity shooter) {
                damager = shooter;
            }
            if (ownerId != null && damager.getUniqueId().equals(ownerId)) {
                event.setCancelled(true);
                return;
            }
            if (isCompanionEntity(damager)) {
                event.setCancelled(true);
                return;
            }
        }

        petLastDamaged.put(pet.getUniqueId(), System.currentTimeMillis());
        if (ownerId != null) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!pet.isValid() || pet.isDead()) return;
                PlayerProfile prof = plugin.getDatabaseManager().getCached(ownerId);
                if (prof == null || prof.getPetType().isEmpty()) return;
                try {
                    PetType type = PetType.valueOf(prof.getPetType().toUpperCase(Locale.ROOT));
                    updatePetName(pet, type, prof.getPetLevel());
                } catch (IllegalArgumentException ignored) {
                }
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPetDeath(EntityDeathEvent event) {
        LivingEntity pet = event.getEntity();
        if (!isCompanionEntity(pet)) return;

        event.getDrops().clear();
        event.setDroppedExp(0);
        petLastDamaged.remove(pet.getUniqueId());
        lastPetNameState.remove(pet.getUniqueId());

        UUID ownerId = getCompanionOwner(pet);
        if (ownerId == null) return;
        activePets.remove(ownerId);

        Player owner = Bukkit.getPlayer(ownerId);
        PlayerProfile profile = owner != null
                ? plugin.getDatabaseManager().getOrLoad(ownerId, owner.getName())
                : plugin.getDatabaseManager().getOrLoad(ownerId, "Traveler");

        long cdSec = Math.max(5L, plugin.getConfigManager().getConfig().getLong("companion.respawn-cooldown-seconds", 120L));
        profile.setPetActive(false);
        profile.setPetReviveAt(System.currentTimeMillis() + cdSec * 1000L);
        profile.markDirty();

        String petLabel = profile.getPetType();
        try {
            petLabel = PetType.valueOf(profile.getPetType().toUpperCase(Locale.ROOT)).coloredName();
        } catch (IllegalArgumentException ignored) {
        }

        if (owner != null && owner.isOnline()) {
            owner.playSound(owner.getLocation(), Sound.ENTITY_WOLF_WHINE, 0.9f, 0.9f);
            pet.getWorld().spawnParticle(Particle.SMOKE, pet.getLocation().add(0, 0.5, 0), 18, 0.4, 0.4, 0.4, 0.03);
            plugin.getMessages().send(owner, "pet-died", Map.of(
                    "pet", petLabel,
                    "seconds", String.valueOf(cdSec)
            ));
        }
    }

    private void startTask() {
        this.companionTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!plugin.getCombatManager().isSafeToHeal(player)) continue;
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                if (!profile.isPetActive() || profile.getPetType().isEmpty()) continue;
                if (getRemainingReviveSeconds(profile) > 0) continue;

                UUID entId = activePets.get(player.getUniqueId());
                Entity pet = entId != null ? Bukkit.getEntity(entId) : null;
                if (pet == null || !pet.isValid() || pet.isDead()) {
                    spawnOrRespawn(player, profile);
                    continue;
                }

                if (!pet.getWorld().equals(player.getWorld()) || pet.getLocation().distanceSquared(player.getLocation()) > 324.0) {
                    pet.teleport(player.getLocation().add(1.0, 0.5, 1.0));
                } else if (pet.getLocation().distanceSquared(player.getLocation()) > 25.0) {
                    Vector toward = player.getLocation().add(0.8, 0.8, 0.8).toVector().subtract(pet.getLocation().toVector()).normalize().multiply(0.45);
                    pet.setVelocity(toward);
                }

                if (pet instanceof LivingEntity living) {
                    long lastHit = petLastDamaged.getOrDefault(pet.getUniqueId(), 0L);
                    AttributeInstance maxAttr = living.getAttribute(Attribute.MAX_HEALTH);
                    if (now - lastHit >= 6000L && maxAttr != null
                            && !living.isDead() && living.getHealth() > 0.0
                            && living.getHealth() < maxAttr.getValue()) {
                        living.setHealth(Math.min(maxAttr.getValue(), living.getHealth() + 0.5));
                    }
                    try {
                        PetType pt = PetType.valueOf(profile.getPetType().toUpperCase(Locale.ROOT));
                        updatePetName(living, pt, profile.getPetLevel());
                    } catch (IllegalArgumentException ignored) {
                    }
                }

                applyPetAbility(player, profile, pet);
            }
        }, 20L, 20L);
    }

    private void applyPetAbility(Player player, PlayerProfile profile, Entity pet) {
        if (!plugin.getCombatManager().isSafeToHeal(player)) return;
        int lvl = profile.getPetLevel();
        switch (profile.getPetType().toUpperCase(Locale.ROOT)) {
            case "ALLAY" -> {
                double r = 4.0 + lvl;
                for (Entity e : pet.getNearbyEntities(r, r, r)) {
                    if (e instanceof Item dropped && dropped.getPickupDelay() <= 0) {
                        ItemStack st = dropped.getItemStack();
                        Map<Integer, ItemStack> left = player.getInventory().addItem(st);
                        if (left.isEmpty()) {
                            dropped.remove();
                            player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, dropped.getLocation(), 4, 0.1, 0.1, 0.1, 0);
                        }
                    }
                }
                AttributeInstance maxHp = player.getAttribute(Attribute.MAX_HEALTH);
                if (maxHp != null && plugin.getCombatManager().isSafeToHeal(player) && player.getHealth() < maxHp.getValue()) {
                    player.setHealth(Math.min(maxHp.getValue(), player.getHealth() + 0.35 * lvl));
                }
            }
            case "WOLF" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 0, true, false));
                LivingEntity enemy = findNearestEnemy(player, pet.getLocation(), 8.0);
                if (enemy != null) {
                    enemy.damage(3.0 + lvl * 1.8, player);
                    pet.getWorld().spawnParticle(Particle.CRIT, enemy.getLocation().add(0, 1.0, 0), 8, 0.3, 0.3, 0.3, 0.05);
                }
            }
            case "BREEZE" -> {
                LivingEntity enemy = findNearestEnemy(player, pet.getLocation(), 10.0);
                if (enemy != null) {
                    enemy.damage(4.0 + lvl * 2.0, player);
                    Vector push = enemy.getLocation().toVector().subtract(pet.getLocation().toVector()).setY(0.2).normalize().multiply(0.65);
                    enemy.setVelocity(push);
                    pet.getWorld().spawnParticle(Particle.CLOUD, enemy.getLocation().add(0, 1.0, 0), 10, 0.3, 0.3, 0.3, 0.05);
                }
            }
            default -> pet.getWorld().spawnParticle(Particle.END_ROD, pet.getLocation().add(0, 0.5, 0), 2, 0.2, 0.2, 0.2, 0.01);
        }
    }

    private LivingEntity findNearestEnemy(Player owner, Location center, double radius) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (e instanceof Monster m && !m.isDead() && !isCompanionEntity(m) && !m.equals(owner)) {
                double d = m.getLocation().distanceSquared(center);
                if (d < bestDist) {
                    bestDist = d;
                    best = m;
                }
            }
        }
        return best;
    }

    private void consumeCakes(Player player, int amount) {
        int rem = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && rem > 0; i++) {
            ItemStack st = contents[i];
            if (plugin.getOraxenHook().matchesId(st, "et_honey_cake")) {
                int take = Math.min(rem, st.getAmount());
                st.setAmount(st.getAmount() - take);
                if (st.getAmount() <= 0) player.getInventory().setItem(i, null);
                rem -= take;
            }
        }
    }

    public void shutdown() {
        if (companionTask != null) companionTask.cancel();
        for (UUID entId : activePets.values()) {
            Entity ent = Bukkit.getEntity(entId);
            if (ent != null) ent.remove();
        }
        activePets.clear();
        petLastDamaged.clear();
        lastPetNameState.clear();
    }
}
