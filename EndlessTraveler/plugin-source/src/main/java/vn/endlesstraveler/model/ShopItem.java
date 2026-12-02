package vn.endlesstraveler.model;

import org.bukkit.Material;

public record ShopItem(
        String id,
        String itemId,
        int amount,
        boolean buyable,
        double vaultPrice,
        int coinsPrice,
        double sellVault,
        Material iconMaterial,
        String category
) {
}
