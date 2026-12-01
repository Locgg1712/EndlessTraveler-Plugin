package vn.endlesstraveler.model;

import org.bukkit.Material;

public record ShopItem(
        String id,
        String itemId,
        int amount,
        double vaultPrice,
        int coinsPrice,
        double sellVault,
        Material iconMaterial
) {
}
