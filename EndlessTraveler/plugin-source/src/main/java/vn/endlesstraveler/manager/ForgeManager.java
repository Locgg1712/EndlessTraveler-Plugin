package vn.endlesstraveler.manager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.QuestType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ForgeManager {
    public static final int MAX_LEVEL = 10;
    public static final int MAGIC_CDR_PER_LEVEL_PERCENT = 3;
    private static final int[] STONE_COSTS = {1, 1, 2, 3, 4, 6, 8, 10, 14, 20};
    private static final int[] SUCCESS_CHANCES = {100, 100, 90, 80, 70, 60, 50, 40, 30, 25};

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey enhanceKey;

    public ForgeManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.enhanceKey = new NamespacedKey(plugin, "et_enhance_level");
    }

    public boolean isEnhanceable(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        String id = plugin.getOraxenHook().getItemId(item);
        if (CombatManager.isRetiredWeapon(id)) return false;
        if (id != null && (id.startsWith("et_blade_") || id.startsWith("et_staff_")
                || id.startsWith("et_spear_") || id.startsWith("et_greatsword_")
                || id.startsWith("et_scythe_") || id.startsWith("et_trident_")
                || id.startsWith("et_hammer_") || id.startsWith("et_dagger_")
                || id.startsWith("et_gauntlet_") || id.startsWith("et_spellbook_"))) {
            return true;
        }
        String name = item.getType().name();
        if (name.endsWith("_SWORD") || name.endsWith("_AXE")
                || name.endsWith("_SPEAR")
                || item.getType() == Material.TRIDENT
                || item.getType() == Material.MACE
                || item.getType() == Material.BOW
                || item.getType() == Material.CROSSBOW) {
            return true;
        }
        // Datapack custom melee weapons built on hoes/tools (e.g. Stellarity Starless Scythe)
        return name.endsWith("_HOE") && hasCustomMeleeDamage(item);
    }

    public static boolean hasCustomMeleeDamage(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasAttributeModifiers()) return false;
        Collection<AttributeModifier> mods = meta.getAttributeModifiers(Attribute.ATTACK_DAMAGE);
        if (mods == null || mods.isEmpty()) return false;
        double sum = 0.0;
        for (AttributeModifier mod : mods) {
            if (mod.getOperation() == AttributeModifier.Operation.ADD_NUMBER) {
                sum += mod.getAmount();
            }
        }
        return sum > 1.5;
    }

    public static double resolveVanillaBaseDamage(Material mat) {
        if (mat == null) return 0.0;
        return switch (mat) {
            case WOODEN_SWORD, GOLDEN_SWORD -> 4.0;
            case STONE_SWORD -> 5.0;
            case IRON_SWORD -> 6.0;
            case DIAMOND_SWORD -> 7.0;
            case NETHERITE_SWORD -> 8.0;
            case WOODEN_AXE, GOLDEN_AXE -> 7.0;
            case STONE_AXE, IRON_AXE, DIAMOND_AXE -> 9.0;
            case NETHERITE_AXE -> 10.0;
            case TRIDENT -> 9.0;
            case MACE -> 6.0;
            default -> {
                String n = mat.name();
                if (n.endsWith("_SPEAR")) yield 7.0;
                yield 0.0;
            }
        };
    }

    /**
     * Resolves the true base melee Attack Damage of any weapon (EndlessTraveler, Datapack, or Vanilla).
     * Returns 0.0 for ranged/spellbook items that do not have melee attack damage.
     */
    public double resolveBaseAttackDamage(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return 0.0;
        String id = plugin.getOraxenHook().getItemId(item);
        CombatManager.WeaponSpec etSpec = CombatManager.getWeaponSpec(id);
        if (etSpec != null) {
            return etSpec.isShield() ? 0.0 : etSpec.actualBaseDamage();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasAttributeModifiers()) {
            Collection<AttributeModifier> mods = meta.getAttributeModifiers(Attribute.ATTACK_DAMAGE);
            if (mods != null && !mods.isEmpty()) {
                double base = 1.0; // player fist base damage
                double scalar = 0.0;
                for (AttributeModifier mod : mods) {
                    if (mod.getOperation() == AttributeModifier.Operation.ADD_NUMBER) {
                        base += mod.getAmount();
                    } else if (mod.getOperation() == AttributeModifier.Operation.ADD_SCALAR) {
                        scalar += mod.getAmount();
                    }
                }
                double total = base * (1.0 + scalar);
                if (total > 0.5) return Math.round(total * 10.0) / 10.0;
            }
        }
        return resolveVanillaBaseDamage(item.getType());
    }

    public int getEnhanceLevel(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return Math.max(0, Math.min(MAX_LEVEL,
                meta.getPersistentDataContainer().getOrDefault(enhanceKey, PersistentDataType.INTEGER, 0)));
    }

    public int getStoneCost(int currentLevel) {
        if (currentLevel < 0 || currentLevel >= STONE_COSTS.length) return 20;
        return STONE_COSTS[currentLevel];
    }

    public double getVaultCost(int currentLevel) {
        return 300.0 * (currentLevel + 1);
    }

    public int getCoinsCost(int currentLevel) {
        return currentLevel >= 5 ? (currentLevel - 3) : 0;
    }

    public int getSuccessChancePercent(int currentLevel) {
        if (currentLevel < 0 || currentLevel >= SUCCESS_CHANCES.length) return 0;
        return SUCCESS_CHANCES[currentLevel];
    }

    public static boolean isMagicItem(String itemId) {
        if (itemId == null) return false;
        String lower = itemId.toLowerCase(Locale.ROOT);
        return lower.startsWith("et_spellbook_") || lower.startsWith("et_staff_");
    }

    public int getBonusDamagePercent(int level) {
        return Math.max(0, level) * 4;
    }

    public double getDamageMultiplier(int level) {
        return 1.0 + (Math.max(0, level) * 0.04);
    }

    public static int getBonusCooldownReductionPercent(int level) {
        return Math.max(0, Math.min(MAX_LEVEL, level)) * MAGIC_CDR_PER_LEVEL_PERCENT;
    }

    public double getCooldownReduction(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return 0.0;
        String id = plugin.getOraxenHook().getItemId(item);
        if (!isMagicItem(id)) return 0.0;
        return getBonusCooldownReductionPercent(getEnhanceLevel(item)) / 100.0;
    }

    public static int getMaxEnhanceForProfile(PlayerProfile profile) {
        if (profile == null) return 2;
        var unlocked = profile.getUnlockedChapters();
        if (unlocked.contains("ch5_cataclysm")) return 10;
        if (unlocked.contains("ch4_aether")) return 7;
        if (unlocked.contains("ch3_undergarden")) return 5;
        if (unlocked.contains("ch2_twilight")) return 3;
        return 2;
    }

    public boolean attemptEnhance(Player player) {
        return attemptEnhance(player, player.getInventory().getHeldItemSlot());
    }

    public boolean attemptEnhance(Player player, int inventorySlot) {
        if (inventorySlot < 0 || inventorySlot >= player.getInventory().getSize()) {
            plugin.getMessages().send(player, "forge-invalid-item");
            return false;
        }
        ItemStack hand = player.getInventory().getItem(inventorySlot);
        if (!isEnhanceable(hand)) {
            plugin.getMessages().send(player, "forge-invalid-item");
            return false;
        }
        String customId = plugin.getOraxenHook().getCustomItemId(hand);
        if (customId != null && !plugin.getCombatManager().checkWeaponChapterUnlocked(player, customId, true)) {
            return false;
        }
        int cur = getEnhanceLevel(hand);
        if (cur >= MAX_LEVEL) {
            plugin.getMessages().send(player, "forge-max-level");
            return false;
        }

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        int chapterCap = getMaxEnhanceForProfile(profile);
        if (cur >= chapterCap) {
            plugin.getMessages().send(player, "forge-chapter-cap", Map.of(
                    "cap", String.valueOf(chapterCap),
                    "chapter", plugin.getQuestManager().getHighestUnlockedChapterTitle(profile)
            ));
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.8f, 1.0f);
            return false;
        }

        int stones = getStoneCost(cur);
        double vault = getVaultCost(cur);
        int coins = getCoinsCost(cur);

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
        player.getInventory().setItem(inventorySlot, hand);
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
        int bonusPct = getBonusDamagePercent(newLevel);
        String itemId = plugin.getOraxenHook().getItemId(item);
        boolean magic = isMagicItem(itemId);
        int cdrPct = magic ? getBonusCooldownReductionPercent(newLevel) : 0;
        Component line = magic
                ? plugin.getMessages().parse("<gold>⚔ Cường hóa: <yellow>+" + newLevel
                + "</yellow> <gray>(+" + bonusPct + "% ST & Phép | -" + cdrPct + "% Hồi Chiêu)</gray>")
                : plugin.getMessages().parse("<gold>⚔ Cường hóa: <yellow>+" + newLevel
                + "</yellow> <gray>(+" + bonusPct + "% ST & Phép)</gray>");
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

        // For Datapack & Vanilla melee weapons (non-ET weapon specs), also display true boosted damage clearly!
        if (CombatManager.getWeaponSpec(itemId) == null) {
            double baseDmg = resolveBaseAttackDamage(item);
            if (baseDmg > 0.0) {
                double boostedDmg = baseDmg * getDamageMultiplier(newLevel);
                Component dmgLine = plugin.getMessages().parse(String.format(Locale.US,
                        "<red>✦ Sát Thương Thực: <white>%.1f → <gold>%.1f ST</gold></white> <gray>(+%d%%)</gray></red>",
                        baseDmg, boostedDmg, bonusPct));
                boolean dmgUpdated = false;
                for (int i = 0; i < lore.size(); i++) {
                    String p = PlainTextComponentSerializer.plainText().serialize(lore.get(i));
                    if (p.contains("Sát Thương Thực:")) {
                        lore.set(i, dmgLine);
                        dmgUpdated = true;
                        break;
                    }
                }
                if (!dmgUpdated) lore.add(dmgLine);
            }
        }

        meta.lore(lore);
        item.setItemMeta(meta);
        if (plugin.getCombatManager() != null && CombatManager.getWeaponSpec(itemId) != null) {
            plugin.getCombatManager().applyWeaponLore(item, itemId);
        }
    }

    public void refreshMagicEnhanceLore(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return;
        String itemId = plugin.getOraxenHook().getItemId(item);
        if (!isMagicItem(itemId)) return;
        int lvl = getEnhanceLevel(item);
        if (lvl <= 0) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        int bonusPct = getBonusDamagePercent(lvl);
        int cdrPct = getBonusCooldownReductionPercent(lvl);
        Component expected = plugin.getMessages().parse("<gold>⚔ Cường hóa: <yellow>+" + lvl
                + "</yellow> <gray>(+" + bonusPct + "% ST & Phép | -" + cdrPct + "% Hồi Chiêu)</gray>");
        boolean updated = false;
        for (int i = 0; i < lore.size(); i++) {
            String p = PlainTextComponentSerializer.plainText().serialize(lore.get(i));
            if (p.contains("⚔ Cường hóa:")) {
                if (p.contains("Hồi Chiêu")) return;
                lore.set(i, expected);
                updated = true;
                break;
            }
        }
        if (!updated) lore.add(expected);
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
