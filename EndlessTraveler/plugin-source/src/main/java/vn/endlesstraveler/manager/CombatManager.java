package vn.endlesstraveler.manager;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Enchantable;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.MenuHolder;
import vn.endlesstraveler.listener.PlayerActivityListener;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.PlayerProfile;

import java.util.*;

public class CombatManager implements Listener {
    public record WeaponSpec(
            String itemId,
            double actualBaseDamage,
            double actualAttackSpeed,
            boolean isShield,
            String tierLabel,
            String bossLabel,
            String chapterLabel,
            String skillTitle,
            String skillDesc
    ) {}

    private static final Map<String, WeaponSpec> WEAPON_SPECS = Map.ofEntries(
            Map.entry("et_blade_origin", new WeaponSpec("et_blade_origin", 6.0, 1.6, false,
                    "T1", "Hộ Vệ Rừng Sâu", "Chương I", "Không có kỹ năng chủ động", null)),
            Map.entry("et_blade_twilight", new WeaponSpec("et_blade_twilight", 7.0, 1.6, false,
                    "T2", "Xà Vương Mộ Quang", "Chương II", "Trảm Mộ Quang <dark_gray>(25 Mana | 4s)</dark_gray>",
                    "Phóng sóng kiếm gây 8.0 ST & Chậm I 1s")),
            Map.entry("et_staff_lich", new WeaponSpec("et_staff_lich", 3.0, 1.2, false,
                    "T2", "Pháp Sư Bất Tử", "Chương II", "Cầu Tử Linh <dark_gray>(20 Mana | 3s)</dark_gray>",
                    "Bắn cầu tử linh gây 9.0 ST & Héo I 3s")),
            Map.entry("et_scythe_reaper", new WeaponSpec("et_scythe_reaper", 8.0, 1.0, false,
                    "T2", "Cai Ngục Tế Bào", "Chương II-C", "Huyết Trảm <dark_gray>(35 Mana | 5s)</dark_gray>",
                    "Quét AOE r4.5 gây 10.0 ST & hồi 25% ST gây ra")),
            Map.entry("et_dagger_shadow", new WeaponSpec("et_dagger_shadow", 5.0, 2.4, false,
                    "T3", "Tiếng Vọng Viễn Cổ", "Chương III", "Ảnh Bộ Đột Kích <dark_gray>(25 Mana | 4s)</dark_gray>",
                    "Lướt tới, tàng hình 3s & đòn kế +50% ST")),
            Map.entry("et_shield_medusa", new WeaponSpec("et_shield_medusa", 0.0, 0.0, true,
                    "T3", "Thiết Giáp Cổ Đại", "Chương III", "Phản Đòn Khiên (chặn trong 1s)",
                    "Giảm 85% ST, +15 Mana, phản 4.0 ST & Chậm III 1.5s")),
            Map.entry("et_trident_aegir", new WeaponSpec("et_trident_aegir", 9.0, 1.1, false,
                    "T4", "Băng Long Viễn Cổ", "Chương IV", "Xoáy Nước <dark_gray>(40 Mana | 5s)</dark_gray>",
                    "Kéo địch r4 lại gần, gây 8.0 ST & Chậm II 3s")),
            Map.entry("et_spear_valkyrie", new WeaponSpec("et_spear_valkyrie", 8.0, 1.3, false,
                    "T4", "Nữ Thần Valkyrie", "Chương IV", "Phóng Thương <dark_gray>(40 Mana | 5s)</dark_gray>",
                    "Phóng luồng thương xuyên 8 block gây 12.0 ST")),
            Map.entry("et_greatsword_surtr", new WeaponSpec("et_greatsword_surtr", 10.0, 1.0, false,
                    "T4", "Hỏa Long Luyện Ngục", "Chương IV", "Sóng Lửa <dark_gray>(45 Mana | 6s)</dark_gray>",
                    "Phóng sóng lửa 8 block gây 12.0 ST & đốt 3s")),
            Map.entry("et_shield_aether", new WeaponSpec("et_shield_aether", 0.0, 0.0, true,
                    "T4", "Thái Dương Thần", "Chương IV", "Phản Đòn Khiên (chặn trong 1s)",
                    "Giảm 85% ST, +20 Mana, phản 6.0 ST & đẩy lùi")),
            Map.entry("et_hammer_mjolnir", new WeaponSpec("et_hammer_mjolnir", 11.0, 0.8, false,
                    "T4-B", "Vệ Binh Tinh Tú", "Chương IV-B", "Sấm Sét <dark_gray>(45 Mana | 6s)</dark_gray>",
                    "Giáng sét AOE r5 gây 12.0 ST, choáng 1s & hất văng")),
            Map.entry("et_greatsword_endless", new WeaponSpec("et_greatsword_endless", 12.0, 1.0, false,
                    "T5", "Chúa Tể Vô Tận", "Chương V", "Vô Tận Trảm <dark_gray>(50 Mana | 7s)</dark_gray>",
                    "AOE r6 gây 18.0 ST & hồi 1 HP/mục tiêu (tối đa 6 HP)"))
    );

