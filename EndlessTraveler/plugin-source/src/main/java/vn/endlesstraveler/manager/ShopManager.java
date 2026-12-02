package vn.endlesstraveler.manager;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.ShopItem;

import java.util.*;

public class ShopManager {
    private final EndlessTravelerPlugin plugin;
    private final Map<String, ShopItem> items = new LinkedHashMap<>();

    public ShopManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        items.clear();
        YamlConfiguration cfg = plugin.getConfigManager().getShop();
        ConfigurationSection sec = cfg.getConfigurationSection("shop");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(id);
            if (s == null) continue;
            Material mat = Material.matchMaterial(s.getString("icon-material", "PAPER"));
            if (mat == null) mat = Material.PAPER;
            items.put(id, new ShopItem(
                    id,
                    s.getString("item-id", id),
                    Math.max(1, s.getInt("amount", 1)),
                    s.getBoolean("buyable", true),
                    Math.max(0.0, s.getDouble("vault-price", 0.0)),
                    Math.max(0, s.getInt("coins-price", 0)),
                    Math.max(0.0, s.getDouble("sell-vault", 0.0)),
                    mat
            ));
        }
    }

    public Collection<ShopItem> getShopItems() {
        return items.values();
    }

    public ShopItem getShopItem(String id) {
        return items.get(id);
    }

    public void buy(Player player, ShopItem shopItem) {
        if (!shopItem.buyable() || (shopItem.vaultPrice() <= 0.0 && shopItem.coinsPrice() <= 0)) {
            plugin.getMessages().send(player, "shop-not-buyable");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (shopItem.coinsPrice() > 0 && profile.getCoins() < shopItem.coinsPrice()) {
            plugin.getMessages().send(player, "shop-not-enough-coins", Map.of("coins", String.valueOf(shopItem.coinsPrice())));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }
        if (shopItem.vaultPrice() > 0) {
            if (!plugin.getVaultHook().isAvailable() || !plugin.getVaultHook().has(player, shopItem.vaultPrice())) {
                plugin.getMessages().send(player, "shop-not-enough-money",
                        Map.of("price", plugin.getVaultHook().format(shopItem.vaultPrice())));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return;
            }
            plugin.getVaultHook().withdraw(player, shopItem.vaultPrice());
        }
        if (shopItem.coinsPrice() > 0) {
            profile.addCoins(-shopItem.coinsPrice());
        }

        ItemStack stack = plugin.getOraxenHook().createItem(shopItem.itemId(), shopItem.amount());
        if (stack != null) {
            Map<Integer, ItemStack> left = player.getInventory().addItem(stack);
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        plugin.getMessages().send(player, "shop-bought", Map.of(
                "amount", String.valueOf(shopItem.amount()),
                "item", plugin.getOraxenHook().friendlyName(shopItem.itemId())
        ));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.2f);
    }

    public void sell(Player player, ShopItem shopItem) {
        if (shopItem.sellVault() <= 0 || !plugin.getVaultHook().isAvailable()) {
            plugin.getMessages().send(player, "shop-not-sellable");
            return;
        }
        boolean expectCustom = shopItem.itemId().toLowerCase(Locale.ROOT).startsWith("et_");
        ItemStack[] contents = player.getInventory().getContents();
        int soldIndex = -1;
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() == Material.AIR) continue;
            if (!expectCustom && plugin.getOraxenHook().getCustomItemId(item) != null) {
                continue; // Never sell custom et_* items as vanilla ingredients
            }
            if (plugin.getOraxenHook().matchesId(item, shopItem.itemId())) {
                soldIndex = i;
                break;
            }
        }
        if (soldIndex < 0) {
            plugin.getMessages().send(player, "shop-missing-item");
            return;
        }
        ItemStack sold = contents[soldIndex];
        sold.setAmount(sold.getAmount() - 1);
        if (sold.getAmount() <= 0) {
            player.getInventory().setItem(soldIndex, null);
        }
        plugin.getVaultHook().deposit(player, shopItem.sellVault());
        plugin.getMessages().send(player, "shop-sold", Map.of(
                "amount", "1",
                "item", plugin.getOraxenHook().friendlyName(shopItem.itemId())
        ));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.0f);
    }
}
