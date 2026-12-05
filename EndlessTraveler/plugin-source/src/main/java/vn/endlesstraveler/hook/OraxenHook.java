package vn.endlesstraveler.hook;

import io.th0rgal.oraxen.api.OraxenItems;
import io.th0rgal.oraxen.items.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OraxenHook {
    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey customIdKey;

    public OraxenHook(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.customIdKey = new NamespacedKey(plugin, "et_item_id");
        if (isAvailable()) {
            plugin.getLogger().info("Đã phát hiện Oraxen! Kích hoạt vật phẩm & model 3D tùy chỉnh.");
        } else {
            plugin.getLogger().info("Chưa cài Oraxen -> Chạy chế độ tương thích (vật phẩm PDC Vanilla).");
        }
    }

    public boolean isAvailable() {
        return plugin.getServer().getPluginManager().isPluginEnabled("Oraxen");
    }

    public ItemStack createGuiIcon(String itemId, Material fallbackMat) {
        if (itemId != null && !itemId.isEmpty() && !itemId.startsWith("et_")) {
            Material vanilla = Material.matchMaterial(itemId.toUpperCase(Locale.ROOT));
            if (vanilla != null && vanilla != Material.AIR) {
                return new ItemStack(vanilla);
            }
        }
        ItemStack result = null;
        if (itemId != null && !itemId.isEmpty() && isAvailable()) {
            try {
                if (OraxenItems.exists(itemId)) {
                    ItemBuilder builder = OraxenItems.getItemById(itemId);
                    if (builder != null) {
                        result = builder.build();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (result == null) {
            Material resolved = (fallbackMat != null && fallbackMat != Material.AIR && fallbackMat != Material.PAPER)
                    ? fallbackMat
                    : resolveFallbackMaterial(itemId);
            result = new ItemStack(resolved);
        }
        if (plugin.getCrownManager() != null && plugin.getCrownManager().isCrown(itemId)) {
            plugin.getCrownManager().applyCrownLore(result, itemId);
        }
        if (plugin.getCombatManager() != null && vn.endlesstraveler.manager.CombatManager.getWeaponSpec(itemId) != null) {
            plugin.getCombatManager().applyWeaponLore(result, itemId);
        }
        if (plugin.getFishingManager() != null && plugin.getFishingManager().isCustomRod(itemId)) {
            plugin.getFishingManager().applyRodLore(result, itemId);
        }
        return result;
    }

    public ItemStack createItem(String id, int amount) {
        if (id == null || id.isEmpty()) return null;

        if (isAvailable()) {
            try {
                if (OraxenItems.exists(id)) {
                    ItemBuilder builder = OraxenItems.getItemById(id);
                    if (builder != null) {
                        ItemStack stack = builder.build();
                        stack.setAmount(Math.max(1, amount));
                        tagId(stack, id);
                        if (plugin.getCrownManager() != null && plugin.getCrownManager().isCrown(id)) {
                            plugin.getCrownManager().applyCrownLore(stack, id);
                        }
                        if (plugin.getCombatManager() != null && vn.endlesstraveler.manager.CombatManager.getWeaponSpec(id) != null) {
                            plugin.getCombatManager().applyWeaponLore(stack, id);
                        }
                        if (plugin.getFishingManager() != null && plugin.getFishingManager().isCustomRod(id)) {
                            plugin.getFishingManager().applyRodLore(stack, id);
                        }
                        return stack;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        Material vanilla = Material.matchMaterial(id.toUpperCase());
        if (vanilla != null && vanilla != Material.AIR) {
            return new ItemStack(vanilla, Math.max(1, amount));
        }

        return createFallbackItem(id, amount);
    }

    public String getCustomItemId(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return null;

        if (isAvailable()) {
            try {
                String oraxenId = OraxenItems.getIdByItem(stack);
                if (oraxenId != null && !oraxenId.isEmpty()) {
                    return oraxenId;
                }
            } catch (Throwable ignored) {
            }
        }

        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            String pdc = meta.getPersistentDataContainer().get(customIdKey, PersistentDataType.STRING);
            if (pdc != null && !pdc.isEmpty()) {
                return pdc;
            }
        }
        return null;
    }

    public String getItemId(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return null;
        String custom = getCustomItemId(stack);
        return custom != null ? custom : stack.getType().name();
    }

    public boolean matchesId(ItemStack stack, String targetId) {
        if (stack == null || stack.getType() == Material.AIR || targetId == null) return false;
        String id = getItemId(stack);
        return targetId.equalsIgnoreCase(id) || stack.getType().name().equalsIgnoreCase(targetId);
    }

    private void tagId(ItemStack stack, String id) {
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(customIdKey, PersistentDataType.STRING, id);
            stack.setItemMeta(meta);
        }
    }

    public static Material resolveFallbackMaterial(String id) {
        if (id == null) return Material.CHEST;
        return switch (id) {
            case "et_handbook", "et_guide_book" -> Material.BOOK;
            case "et_boss_map" -> Material.FILLED_MAP;
            case "et_coin" -> Material.GOLD_NUGGET;
            case "et_blade_origin" -> Material.IRON_SWORD;
            case "et_blade_twilight" -> Material.DIAMOND_SWORD;
            case "et_staff_lich" -> Material.BLAZE_ROD;
            case "et_staff_frost" -> Material.DIAMOND_HOE;
            case "et_blade_echo", "et_greatsword_endless", "et_greatsword_surtr" -> Material.NETHERITE_SWORD;
            case "et_spear_valkyrie", "et_trident_aegir" -> Material.TRIDENT;
            case "et_shield_aether", "et_shield_medusa" -> Material.SHIELD;
            case "et_scythe_reaper" -> Material.NETHERITE_HOE;
            case "et_hammer_mjolnir" -> Material.MACE;
            case "et_dagger_shadow" -> Material.DIAMOND_SWORD;
            case "et_staff_snake", "et_staff_anubis" -> Material.BLAZE_ROD;
            case "et_gauntlet_titan" -> Material.NETHERITE_AXE;
            case "et_backpack", "et_abyss_chest" -> Material.CHEST;
            case "et_waystone_scroll" -> Material.ENDER_PEARL;
            case "et_orb_rebirth" -> Material.AMETHYST_SHARD;
            case "et_mana_elixir" -> Material.POTION;
            case "et_upgrade_stone" -> Material.QUARTZ;
            case "et_herb_vital" -> Material.DRIED_KELP;
            case "et_stew_traveler" -> Material.RABBIT_STEW;
            case "et_honey_cake" -> Material.PUMPKIN_PIE;
            case "et_star_fish", "et_fish_easter_crystal_octopus" -> Material.TROPICAL_FISH;
            case "et_twilight_carp", "et_fish_easter_lantern_angler" -> Material.COD;
            case "et_fish_easter_crown_koi", "et_fish_easter_phoenix_betta" -> Material.SALMON;
            case "et_dish_herb_soup" -> Material.MUSHROOM_STEW;
            case "et_dish_star_feast" -> Material.COOKED_SALMON;
            case "et_dish_dragon_steak" -> Material.COOKED_BEEF;
            case "et_station_cooking_pot" -> Material.CAULDRON;
            case "et_station_grill" -> Material.IRON_INGOT;
            case "et_station_cutting_board" -> Material.OAK_SLAB;
            case "et_cooking_tool_knife" -> Material.IRON_SWORD;
            case "et_cooking_tool_ladle" -> Material.STICK;
            case "et_ingredient_fish_fillet" -> Material.SALMON;
            case "et_ingredient_chopped_veg" -> Material.CARROT;
            case "et_ingredient_herb_blend" -> Material.DRIED_KELP;
            case "et_ingredient_sea_salt" -> Material.SUGAR;
            case "et_ingredient_spice_mix" -> Material.GLOWSTONE_DUST;
            case "et_food_river_porridge", "et_food_seafood_soup", "et_food_mushroom_noodles" -> Material.MUSHROOM_STEW;
            case "et_food_swamp_stew", "et_food_nether_hotpot", "et_food_abyssal_banquet" -> Material.RABBIT_STEW;
            case "et_food_herb_grilled_fish", "et_food_twilight_roast", "et_food_void_feast" -> Material.COOKED_SALMON;
            case "et_food_crispy_fillet", "et_food_smoked_cave_trout" -> Material.COOKED_COD;
            case "et_food_star_feast_secret", "et_food_twilight_banquet_secret" -> Material.COOKED_SALMON;
            case "et_food_galaxy_banquet_secret" -> Material.RABBIT_STEW;
            case "et_food_abyss_dragonfish_secret" -> Material.COOKED_BEEF;
            case "et_fish_trophy_stand" -> Material.OAK_SLAB;
            case "et_fish_trophy_wall" -> Material.OAK_SIGN;
            case "et_fertilizer_basic", "et_fertilizer_rich", "et_fertilizer_arcane" -> Material.BONE_MEAL;
            case "et_sprinkler_wood" -> Material.OAK_SLAB;
            case "et_sprinkler_copper" -> Material.COPPER_INGOT;
            case "et_sprinkler_crystal" -> Material.PRISMARINE_SHARD;
            case "et_sprinkler_starlight" -> Material.NETHER_STAR;
            case "et_compost_bin" -> Material.COMPOSTER;
            case "et_crop_strawberry" -> Material.SWEET_BERRIES;
            case "et_crop_bell_pepper", "et_crop_shallot" -> Material.CARROT;
            case "et_crop_rosemary" -> Material.KELP;
            case "et_crop_starlight_bloom", "et_crop_twilight_lotus" -> Material.AMETHYST_SHARD;
            case "et_crop_eggplant", "et_crop_cabbage", "et_crop_cauliflower", "et_crop_garlic" -> Material.POTATO;
            case "et_farm_registry" -> Material.BOOK;
            case "et_feeder_wood" -> Material.OAK_SLAB;
            case "et_feeder_iron" -> Material.IRON_INGOT;
            case "et_animal_water_trough" -> Material.CAULDRON;
            case "et_animal_egg" -> Material.EGG;
            case "et_animal_milk" -> Material.MILK_BUCKET;
            case "et_animal_wool" -> Material.WHITE_WOOL;
            case "et_food_cabbage_soup", "et_food_starlight_salad_secret" -> Material.MUSHROOM_STEW;
            case "et_food_herb_omelette" -> Material.COOKED_COD;
            case "et_food_farm_steak" -> Material.COOKED_BEEF;
            case "et_ring_mana" -> Material.PRISMARINE_CRYSTALS;
            case "et_ring_power" -> Material.BLAZE_POWDER;
            case "et_ring_vampiric" -> Material.REDSTONE;
            case "et_amulet_vitality" -> Material.HEART_OF_THE_SEA;
            case "et_amulet_wind" -> Material.FEATHER;
            case "et_belt_lantern" -> Material.LANTERN;
            case "et_emblem_scholar" -> Material.ENCHANTED_BOOK;
            case "et_emblem_endless", "et_emblem_chronicle" -> Material.NETHER_STAR;
            case "et_spellbook_fire", "et_spellbook_frost", "et_spellbook_lightning",
                    "et_spellbook_void", "et_spellbook_holy" -> Material.ENCHANTED_BOOK;
            case "et_crown_twilight", "et_crown_lich", "et_crown_frost", "et_mask_echo",
                    "et_halo_valkyrie", "et_crown_overlord", "et_crown_honey",
                    "et_crown_starlight", "et_crown_slime", "et_hat_demon_horns",
                    "et_hat_witch", "et_hat_chef" -> Material.GOLDEN_HELMET;
            default -> id.startsWith("et_seed_") ? Material.WHEAT_SEEDS
                    : id.startsWith("et_crop_") ? Material.POTATO
                    : id.startsWith("et_key_") ? Material.TRIPWIRE_HOOK
                    : id.startsWith("et_summon_") ? Material.NETHER_STAR
                    : id.startsWith("et_rod_") ? Material.FISHING_ROD
                    : id.startsWith("et_fish_") ? Material.COD
                    : id.startsWith("et_bait_") ? Material.TROPICAL_FISH
                    : Material.BOOK;
        };
    }

    private ItemStack createFallbackItem(String id, int amount) {
        Material mat = resolveFallbackMaterial(id);

        ItemStack stack = new ItemStack(mat, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.getMessages().parse("<gold><bold>" + friendlyName(id) + "</bold></gold>"));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            var acc = plugin.getAccessoryManager() != null ? plugin.getAccessoryManager().getSpec(id) : null;
            if (acc != null) {
                lore.add(plugin.getMessages().parse("<gray>Phụ kiện ô <aqua>[" + acc.slot().plainName() + "]</aqua> — Đeo qua <yellow>/et acc</yellow></gray>"));
                if (acc.maxHealthBonus() > 0) lore.add(plugin.getMessages().parse("<green>• +" + acc.maxHealthBonus() + " Máu Tối Đa</green>"));
                if (acc.attackDamageBonus() > 0) lore.add(plugin.getMessages().parse("<red>• +" + acc.attackDamageBonus() + " Sát Thương Cận Chiến</red>"));
                if (acc.moveSpeedPercent() > 0) lore.add(plugin.getMessages().parse("<aqua>• +" + Math.round(acc.moveSpeedPercent() * 100) + "% Tốc Độ Di Chuyển</aqua>"));
                if (acc.maxManaBonus() > 0) lore.add(plugin.getMessages().parse("<blue>• +" + (int) acc.maxManaBonus() + " Mana Tối Đa</blue>"));
                if (acc.manaRegenBonus() > 0) lore.add(plugin.getMessages().parse("<aqua>• +" + acc.manaRegenBonus() + "/giây Hồi Mana</aqua>"));
                if (acc.spellPowerBonus() > 0) lore.add(plugin.getMessages().parse("<light_purple>• +" + Math.round(acc.spellPowerBonus() * 100) + "% Sức Mạnh Phép</light_purple>"));
                if (acc.xpBonus() > 0) lore.add(plugin.getMessages().parse("<green>• +" + Math.round(acc.xpBonus() * 100) + "% Kinh Nghiệm (XP)</green>"));
                if (acc.vampiric()) lore.add(plugin.getMessages().parse("<red>• Hút 5% Máu khi tấn công kẻ địch</red>"));
                if (acc.dynamicLight()) lore.add(plugin.getMessages().parse("<yellow>• Tự động thắp sáng trong hang tối</yellow>"));
                if (acc.chronicleRelic()) lore.add(plugin.getMessages().parse("<gold>• Thánh Vật: Chặn đòn chí tử (90s hồi)</gold>"));
            } else {
                lore.add(plugin.getMessages().parse("<gray>Vật phẩm thế giới <gold>Vô Tận Lữ Khách</gold></gray>"));
            }
            meta.lore(lore);
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.getPersistentDataContainer().set(customIdKey, PersistentDataType.STRING, id);
            stack.setItemMeta(meta);
        }
        if (plugin.getCrownManager() != null && plugin.getCrownManager().isCrown(id)) {
            plugin.getCrownManager().applyCrownLore(stack, id);
        }
        if (plugin.getCombatManager() != null && vn.endlesstraveler.manager.CombatManager.getWeaponSpec(id) != null) {
            plugin.getCombatManager().applyWeaponLore(stack, id);
        }
        if (plugin.getFishingManager() != null && plugin.getFishingManager().isCustomRod(id)) {
            plugin.getFishingManager().applyRodLore(stack, id);
        }
        return stack;
    }

    public String friendlyName(String id) {
        return resolveFriendlyName(id);
    }

    public static String resolveFriendlyName(String id) {
        if (id == null) return "";
        return switch (id) {
            case "et_handbook" -> "Sổ Tay Vô Tận Lữ Khách";
            case "et_guide_book" -> "Cẩm Nang Hướng Dẫn Chơi";
            case "et_coin" -> "Xu Lữ Khách";
            case "et_blade_origin" -> "Kiếm Khởi Nguyên Lữ Khách";
            case "et_blade_twilight" -> "Kiếm Mộ Quang";
            case "et_staff_lich" -> "Quyền Trượng Bất Tử";
            case "et_staff_frost" -> "Trượng Băng Tuyết Nữ Hoàng";
            case "et_blade_echo" -> "Lưỡi Kiếm Viễn Cổ";
            case "et_spear_valkyrie" -> "Thương Thần Valkyrie";
            case "et_greatsword_endless" -> "Đại Kiếm Vô Tận Lữ Khách";
            case "et_shield_aether" -> "Khiên Thánh Thiên Cảnh";
            case "et_scythe_reaper" -> "Lưỡi Hái Tử Thần Hel";
            case "et_greatsword_surtr" -> "Hỏa Kiếm Surtr Luyện Ngục";
            case "et_trident_aegir" -> "Đinh Ba Hải Thần Aegir";
            case "et_hammer_mjolnir" -> "Thần Chùy Mjolnir";
            case "et_dagger_shadow" -> "Đoản Đao Hắc Ám";
            case "et_staff_snake" -> "Trượng Hắc Xà Jormungandr";
            case "et_gauntlet_titan" -> "Thiết Quyền Titan";
            case "et_staff_anubis" -> "Quyền Trượng Thần Anubis";
            case "et_shield_medusa" -> "Khiên Hóa Đá Medusa";
            case "et_backpack" -> "Ba Lô Vô Tận Lữ Khách";
            case "et_waystone_scroll" -> "Cuộn Đá Dịch Chuyển";
            case "et_orb_rebirth" -> "Ngọc Đổi Nguyên Tố";
            case "et_crown_twilight" -> "Vương Miện Mộ Quang";
            case "et_crown_lich" -> "Vương Miện Pháp Sư Bất Tử";
            case "et_crown_frost" -> "Vương Miện Băng Tuyết";
            case "et_mask_echo" -> "Mặt Nạ Tử Thần Viễn Cổ";
            case "et_halo_valkyrie" -> "Vầng Hào Quang Valkyrie";
            case "et_crown_overlord" -> "Vương Miện Chúa Tể Vô Tận";
            case "et_crown_honey" -> "Vương Miện Ong Chúa";
            case "et_crown_starlight" -> "Vương Miện Tinh Tú";
            case "et_crown_slime" -> "Vương Miện Vua Slime";
            case "et_hat_demon_horns" -> "Sừng Ác Quỷ Vô Tận";
            case "et_hat_witch" -> "Mũ Phù Thủy Hắc Ám";
            case "et_hat_chef" -> "Mũ Đầu Bếp Hoàng Gia";
            case "et_key_twilight" -> "Ấn Ký Rừng Mộ Quang";
            case "et_key_undergarden" -> "Ấn Ký Vườn Địa Hạ";
            case "et_key_aether" -> "Ấn Ký Không Vực Thiên Cảnh";
            case "et_key_cataclysm" -> "Ấn Ký Hư Vô Chi Địa";
            case "et_trophy_twilight" -> "Huân Chương: Chinh Phục Mộ Quang";
            case "et_trophy_abyss" -> "Huân Chương: Tiếng Vọng Địa Hạ";
            case "et_trophy_aether" -> "Huân Chương: Đỉnh Cao Thiên Cảnh";
            case "et_trophy_endless" -> "Huân Chương: Vô Tận Lữ Khách";
            case "et_mana_elixir" -> "Linh Dịch Mana";
            case "et_upgrade_stone" -> "Đá Tinh Luyện Dị Giới";
            case "et_herb_vital" -> "Thảo Dược Sinh Mệnh";
            case "et_stew_traveler" -> "Món Hầm Lữ Khách";
            case "et_honey_cake" -> "Bánh Mật Ngọt";
            case "et_star_fish" -> "Cá Ánh Sao";
            case "et_twilight_carp" -> "Cá Chép Mộ Quang";
            case "et_abyss_chest" -> "Rương Kho Báu Vực Sâu";
            case "et_dish_herb_soup" -> "Canh Thảo Dược Sinh Mệnh";
            case "et_dish_star_feast" -> "Yến Tiệc Cá Ánh Sao";
            case "et_dish_dragon_steak" -> "Bít Tết Long Hỏa";
            case "et_fish_oak_carp" -> "Cá Chép Gỗ Sồi";
            case "et_fish_rainy_bass" -> "Cá Vược Mưa Rào";
            case "et_fish_carrot_carp" -> "Cá Chép Hoàng Kim";
            case "et_fish_cloudy_crab" -> "Cua Bọt Biển";
            case "et_fish_spikerfish" -> "Cá Gai San Hô";
            case "et_fish_icicle_fish" -> "Cá Băng Tinh";
            case "et_fish_blizzard_bass" -> "Cá Vược Bão Tuyết";
            case "et_fish_lilyfish" -> "Cá Lá Súng";
            case "et_fish_slimefish" -> "Cá Nhớt Đầm Lầy";
            case "et_fish_bonefish" -> "Cá Xương Ngầm";
            case "et_fish_terrafish" -> "Cá Địa Thạch";
            case "et_fish_lunarfish" -> "Cá Nguyệt Ảnh";
            case "et_fish_blackstone_trout" -> "Cá Hồi Đá Đen";
            case "et_fish_magma_cod" -> "Cá Tuyết Dung Nham";
            case "et_fish_gilded_carp" -> "Cá Chép Dát Vàng";
            case "et_fish_chorus_cod" -> "Cá Tuyết Điệp Khúc";
            case "et_fish_ender_eel" -> "Lươn Hư Không";
            case "et_fish_galaxy_starfish" -> "Sao Biển Ngân Hà";
            case "et_fish_dragonfish" -> "Long Ngư Hư Vô";
            case "et_fish_easter_crown_koi" -> "Cá Koi Vương Miện";
            case "et_fish_easter_lantern_angler" -> "Cá Đèn Lồng Vực Sâu";
            case "et_fish_easter_crystal_octopus" -> "Bạch Tuộc Pha Lê Biển";
            case "et_fish_easter_phoenix_betta" -> "Cá Phượng Hoàng Dung Nham";
            case "et_rod_traveler" -> "Cần Câu Lữ Khách";
            case "et_rod_hunter" -> "Cần Câu Thợ Săn";
            case "et_rod_ocean" -> "Cần Câu Đại Dương";
            case "et_rod_twilight" -> "Cần Câu Mộ Quang";
            case "et_rod_starlight" -> "Cần Câu Tinh Tú";
            case "et_rod_void" -> "Cần Câu Hư Không";
            case "et_bait_basic" -> "Mồi Cám Phổ Thông";
            case "et_bait_river" -> "Mồi Giun Sông Suối";
            case "et_bait_ocean" -> "Mồi Tép Biển Sâu";
            case "et_bait_night" -> "Mồi Đom Đóm Mộ Quang";
            case "et_bait_arcane" -> "Mồi Tinh Tú Ma Thuật";
            case "et_station_cooking_pot" -> "Nồi Nấu Lữ Khách";
            case "et_station_grill" -> "Vỉ Nướng Dã Ngoại";
            case "et_station_cutting_board" -> "Thớt Sơ Chế";
            case "et_cooking_tool_knife" -> "Dao Bếp Lữ Khách";
            case "et_cooking_tool_ladle" -> "Muôi Bếp Gỗ";
            case "et_ingredient_fish_fillet" -> "Phi Lê Cá Tươi";
            case "et_ingredient_chopped_veg" -> "Rau Củ Thái Sẵn";
            case "et_ingredient_herb_blend" -> "Thảo Mộc Băm Nhuyễn";
            case "et_ingredient_sea_salt" -> "Muối Biển Tinh Khiết";
            case "et_ingredient_spice_mix" -> "Gia Vị Ngũ Vị Lữ Khách";
            case "et_food_river_porridge" -> "Cháo Cá Sông Ấm";
            case "et_food_seafood_soup" -> "Súp Hải Sản Biển Xanh";
            case "et_food_swamp_stew" -> "Súp Hầm Đầm Lầy";
            case "et_food_mushroom_noodles" -> "Mì Nấm Thảo Mộc";
            case "et_food_nether_hotpot" -> "Lẩu Dung Nham Địa Ngục";
            case "et_food_abyssal_banquet" -> "Đại Tiệc Biển Sâu";
            case "et_food_herb_grilled_fish" -> "Cá Nướng Thảo Mộc";
            case "et_food_crispy_fillet" -> "Phi Lê Cá Chiên Giòn";
            case "et_food_twilight_roast" -> "Cá Chép Mộ Quang Nướng";
            case "et_food_smoked_cave_trout" -> "Cá Hang Xông Khói Phát Sáng";
            case "et_food_void_feast" -> "Yến Tiệc Hư Không Nướng";
            case "et_food_star_feast_secret" -> "Bí Mật Ánh Sao";
            case "et_food_twilight_banquet_secret" -> "Tiệc Mộ Quang Bí Ẩn";
            case "et_food_galaxy_banquet_secret" -> "Đại Tiệc Ngân Hà";
            case "et_food_abyss_dragonfish_secret" -> "Long Ngư Vô Vực";
            case "et_fish_trophy_stand" -> "Giá Trưng Bày Cá Đặt Sàn";
            case "et_fish_trophy_wall" -> "Khung Treo Cá Tường";
            case "et_seed_eggplant" -> "Hạt Giống Cà Tím";
            case "et_seed_cabbage" -> "Hạt Giống Bắp Cải";
            case "et_seed_bell_pepper" -> "Hạt Giống Ớt Chuông";
            case "et_seed_cauliflower" -> "Hạt Giống Súp Lơ";
            case "et_seed_strawberry" -> "Hạt Giống Dâu Tây";
            case "et_seed_shallot" -> "Củ Giống Hành Tím";
            case "et_seed_garlic" -> "Tép Giống Tỏi";
            case "et_seed_rosemary" -> "Hạt Giống Hương Thảo";
            case "et_seed_starlight_bloom" -> "Hạt Giống Hoa Ánh Sao";
            case "et_seed_twilight_lotus" -> "Hạt Giống Sen Mộ Quang";
            case "et_crop_eggplant" -> "Cà Tím Tươi";
            case "et_crop_cabbage" -> "Bắp Cải Cuộn";
            case "et_crop_bell_pepper" -> "Ớt Chuông Ngọt";
            case "et_crop_cauliflower" -> "Bông Súp Lơ Trắng";
            case "et_crop_strawberry" -> "Dâu Tây Chín Mọng";
            case "et_crop_shallot" -> "Củ Hành Tím";
            case "et_crop_garlic" -> "Củ Tỏi Trắng";
            case "et_crop_rosemary" -> "Nhánh Hương Thảo";
            case "et_crop_starlight_bloom" -> "Hoa Ánh Sao";
            case "et_crop_twilight_lotus" -> "Sen Mộ Quang";
            case "et_fertilizer_basic" -> "Phân Hữu Cơ";
            case "et_fertilizer_rich" -> "Phân Dinh Dưỡng";
            case "et_fertilizer_arcane" -> "Phân Tinh Tú";
            case "et_sprinkler_wood" -> "Máy Tưới Gỗ Cấp I";
            case "et_sprinkler_copper" -> "Máy Tưới Đồng Cấp II";
            case "et_sprinkler_crystal" -> "Máy Tưới Pha Lê Cấp III";
            case "et_sprinkler_starlight" -> "Máy Tưới Ánh Sao Cấp IV";
            case "et_compost_bin" -> "Thùng Ủ Phân Hữu Cơ";
            case "et_farm_registry" -> "Sổ Đăng Ký Trang Trại";
            case "et_feeder_wood" -> "Máng Thức Ăn Gỗ Cấp I";
            case "et_feeder_iron" -> "Máng Thức Ăn Sắt Cấp II";
            case "et_animal_water_trough" -> "Máng Nước Vật Nuôi";
            case "et_animal_egg" -> "Trứng Tươi Trang Trại";
            case "et_animal_milk" -> "Sữa Tươi Trang Trại";
            case "et_animal_wool" -> "Len Mịn Trang Trại";
            case "et_food_cabbage_soup" -> "Súp Bắp Cải Đồng Quê";
            case "et_food_herb_omelette" -> "Trứng Cuộn Thảo Mộc";
            case "et_food_farm_steak" -> "Bít Tết Gia Vị Trang Trại";
            case "et_food_starlight_salad_secret" -> "Salad Ánh Sao";
            case "et_spellbook_fire" -> "Sách Phép: Hỏa Ngục";
            case "et_spellbook_frost" -> "Sách Phép: Băng Hàn";
            case "et_spellbook_lightning" -> "Sách Phép: Thiên Lôi";
            case "et_spellbook_void" -> "Sách Phép: Hư Không";
            case "et_spellbook_holy" -> "Sách Phép: Thánh Quang";
            case "et_ring_mana" -> "Nhẫn Ma Lực";
            case "et_ring_power" -> "Nhẫn Sức Mạnh";
            case "et_ring_vampiric" -> "Nhẫn Huyết Nguyệt";
            case "et_amulet_vitality" -> "Dây Chuyền Sinh Lực";
            case "et_amulet_wind" -> "Dây Chuyền Phong Thần";
            case "et_belt_lantern" -> "Đai Đèn Thắt Lưng";
            case "et_emblem_scholar" -> "Huy Hiệu Học Giả";
            case "et_emblem_endless" -> "Huy Hiệu Vô Tận";
            case "et_emblem_chronicle" -> "Thánh Ấn Biên Niên Lữ Khách";
            case "et_summon_guardian" -> "Đá Triệu Hồi: Hộ Vệ Rừng Sâu";
            case "et_summon_naga" -> "Đá Triệu Hồi: Xà Vương Mộ Quang";
            case "et_summon_lich" -> "Đá Triệu Hồi: Pháp Sư Bất Tử";
            case "et_summon_snowqueen" -> "Đá Triệu Hồi: Nữ Hoàng Băng Tuyết";
            case "et_summon_forgotten" -> "Đá Triệu Hồi: Kẻ Quên Lãng";
            case "et_summon_echo" -> "Đá Triệu Hồi: Tiếng Vọng Viễn Cổ";
            case "et_summon_valkyrie" -> "Đá Triệu Hồi: Nữ Thần Valkyrie";
            case "et_summon_sunspirit" -> "Đá Triệu Hồi: Thái Dương Thần";
            case "et_summon_frostfire" -> "Đá Triệu Hồi: Hỏa Băng Song Đế";
            case "et_summon_overlord" -> "Ấn Ký Triệu Hồi: Chúa Tể Vô Tận";
            case "et_summon_honeyqueen" -> "Đá Triệu Hồi: Ong Chúa Mật Ngọt";
            case "et_summon_cellwarden" -> "Đá Triệu Hồi: Cai Ngục Tế Bào";
            case "et_summon_starlight" -> "Đá Triệu Hồi: Vệ Binh Tinh Tú";
            case "et_summon_frostdragon" -> "Đá Triệu Hồi: Băng Long Viễn Cổ";
            case "et_summon_firedragon" -> "Đá Triệu Hồi: Hỏa Long Luyện Ngục";
            case "et_summon_kingslime" -> "Đá Triệu Hồi: Vua Slime Hội Lưu";
            case "et_summon_wroughtnaut" -> "Đá Triệu Hồi: Thiết Giáp Cổ Đại";
            case "et_summon_pumpkinlord" -> "Đá Triệu Hồi: Lãnh Chúa Bí Ngô";
            case "et_boss_map" -> "Bản Đồ Du Hành Thủ Lĩnh";
            case "CARROT" -> "Cà Rốt";
            case "POTATO" -> "Khoai Tây";
            case "COOKED_BEEF" -> "Thịt Bò Chín";
            case "WHEAT" -> "Lúa Mì";
            case "SUGAR" -> "Đường";
            case "HONEY_BOTTLE" -> "Chai Mật Ong";
            case "BROWN_MUSHROOM" -> "Nấm Nâu";
            case "BOWL" -> "Bát Gỗ";
            case "BREAD" -> "Bánh Mì";
            case "BLAZE_POWDER" -> "Bột Quỷ Lửa";
            case "IRON_INGOT" -> "Phôi Sắt";
            case "HONEYCOMB" -> "Sáp Ong";
            case "SLIME_BALL" -> "Bóng Slime";
            case "PRISMARINE_SHARD" -> "Mảnh Lăng Kính";
            case "BONE" -> "Xương";
            case "ENDER_PEARL" -> "Ngọc Ender";
            case "PACKED_ICE" -> "Băng Nén";
            case "IRON_BARS" -> "Song Sắt";
            case "DIAMOND" -> "Kim Cương";
            case "ECHO_SHARD" -> "Mảnh Vọng Âm";
            case "CARVED_PUMPKIN" -> "Bí Ngô Khắc";
            case "BLAZE_ROD" -> "Que Quỷ Lửa";
            case "IRON_BLOCK" -> "Khối Sắt";
            case "BLUE_ICE" -> "Băng Xanh";
            case "MAGMA_CREAM" -> "Kem Dung Nham";
            case "FEATHER" -> "Lông Vũ";
            case "GOLDEN_APPLE" -> "Táo Vàng";
            case "GLOWSTONE_DUST" -> "Bụi Đá Phát Sáng";
            case "AMETHYST_SHARD" -> "Mảnh Thạch Anh";
            case "ENDER_EYE" -> "Mắt Ender";
            case "GOLD_INGOT" -> "Phôi Vàng";
            case "EMERALD" -> "Ngọc Lục Bảo";
            case "COAL" -> "Than Đá";
            case "REDSTONE" -> "Đá Đỏ";
            case "LAPIS_LAZULI" -> "Ngọc Lưu Ly";
            case "QUARTZ" -> "Thạch Anh Nether";
            case "NETHERITE_SCRAP" -> "Mảnh Netherite";
            case "OAK_LOG" -> "Gỗ Sồi";
            case "COBBLESTONE" -> "Đá Cuội";
            case "EXPERIENCE_BOTTLE" -> "Chai Kinh Nghiệm";
            case "COOKED_SALMON" -> "Cá Hồi Chín";
            case "BEETROOT" -> "Củ Dền";
            case "MELON_SLICE" -> "Dưa Hấu Miếng";
            case "SWEET_BERRIES" -> "Quả Mọng Ngọt";
            case "GLOW_BERRIES" -> "Quả Mọng Phát Sáng";
            case "APPLE" -> "Táo Đỏ";
            case "RED_MUSHROOM" -> "Nấm Đỏ";
            case "COCOA_BEANS" -> "Hạt Ca Cao";
            case "EGG" -> "Trứng Gà";
            case "MILK_BUCKET" -> "Xô Sữa";
            case "BEEF" -> "Thịt Bò Sống";
            case "PORKCHOP" -> "Thịt Heo Sống";
            case "COOKED_PORKCHOP" -> "Thịt Heo Chín";
            case "CHICKEN" -> "Thịt Gà Sống";
            case "COOKED_CHICKEN" -> "Thịt Gà Chín";
            case "SALMON" -> "Cá Hồi Sống";
            case "SPRUCE_LOG" -> "Gỗ Vân Sam";
            case "BIRCH_LOG" -> "Gỗ Bạch Dương";
            case "DARK_OAK_LOG" -> "Gỗ Sồi Sẫm";
            case "SAND" -> "Cát Vàng";
            case "GRAVEL" -> "Sỏi Đá";
            case "CLAY_BALL" -> "Đất Sét";
            case "COPPER_INGOT" -> "Phôi Đồng";
            case "ROTTEN_FLESH" -> "Thịt Thối";
            case "STRING" -> "Tơ Nhện";
            case "SPIDER_EYE" -> "Mắt Nhện";
            case "GUNPOWDER" -> "Thuốc Súng";
            case "ARROW" -> "Mũi Tên";
            case "LEATHER" -> "Da Thuộc";
            case "WHITE_WOOL" -> "Len Trắng";
            case "INK_SAC" -> "Túi Mực";
            case "GLOW_INK_SAC" -> "Túi Mực Phát Sáng";
            case "SUGAR_CANE" -> "Mía Đường";
            case "BAMBOO" -> "Tre Trúc";
            case "CACTUS" -> "Xương Rồng";
            case "KELP" -> "Tảo Bẹ";
            case "NETHER_WART" -> "Bướu Nether";
            case "GHAST_TEAR" -> "Nước Mắt Ghast";
            case "PHANTOM_MEMBRANE" -> "Màng Phantom";
            case "SHULKER_SHELL" -> "Vỏ Shulker";
            case "TORCH" -> "Đuốc";
            case "LANTERN" -> "Đèn Lồng";
            case "BOOK" -> "Sách Thường";
            case "BOOKSHELF" -> "Giá Sách";
            case "PAPER" -> "Giấy";
            case "NAME_TAG" -> "Thẻ Tên";
            case "SADDLE" -> "Yên Ngựa";
            case "LEAD" -> "Dây Dắt";
            case "SPYGLASS" -> "Ống Nhòm";
            case "BUCKET" -> "Xô Sắt";
            case "WATER_BUCKET" -> "Xô Nước";
            case "LAVA_BUCKET" -> "Xô Dung Nham";
            case "FLINT_AND_STEEL" -> "Bật Lửa";
            case "SHEARS" -> "Kéo Cắt Lông";
            case "COMPASS" -> "La Bàn";
            case "CLOCK" -> "Đồng Hồ";
            case "FIREWORK_ROCKET" -> "Pháo Hoa Bay";
            case "CHEST" -> "Rương Gỗ";
            case "ENDER_CHEST" -> "Rương Ender";
            case "SHULKER_BOX" -> "Hộp Shulker";
            case "ANVIL" -> "Đe Rèn";
            case "ENCHANTING_TABLE" -> "Bàn Phù Phép";
            case "BREWING_STAND" -> "Giàn Pha Thuốc";
            case "BEACON" -> "Đèn Hiệu Beacon";
            case "HOPPER" -> "Phễu Chuyển Đồ";
            case "PISTON" -> "Piston";
            case "STICKY_PISTON" -> "Piston Dính";
            case "OBSERVER" -> "Máy Quan Sát";
            case "REPEATER" -> "Bộ Lặp Đá Đỏ";
            case "COMPARATOR" -> "Bộ So Sánh Đá Đỏ";
            case "RAIL" -> "Đường Ray Thường";
            case "POWERED_RAIL" -> "Đường Ray Tăng Tốc";
            case "MINECART" -> "Xe Mỏ";
            case "BOW" -> "Cung Tên";
            case "CROSSBOW" -> "Nỏ";
            case "SHIELD" -> "Khiên Sắt";
            case "FISHING_ROD" -> "Cần Câu Cá";
            case "TRIDENT" -> "Đinh Ba Hải Thần";
            case "ELYTRA" -> "Cánh Cứng Elytra";
            case "DIAMOND_SWORD" -> "Kiếm Kim Cương";
            case "DIAMOND_PICKAXE" -> "Cuốc Kim Cương";
            case "DIAMOND_AXE" -> "Rìu Kim Cương";
            case "DIAMOND_SHOVEL" -> "Xẻng Kim Cương";
            case "DIAMOND_HELMET" -> "Mũ Kim Cương";
            case "DIAMOND_CHESTPLATE" -> "Giáp Ngực Kim Cương";
            case "DIAMOND_LEGGINGS" -> "Quần Kim Cương";
            case "DIAMOND_BOOTS" -> "Ủng Kim Cương";
            case "WHEAT_SEEDS" -> "Hạt Giống Lúa Mì";
            case "PUMPKIN" -> "Quả Bí Ngô";
            case "MELON" -> "Quả Dưa Hấu";
            case "CHORUS_FRUIT" -> "Quả Điệp Khúc";
            case "GOLDEN_CARROT" -> "Cà Rốt Vàng";
            case "BAKED_POTATO" -> "Khoai Tây Nướng";
            case "MUTTON" -> "Thịt Cừu Sống";
            case "COOKED_MUTTON" -> "Thịt Cừu Chín";
            case "COD" -> "Cá Tuyết Sống";
            case "COOKED_COD" -> "Cá Tuyết Chín";
            case "PUMPKIN_PIE" -> "Bánh Bí Ngô";
            case "CAKE" -> "Bánh Kem";
            case "COOKIE" -> "Bánh Quy";
            case "MUSHROOM_STEW" -> "Súp Nấm";
            case "DRIED_KELP_BLOCK" -> "Khối Tảo Bẹ Khô";
            case "ENCHANTED_GOLDEN_APPLE" -> "Táo Vàng Phù Phép";
            case "JUNGLE_LOG" -> "Gỗ Rừng Nhiệt Đới";
            case "ACACIA_LOG" -> "Gỗ Keo";
            case "MANGROVE_LOG" -> "Gỗ Đước";
            case "CHERRY_LOG" -> "Gỗ Anh Đào";
            case "CRIMSON_STEM" -> "Thân Nấm Đỏ Thẫm";
            case "WARPED_STEM" -> "Thân Nấm Xanh Lam";
            case "STONE" -> "Đá Mịn";
            case "DEEPSLATE" -> "Đá Phiến Sâu";
            case "COBBLED_DEEPSLATE" -> "Đá Cuội Phiến Sâu";
            case "DIRT" -> "Đất";
            case "GRASS_BLOCK" -> "Khối Cỏ";
            case "GLASS" -> "Kính Trong Suốt";
            case "OBSIDIAN" -> "Hắc Diện Thạch";
            case "CRYING_OBSIDIAN" -> "Hắc Diện Thạch Khóc";
            case "NETHERRACK" -> "Đá Địa Ngục";
            case "SOUL_SAND" -> "Cát Linh Hồn";
            case "BLACKSTONE" -> "Đá Đen";
            case "BASALT" -> "Đá Bazan";
            case "END_STONE" -> "Đá End";
            case "BRICK" -> "Gạch Nung";
            case "FLINT" -> "Đá Lửa";
            case "GLOWSTONE" -> "Đá Phát Sáng";
            case "SEA_LANTERN" -> "Đèn Biển";
            case "AMETHYST_BLOCK" -> "Khối Thạch Anh Tím";
            case "RAW_COPPER" -> "Đồng Thô";
            case "RAW_IRON" -> "Sắt Thô";
            case "RAW_GOLD" -> "Vàng Thô";
            case "CHARCOAL" -> "Than Gỗ";
            case "NETHERITE_INGOT" -> "Phôi Netherite";
            case "PRISMARINE_CRYSTALS" -> "Tinh Thể Lăng Kính";
            case "BONE_MEAL" -> "Bột Xương";
            case "RABBIT_HIDE" -> "Da Thỏ";
            case "RABBIT_FOOT" -> "Chân Thỏ May Mắn";
            case "NAUTILUS_SHELL" -> "Vỏ Ốc Anh Vũ";
            case "HEART_OF_THE_SEA" -> "Trái Tim Biển Cả";
            case "WITHER_SKELETON_SKULL" -> "Đầu Wither Skeleton";
            case "NETHER_STAR" -> "Ngôi Sao Nether";
            case "DRAGON_BREATH" -> "Hơi Thở Rồng";
            case "TOTEM_OF_UNDYING" -> "Vật Tổ Bất Tử";
            case "TURTLE_SCUTE" -> "Vảy Rùa";
            case "ARMADILLO_SCUTE" -> "Vảy Tatu";
            case "BREEZE_ROD" -> "Que Gió Breeze";
            default -> humanizeId(id);
        };
    }

    private static String humanizeId(String id) {
        String clean = id.startsWith("et_") ? id.substring(3) : id;
        String[] parts = clean.toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.isEmpty() ? clean : sb.toString();
    }
}