    private static final Map<String, Double> RETIRED_WEAPON_CAPS = Map.of(
            "et_blade_echo", 9.0,
            "et_gauntlet_titan", 9.0,
            "et_staff_frost", 3.0,
            "et_staff_snake", 3.0,
            "et_staff_anubis", 3.0
    );

    private static final Map<String, String> WEAPON_REQUIRED_CHAPTER = Map.ofEntries(
            Map.entry("et_blade_origin", "ch1_origin"),
            Map.entry("et_blade_twilight", "ch2_twilight"),
            Map.entry("et_staff_lich", "ch2_twilight"),
            Map.entry("et_spellbook_fire", "ch2_twilight"),
            Map.entry("et_spellbook_frost", "ch2_twilight"),
            Map.entry("et_scythe_reaper", "ch2c_minecells"),
            Map.entry("et_spellbook_void", "ch2c_minecells"),
            Map.entry("et_dagger_shadow", "ch3_undergarden"),
            Map.entry("et_shield_medusa", "ch3_undergarden"),
            Map.entry("et_trident_aegir", "ch4_aether"),
            Map.entry("et_greatsword_surtr", "ch4_aether"),
            Map.entry("et_spear_valkyrie", "ch4_aether"),
            Map.entry("et_shield_aether", "ch4_aether"),
            Map.entry("et_spellbook_lightning", "ch4_aether"),
            Map.entry("et_hammer_mjolnir", "ch4b_starlight"),
            Map.entry("et_spellbook_holy", "ch4b_starlight"),
            Map.entry("et_greatsword_endless", "ch5_cataclysm")
    );

    private static final int WEAPON_LORE_VERSION = 3;

    private final EndlessTravelerPlugin plugin;
    private final NamespacedKey weaponLoreVerKey;
    private final NamespacedKey weaponDmgAttrKey;
    private final NamespacedKey weaponSpdAttrKey;
    private final Map<UUID, Integer> comboStep = new HashMap<>();
    private final Map<UUID, Long> lastComboTime = new HashMap<>();
    private final Map<UUID, Long> lastShieldRaise = new HashMap<>();
    private final Map<UUID, Long> shadowAmbushUntil = new HashMap<>();
    private final Map<UUID, Long> lastBossHitMs = new HashMap<>();
    private final Map<UUID, Long> chronicleAegisCooldown = new HashMap<>();
    private final Map<UUID, Long> chapterWarnCooldown = new HashMap<>();
    private final Set<UUID> inComboSweep = new HashSet<>();
    private final Set<UUID> awaitingRespawn = new HashSet<>();

