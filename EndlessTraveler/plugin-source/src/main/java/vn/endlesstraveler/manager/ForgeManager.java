package vn.endlesstraveler.manager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ForgeManager {
    public static final int MAX_LEVEL = 10;
    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey enhanceKey;

    public ForgeManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.enhanceKey = new NamespacedKey(plugin, "et_enhance_level");
    }

    public boolean isEnhanceable(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        String id = plugin.getOraxenHook().getItemId(item);
        if (id != null && (id.startsWith("et_blade_") || id.startsWith("et_staff_")
                || id.startsWith("et_spear_") || id.startsWith("et_greatsword_")
                || id.startsWith("et_scythe_") || id.startsWith("et_trident_")
                || id.startsWith("et_hammer_") || id.startsWith("et_dagger_")
                || id.startsWith("et_gauntlet_") || id.startsWith("et_spellbook_"))) {
            return true;
        }
        String name = item.getType().name();
        return name.endsWith("_SWORD") || name.endsWith("_AXE")
                || item.getType() == Material.TRIDENT
                || item.getType() == Material.MACE
                || item.getType() == Material.BOW
                || item.getType() == Material.CROSSBOW;
    }

    public int getEnhanceLevel(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return Math.max(0, Math.min(MAX_LEVEL,
                meta.getPersistentDataContainer().getOrDefault(enhanceKey, PersistentDataType.INTEGER, 0)));
    }

    public int getStoneCost(int currentLevel) {
        return 1 + (currentLevel / 2);
    }

    public double getVaultCost(int currentLevel) {
        return 300.0 * (currentLevel + 1);
    }

    public int getCoinsCost(int currentLevel) {
        return currentLevel >= 5 ? (currentLevel - 3) : 0;
    }

    public int getSuccessChancePercent(int currentLevel) {
        return switch (currentLevel) {
            case 0, 1, 2, 3, 4 -> 100;
            case 5 -> 85;
            case 6 -> 75;
            case 7 -> 65;
            case 8 -> 55;
            case 9 -> 45;
            default -> 0;
        };
    }

    public double getBonusMeleeDamage(int level) {
        return level * 1.2;
    }

    public boolean attemptEnhance(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!isEnhanceable(hand)) {
            plugin.getMessages().send(player, "forge-invalid-item");
            return false;
        }
        int cur = getEnhanceLevel(hand);
        if (cur >= MAX_LEVEL) {
            plugin.getMessages().send(player, "forge-max-level");
            return false;
        }

        int stones = getStoneCost(cur);
        double vault = getVaultCost(cur);
        int coins = getCoinsCost(cur);
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());

        if (plugin.getQuestManager().countMatchingItems(player, "et_upgrade_stone") < stones) {
            plugin.getMessages().send(player, "forge-need-stones", Map.of("amount", String.valueOf(stones)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (vault > 0 && plugin.getVaultHook().isAvailable() && !plugin.getVaultHook().has(player, vault)) {
            plugin.getMessages().send(player, "shop-not-enough-money", Map.of("price", plugin.getVaultHook().format(vault)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        if (coins > 0 && profile.getCoins() < coins) {
            plugin.getMessages().send(player, "shop-not-enough-coins", Map.of("coins", String.valueOf(coins)));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        // Consume materials
        consumeItems(player, "et_upgrade_stone", stones);
        if (vault > 0 && plugin.getVaultHook().isAvailable()) {
            plugin.getVaultHook().withdraw(player, vault);
        }
        if (coins > 0) {
            profile.addCoins(-coins);
        }

        int chance = getSuccessChancePercent(cur);
        boolean success = ThreadLocalRandom.current().nextInt(100) < chance;
        if (!success) {
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.8f, 0.6f);
            plugin.getMessages().send(player, "forge-fail", Map.of("level", String.valueOf(cur + 1)));
            return false;
        }

        int next = cur + 1;
        applyEnhanceMeta(hand, next);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.25f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.2, 0), 25, 0.5, 0.5, 0.5, 0.1);
        plugin.getMessages().send(player, "forge-success", Map.of("level", String.valueOf(next)));
        plugin.getQuestManager().handleProgress(player, QuestType.ENHANCE_ITEM, "ANY", 1);
        return true;
    }

    private void applyEnhanceMeta(ItemStack item, int newLevel) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(enhanceKey, PersistentDataType.INTEGER, newLevel);

        Component baseName = meta.hasDisplayName() && meta.displayName() != null
                ? meta.displayName()
                : Component.text(plugin.getOraxenHook().friendlyName(plugin.getOraxenHook().getItemId(item)));
        String plain = PlainTextComponentSerializer.plainText().serialize(baseName);
        String stripped = plain.replaceAll("\\s*\\[\\+\\d+\\]$", "").trim();
        String colorPrefix = newLevel >= 8 ? "<gradient:#FF0054:#FFD700>" : (newLevel >= 5 ? "<light_purple>" : "<gold>");
        meta.displayName(plugin.getMessages().parse(colorPrefix + "<bold>" + stripped + "</bold> <gold>[+" + newLevel + "]</gold>"));

        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        String dmgStr = String.format("%.1f", getBonusMeleeDamage(newLevel));
        int spellPct = newLevel * 8;
        Component line = plugin.getMessages().parse("<gold>⚔ Cường hóa: <yellow>+" + newLevel
                + "</yellow> <gray>(+" + dmgStr + " ST | +" + spellPct + "% Phép)</gray>");
        boolean updated = false;
        for (int i = 0; i < lore.size(); i++) {
            String p = PlainTextComponentSerializer.plainText().serialize(lore.get(i));
            if (p.contains("⚔ Cường hóa:")) {
                lore.set(i, line);
                updated = true;
                break;
            }
        }
        if (!updated) lore.add(line);
        meta.lore(lore);
        item.setItemMeta(meta);
    }

    private void consumeItems(Player player, String itemId, int amount) {
        int rem = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && rem > 0; i++) {
            ItemStack st = contents[i];
            if (plugin.getOraxenHook().matchesId(st, itemId)) {
                int take = Math.min(rem, st.getAmount());
                st.setAmount(st.getAmount() - take);
                if (st.getAmount() <= 0) {
                    player.getInventory().setItem(i, null);
                }
                rem -= take;
            }
        }
    }
}
