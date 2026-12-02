package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Light;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;

public class AccessoryManager {
    public static final double MAX_HP_CAP = 8.0;
    public static final double MAX_DMG_CAP = 3.0;
    public static final double MAX_MANA_CAP = 80.0;
    public static final double MAX_SPELL_POWER_CAP = 0.20;
    public static final double VAMPIRIC_LIFESTEAL = 0.05;

    public enum SlotType {
        RING("Nhẫn", "<aqua>Ô Nhẫn</aqua>"),
        NECKLACE("Dây Chuyền", "<green>Ô Dây Chuyền</green>"),
        LANTERN("Đai Đèn", "<gold>Ô Đai Đèn</gold>"),
        EMBLEM("Huy Hiệu", "<light_purple>Ô Huy Hiệu</light_purple>");

        private final String plainName;
        private final String coloredTitle;

        SlotType(String plainName, String coloredTitle) {
            this.plainName = plainName;
            this.coloredTitle = coloredTitle;
        }

        public String plainName() { return plainName; }
        public String coloredTitle() { return coloredTitle; }
    }

    public record AccessorySpec(
            String itemId,
            SlotType slot,
            double maxHealthBonus,
            double attackDamageBonus,
            double moveSpeedPercent,
            double maxManaBonus,
            double manaRegenBonus,
            double spellPowerBonus,
            double xpBonus,
            boolean dynamicLight,
            boolean vampiric,
            boolean chronicleRelic
    ) {}

    public record CappedAccessoryTotals(
            double maxHealth,
            double attackDamage,
            double moveSpeedPercent,
            double maxMana,
            double manaRegen,
            double spellPowerBonus,
            double xpBonus
    ) {}

    private final EndlessTravelerPlugin plugin;
    private final Map<String, AccessorySpec> specs = new LinkedHashMap<>();
    private final Map<UUID, Location> activeLightBlocks = new HashMap<>();
    private final NamespacedKey hpKey;
    private final NamespacedKey dmgKey;
    private final NamespacedKey spdKey;
    private BukkitTask lanternTask;
    private int auraCycle = 0;