    public CombatManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.weaponLoreVerKey = new NamespacedKey(plugin, "et_weapon_lore_ver");
        this.weaponDmgAttrKey = new NamespacedKey(plugin, "et_weapon_dmg");
        this.weaponSpdAttrKey = new NamespacedKey(plugin, "et_weapon_spd");
    }

    public void markDead(UUID uuid) {
        if (uuid != null) awaitingRespawn.add(uuid);
    }

    public void clearDead(UUID uuid) {
        if (uuid != null) awaitingRespawn.remove(uuid);
    }

    public boolean isSafeToHeal(Player player) {
        return player != null
                && player.isOnline()
                && !player.isDead()
                && player.getHealth() > 0.0
                && !awaitingRespawn.contains(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeathLock(PlayerDeathEvent event) {
        markDead(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerRespawnUnlock(PlayerRespawnEvent event) {
        clearDead(event.getPlayer().getUniqueId());
    }

    public static Double getRetiredWeaponCap(String itemId) {
        if (itemId == null) return null;
        return RETIRED_WEAPON_CAPS.get(itemId.toLowerCase(Locale.ROOT));
    }

    public static Set<String> getRetiredWeaponIds() {
        return RETIRED_WEAPON_CAPS.keySet();
    }

    public static boolean isRetiredWeapon(String itemId) {
        return itemId != null && RETIRED_WEAPON_CAPS.containsKey(itemId.toLowerCase(Locale.ROOT));
    }

    public static String getRequiredChapterForItem(String itemId) {
        if (itemId == null) return null;
        return WEAPON_REQUIRED_CHAPTER.get(itemId.toLowerCase(Locale.ROOT));
    }

    public static WeaponSpec getWeaponSpec(String itemId) {
        if (itemId == null) return null;
        return WEAPON_SPECS.get(itemId.toLowerCase(Locale.ROOT));
    }

    public static Collection<WeaponSpec> getAllActiveWeaponSpecs() {
        return WEAPON_SPECS.values();
    }

    public void applyWeaponLore(ItemStack stack, String itemId) {
        if (stack == null || stack.getType() == Material.AIR || plugin.getMessages() == null) return;
        String resolvedId = itemId != null ? itemId : plugin.getOraxenHook().getItemId(stack);
        WeaponSpec spec = getWeaponSpec(resolvedId);
        if (spec == null) return;

        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;

        int enhanceLvl = plugin.getForgeManager() != null ? plugin.getForgeManager().getEnhanceLevel(stack) : 0;
        double forgeMult = plugin.getForgeManager() != null ? plugin.getForgeManager().getDamageMultiplier(enhanceLvl) : 1.0;

        if (!spec.isShield()) {
            meta.removeAttributeModifier(Attribute.ATTACK_DAMAGE);
            meta.removeAttributeModifier(Attribute.ATTACK_SPEED);
            meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                    weaponDmgAttrKey, spec.actualBaseDamage() - 1.0,
                    AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            meta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(
                    weaponSpdAttrKey, spec.actualAttackSpeed() - 4.0,
                    AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
        }
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.getMessages().parse("<yellow>Bậc " + spec.tierLabel()
                + " · Rơi độc quyền: <gold>" + spec.bossLabel() + "</gold></yellow>"));
        lore.add(plugin.getMessages().parse(""));
        lore.add(plugin.getMessages().parse("<gold>✦ Chỉ Số Thực Tế:</gold>"));
        if (spec.isShield()) {
            lore.add(plugin.getMessages().parse("<aqua>• Loại: <white>Khiên 3D Phản Đòn</white></aqua>"));
        } else {
            if (enhanceLvl > 0) {
                double boosted = spec.actualBaseDamage() * forgeMult;
                lore.add(plugin.getMessages().parse(String.format(Locale.US,
                        "<red>• Sát Thương Thực: <white>%.1f → <gold>%.1f ST</gold></white> <gray>(+%d%%)</gray></red>",
                        spec.actualBaseDamage(), boosted, enhanceLvl * 4)));
            } else {
                lore.add(plugin.getMessages().parse(String.format(Locale.US,
                        "<red>• Sát Thương Thực: <white>%.1f ST</white></red>", spec.actualBaseDamage())));
            }
            lore.add(plugin.getMessages().parse(String.format(Locale.US,
                    "<aqua>• Tốc Độ Đánh: <white>%.1f đòn/giây</white></aqua>", spec.actualAttackSpeed())));
        }
        lore.add(plugin.getMessages().parse(""));
        lore.add(plugin.getMessages().parse("<aqua>▸ " + (spec.isShield() ? "Nội tại: " : "Chuột phải: ")
                + "<white>" + spec.skillTitle() + "</white></aqua>"));
        if (spec.skillDesc() != null && !spec.skillDesc().isEmpty()) {
            lore.add(plugin.getMessages().parse("<gray>  " + spec.skillDesc() + "</gray>"));
        }
        if (enhanceLvl > 0) {
            boolean magicWeapon = ForgeManager.isMagicItem(spec.itemId());
            if (magicWeapon) {
                int cdrPct = ForgeManager.getBonusCooldownReductionPercent(enhanceLvl);
                lore.add(plugin.getMessages().parse("<gold>⚔ Cường hóa: <yellow>+" + enhanceLvl
                        + "</yellow> <gray>(+" + (enhanceLvl * 4) + "% ST & Phép | -" + cdrPct + "% Hồi Chiêu)</gray>"));
            } else {
                lore.add(plugin.getMessages().parse("<gold>⚔ Cường hóa: <yellow>+" + enhanceLvl
                        + "</yellow> <gray>(+" + (enhanceLvl * 4) + "% ST & Phép)</gray>"));
            }
        }
        lore.add(plugin.getMessages().parse("<dark_gray>Yêu cầu: " + spec.chapterLabel()
                + (spec.isShield() ? " · Giơ khiên đúng lúc để phản đòn" : " · Cường hóa tại /et forge") + "</dark_gray>"));

        meta.lore(lore);
        meta.getPersistentDataContainer().set(weaponLoreVerKey, PersistentDataType.INTEGER,
                WEAPON_LORE_VERSION * 100 + enhanceLvl);
        stack.setItemMeta(meta);
        if (stack.getType() == Material.BLAZE_ROD) {
            try {
                if (!stack.hasData(DataComponentTypes.ENCHANTABLE)) {
                    stack.setData(DataComponentTypes.ENCHANTABLE, Enchantable.enchantable(15));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public boolean ensureWeaponUpToDate(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return false;
        String id = plugin.getOraxenHook().getCustomItemId(stack);
        if (getWeaponSpec(id) == null) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return false;
        int enhanceLvl = plugin.getForgeManager() != null ? plugin.getForgeManager().getEnhanceLevel(stack) : 0;
        int expected = WEAPON_LORE_VERSION * 100 + enhanceLvl;
        int cur = meta.getPersistentDataContainer().getOrDefault(weaponLoreVerKey, PersistentDataType.INTEGER, 0);
        if (cur == expected && meta.hasItemFlag(ItemFlag.HIDE_ATTRIBUTES)) {
            return false;
        }
        applyWeaponLore(stack, id);
        return true;
    }

    public void refreshInventoryWeaponLore(Player player) {
        if (player == null || !player.isOnline()) return;
        refreshContainerWeapons(player.getInventory());
    }

    private void refreshContainerWeapons(Inventory inv) {
        if (inv == null) return;
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (ensureWeaponUpToDate(item)) {
                inv.setItem(i, item);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeaponHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        int slot = event.getNewSlot();
        ItemStack item = player.getInventory().getItem(slot);
        if (ensureWeaponUpToDate(item)) {
            player.getInventory().setItem(slot, item);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeaponPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        ItemStack item = event.getItem().getItemStack();
        if (ensureWeaponUpToDate(item)) {
            event.getItem().setItemStack(item);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeaponInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Inventory top = event.getInventory();
        if (top.getHolder() instanceof MenuHolder) return;
        refreshContainerWeapons(top);
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeaponInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (event.getInventory().getHolder() instanceof MenuHolder) return;
        ItemStack current = event.getCurrentItem();
        if (ensureWeaponUpToDate(current) && event.getClickedInventory() != null) {
            event.getClickedInventory().setItem(event.getSlot(), current);
        }
        ItemStack cursor = event.getCursor();
        if (ensureWeaponUpToDate(cursor)) {
            event.getWhoClicked().setItemOnCursor(cursor);
        }
    }

    public boolean checkWeaponChapterUnlocked(Player player, String itemId, boolean sendHint) {
        if (itemId == null || player == null || player.getGameMode() == GameMode.CREATIVE) return true;
        String reqCh = getRequiredChapterForItem(itemId);
        if (reqCh == null) return true;

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        if (profile.getUnlockedChapters().contains(reqCh)) {
            return true;
        }

        if (sendHint) {
            long now = System.currentTimeMillis();
            long prev = chapterWarnCooldown.getOrDefault(player.getUniqueId(), 0L);
            if (now - prev >= 3000L) {
                chapterWarnCooldown.put(player.getUniqueId(), now);
                Chapter ch = plugin.getQuestManager().getChapter(reqCh);
                String chTitle = ch != null ? ch.title() : reqCh;
                plugin.getMessages().send(player, "weapon-chapter-locked", Map.of(
                        "item", plugin.getOraxenHook().friendlyName(itemId),
                        "chapter", chTitle
                ));
                player.playSound(player.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.7f, 1.0f);
            }
        }
        return false;
    }

    public void grantShadowAmbush(UUID playerUuid, long durationMs) {
        shadowAmbushUntil.put(playerUuid, System.currentTimeMillis() + Math.max(0L, durationMs));
    }

    @EventHandler
    public void onShieldRaise(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if (action == Action.RIGHT_CLICK_BLOCK && !player.isSneaking()
                && event.getClickedBlock() != null
                && PlayerActivityListener.isInteractiveBlock(event.getClickedBlock().getType())) {
            return;
        }
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        if (main.getType() == Material.SHIELD || off.getType() == Material.SHIELD) {
            lastShieldRaise.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onCompanionTarget(EntityTargetLivingEntityEvent event) {
        if (plugin.getCompanionManager().isCompanionEntity(event.getEntity())
                && event.getTarget() instanceof Player) {
            event.setCancelled(true);
        }
    }

    private final NamespacedKey spellProjDmgKey = new NamespacedKey("endlesstraveler", "et_spell_dmg");
    private final NamespacedKey spellProjWitherKey = new NamespacedKey("endlesstraveler", "et_spell_wither");

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Projectile proj
                && proj.getPersistentDataContainer().has(spellProjDmgKey, org.bukkit.persistence.PersistentDataType.DOUBLE)) {
            if (SpellManager.isProtectedVillager(event.getEntity())
                    || plugin.getCompanionManager().isCompanionEntity(event.getEntity())) {
                event.setCancelled(true);
                event.getEntity().setFireTicks(0);
                proj.remove();
                return;
            }
            double spellDmg = proj.getPersistentDataContainer().getOrDefault(spellProjDmgKey, org.bukkit.persistence.PersistentDataType.DOUBLE, event.getDamage());
            event.setDamage(spellDmg);
            int witherTicks = proj.getPersistentDataContainer().getOrDefault(spellProjWitherKey, org.bukkit.persistence.PersistentDataType.INTEGER, 0);
            if (witherTicks > 0 && event.getEntity() instanceof LivingEntity le) {
                le.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, witherTicks, 0));
            }
            return;
        }

        // Parry check when player blocks with shield
        if (event.getEntity() instanceof Player defender && defender.isBlocking()) {
            long raisedAt = lastShieldRaise.getOrDefault(defender.getUniqueId(), 0L);
            if (System.currentTimeMillis() - raisedAt <= 1000L && event.getDamager() instanceof LivingEntity attacker) {
                event.setDamage(event.getDamage() * 0.15);
                boolean hasAetherShield = (plugin.getOraxenHook().matchesId(defender.getInventory().getItemInOffHand(), "et_shield_aether")
                        || plugin.getOraxenHook().matchesId(defender.getInventory().getItemInMainHand(), "et_shield_aether"))
                        && checkWeaponChapterUnlocked(defender, "et_shield_aether", true);
                boolean hasMedusaShield = (plugin.getOraxenHook().matchesId(defender.getInventory().getItemInOffHand(), "et_shield_medusa")
                        || plugin.getOraxenHook().matchesId(defender.getInventory().getItemInMainHand(), "et_shield_medusa"))
                        && checkWeaponChapterUnlocked(defender, "et_shield_medusa", true);
                double reflectDmg = hasAetherShield ? 6.0 : (hasMedusaShield ? 4.0 : 3.0);
                double manaGain = hasAetherShield ? 20.0 : (hasMedusaShield ? 15.0 : 10.0);

                attacker.damage(reflectDmg, defender);
                if (hasMedusaShield) {
                    attacker.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 2));
                }
                Vector kb = attacker.getLocation().toVector().subtract(defender.getLocation().toVector()).setY(0.25).normalize().multiply(0.95);
                attacker.setVelocity(kb);

                PlayerProfile defProfile = plugin.getDatabaseManager().getOrLoad(defender.getUniqueId(), defender.getName());
                defProfile.setMana(defProfile.getMana() + manaGain);
                plugin.getSpellManager().sendManaActionBar(defender, defProfile);

                defender.playSound(defender.getLocation(), hasMedusaShield ? Sound.BLOCK_STONE_HIT : Sound.BLOCK_ANVIL_LAND, 0.8f, 1.6f);
                defender.getWorld().spawnParticle(Particle.END_ROD, defender.getLocation().add(0, 1.2, 0), 16, 0.5, 0.4, 0.5, 0.08);
                plugin.getMessages().send(defender, "combat-parry", Map.of("mana", String.valueOf((int) manaGain)));
                return;
            }
        }

        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (attacker.equals(target)) return;
        if (event.getCause() == EntityDamageEvent.DamageCause.THORNS) return;
        if (!isSafeToHeal(attacker)) return;
        if (inComboSweep.contains(attacker.getUniqueId())) return;

        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        String weaponId = plugin.getOraxenHook().getCustomItemId(weapon);
        if (weaponId != null && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK
                && SpellManager.isProtectedVillager(target)) {
            event.setCancelled(true);
            return;
        }
        if (weaponId != null && !checkWeaponChapterUnlocked(attacker, weaponId, true)) {
            event.setDamage(Math.min(event.getDamage(), 4.0));
            return;
        }
        double baseDamage = event.getDamage();
        Double retiredCap = getRetiredWeaponCap(weaponId);
        if (retiredCap != null) {
            baseDamage = Math.min(baseDamage, retiredCap);
        }

        int enhanceLvl = plugin.getForgeManager().getEnhanceLevel(weapon);
        double damage = baseDamage * plugin.getForgeManager().getDamageMultiplier(enhanceLvl);

        // Shadow Ambush (+50% next melee hit)
        Long ambushExp = shadowAmbushUntil.get(attacker.getUniqueId());
        if (ambushExp != null) {
            shadowAmbushUntil.remove(attacker.getUniqueId());
            if (System.currentTimeMillis() <= ambushExp) {
                damage *= 1.50;
                attacker.removePotionEffect(PotionEffectType.INVISIBILITY);
                attacker.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1.0, 0), 22, 0.4, 0.4, 0.4, 0.15);
                attacker.playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.25f);
            }
        }

        // Better Combat style 3-hit combo on full/near-full swing
        if (isMeleeWeapon(weapon) && attacker.getAttackCooldown() >= 0.75f) {
            long now = System.currentTimeMillis();
            long prev = lastComboTime.getOrDefault(attacker.getUniqueId(), 0L);
            int step = (now - prev <= 2600L) ? (comboStep.getOrDefault(attacker.getUniqueId(), 0) % 3) + 1 : 1;
            comboStep.put(attacker.getUniqueId(), step);
            lastComboTime.put(attacker.getUniqueId(), now);

            Location hitLoc = target.getLocation().add(0, 1.0, 0);
            if (step == 1) {
                attacker.getWorld().spawnParticle(Particle.SWEEP_ATTACK, hitLoc, 1, 0.1, 0.1, 0.1, 0);
            } else if (step == 2) {
                damage *= 1.15;
                attacker.getWorld().spawnParticle(Particle.CRIT, hitLoc, 14, 0.4, 0.4, 0.4, 0.1);
                attacker.playSound(hitLoc, Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.9f, 1.2f);
            } else {
                damage *= 1.35;
                attacker.getWorld().spawnParticle(Particle.SWEEP_ATTACK, hitLoc, 3, 0.8, 0.2, 0.8, 0);
                attacker.getWorld().spawnParticle(Particle.END_ROD, hitLoc, 18, 1.2, 0.3, 1.2, 0.05);
                attacker.playSound(hitLoc, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.8f);

                double sweepDmg = damage * 0.6;
                inComboSweep.add(attacker.getUniqueId());
                try {
                    for (Entity e : hitLoc.getWorld().getNearbyEntities(hitLoc, 3.2, 2.2, 3.2)) {
                        if (e instanceof LivingEntity other && !other.equals(target)
                                && !(other instanceof Player)
                                && !SpellManager.isProtectedVillager(other)
                                && !plugin.getCompanionManager().isCompanionEntity(other)) {
                            other.damage(sweepDmg, attacker);
                        }
                    }
                } finally {
                    inComboSweep.remove(attacker.getUniqueId());
                }
            }
        }

        event.setDamage(damage);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVampiricLifesteal(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (attacker.equals(target)) return;
        if (event.getCause() == EntityDamageEvent.DamageCause.THORNS) return;
        if (!isSafeToHeal(attacker)) return;
        if (plugin.getCompanionManager().isCompanionEntity(target)) return;

        double finalDmg = event.getFinalDamage();
        if (finalDmg <= 0.1) return;

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(attacker.getUniqueId(), attacker.getName());
        if (!plugin.getAccessoryManager().hasAccessory(profile, "et_ring_vampiric")) return;

        double heal = Math.min(3.0, finalDmg * AccessoryManager.VAMPIRIC_LIFESTEAL);
        AttributeInstance maxHp = attacker.getAttribute(Attribute.MAX_HEALTH);
        if (maxHp != null && heal > 0.1 && isSafeToHeal(attacker)) {
            attacker.setHealth(Math.min(maxHp.getValue(), attacker.getHealth() + heal));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBossDamagePlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Entity bossEntity = resolveBossEntity(event.getDamager());
        if (bossEntity == null) return;

        // Neutralize vanilla Warden Sonic Boom bypass damage
        if (event.getCause() == EntityDamageEvent.DamageCause.SONIC_BOOM) {
            event.setCancelled(true);
            return;
        }

        var cfg = plugin.getConfigManager().getConfig();
        long gapTicks = Math.max(0L, cfg.getLong("boss-damage-cap.global-hit-gap-ticks", 10L));
        long now = System.currentTimeMillis();
        if (gapTicks > 0) {
            long gapMs = gapTicks * 50L;
            long prevHit = lastBossHitMs.getOrDefault(player.getUniqueId(), 0L);
            if (now - prevHit < gapMs) {
                event.setCancelled(true);
                return;
            }
            lastBossHitMs.put(player.getUniqueId(), now);
        }

        if (cfg.getBoolean("boss-damage-cap.enabled", true)) {
            AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
            double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
            boolean isMelee = event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                    || event.getCause() == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK;
            double maxPct = isMelee
                    ? cfg.getDouble("boss-damage-cap.melee-max-percent", 0.35)
                    : cfg.getDouble("boss-damage-cap.skill-max-percent", 0.50);
            double cap = Math.max(1.0, maxHp * maxPct);

            for (int pass = 0; pass < 2; pass++) {
                double fin = event.getFinalDamage();
                if (fin > cap && fin > 0.01) {
                    event.setDamage(event.getDamage() * (cap / fin));
                } else {
                    break;
                }
            }
        }

        if (cfg.getBoolean("boss-damage-cap.debug-log", false)) {
            AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
            double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
            plugin.getLogger().info(String.format("[DMG] %s <- %s | cause=%s base=%.1f final=%.1f hp=%.1f/%.1f",
                    player.getName(),
                    plugin.getBossVisualManager().getBossId(bossEntity),
                    event.getCause(),
                    event.getDamage(),
                    event.getFinalDamage(),
                    player.getHealth(),
                    maxHp));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChronicleAegis(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!isSafeToHeal(player)) return;
        if (player.getHealth() - event.getFinalDamage() > 0.5) return;

        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        if (!plugin.getAccessoryManager().hasChronicleRelic(profile)) return;

        long now = System.currentTimeMillis();
        long readyAt = chronicleAegisCooldown.getOrDefault(player.getUniqueId(), 0L);
        if (now < readyAt) return;

        chronicleAegisCooldown.put(player.getUniqueId(), now + 90_000L);
        event.setCancelled(true);

        AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
        double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
        player.setHealth(Math.min(maxHp, Math.max(4.0, player.getHealth()) + 6.0));
        profile.setMana(profile.getMana() + 40.0);
        plugin.getSpellManager().sendManaActionBar(player, profile);

        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 160, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0));

        Location loc = player.getLocation();
        for (Entity e : player.getWorld().getNearbyEntities(loc, 5.0, 3.5, 5.0)) {
            if (e instanceof LivingEntity le && !(le instanceof Player)
                    && !SpellManager.isProtectedVillager(le)
                    && !plugin.getCompanionManager().isCompanionEntity(le)) {
                Vector kb = le.getLocation().toVector().subtract(loc.toVector());
                if (kb.lengthSquared() < 0.01) kb = new Vector(1, 0, 0);
                le.setVelocity(kb.setY(0).normalize().multiply(1.15).setY(0.35));
            }
        }

        player.playSound(loc, Sound.ITEM_TOTEM_USE, 0.9f, 1.15f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc.clone().add(0, 1.2, 0), 40, 0.7, 0.7, 0.7, 0.15);
        player.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, 1.0, 0), 24, 0.8, 0.6, 0.8, 0.08);
        plugin.getMessages().send(player, "chronicle-aegis-triggered");
    }

    private Entity resolveBossEntity(Entity damager) {
        if (damager == null) return null;
        if (plugin.getBossVisualManager().getBossId(damager) != null) return damager;
        if (damager instanceof Projectile proj && proj.getShooter() instanceof Entity shooter) {
            if (plugin.getBossVisualManager().getBossId(shooter) != null) return shooter;
        }
        return null;
    }

    private boolean isMeleeWeapon(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        String id = plugin.getOraxenHook().getItemId(item);
        if (id != null && (id.startsWith("et_blade_") || id.startsWith("et_spear_")
                || id.startsWith("et_greatsword_") || id.startsWith("et_staff_")
                || id.startsWith("et_scythe_") || id.startsWith("et_trident_")
                || id.startsWith("et_hammer_") || id.startsWith("et_dagger_")
                || id.startsWith("et_gauntlet_"))) {
            return true;
        }
        String mat = item.getType().name();
        return mat.endsWith("_SWORD") || mat.endsWith("_AXE")
                || item.getType() == Material.TRIDENT || item.getType() == Material.MACE;
    }

    public void cleanup(UUID uuid) {
        comboStep.remove(uuid);
        lastComboTime.remove(uuid);
        lastShieldRaise.remove(uuid);
        shadowAmbushUntil.remove(uuid);
        lastBossHitMs.remove(uuid);
        chronicleAegisCooldown.remove(uuid);
        chapterWarnCooldown.remove(uuid);
        inComboSweep.remove(uuid);
        awaitingRespawn.remove(uuid);
    }
}
