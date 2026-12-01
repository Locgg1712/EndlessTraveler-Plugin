package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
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
            boolean vampiric
    ) {}

    private final EndlessTravelerPlugin plugin;
    private final Map<String, AccessorySpec> specs = new LinkedHashMap<>();
    private final Map<UUID, Location> activeLightBlocks = new HashMap<>();
    private final NamespacedKey hpKey;
    private final NamespacedKey dmgKey;
    private final NamespacedKey spdKey;
    private BukkitTask lanternTask;

    public AccessoryManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.hpKey = new NamespacedKey(plugin, "et_acc_hp");
        this.dmgKey = new NamespacedKey(plugin, "et_acc_dmg");
        this.spdKey = new NamespacedKey(plugin, "et_acc_spd");
        registerSpecs();
        startLanternTask();
    }

    private void registerSpecs() {
        specs.put("et_ring_mana", new AccessorySpec("et_ring_mana", SlotType.RING, 0, 0, 0, 35, 2.0, 0, 0, false, false));
        specs.put("et_ring_power", new AccessorySpec("et_ring_power", SlotType.RING, 0, 3.0, 0, 0, 0, 0.10, 0, false, false));
        specs.put("et_ring_vampiric", new AccessorySpec("et_ring_vampiric", SlotType.RING, 0, 1.5, 0, 0, 0, 0, 0, false, true));
        specs.put("et_amulet_vitality", new AccessorySpec("et_amulet_vitality", SlotType.NECKLACE, 6.0, 0, 0, 0, 0, 0, 0, false, false));
        specs.put("et_amulet_wind", new AccessorySpec("et_amulet_wind", SlotType.NECKLACE, 0, 0, 0.15, 0, 1.0, 0, 0, false, false));
        specs.put("et_belt_lantern", new AccessorySpec("et_belt_lantern", SlotType.LANTERN, 0, 0, 0, 10, 0, 0, 0, true, false));
        specs.put("et_emblem_scholar", new AccessorySpec("et_emblem_scholar", SlotType.EMBLEM, 0, 0, 0, 25, 1.5, 0, 0.25, false, false));
        specs.put("et_emblem_endless", new AccessorySpec("et_emblem_endless", SlotType.EMBLEM, 8.0, 4.0, 0, 50, 2.5, 0.25, 0, false, false));
    }

    public AccessorySpec getSpec(String itemId) {
        return itemId == null ? null : specs.get(itemId);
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

        // Take 1 from clicked stack
        clickedStack.setAmount(clickedStack.getAmount() - 1);

        // Return previous accessory if any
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

    public void applyStats(Player player, PlayerProfile profile) {
        double hpBonus = 0;
        double dmgBonus = 0;
        double spdBonus = 0;
        double manaBonus = 0;

        for (String itemId : profile.getEquippedAccessories().values()) {
            AccessorySpec s = specs.get(itemId);
            if (s == null) continue;
            hpBonus += s.maxHealthBonus();
            dmgBonus += s.attackDamageBonus();
            spdBonus += s.moveSpeedPercent();
            manaBonus += s.maxManaBonus();
        }

        applyAttribute(player.getAttribute(Attribute.MAX_HEALTH), hpKey, hpBonus, AttributeModifier.Operation.ADD_NUMBER);
        applyAttribute(player.getAttribute(Attribute.ATTACK_DAMAGE), dmgKey, dmgBonus, AttributeModifier.Operation.ADD_NUMBER);
        applyAttribute(player.getAttribute(Attribute.MOVEMENT_SPEED), spdKey, spdBonus, AttributeModifier.Operation.ADD_SCALAR);

        AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null && player.getHealth() > maxHpAttr.getValue()) {
            player.setHealth(maxHpAttr.getValue());
        }

        double baseMana = plugin.getConfigManager().getConfig().getDouble("mana.max-mana", 100.0);
        profile.setMaxMana(baseMana + manaBonus);
    }

    private void applyAttribute(AttributeInstance attr, NamespacedKey key, double amount, AttributeModifier.Operation op) {
        if (attr == null) return;
        attr.removeModifier(key);
        if (Math.abs(amount) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(key, amount, op));
        }
    }

    public double getBonusManaRegen(PlayerProfile profile) {
        double sum = 0;
        for (String id : profile.getEquippedAccessories().values()) {
            AccessorySpec s = specs.get(id);
            if (s != null) sum += s.manaRegenBonus();
        }
        return sum;
    }

    public double getSpellPowerMultiplier(PlayerProfile profile) {
        double bonus = 0;
        for (String id : profile.getEquippedAccessories().values()) {
            AccessorySpec s = specs.get(id);
            if (s != null) bonus += s.spellPowerBonus();
        }
        return 1.0 + bonus;
    }

    public double getXpMultiplier(PlayerProfile profile) {
        double bonus = 0;
        for (String id : profile.getEquippedAccessories().values()) {
            AccessorySpec s = specs.get(id);
            if (s != null) bonus += s.xpBonus();
        }
        return 1.0 + bonus;
    }

    public boolean hasAccessory(PlayerProfile profile, String itemId) {
        return profile.getEquippedAccessories().containsValue(itemId);
    }

    private void startLanternTask() {
        this.lanternTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                String lanternId = profile.getEquippedAccessories().get(SlotType.LANTERN.name());
                AccessorySpec spec = specs.get(lanternId);
                if (spec == null || !spec.dynamicLight()) {
                    clearLight(player);
                    continue;
                }
                updateLight(player);
            }
        }, 5L, 5L);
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
