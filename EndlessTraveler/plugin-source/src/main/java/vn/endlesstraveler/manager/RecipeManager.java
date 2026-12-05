package vn.endlesstraveler.manager;

import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.model.Quest;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registers all 19 shaped 3x3 Crafting Table recipes for EndlessTraveler items
 * (no weapons or upgrade stones; includes Chapter Certificate fusion into et_emblem_chronicle)
 * and enforces storyline quest progression.
 */
public class RecipeManager implements Listener {
    public record RecipeEntry(String itemId, NamespacedKey key, String requiredQuestId) {}

    public static final List<String> CHRONICLE_CERTIFICATES = List.of(
            "et_key_twilight",
            "et_key_undergarden",
            "et_key_aether",
            "et_key_cataclysm",
            "et_trophy_endless"
    );

    public static final Map<String, String> QUEST_UNLOCK_MAP;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("et_orb_rebirth", "q1_guardian");
        m.put("et_mana_elixir", "q1_iron");
        m.put("et_backpack", "qcf_slime");
        m.put("et_waystone_scroll", "qcf_pumpkin");
        m.put("et_stew_traveler", "ql_eat");
        m.put("et_honey_cake", "q2b_honey");
        m.put("et_belt_lantern", "qc_undead");
        m.put("et_ring_mana", "ql_cook_soup");
        m.put("et_ring_power", "qci_fire");
        m.put("et_ring_vampiric", "q2c_warden");
        m.put("et_amulet_vitality", "q2b_queen");
        m.put("et_amulet_wind", "ql_upgrade_pet");
        m.put("et_emblem_scholar", "q4b_explore");
        m.put("et_spellbook_fire", "q2_lich");
        m.put("et_spellbook_frost", "qci_frost");
        m.put("et_spellbook_lightning", "q4_valkyrie");
        m.put("et_spellbook_void", "q3_echo");
        m.put("et_spellbook_holy", "q4b_starlight");
        m.put("et_emblem_chronicle", "q5_overlord");
        QUEST_UNLOCK_MAP = Collections.unmodifiableMap(m);
    }

    private final EndlessTravelerPlugin plugin;
    private final Map<NamespacedKey, RecipeEntry> byKey = new LinkedHashMap<>();
    private final Map<String, RecipeEntry> byItem = new LinkedHashMap<>();
    private final Map<String, List<RecipeEntry>> byQuest = new LinkedHashMap<>();
    private final Set<NamespacedKey> customIngredientRecipes = new HashSet<>();
    private final Map<UUID, Long> hintCooldowns = new ConcurrentHashMap<>();

    public RecipeManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    public synchronized void registerAll() {
        clearRegistered();

        register("et_orb_rebirth", 1, CraftingBookCategory.MISC, QUEST_UNLOCK_MAP.get("et_orb_rebirth"),
                new String[]{"ADA", "BEB", "ADA"},
                Map.of(
                        'A', Material.AMETHYST_SHARD,
                        'D', Material.DIAMOND,
                        'B', Material.BLAZE_POWDER,
                        'E', Material.ENDER_EYE
                ), false);

        register("et_mana_elixir", 2, CraftingBookCategory.MISC, QUEST_UNLOCK_MAP.get("et_mana_elixir"),
                new String[]{" A ", "LGL", " L "},
                Map.of(
                        'A', Material.AMETHYST_SHARD,
                        'L', Material.LAPIS_LAZULI,
                        'G', Material.GLASS_BOTTLE
                ), false);

        register("et_backpack", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_backpack"),
                new String[]{"LLL", "LCL", "LIL"},
                Map.of(
                        'L', Material.LEATHER,
                        'C', Material.CHEST,
                        'I', Material.IRON_INGOT
                ), false);

        register("et_waystone_scroll", 1, CraftingBookCategory.MISC, QUEST_UNLOCK_MAP.get("et_waystone_scroll"),
                new String[]{" P ", "PEP", " L "},
                Map.of(
                        'P', Material.PAPER,
                        'E', Material.ENDER_PEARL,
                        'L', Material.LAPIS_LAZULI
                ), false);

        register("et_stew_traveler", 1, CraftingBookCategory.MISC, QUEST_UNLOCK_MAP.get("et_stew_traveler"),
                new String[]{" C ", "PBP", " W "},
                Map.of(
                        'C', Material.CARROT,
                        'P', Material.POTATO,
                        'B', Material.COOKED_BEEF,
                        'W', Material.BOWL
                ), false);

        register("et_honey_cake", 1, CraftingBookCategory.MISC, QUEST_UNLOCK_MAP.get("et_honey_cake"),
                new String[]{"SHS", "WWW", " E "},
                Map.of(
                        'S', Material.SUGAR,
                        'H', Material.HONEY_BOTTLE,
                        'W', Material.WHEAT,
                        'E', Material.EGG
                ), false);

        register("et_belt_lantern", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_belt_lantern"),
                new String[]{"LIL", "IAI", "LIL"},
                Map.of(
                        'L', Material.LEATHER,
                        'I', Material.IRON_INGOT,
                        'A', Material.LANTERN
                ), false);

        register("et_ring_mana", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_ring_mana"),
                new String[]{"GAG", "G G", "GLG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'A', Material.AMETHYST_SHARD,
                        'L', Material.LAPIS_BLOCK
                ), false);

        register("et_ring_power", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_ring_power"),
                new String[]{"GBG", "G G", "GDG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'B', Material.BLAZE_POWDER,
                        'D', Material.DIAMOND
                ), false);

        register("et_ring_vampiric", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_ring_vampiric"),
                new String[]{"GRG", "G G", "GNG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'R', Material.REDSTONE_BLOCK,
                        'N', Material.NETHERITE_SCRAP
                ), false);

        register("et_amulet_vitality", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_amulet_vitality"),
                new String[]{" S ", "S S", "GAG"},
                Map.of(
                        'S', Material.STRING,
                        'G', Material.GOLD_INGOT,
                        'A', Material.GOLDEN_APPLE
                ), false);

        register("et_amulet_wind", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_amulet_wind"),
                new String[]{" S ", "S S", "FPF"},
                Map.of(
                        'S', Material.STRING,
                        'F', Material.FEATHER,
                        'P', Material.PHANTOM_MEMBRANE
                ), false);

        register("et_emblem_scholar", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_emblem_scholar"),
                new String[]{"GEG", "BDB", "GEG"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'E', Material.EMERALD,
                        'B', Material.BOOK,
                        'D', Material.DIAMOND
                ), false);

        register("et_spellbook_fire", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_spellbook_fire"),
                new String[]{"BFB", "BKB", "DMD"},
                Map.of(
                        'B', Material.BLAZE_POWDER,
                        'F', Material.FIRE_CHARGE,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND,
                        'M', Material.MAGMA_CREAM
                ), false);

        register("et_spellbook_frost", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_spellbook_frost"),
                new String[]{"PBP", "IKI", "DPD"},
                Map.of(
                        'P', Material.PACKED_ICE,
                        'B', Material.BLUE_ICE,
                        'I', Material.PRISMARINE_CRYSTALS,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND
                ), false);

        register("et_spellbook_lightning", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_spellbook_lightning"),
                new String[]{"CLC", "AKA", "DCD"},
                Map.of(
                        'C', Material.COPPER_INGOT,
                        'L', Material.LIGHTNING_ROD,
                        'A', Material.AMETHYST_SHARD,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND
                ), false);

        register("et_spellbook_void", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_spellbook_void"),
                new String[]{"OCO", "EKE", "DND"},
                Map.of(
                        'O', Material.OBSIDIAN,
                        'C', Material.CRYING_OBSIDIAN,
                        'E', Material.ENDER_EYE,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND,
                        'N', Material.ECHO_SHARD
                ), false);

        register("et_spellbook_holy", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_spellbook_holy"),
                new String[]{"GAG", "LKL", "DGD"},
                Map.of(
                        'G', Material.GOLD_INGOT,
                        'A', Material.GOLDEN_APPLE,
                        'L', Material.GLOWSTONE_DUST,
                        'K', Material.BOOK,
                        'D', Material.DIAMOND
                ), false);

        register("et_emblem_chronicle", 1, CraftingBookCategory.EQUIPMENT, QUEST_UNLOCK_MAP.get("et_emblem_chronicle"),
                new String[]{" K ", "KPK", " K "},
                Map.of(
                        'K', Material.TRIPWIRE_HOOK,
                        'P', Material.PAPER
                ), true);

        // Open survival recipes for v2.3.0 World Cooking Stations, Tools & Starter Rods (unlocked from Lv.1)
        register("et_station_cooking_pot", 1, CraftingBookCategory.MISC, "",
                new String[]{"I I", "IBI", "ICI"},
                Map.of(
                        'I', Material.IRON_INGOT,
                        'B', Material.BOWL,
                        'C', Material.COPPER_INGOT
                ), false);

        register("et_station_grill", 1, CraftingBookCategory.MISC, "",
                new String[]{"BBB", "I I", "ICI"},
                Map.of(
                        'B', Material.IRON_BARS,
                        'I', Material.IRON_INGOT,
                        'C', Material.COAL
                ), false);

        register("et_station_cutting_board", 1, CraftingBookCategory.MISC, "",
                new String[]{"   ", "SSS", "PIP"},
                Map.of(
                        'S', Material.OAK_SLAB,
                        'P', Material.OAK_PLANKS,
                        'I', Material.IRON_NUGGET
                ), false);

        register("et_cooking_tool_knife", 1, CraftingBookCategory.EQUIPMENT, "",
                new String[]{"  I", " I ", "S  "},
                Map.of(
                        'I', Material.IRON_INGOT,
                        'S', Material.STICK
                ), false);

        register("et_cooking_tool_ladle", 1, CraftingBookCategory.EQUIPMENT, "",
                new String[]{"  B", " S ", "S  "},
                Map.of(
                        'B', Material.BOWL,
                        'S', Material.STICK
                ), false);

        register("et_rod_traveler", 1, CraftingBookCategory.EQUIPMENT, "",
                new String[]{"  S", " ST", "S T"},
                Map.of(
                        'S', Material.STICK,
                        'T', Material.STRING
                ), false);

        register("et_rod_hunter", 1, CraftingBookCategory.EQUIPMENT, "",
                new String[]{"  I", " ST", "S C"},
                Map.of(
                        'I', Material.IRON_INGOT,
                        'S', Material.STICK,
                        'T', Material.STRING,
                        'C', Material.COPPER_INGOT
                ), false);

        register("et_fish_trophy_stand", 1, CraftingBookCategory.MISC, "",
                new String[]{"   ", "SSS", "PGP"},
                Map.of(
                        'S', Material.OAK_SLAB,
                        'P', Material.OAK_PLANKS,
                        'G', Material.GOLD_INGOT
                ), false);

        register("et_fish_trophy_wall", 1, CraftingBookCategory.MISC, "",
                new String[]{"PPP", "PGP", "PPP"},
                Map.of(
                        'P', Material.OAK_PLANKS,
                        'G', Material.GOLD_INGOT
                ), false);

        for (Player online : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(online.getUniqueId(), online.getName());
            syncUnlockedRecipes(online, profile);
        }
        plugin.getLogger().info("Đã đăng ký " + byKey.size() + " công thức Bàn Chế Tạo (mở khóa theo cốt truyện).");
    }

    private void register(String itemId, int amount, CraftingBookCategory category, String requiredQuestId,
                          String[] shape, Map<Character, Material> ingredients, boolean usesCustomIngredients) {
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

            RecipeEntry entry = new RecipeEntry(itemId, key, requiredQuestId);
            byKey.put(key, entry);
            byItem.put(itemId, entry);
            if (usesCustomIngredients) {
                customIngredientRecipes.add(key);
            }
            if (requiredQuestId != null && !requiredQuestId.isEmpty()) {
                byQuest.computeIfAbsent(requiredQuestId, k -> new ArrayList<>()).add(entry);
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Lỗi đăng ký công thức " + itemId + ": " + t.getMessage());
        }
    }

    public boolean isCustomIngredientRecipe(NamespacedKey key) {
        return key != null && customIngredientRecipes.contains(key);
    }

    public boolean isRecipeUnlocked(PlayerProfile profile, String itemId) {
        RecipeEntry entry = byItem.get(itemId);
        if (entry == null) return true;
        if (entry.requiredQuestId() == null || entry.requiredQuestId().isEmpty()) return true;
        return profile != null && profile.getClaimedQuests().contains(entry.requiredQuestId());
    }

    public String getRequiredQuestId(String itemId) {
        RecipeEntry entry = byItem.get(itemId);
        return entry != null ? entry.requiredQuestId() : QUEST_UNLOCK_MAP.get(itemId);
    }

    public List<String> getUnlockedItemIdsForQuest(String questId) {
        List<RecipeEntry> entries = byQuest.get(questId);
        if (entries == null || entries.isEmpty()) return List.of();
        return entries.stream().map(RecipeEntry::itemId).toList();
    }

    public synchronized void syncUnlockedRecipes(Player player, PlayerProfile profile) {
        if (player == null || !player.isOnline() || byKey.isEmpty()) return;
        List<NamespacedKey> unlocked = new ArrayList<>();
        List<NamespacedKey> locked = new ArrayList<>();
        for (RecipeEntry entry : byKey.values()) {
            if (isRecipeUnlocked(profile, entry.itemId())) {
                unlocked.add(entry.key());
            } else {
                locked.add(entry.key());
            }
        }
        if (!unlocked.isEmpty()) player.discoverRecipes(unlocked);
        if (!locked.isEmpty()) player.undiscoverRecipes(locked);
    }

    public void unlockForQuest(Player player, String questId) {
        if (player == null || !player.isOnline() || questId == null) return;
        List<RecipeEntry> entries = byQuest.get(questId);
        if (entries == null || entries.isEmpty()) return;

        List<NamespacedKey> keys = entries.stream().map(RecipeEntry::key).toList();
        player.discoverRecipes(keys);
        for (RecipeEntry entry : entries) {
            String itemName = plugin.getOraxenHook().friendlyName(entry.itemId());
            plugin.getMessages().send(player, "recipe-unlocked", Map.of("item", itemName));
        }
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.35f);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (!(event.getRecipe() instanceof Keyed keyed)) return;
        RecipeEntry entry = byKey.get(keyed.getKey());
        if (entry == null) return;

        if (customIngredientRecipes.contains(keyed.getKey())) {
            if (!hasAllChronicleCertificates(event.getInventory().getMatrix())) {
                event.getInventory().setResult(null);
                return;
            }
        } else {
            // Standard EndlessTraveler recipes must not consume custom et_* items
            for (ItemStack s : event.getInventory().getMatrix()) {
                String cid = plugin.getOraxenHook().getCustomItemId(s);
                if (cid != null && cid.toLowerCase(Locale.ROOT).startsWith("et_")) {
                    event.getInventory().setResult(null);
                    return;
                }
            }
        }

        if (!(event.getView().getPlayer() instanceof Player player)) return;

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (isRecipeUnlocked(profile, entry.itemId())) return;

        event.getInventory().setResult(null);
        long now = System.currentTimeMillis();
        Long last = hintCooldowns.get(player.getUniqueId());
        if (last == null || now - last >= 2000L) {
            hintCooldowns.put(player.getUniqueId(), now);
            Quest reqQuest = plugin.getQuestManager().getQuest(entry.requiredQuestId());
            String questTitle = reqQuest != null ? reqQuest.title() : entry.requiredQuestId();
            String itemName = plugin.getOraxenHook().friendlyName(entry.itemId());
            player.sendActionBar(plugin.getMessages().parse(
                    plugin.getMessages().raw("recipe-locked-hint")
                            .replace("%quest%", questTitle)
                            .replace("%item%", itemName)
            ));
        }
    }

    private boolean hasAllChronicleCertificates(ItemStack[] matrix) {
        if (matrix == null) return false;
        Set<String> found = new HashSet<>();
        for (ItemStack stack : matrix) {
            String cid = plugin.getOraxenHook().getCustomItemId(stack);
            if (cid != null) {
                found.add(cid.toLowerCase(Locale.ROOT));
            }
        }
        return found.containsAll(CHRONICLE_CERTIFICATES);
    }

    public List<NamespacedKey> getRegisteredKeys() {
        return List.copyOf(byKey.keySet());
    }

    public synchronized void clearRegistered() {
        for (NamespacedKey key : byKey.keySet()) {
            Bukkit.removeRecipe(key);
        }
        byKey.clear();
        byItem.clear();
        byQuest.clear();
        customIngredientRecipes.clear();
        hintCooldowns.clear();
    }
}
