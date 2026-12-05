package vn.endlesstraveler.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.inventory.view.EnchantmentView;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.CombatManager;
import vn.endlesstraveler.manager.ForgeManager;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Enables normal Minecraft enchanting (Enchanting Table + Anvil + Enchanted Books,
 * including datapack enchantments) for custom EndlessTraveler equipment whose base
 * material differs from its RPG equipment role:
 * - Scythe (et_scythe_reaper, NETHERITE_HOE) -> Sword/Weapon enchantments
 * - Staffs (et_staff_*, BLAZE_ROD/HOE) -> Sword/Weapon enchantments
 * - 3D Crowns & Hats (et_crown_*, et_hat_*, et_mask_*, et_halo_*, PAPER) -> Helmet enchantments
 * Standard-material weapons/shields/fishing rods already work natively in Minecraft.
 */
public class CustomEnchantListener implements Listener {
    private final EndlessTravelerPlugin plugin;

    public CustomEnchantListener(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public static boolean isEnchantableEquipment(String itemId, Material type) {
        if (itemId == null || itemId.isEmpty()) return false;
        String lower = itemId.toLowerCase(Locale.ROOT);
        if (CombatManager.getWeaponSpec(lower) != null) return true;
        if (lower.startsWith("et_blade_") || lower.startsWith("et_staff_")
                || lower.startsWith("et_scythe_") || lower.startsWith("et_dagger_")
                || lower.startsWith("et_trident_") || lower.startsWith("et_spear_")
                || lower.startsWith("et_greatsword_") || lower.startsWith("et_hammer_")
                || lower.startsWith("et_shield_") || lower.startsWith("et_gauntlet_")) {
            return true;
        }
        if (lower.startsWith("et_crown_") || lower.startsWith("et_hat_")
                || lower.startsWith("et_mask_") || lower.startsWith("et_halo_")) {
            return true;
        }
        if (lower.startsWith("et_rod_")) {
            return true;
        }
        return false;
    }

    /**
     * Resolves the vanilla proxy material used to determine compatible enchantments
     * for custom gear whose base item material doesn't match its RPG class.
     * Returns null when the item's native material already handles enchanting properly.
     */
    public static Material resolveEnchantProxyMaterial(String itemId, Material actualType) {
        if (itemId == null || itemId.isEmpty()) return null;
        String lower = itemId.toLowerCase(Locale.ROOT);

        // 3D Crowns / Hats (PAPER) -> Helmet enchantments
        if (lower.startsWith("et_crown_") || lower.startsWith("et_hat_")
                || lower.startsWith("et_mask_") || lower.startsWith("et_halo_")) {
            if (actualType == null || !actualType.name().endsWith("_HELMET")) {
                return Material.DIAMOND_HELMET;
            }
            return null;
        }

        // Scythe (NETHERITE_HOE) & Magic Staffs (BLAZE_ROD / HOE) -> Sword/Weapon enchantments
        if (lower.equals("et_scythe_reaper") || lower.startsWith("et_scythe_") || lower.startsWith("et_staff_")) {
            if (actualType == null || !actualType.name().endsWith("_SWORD")) {
                return Material.DIAMOND_SWORD;
            }
            return null;
        }

        return null;
    }

    public static boolean isTechnicalDatapackEnchant(Enchantment ench) {
        if (ench == null) return false;
        String key = ench.getKey().asString().toLowerCase(Locale.ROOT);
        return key.contains("_technical/") || key.contains("function_only");
    }

    public static boolean hasOnlyTechnicalEnchants(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;
        Map<Enchantment, Integer> enchants = item.getEnchantments();
        if (enchants.isEmpty()) return false;
        for (Enchantment e : enchants.keySet()) {
            if (!isTechnicalDatapackEnchant(e)) return false;
        }
        return true;
    }

    public static boolean isDatapackAnvilRescueNeeded(ItemStack first) {
        if (first == null || first.getType().isAir()) return false;
        // 1. Datapack melee weapon built on a Hoe (e.g. Stellarity Starless Scythe)
        if (first.getType().name().endsWith("_HOE") && ForgeManager.hasCustomMeleeDamage(first)) {
            return true;
        }
        // 2. Datapack item with inflated repair_cost >= 40 (e.g. Incendium Firestorm / Sentry's Wrath rc=1000)
        ItemMeta meta = first.getItemMeta();
        if (meta instanceof Repairable rep && rep.getRepairCost() >= 40) {
            return true;
        }
        // 3. Datapack weapon carrying _technical/* enchantments (e.g. Stellarity Dragonblade/Harvester/Kaleidoscope/Prismember)
        for (Enchantment e : first.getEnchantments().keySet()) {
            if (isTechnicalDatapackEnchant(e)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasConflictIgnoringTechnical(Enchantment candidate, Set<Enchantment> existing, boolean ignoreTechnical) {
        for (Enchantment other : existing) {
            if (other.equals(candidate)) continue;
            if (ignoreTechnical && isTechnicalDatapackEnchant(other)) continue;
            if (candidate.conflictsWith(other) || other.conflictsWith(candidate)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isZeroDurability(Material mat) {
        if (mat == null) return true;
        if (org.bukkit.Bukkit.getServer() != null) {
            return mat.getMaxDurability() <= 0;
        }
        String name = mat.name();
        return !(name.endsWith("_SWORD") || name.endsWith("_AXE") || name.endsWith("_PICKAXE")
                || name.endsWith("_SHOVEL") || name.endsWith("_HOE")
                || name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS")
                || mat == Material.TRIDENT || mat == Material.MACE
                || mat == Material.SHIELD || mat == Material.FISHING_ROD
                || mat == Material.BOW || mat == Material.CROSSBOW || mat == Material.ELYTRA);
    }

    private static boolean isUselessDurabilityEnchant(Enchantment ench, Material itemMat) {
        if (!isZeroDurability(itemMat)) return false;
        return Enchantment.UNBREAKING.equals(ench) || Enchantment.MENDING.equals(ench);
    }

    public static boolean canApplyToProxy(Enchantment ench, ItemStack proxy, Material actualItemMat) {
        if (ench == null || proxy == null) return false;
        if (isUselessDurabilityEnchant(ench, actualItemMat)) return false;
        return ench.canEnchantItem(proxy);
    }

    private static boolean hasConflict(Enchantment candidate, Set<Enchantment> existing) {
        for (Enchantment other : existing) {
            if (!other.equals(candidate) && (candidate.conflictsWith(other) || other.conflictsWith(candidate))) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getItem(0);
        ItemStack second = inv.getItem(1);
        if (first == null || first.getType().isAir()) return;

        String firstId = plugin.getOraxenHook().getCustomItemId(first);
        Material proxyMat = resolveEnchantProxyMaterial(firstId, first.getType());
        boolean datapackRescue = (proxyMat == null) && !CustomItemProtectionListener.isCustomEtId(firstId)
                && isDatapackAnvilRescueNeeded(first);
        if (proxyMat == null && !datapackRescue) return;

        // Only handle Enchanted Book merging here; vanilla handles plain renaming or repair
        if (second == null || second.getType() != Material.ENCHANTED_BOOK) return;
        if (CustomItemProtectionListener.isCustomEtId(plugin.getOraxenHook().getCustomItemId(second))) {
            event.setResult(null);
            return;
        }
        if (!(second.getItemMeta() instanceof EnchantmentStorageMeta bookMeta)) return;
        Map<Enchantment, Integer> stored = bookMeta.getStoredEnchants();
        if (stored.isEmpty()) return;

        Material effectiveProxyMat = proxyMat != null
                ? proxyMat
                : (first.getType().name().endsWith("_HOE") && ForgeManager.hasCustomMeleeDamage(first)
                        ? Material.DIAMOND_SWORD
                        : first.getType());
        ItemStack proxy = new ItemStack(effectiveProxyMat);
        ItemStack result = first.clone();
        Map<Enchantment, Integer> current = new LinkedHashMap<>(result.getEnchantments());

        int enchantCost = 0;
        boolean changed = false;

        for (Map.Entry<Enchantment, Integer> entry : stored.entrySet()) {
            Enchantment ench = entry.getKey();
            int bookLvl = entry.getValue();
            if (!canApplyToProxy(ench, proxy, first.getType())) continue;
            if (hasConflictIgnoringTechnical(ench, current.keySet(), datapackRescue)) {
                enchantCost += 1;
                continue;
            }

            int curLvl = current.getOrDefault(ench, 0);
            int targetLvl;
            if (curLvl == bookLvl && curLvl < ench.getMaxLevel()) {
                targetLvl = curLvl + 1;
            } else if (bookLvl > curLvl) {
                targetLvl = Math.min(bookLvl, ench.getMaxLevel());
            } else {
                continue;
            }

            current.put(ench, targetLvl);
            result.addUnsafeEnchantment(ench, targetLvl);
            int unitCost = Math.max(1, ench.getAnvilCost() / 2);
            enchantCost += Math.max(1, unitCost * targetLvl);
            changed = true;
        }

        // Handle optional rename while preserving MiniMessage/datapack display name when unchanged
        AnvilView view = event.getView();
        String renameText = view.getRenameText();
        boolean renamed = false;
        ItemMeta resMeta = result.getItemMeta();
        if (resMeta != null && renameText != null && !renameText.isBlank()) {
            String curPlain = resMeta.hasDisplayName() && resMeta.displayName() != null
                    ? PlainTextComponentSerializer.plainText().serialize(resMeta.displayName())
                    : "";
            if (!renameText.equals(curPlain)) {
                resMeta.displayName(Component.text(renameText));
                renamed = true;
            }
        }

        if (!changed && !renamed) {
            if (proxyMat != null) {
                event.setResult(null);
            }
            return;
        }

        int rawPrior1 = (first.getItemMeta() instanceof Repairable r1) ? Math.max(0, r1.getRepairCost()) : 0;
        // Clamp datapack anti-anvil repair_cost (e.g. Incendium rc=1000) so players can enchant normally
        int prior1 = datapackRescue && rawPrior1 >= 40 ? 4 : Math.min(31, rawPrior1);
        int prior2 = (bookMeta instanceof Repairable r2) ? Math.min(31, Math.max(0, r2.getRepairCost())) : 0;
        int totalCost = prior1 + prior2 + enchantCost + (renamed ? 1 : 0);
        if (totalCost < 1) totalCost = 1;
        if (totalCost > 35) totalCost = 35;

        if (resMeta instanceof Repairable rep) {
            int nextPrior = Math.min(20, Math.max(prior1, prior2) * 2 + 1);
            rep.setRepairCost(nextPrior);
        }
        if (resMeta != null) {
            result.setItemMeta(resMeta);
        }

        event.setResult(result);
        view.setRepairCost(totalCost);
        view.setRepairItemCountCost(1);
    }

    private Material resolveTableProxy(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        String itemId = plugin.getOraxenHook().getCustomItemId(item);
        Material etProxy = resolveEnchantProxyMaterial(itemId, item.getType());
        if (etProxy != null) {
            return item.getEnchantments().isEmpty() ? etProxy : null;
        }
        if (!CustomItemProtectionListener.isCustomEtId(itemId)) {
            boolean isMeleeHoe = item.getType().name().endsWith("_HOE") && ForgeManager.hasCustomMeleeDamage(item);
            if (isMeleeHoe && (item.getEnchantments().isEmpty() || hasOnlyTechnicalEnchants(item))) {
                return Material.DIAMOND_SWORD;
            }
            if (hasOnlyTechnicalEnchants(item)) {
                return item.getType();
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onPrepareItemEnchant(PrepareItemEnchantEvent event) {
        ItemStack item = event.getItem();
        Material proxyMat = resolveTableProxy(item);
        if (proxyMat == null) return;

        EnchantmentOffer[] rolled;
        try {
            rolled = EnchantmentOffer.rollEnchantmentOffers(
                    new ItemStack(proxyMat),
                    event.getView().getEnchantmentSeed(),
                    event.getEnchantmentBonus(),
                    3
            );
        } catch (Throwable ignored) {
            return;
        }
        if (rolled == null) return;

        EnchantmentOffer[] targetOffers = event.getOffers();
        boolean anyOffer = false;
        Enchantment fallbackEnch = proxyMat == Material.DIAMOND_HELMET
                ? Enchantment.PROTECTION
                : Enchantment.SHARPNESS;

        for (int i = 0; i < Math.min(targetOffers.length, rolled.length); i++) {
            EnchantmentOffer offer = rolled[i];
            if (offer != null) {
                if (isUselessDurabilityEnchant(offer.getEnchantment(), item.getType())) {
                    int lvl = Math.max(1, Math.min(offer.getEnchantmentLevel(), fallbackEnch.getMaxLevel()));
                    offer = new EnchantmentOffer(fallbackEnch, lvl, offer.getCost());
                }
                targetOffers[i] = offer;
                anyOffer = true;
            } else {
                targetOffers[i] = null;
            }
        }

        if (anyOffer) {
            event.setCancelled(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onEnchantItem(EnchantItemEvent event) {
        ItemStack item = event.getItem();
        Material proxyMat = resolveTableProxy(item);
        if (proxyMat == null) return;

        Player player = event.getEnchanter();
        int button = Math.max(0, Math.min(2, event.whichButton()));
        int lapisCost = button + 1;
        int requiredLevel = event.getExpLevelCost();

        if (!(event.getInventory() instanceof EnchantingInventory enchInv)) return;

        boolean creative = player.getGameMode() == GameMode.CREATIVE;
        ItemStack lapis = enchInv.getSecondary();
        if (!creative) {
            if (player.getLevel() < requiredLevel) {
                event.setCancelled(true);
                return;
            }
            if (lapis == null || lapis.getType() != Material.LAPIS_LAZULI || lapis.getAmount() < lapisCost) {
                event.setCancelled(true);
                return;
            }
        }

        int seed = (event.getView() instanceof EnchantmentView ev)
                ? ev.getEnchantmentSeed()
                : player.getEnchantmentSeed();
        Random rng = new Random(seed ^ ((button + 1L) * 0x9E3779B97F4A7C15L));

        Map<Enchantment, Integer> chosen = new LinkedHashMap<>();
        Enchantment hint = event.getEnchantmentHint();
        int hintLvl = event.getLevelHint();
        if (hint != null && hintLvl > 0 && !isUselessDurabilityEnchant(hint, item.getType())) {
            chosen.put(hint, Math.min(hintLvl, hint.getMaxLevel()));
        }

        try {
            ItemStack proxy = new ItemStack(proxyMat);
            ItemStack enchantedProxy = proxy.enchantWithLevels(Math.max(1, requiredLevel), false, rng);
            for (Map.Entry<Enchantment, Integer> e : enchantedProxy.getEnchantments().entrySet()) {
                Enchantment ench = e.getKey();
                if (chosen.containsKey(ench)) continue;
                if (isUselessDurabilityEnchant(ench, item.getType())) continue;
                if (hasConflict(ench, chosen.keySet())) continue;
                chosen.put(ench, Math.min(e.getValue(), ench.getMaxLevel()));
            }
        } catch (Throwable ignored) {
        }

        if (chosen.isEmpty()) {
            Enchantment fallback = proxyMat == Material.DIAMOND_HELMET
                    ? Enchantment.PROTECTION
                    : Enchantment.SHARPNESS;
            chosen.put(fallback, 1);
        }

        // Cancel vanilla handler (which strips "incompatible" enchants from HOE/BLAZE_ROD/PAPER)
        // and execute the exact vanilla XP/Lapis/Seed transaction cleanly.
        event.setCancelled(true);

        if (!creative) {
            player.setLevel(Math.max(0, player.getLevel() - lapisCost));
            int remLapis = lapis.getAmount() - lapisCost;
            if (remLapis <= 0) {
                enchInv.setSecondary(null);
            } else {
                lapis.setAmount(remLapis);
                enchInv.setSecondary(lapis);
            }
        }

        ItemStack result = item.clone();
        result.addUnsafeEnchantments(chosen);
        enchInv.setItem(result);

        int nextSeed = ThreadLocalRandom.current().nextInt();
        player.setEnchantmentSeed(nextSeed);
        if (event.getView() instanceof EnchantmentView ev) {
            ev.setEnchantmentSeed(nextSeed);
        }

        player.playSound(event.getEnchantBlock().getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE,
                1.0f, 0.9f + ThreadLocalRandom.current().nextFloat() * 0.1f);
        player.updateInventory();
    }
}