    public AccessoryManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.hpKey = new NamespacedKey(plugin, "et_acc_hp");
        this.dmgKey = new NamespacedKey(plugin, "et_acc_dmg");
        this.spdKey = new NamespacedKey(plugin, "et_acc_spd");
        registerDefaultSpecs(this.specs);
        startLanternTask();
    }

    public static void registerDefaultSpecs(Map<String, AccessorySpec> target) {
        target.put("et_ring_mana", new AccessorySpec("et_ring_mana", SlotType.RING, 0, 0, 0, 30, 1.5, 0, 0, false, false, false));
        target.put("et_ring_power", new AccessorySpec("et_ring_power", SlotType.RING, 0, 2.0, 0, 0, 0, 0.10, 0, false, false, false));
        target.put("et_ring_vampiric", new AccessorySpec("et_ring_vampiric", SlotType.RING, 0, 1.0, 0, 0, 0, 0, 0, false, true, false));
        target.put("et_amulet_vitality", new AccessorySpec("et_amulet_vitality", SlotType.NECKLACE, 4.0, 0, 0, 0, 0, 0, 0, false, false, false));
        target.put("et_amulet_wind", new AccessorySpec("et_amulet_wind", SlotType.NECKLACE, 0, 0, 0.12, 0, 1.0, 0, 0, false, false, false));
        target.put("et_belt_lantern", new AccessorySpec("et_belt_lantern", SlotType.LANTERN, 0, 0, 0, 10, 0, 0, 0, true, false, false));
        target.put("et_emblem_scholar", new AccessorySpec("et_emblem_scholar", SlotType.EMBLEM, 0, 0, 0, 25, 1.5, 0, 0.25, false, false, false));
        target.put("et_emblem_endless", new AccessorySpec("et_emblem_endless", SlotType.EMBLEM, 4.0, 2.0, 0, 30, 1.5, 0.15, 0, false, false, false));
        target.put("et_emblem_chronicle", new AccessorySpec("et_emblem_chronicle", SlotType.EMBLEM, 4.0, 1.5, 0, 30, 2.0, 0.15, 0.15, false, false, true));
    }

    public static CappedAccessoryTotals computeCappedStats(Collection<AccessorySpec> equipped) {
        double hp = 0;
        double dmg = 0;
        double spd = 0;
        double mana = 0;
        double regen = 0;
        double spell = 0;
        double xp = 0;
        if (equipped != null) {
            for (AccessorySpec s : equipped) {
                if (s == null) continue;
                hp += s.maxHealthBonus();
                dmg += s.attackDamageBonus();
                spd += s.moveSpeedPercent();
                mana += s.maxManaBonus();
                regen += s.manaRegenBonus();
                spell += s.spellPowerBonus();
                xp += s.xpBonus();
            }
        }
        return new CappedAccessoryTotals(
                Math.min(MAX_HP_CAP, hp),
                Math.min(MAX_DMG_CAP, dmg),
                spd,
                Math.min(MAX_MANA_CAP, mana),
                regen,
                Math.min(MAX_SPELL_POWER_CAP, spell),
                xp
        );
    }

    public AccessorySpec getSpec(String itemId) {
        return itemId == null ? null : specs.get(itemId);
    }

    public Collection<AccessorySpec> getAllSpecs() {
        return Collections.unmodifiableCollection(specs.values());
    }

    public boolean equipFromInventory(Player player, ItemStack clickedStack) {
        if (clickedStack == null || clickedStack.getType() == Material.AIR) return false;
        String itemId = plugin.getOraxenHook().getItemId(clickedStack);
        AccessorySpec spec = getSpec(itemId);
        if (spec == null) {
            plugin.getMessages().send(player, "accessory-invalid");
            return false;
        }

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        String previous = profile.getEquippedAccessories().put(spec.slot().name(), spec.itemId());
        profile.markDirty();

        clickedStack.setAmount(clickedStack.getAmount() - 1);

        if (previous != null && !previous.isEmpty()) {
            ItemStack oldItem = plugin.getOraxenHook().createItem(previous, 1);
            if (oldItem != null) {
                Map<Integer, ItemStack> left = player.getInventory().addItem(oldItem);
                for (ItemStack drop : left.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }

        applyStats(player, profile);
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 0.9f, 1.15f);
        plugin.getMessages().send(player, "accessory-equipped", Map.of(
                "item", plugin.getOraxenHook().friendlyName(spec.itemId()),
                "slot", spec.slot().plainName()
        ));
        return true;
    }

    public boolean unequipSlot(Player player, SlotType slot) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        String removed = profile.getEquippedAccessories().remove(slot.name());
        if (removed == null || removed.isEmpty()) return false;
        profile.markDirty();

        ItemStack item = plugin.getOraxenHook().createItem(removed, 1);
        if (item != null) {
            Map<Integer, ItemStack> left = player.getInventory().addItem(item);
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        if (slot == SlotType.LANTERN) {
            clearLight(player);
        }
        applyStats(player, profile);
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 0.8f, 0.9f);
        plugin.getMessages().send(player, "accessory-unequipped", Map.of(
                "item", plugin.getOraxenHook().friendlyName(removed)
        ));
        return true;
    }

    public boolean tryCraftChronicleEmblem(Player player) {
        List<String> missing = new ArrayList<>();
        for (String certId : RecipeManager.CHRONICLE_CERTIFICATES) {
            if (plugin.getQuestManager().countMatchingItems(player, certId) < 1) {
                missing.add(plugin.getOraxenHook().friendlyName(certId));
            }
        }
        if (!missing.isEmpty()) {
            plugin.getMessages().send(player, "chronicle-missing-certs", Map.of("missing", String.join(", ", missing)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        for (String certId : RecipeManager.CHRONICLE_CERTIFICATES) {
            consumeOne(player, certId);
        }

        ItemStack emblem = plugin.getOraxenHook().createItem("et_emblem_chronicle", 1);
        if (emblem != null) {
            Map<Integer, ItemStack> left = player.getInventory().addItem(emblem);
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.2, 0), 36, 0.6, 0.6, 0.6, 0.12);
        plugin.getMessages().send(player, "chronicle-crafted");
        return true;
    }

    private void consumeOne(Player player, String itemId) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack st = contents[i];
            if (plugin.getOraxenHook().matchesId(st, itemId)) {
                st.setAmount(st.getAmount() - 1);
                if (st.getAmount() <= 0) {
                    player.getInventory().setItem(i, null);
                }
                return;
            }
        }
    }

    private List<AccessorySpec> getEquippedSpecs(PlayerProfile profile) {
        List<AccessorySpec> list = new ArrayList<>();
        for (String itemId : profile.getEquippedAccessories().values()) {
            AccessorySpec s = specs.get(itemId);
            if (s != null) list.add(s);
        }
        return list;
    }

    public void applyStats(Player player, PlayerProfile profile) {
        CappedAccessoryTotals totals = computeCappedStats(getEquippedSpecs(profile));

        applyAttribute(player.getAttribute(Attribute.MAX_HEALTH), hpKey, totals.maxHealth(), AttributeModifier.Operation.ADD_NUMBER);
        applyAttribute(player.getAttribute(Attribute.ATTACK_DAMAGE), dmgKey, totals.attackDamage(), AttributeModifier.Operation.ADD_NUMBER);
        applyAttribute(player.getAttribute(Attribute.MOVEMENT_SPEED), spdKey, totals.moveSpeedPercent(), AttributeModifier.Operation.ADD_SCALAR);

        AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null && player.getHealth() > maxHpAttr.getValue()) {
            player.setHealth(maxHpAttr.getValue());
        }

        double baseMana = plugin.getConfigManager().getConfig().getDouble("mana.max-mana", 100.0);
        profile.setMaxMana(baseMana + totals.maxMana());
    }

    private void applyAttribute(AttributeInstance attr, NamespacedKey key, double amount, AttributeModifier.Operation op) {
        if (attr == null) return;
        attr.removeModifier(key);
        if (Math.abs(amount) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(key, amount, op));
        }
    }

    public double getBonusManaRegen(PlayerProfile profile) {
        return computeCappedStats(getEquippedSpecs(profile)).manaRegen();
    }

    public double getSpellPowerMultiplier(PlayerProfile profile) {
        return 1.0 + computeCappedStats(getEquippedSpecs(profile)).spellPowerBonus();
    }

    public double getXpMultiplier(PlayerProfile profile) {
        return 1.0 + computeCappedStats(getEquippedSpecs(profile)).xpBonus();
    }

    public boolean hasAccessory(PlayerProfile profile, String itemId) {
        return profile.getEquippedAccessories().containsValue(itemId);
    }

    public boolean hasChronicleRelic(PlayerProfile profile) {
        if (profile == null) return false;
        for (String id : profile.getEquippedAccessories().values()) {
            AccessorySpec s = specs.get(id);
            if (s != null && s.chronicleRelic()) return true;
        }
        return false;
    }

    private void startLanternTask() {
        this.lanternTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            auraCycle++;
            boolean emitAura = (auraCycle % 2 == 0);
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                String lanternId = profile.getEquippedAccessories().get(SlotType.LANTERN.name());
                AccessorySpec spec = specs.get(lanternId);
                if (spec == null || !spec.dynamicLight()) {
                    if (activeLightBlocks.containsKey(player.getUniqueId())) {
                        clearLight(player);
                    }
                } else {
                    updateLight(player);
                }

                if (emitAura && !player.isDead() && hasChronicleRelic(profile)) {
                    Location loc = player.getLocation().add(0, 1.0, 0);
                    player.getWorld().spawnParticle(Particle.END_ROD, loc, 2, 0.45, 0.35, 0.45, 0.01);
                    player.getWorld().spawnParticle(Particle.ENCHANT, loc, 2, 0.45, 0.35, 0.45, 0.05);
                }
            }
        }, 10L, 10L);
    }

    private void updateLight(Player player) {
        Location eye = player.getEyeLocation();
        Block candidate = eye.getBlock();
        if (!isReplaceableAir(candidate.getType())) {
            candidate = player.getLocation().getBlock();
            if (!isReplaceableAir(candidate.getType())) {
                clearLight(player);
                return;
            }
        }
        Location targetLoc = candidate.getLocation();
        Location prev = activeLightBlocks.get(player.getUniqueId());
        if (prev != null && prev.getWorld().equals(targetLoc.getWorld())
                && prev.getBlockX() == targetLoc.getBlockX()
                && prev.getBlockY() == targetLoc.getBlockY()
                && prev.getBlockZ() == targetLoc.getBlockZ()) {
            return;
        }
        clearLight(player);
        Light lightData = (Light) Material.LIGHT.createBlockData();
        lightData.setLevel(13);
        player.sendBlockChange(targetLoc, lightData);
        activeLightBlocks.put(player.getUniqueId(), targetLoc);
    }

    public void clearLight(Player player) {
        Location prev = activeLightBlocks.remove(player.getUniqueId());
        if (prev != null && prev.getWorld() != null && player.isOnline() && prev.getWorld().equals(player.getWorld())) {
            player.sendBlockChange(prev, prev.getBlock().getBlockData());
        }
    }

    public void shutdown() {
        if (lanternTask != null) lanternTask.cancel();
        for (Player p : Bukkit.getOnlinePlayers()) {
            clearLight(p);
        }
        activeLightBlocks.clear();
    }

    private static boolean isReplaceableAir(Material mat) {
        return mat == Material.AIR || mat == Material.CAVE_AIR || mat == Material.VOID_AIR;
    }
}
