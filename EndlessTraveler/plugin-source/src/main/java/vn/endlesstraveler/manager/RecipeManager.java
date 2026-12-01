package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.util.*;

/**
 * Registers all 21 shaped 3x3 Crafting Table recipes for EndlessTraveler items
 * and automatically unlocks them in every player's native Recipe Book upon join.
 */
public class RecipeManager {
    private final EndlessTravelerPlugin plugin;
    private final List<NamespacedKey> registeredKeys = new ArrayList<>();

    public RecipeManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public synchronized void registerAll() {
        clearRegistered();

        register("et_orb_rebirth", 1, CraftingBookCategory.MISC,
                new String[]{"ADA", "BEB", "ADA"},
                Map.of(
                        'A', Material.AMETHYST_SHARD,
                        'D', Material.DIAMOND,
                        'B', Material.BLAZE_POWDER,
                        'E', Material.ENDER_EYE
                ));

        register("et_mana_elixir", 2, CraftingBookCategory.MISC,
                new String[]{" A ", "LGL", " L "},
                Map.of(
                        'A', Material.AMETHYST_SHARD,
                        'L', Material.LAPIS_LAZULI,
                        'G', Material.GLASS_BOTTLE
                ));

        register("et_upgrade_stone", 1, CraftingBookCategory.MISC,
                new String[]{"QAQ", "ADA", "QAQ"},
                Map.of(
                        'Q', Material.QUARTZ,
                        'A', Material.AMETHYST_SHARD,
                        'D', Material.DIAMOND
                ));

        register("et_backpack", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"LLL", "LCL", "LIL"},
                Map.of(
                        'L', Material.LEATHER,
                        'C', Material.CHEST,
                        'I', Material.IRON_INGOT
                ));

        register("et_waystone_scroll", 1, CraftingBookCategory.MISC,
                new String[]{" P ", "PEP", " L "},
                Map.of(
                        'P', Material.PAPER,
                        'E', Material.ENDER_PEARL,
                        'L', Material.LAPIS_LAZULI
                ));

        register("et_stew_traveler", 1, CraftingBookCategory.MISC,
                new String[]{" C ", "PBP", " W "},
                Map.of(
                        'C', Material.CARROT,
                        'P', Material.POTATO,
                        'B', Material.COOKED_BEEF,
                        'W', Material.BOWL
                ));

        register("et_honey_cake", 1, CraftingBookCategory.MISC,
                new String[]{"SHS", "WWW", " E "},
                Map.of(
                        'S', Material.SUGAR,
                        'H', Material.HONEY_BOTTLE,
                        'W', Material.WHEAT,
                        'E', Material.EGG
                ));

        register("et_belt_lantern", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"LIL", "IAI", "LIL"},
                Map.of(
                        'L', Material.LEATHER,
                        'I', Material.IRON_INGOT,
                        'A', Material.LANTERN
                ));

        register("et_ring_mana", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"GAG", "G G", "GLG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'A', Material.AMETHYST_SHARD,
                        'L', Material.LAPIS_BLOCK
                ));

        register("et_ring_power", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"GBG", "G G", "GDG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'B', Material.BLAZE_POWDER,
                        'D', Material.DIAMOND
                ));

        register("et_ring_vampiric", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"GRG", "G G", "GNG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'R', Material.REDSTONE_BLOCK,
                        'N', Material.NETHERITE_SCRAP
                ));

        register("et_amulet_vitality", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{" S ", "S S", "GAG"},
                Map.of(
                        'S', Material.STRING,
                        'G', Material.GOLD_INGOT,
                        'A', Material.GOLDEN_APPLE
                ));

        register("et_amulet_wind", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{" S ", "S S", "FPF"},
                Map.of(
                        'S', Material.STRING,
                        'F', Material.FEATHER,
                        'P', Material.PHANTOM_MEMBRANE
                ));

        register("et_emblem_scholar", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"GEG", "BDB", "GEG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'E', Material.EMERALD,
                        'B', Material.BOOK,
                        'D', Material.DIAMOND
                ));

        register("et_spellbook_fire", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"BFB", "BKB", "DMD"},
                Map.of(
                        'B', Material.BLAZE_POWDER,
                        'F', Material.FIRE_CHARGE,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND,
                        'M', Material.MAGMA_CREAM
                ));

        register("et_spellbook_frost", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"PBP", "IKI", "DPD"},
                Map.of(
                        'P', Material.PACKED_ICE,
                        'B', Material.BLUE_ICE,
                        'I', Material.PRISMARINE_CRYSTALS,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND
                ));

        register("et_spellbook_lightning", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"CLC", "AKA", "DCD"},
                Map.of(
                        'C', Material.COPPER_INGOT,
                        'L', Material.LIGHTNING_ROD,
                        'A', Material.AMETHYST_SHARD,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND
                ));

        register("et_spellbook_void", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"OCO", "EKE", "DND"},
                Map.of(
                        'O', Material.OBSIDIAN,
                        'C', Material.CRYING_OBSIDIAN,
                        'E', Material.ENDER_EYE,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND,
                        'N', Material.ECHO_SHARD
                ));

        register("et_spellbook_holy", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"GAG", "LKL", "DGD"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'A', Material.GOLDEN_APPLE,
                        'L', Material.GLOWSTONE_DUST,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND
                ));

        register("et_blade_origin", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{" I ", "AIA", " S "},
                Map.of(
                        'I', Material.IRON_INGOT,
                        'A', Material.AMETHYST_SHARD,
                        'S', Material.STICK
                ));

        register("et_shield_medusa", 1, CraftingBookCategory.EQUIPMENT,
                new String[]{"EOE", "FHF", "EOE"},
                Map.of(
                        'E', Material.EMERALD,
                        'O', Material.OBSIDIAN,
                        'F', Material.FERMENTED_SPIDER_EYE,
                        'H', Material.SHIELD
                ));

        for (Player online : Bukkit.getOnlinePlayers()) {
            discoverAll(online);
        }
        plugin.getLogger().info("Đã đăng ký " + registeredKeys.size() + " công thức Bàn Chế Tạo (tự mở khóa Sách Công Thức).");
    }

    private void register(String itemId, int amount, CraftingBookCategory category,
                          String[] shape, Map<Character, Material> ingredients) {
        try {
            NamespacedKey key = new NamespacedKey(plugin, "recipe_" + itemId);
            Bukkit.removeRecipe(key);
            ItemStack result = plugin.getOraxenHook().createItem(itemId, amount);
            if (result == null) {
                plugin.getLogger().warning("Bỏ qua công thức " + itemId + " vì không tạo được Oraxen item.");
                return;
            }
            ShapedRecipe recipe = new ShapedRecipe(key, result);
            recipe.shape(shape);
            recipe.setCategory(category);
            for (Map.Entry<Character, Material> entry : ingredients.entrySet()) {
                recipe.setIngredient(entry.getKey(), entry.getValue());
            }
            Bukkit.addRecipe(recipe);
            registeredKeys.add(key);
        } catch (Throwable t) {
            plugin.getLogger().warning("Lỗi đăng ký công thức " + itemId + ": " + t.getMessage());
        }
    }

    public void discoverAll(Player player) {
        if (player == null || !player.isOnline() || registeredKeys.isEmpty()) return;
        player.discoverRecipes(registeredKeys);
    }

    public List<NamespacedKey> getRegisteredKeys() {
        return Collections.unmodifiableList(registeredKeys);
    }

    public synchronized void clearRegistered() {
        for (NamespacedKey key : registeredKeys) {
            Bukkit.removeRecipe(key);
        }
        registeredKeys.clear();
    }
}
