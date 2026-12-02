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

import java.util.List;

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
        if (itemId != null && !itemId.isEmpty() && isAvailable()) {
            try {
                if (OraxenItems.exists(itemId)) {
                    ItemBuilder builder = OraxenItems.getItemById(itemId);
                    if (builder != null) {
                        return builder.build();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return new ItemStack(fallbackMat != null ? fallbackMat : Material.PAPER);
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

    private ItemStack createFallbackItem(String id, int amount) {
        Material mat = switch (id) {
            case "et_handbook" -> Material.BOOK;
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
            case "et_backpack" -> Material.CHEST;
            case "et_waystone_scroll" -> Material.PAPER;
            case "et_orb_rebirth" -> Material.AMETHYST_SHARD;
            case "et_mana_elixir" -> Material.GLASS_BOTTLE;
            case "et_upgrade_stone" -> Material.QUARTZ;
            case "et_herb_vital" -> Material.DRIED_KELP;
            case "et_stew_traveler" -> Material.RABBIT_STEW;
            case "et_honey_cake" -> Material.PUMPKIN_PIE;
            case "et_star_fish" -> Material.TROPICAL_FISH;
            case "et_twilight_carp" -> Material.COD;
            case "et_abyss_chest" -> Material.CHEST;
            case "et_dish_herb_soup" -> Material.MUSHROOM_STEW;
            case "et_dish_star_feast" -> Material.COOKED_SALMON;
            case "et_dish_dragon_steak" -> Material.COOKED_BEEF;
            case "et_belt_lantern" -> Material.LANTERN;
            case "et_emblem_chronicle" -> Material.PAPER;
            case "et_spellbook_fire", "et_spellbook_frost", "et_spellbook_lightning",
                    "et_spellbook_void", "et_spellbook_holy" -> Material.ENCHANTED_BOOK;
            case "et_crown_twilight", "et_crown_lich", "et_crown_frost", "et_mask_echo",
                    "et_halo_valkyrie", "et_crown_overlord", "et_crown_honey",
                    "et_crown_starlight", "et_crown_slime", "et_hat_demon_horns",
                    "et_hat_witch", "et_hat_chef" -> Material.GOLDEN_HELMET;
            default -> id.startsWith("et_key_") ? Material.TRIPWIRE_HOOK
                    : id.startsWith("et_summon_") ? Material.NETHER_STAR
                    : Material.PAPER;
        };

        ItemStack stack = new ItemStack(mat, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.getMessages().parse("<gold><bold>" + friendlyName(id) + "</bold></gold>"));
            meta.lore(List.of(
                    plugin.getMessages().parse("<gray>ID: <yellow>" + id + "</yellow>"),
                    plugin.getMessages().parse("<dark_gray>(Cài thêm Oraxen.jar để hiện texture 32x32 & 3D)")
            ));
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.getPersistentDataContainer().set(customIdKey, PersistentDataType.STRING, id);
            stack.setItemMeta(meta);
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
            case "et_orb_rebirth" -> "Ngọc Luân Hồi Tộc & Hệ";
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
            default -> id;
        };
    }
}
