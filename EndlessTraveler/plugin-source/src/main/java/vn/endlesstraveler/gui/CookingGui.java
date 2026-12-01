package vn.endlesstraveler.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.manager.SurvivalManager;

import java.util.ArrayList;
import java.util.List;

public class CookingGui {
    public static void open(EndlessTravelerPlugin plugin, Player player) {
        MenuHolder menu = new MenuHolder(plugin, 36, "<green><bold>🍲 Nồi Nấu Lữ Khách</bold></green>");
        menu.fillBorder(plugin, Material.LIME_STAINED_GLASS_PANE);

        int[] slots = {11, 12, 13, 14, 15};
        List<SurvivalManager.CookRecipe> recipes = plugin.getSurvivalManager().getRecipes();
        for (int i = 0; i < recipes.size() && i < slots.length; i++) {
            SurvivalManager.CookRecipe r = recipes.get(i);
            List<String> lore = new ArrayList<>(r.effectLore());
            lore.add("");
            lore.add("<gray>Nguyên liệu cần:");
            boolean canCook = true;
            for (SurvivalManager.IngredientReq req : r.ingredients()) {
                int has = plugin.getQuestManager().countMatchingItems(player, req.itemId());
                if (has < req.amount()) canCook = false;
                String color = has >= req.amount() ? "<green>" : "<red>";
                lore.add("  " + color + "• " + plugin.getOraxenHook().friendlyName(req.itemId())
                        + " (" + has + "/" + req.amount() + ")");
            }
            lore.add("");
            lore.add(canCook ? "<yellow>▸ Click để Nấu Ngay!</yellow>" : "<red>Thiếu nguyên liệu</red>");

            ItemStack icon = plugin.getOraxenHook().createGuiIcon(r.resultItemId(), r.fallbackIcon());
            menu.setItem(slots[i], MenuHolder.makeIcon(plugin, icon, r.displayName(), lore, canCook), (p, c) -> {
                plugin.getSurvivalManager().tryCook(p, r);
                open(plugin, p);
            });
        }

        menu.setItem(31, MenuHolder.makeIcon(plugin, Material.ARROW, "<yellow>◀ Quay lại Sổ Tay</yellow>", List.of(), false),
                (p, c) -> MainMenuGui.open(plugin, p));

        player.openInventory(menu.getInventory());
    }
}
