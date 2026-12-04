package vn.endlesstraveler.manager;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Enchantable;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.gui.MenuHolder;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.util.InventoryUtil;

import java.util.*;

public class CrownManager implements Listener {
    public static final int CROWN_LORE_VERSION = 2;

    public record CrownSpec(
            String itemId,
            double armor,
            double maxHealth,
            double attackDamage,
            double moveSpeedPct,
            double knockbackResist,
            double maxMana,
            double manaRegen,
            double spellPowerBonus,
            double cooldownReduction,
            double xpBonus,
            String passiveSummary
    ) {}

    private final EndlessTravelerPlugin plugin;
    private final Map<String, CrownSpec> specs = new LinkedHashMap<>();
    private final Map<UUID, String> lastEquippedCrown = new HashMap<>();
    private final NamespacedKey armorKey;
    private final NamespacedKey hpKey;
    private final NamespacedKey dmgKey;
    private final NamespacedKey spdKey;
    private final NamespacedKey kbKey;
    private final NamespacedKey crownLoreVerKey;
    private BukkitTask passiveTask;
    private int tickCounter = 0;

    public CrownManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.armorKey = new NamespacedKey(plugin, "et_crown_armor");
        this.hpKey = new NamespacedKey(plugin, "et_crown_hp");
        this.dmgKey = new NamespacedKey(plugin, "et_crown_dmg");
        this.spdKey = new NamespacedKey(plugin, "et_crown_spd");
        this.kbKey = new NamespacedKey(plugin, "et_crown_kb");
        this.crownLoreVerKey = new NamespacedKey(plugin, "et_crown_lore_ver");
        registerDefaultSpecs(this.specs);
        startTask();
    }

    public static void registerDefaultSpecs(Map<String, CrownSpec> target) {
        target.put("et_crown_twilight", new CrownSpec("et_crown_twilight", 2, 2, 0, 0, 0, 15, 0, 0, 0, 0, "Nhìn Đêm trong bóng tối"));
        target.put("et_crown_honey", new CrownSpec("et_crown_honey", 2, 2, 0, 0, 0, 0, 1.0, 0, 0, 0, "Tốc Độ I khi HP ≥ 80%"));
        target.put("et_crown_slime", new CrownSpec("et_crown_slime", 2, 2, 0, 0, 0.15, 0, 0, 0, 0, 0, "Bật Nhảy I & -40% sát thương rơi"));
        target.put("et_crown_lich", new CrownSpec("et_crown_lich", 3, 0, 0, 0, 0, 35, 1.5, 0.08, 0, 0, "Hào quang Tử Linh"));
        target.put("et_crown_frost", new CrownSpec("et_crown_frost", 3, 3, 0, 0, 0, 25, 0, 0.06, 0, 0, "Miễn nhiễm Chậm & hào quang băng"));
        target.put("et_mask_echo", new CrownSpec("et_mask_echo", 4, 4, 1.5, 0, 0, 0, 0, 0, 0, 0, "Nhìn Đêm & miễn Mù/Bóng Tối"));
        target.put("et_halo_valkyrie", new CrownSpec("et_halo_valkyrie", 4, 4, 0, 0.10, 0, 25, 0, 0, 0, 0, "Giữ Shift trên không để Rơi Chậm"));
        target.put("et_crown_starlight", new CrownSpec("et_crown_starlight", 4, 0, 0, 0, 0, 45, 2.0, 0.10, 0, 0.10, "Hào quang Ánh Sao & +10% EXP"));
        target.put("et_crown_overlord", new CrownSpec("et_crown_overlord", 6, 6, 2.0, 0, 0, 50, 0, 0.12, 0, 0, "Kháng Lửa & hào quang Hư Vô"));
        target.put("et_hat_demon_horns", new CrownSpec("et_hat_demon_horns", 4, 2, 2.5, 0, 0, 0, 0, 0, 0, 0, "Kháng Lửa vĩnh viễn & hào quang lửa"));
        target.put("et_hat_witch", new CrownSpec("et_hat_witch", 2, 0, 0, 0, 0, 35, 2.0, 0.10, 0.15, 0, "Miễn nhiễm Độc & hào quang phép"));
        target.put("et_hat_chef", new CrownSpec("et_hat_chef", 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, "Hồi nhẹ độ no & ×1.5 thời gian buff /et cook"));
    }

    public boolean isCrown(String itemId) {
        return itemId != null && specs.containsKey(itemId.toLowerCase(Locale.ROOT));
    }

    public CrownSpec getSpec(String itemId) {
        return itemId == null ? null : specs.get(itemId.toLowerCase(Locale.ROOT));
    }

    public Collection<CrownSpec> getAllSpecs() {
        return Collections.unmodifiableCollection(specs.values());
    }

    public void applyCrownLore(ItemStack stack, String itemId) {
        if (stack == null || stack.getType() == Material.AIR || plugin.getMessages() == null) return;
        String resolvedId = itemId != null ? itemId : plugin.getOraxenHook().getItemId(stack);
        CrownSpec spec = getSpec(resolvedId);
        if (spec == null) return;

        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;

        if (!meta.hasDisplayName()) {
            meta.displayName(plugin.getMessages().parse("<gold><bold>"
                    + plugin.getOraxenHook().friendlyName(spec.itemId()) + "</bold></gold>"));
        }

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gray>Trang Bị Đầu 3D • <yellow>Đội lên đầu để kích hoạt</yellow></gray>"));
        lore.add(plugin.getMessages().parse(""));
        lore.add(plugin.getMessages().parse("<gold>✦ Chỉ Số Khi Đội:</gold>"));
        if (spec.armor() > 0) {
            lore.add(plugin.getMessages().parse("<aqua>• +<white>" + fmtStat(spec.armor()) + "</white> Giáp</aqua>"));
        }
        if (spec.maxHealth() > 0) {
            lore.add(plugin.getMessages().parse("<red>• +<white>" + fmtStat(spec.maxHealth())
                    + "</white> Máu Tối Đa (<white>" + fmtStat(spec.maxHealth() / 2.0) + " ❤</white>)</red>"));
        }
        if (spec.attackDamage() > 0) {
            lore.add(plugin.getMessages().parse("<gold>• +<white>" + fmtStat(spec.attackDamage()) + "</white> Sát Thương</gold>"));
        }
        if (spec.moveSpeedPct() > 0) {
            lore.add(plugin.getMessages().parse("<green>• +<white>" + Math.round(spec.moveSpeedPct() * 100.0) + "%</white> Tốc Độ Di Chuyển</green>"));
        }
        if (spec.knockbackResist() > 0) {
            lore.add(plugin.getMessages().parse("<yellow>• +<white>" + Math.round(spec.knockbackResist() * 100.0) + "%</white> Kháng Đẩy Lùi</yellow>"));
        }
        if (spec.maxMana() > 0) {
            lore.add(plugin.getMessages().parse("<blue>• +<white>" + fmtStat(spec.maxMana()) + "</white> Mana Tối Đa</blue>"));
        }
        if (spec.manaRegen() > 0) {
            lore.add(plugin.getMessages().parse("<aqua>• +<white>" + fmtStat(spec.manaRegen()) + "/s</white> Hồi Mana</aqua>"));
        }
        if (spec.spellPowerBonus() > 0) {
            lore.add(plugin.getMessages().parse("<light_purple>• +<white>" + Math.round(spec.spellPowerBonus() * 100.0) + "%</white> Sát Thương Phép</light_purple>"));
        }
        if (spec.cooldownReduction() > 0) {
            lore.add(plugin.getMessages().parse("<aqua>• -<white>" + Math.round(spec.cooldownReduction() * 100.0) + "%</white> Thời Gian Hồi Chiêu</aqua>"));
        }
        if (spec.xpBonus() > 0) {
            lore.add(plugin.getMessages().parse("<green>• +<white>" + Math.round(spec.xpBonus() * 100.0) + "%</white> EXP Nhận Được</green>"));
        }
        lore.add(plugin.getMessages().parse(""));
        lore.add(plugin.getMessages().parse("<yellow>✦ Hiệu Ứng Bị Động: <white>" + spec.passiveSummary() + "</white></yellow>"));
        lore.add(plugin.getMessages().parse("<dark_gray>Chuột phải khi cầm hoặc kéo vào ô Mũ để đội · Có thể phù phép Mũ</dark_gray>"));

        meta.lore(lore);
        meta.getPersistentDataContainer().set(crownLoreVerKey, PersistentDataType.INTEGER, CROWN_LORE_VERSION);
        stack.setItemMeta(meta);
        applyEnchantableComponent(stack);
    }

    private static void applyEnchantableComponent(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return;
        try {
            if (!stack.hasData(DataComponentTypes.ENCHANTABLE)) {
                stack.setData(DataComponentTypes.ENCHANTABLE, Enchantable.enchantable(15));
            }
        } catch (Throwable ignored) {
        }
    }

    public boolean ensureCrownUpToDate(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) return false;
        String id = plugin.getOraxenHook().getCustomItemId(stack);
        if (!isCrown(id)) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return false;
        int cur = meta.getPersistentDataContainer().getOrDefault(crownLoreVerKey, PersistentDataType.INTEGER, 0);
        boolean needsEnchantable = false;
        try {
            needsEnchantable = !stack.hasData(DataComponentTypes.ENCHANTABLE);
        } catch (Throwable ignored) {
        }
        if (cur == CROWN_LORE_VERSION && !needsEnchantable) {
            return false;
        }
        applyCrownLore(stack, id);
        return true;
    }

    public void refreshInventoryCrownLore(Player player) {
        if (player == null || !player.isOnline()) return;
        refreshContainerCrowns(player.getInventory());
    }

    private void refreshContainerCrowns(Inventory inv) {
        if (inv == null) return;
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (ensureCrownUpToDate(item)) {
                inv.setItem(i, item);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCrownHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        int slot = event.getNewSlot();
        ItemStack item = player.getInventory().getItem(slot);
        if (ensureCrownUpToDate(item)) {
            player.getInventory().setItem(slot, item);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCrownPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        ItemStack item = event.getItem().getItemStack();
        if (ensureCrownUpToDate(item)) {
            event.getItem().setItemStack(item);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCrownInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Inventory top = event.getInventory();
        if (top.getHolder() instanceof MenuHolder) return;
        refreshContainerCrowns(top);
    }

    private static String fmtStat(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    public CrownSpec getEquippedSpec(Player player) {
        if (player == null) return null;
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null || helmet.getType() == Material.AIR) return null;
        return getSpec(plugin.getOraxenHook().getItemId(helmet));
    }

    public boolean equipFromHand(Player player, ItemStack handItem) {
        if (player == null || handItem == null || handItem.getType() == Material.AIR) return false;
        String itemId = plugin.getOraxenHook().getItemId(handItem);
        CrownSpec spec = getSpec(itemId);
        if (spec == null) return false;

        ItemStack previous = player.getInventory().getHelmet();
        ItemStack crownOne = handItem.clone();
        crownOne.setAmount(1);
        applyCrownLore(crownOne, spec.itemId());
        player.getInventory().setHelmet(crownOne);

        if (handItem.getAmount() <= 1 && previous != null && previous.getType() != Material.AIR) {
            player.getInventory().setItemInMainHand(previous);
        } else {
            handItem.setAmount(handItem.getAmount() - 1);
            if (handItem.getAmount() <= 0) {
                player.getInventory().setItemInMainHand(null);
            }
            if (previous != null && previous.getType() != Material.AIR) {
                InventoryUtil.giveOrDrop(plugin, player, previous);
            }
        }

        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 0.9f, 1.15f);
        plugin.getMessages().send(player, "crown-equipped", Map.of(
                "item", plugin.getOraxenHook().friendlyName(spec.itemId())
        ));
        refreshPlayerStats(player);
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (event.getSlotType() == InventoryType.SlotType.ARMOR && event.getSlot() == 39) {
            ItemStack cursor = event.getCursor();
            String cursorId = plugin.getOraxenHook().getItemId(cursor);
            if (cursor != null && cursor.getType() != Material.AIR && isCrown(cursorId)) {
                event.setCancelled(true);
                ItemStack previous = player.getInventory().getHelmet();
                ItemStack crownOne = cursor.clone();
                crownOne.setAmount(1);
                applyCrownLore(crownOne, cursorId);
                player.getInventory().setHelmet(crownOne);

                if (cursor.getAmount() <= 1) {
                    player.setItemOnCursor(previous != null && previous.getType() != Material.AIR ? previous : null);
                } else {
                    cursor.setAmount(cursor.getAmount() - 1);
                    player.setItemOnCursor(cursor);
                    if (previous != null && previous.getType() != Material.AIR) {
                        InventoryUtil.giveOrDrop(plugin, player, previous);
                    }
                }

                player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 0.9f, 1.15f);
                plugin.getMessages().send(player, "crown-equipped", Map.of(
                        "item", plugin.getOraxenHook().friendlyName(cursorId)
                ));
                Bukkit.getScheduler().runTask(plugin, () -> refreshPlayerStats(player));
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> refreshPlayerStats(player));
            return;
        }

        if (event.isShiftClick()
                && event.getClickedInventory() != null
                && event.getClickedInventory().equals(player.getInventory())
                && event.getView().getTopInventory().getType() == InventoryType.CRAFTING) {
            ItemStack clicked = event.getCurrentItem();
            String clickedId = plugin.getOraxenHook().getItemId(clicked);
            if (clicked != null && clicked.getType() != Material.AIR && isCrown(clickedId)) {
                ItemStack helmet = player.getInventory().getHelmet();
                if (helmet == null || helmet.getType() == Material.AIR) {
                    event.setCancelled(true);
                    ItemStack crownOne = clicked.clone();
                    crownOne.setAmount(1);
                    applyCrownLore(crownOne, clickedId);
                    player.getInventory().setHelmet(crownOne);

                    clicked.setAmount(clicked.getAmount() - 1);
                    if (clicked.getAmount() <= 0) {
                        event.getClickedInventory().setItem(event.getSlot(), null);
                    }

                    player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 0.9f, 1.15f);
                    plugin.getMessages().send(player, "crown-equipped", Map.of(
                            "item", plugin.getOraxenHook().friendlyName(clickedId)
                    ));
                    Bukkit.getScheduler().runTask(plugin, () -> refreshPlayerStats(player));
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCrownDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        CrownSpec spec = getEquippedSpec(player);
        if (spec == null) return;

        if (event.getCause() == EntityDamageEvent.DamageCause.FALL && spec.itemId().equals("et_crown_slime")) {
            event.setDamage(event.getDamage() * 0.60);
        } else if (event.getCause() == EntityDamageEvent.DamageCause.POISON && spec.itemId().equals("et_hat_witch")) {
            event.setCancelled(true);
        }
    }

    public void refreshPlayerStats(Player player) {
        if (player == null || !player.isOnline()) return;
        applyCrownStats(player);
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getAccessoryManager().applyStats(player, profile);
    }

    public void applyCrownStats(Player player) {
        if (player == null || !player.isOnline()) return;
        CrownSpec spec = getEquippedSpec(player);
        lastEquippedCrown.put(player.getUniqueId(), spec != null ? spec.itemId() : "");

        applyAttr(player.getAttribute(Attribute.ARMOR), armorKey, spec != null ? spec.armor() : 0.0, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.MAX_HEALTH), hpKey, spec != null ? spec.maxHealth() : 0.0, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.ATTACK_DAMAGE), dmgKey, spec != null ? spec.attackDamage() : 0.0, AttributeModifier.Operation.ADD_NUMBER);
        applyAttr(player.getAttribute(Attribute.MOVEMENT_SPEED), spdKey, spec != null ? spec.moveSpeedPct() : 0.0, AttributeModifier.Operation.ADD_SCALAR);
        applyAttr(player.getAttribute(Attribute.KNOCKBACK_RESISTANCE), kbKey, spec != null ? spec.knockbackResist() : 0.0, AttributeModifier.Operation.ADD_NUMBER);

        AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null && plugin.getCombatManager().isSafeToHeal(player) && player.getHealth() > maxHpAttr.getValue()) {
            player.setHealth(Math.max(1.0, maxHpAttr.getValue()));
        }
    }

    private void applyAttr(AttributeInstance attr, NamespacedKey key, double amount, AttributeModifier.Operation op) {
        if (attr == null) return;
        attr.removeModifier(key);
        if (Math.abs(amount) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(key, amount, op));
        }
    }

    public double getBonusMaxMana(Player player) {
        CrownSpec spec = getEquippedSpec(player);
        return spec != null ? spec.maxMana() : 0.0;
    }

    public double getBonusManaRegen(Player player) {
        CrownSpec spec = getEquippedSpec(player);
        return spec != null ? spec.manaRegen() : 0.0;
    }

    public double getBonusSpellPower(Player player) {
        CrownSpec spec = getEquippedSpec(player);
        return spec != null ? spec.spellPowerBonus() : 0.0;
    }

    public double getCooldownReduction(Player player) {
        CrownSpec spec = getEquippedSpec(player);
        return spec != null ? spec.cooldownReduction() : 0.0;
    }

    public double getXpMultiplier(Player player) {
        CrownSpec spec = getEquippedSpec(player);
        return spec != null ? 1.0 + spec.xpBonus() : 1.0;
    }

    public boolean hasChefHat(Player player) {
        CrownSpec spec = getEquippedSpec(player);
        return spec != null && spec.itemId().equals("et_hat_chef");
    }

    private void startTask() {
        this.passiveTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            tickCounter++;
            boolean emitParticles = (tickCounter % 2 == 0);
            boolean chefFeedTick = (tickCounter % 8 == 0);
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!plugin.getCombatManager().isSafeToHeal(player)) continue;
                CrownSpec spec = getEquippedSpec(player);
                String curId = spec != null ? spec.itemId() : "";
                String prevId = lastEquippedCrown.getOrDefault(player.getUniqueId(), "");
                if (!curId.equals(prevId)) {
                    refreshPlayerStats(player);
                }
                if (spec == null) continue;

                applyPassiveAndParticles(player, spec.itemId(), emitParticles, chefFeedTick);
            }
        }, 20L, 20L);
    }

    private void applyPassiveAndParticles(Player player, String crownId, boolean emitParticles, boolean chefFeedTick) {
        Location head = player.getEyeLocation().add(0, 0.45, 0);
        switch (crownId) {
            case "et_crown_twilight" -> {
                if (player.getLocation().getBlock().getLightLevel() <= 7) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 260, 0, true, false, false));
                }
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, head, 1, 0.25, 0.1, 0.25, 0);
                }
            }
            case "et_crown_honey" -> {
                AttributeInstance maxHp = player.getAttribute(Attribute.MAX_HEALTH);
                double limit = maxHp != null ? maxHp.getValue() * 0.80 : 16.0;
                if (player.getHealth() >= limit) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 0, true, false, false));
                }
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.FALLING_HONEY, head, 2, 0.25, 0.1, 0.25, 0);
                }
            }
            case "et_crown_slime" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 45, 0, true, false, false));
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, head, 1, 0.25, 0.1, 0.25, 0);
                }
            }
            case "et_crown_lich" -> {
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.WITCH, head, 2, 0.28, 0.1, 0.28, 0.01);
                }
            }
            case "et_crown_frost" -> {
                if (player.hasPotionEffect(PotionEffectType.SLOWNESS)) {
                    player.removePotionEffect(PotionEffectType.SLOWNESS);
                }
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.SNOWFLAKE, head, 2, 0.28, 0.12, 0.28, 0.01);
                }
            }
            case "et_mask_echo" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 260, 0, true, false, false));
                if (player.hasPotionEffect(PotionEffectType.BLINDNESS)) player.removePotionEffect(PotionEffectType.BLINDNESS);
                if (player.hasPotionEffect(PotionEffectType.DARKNESS)) player.removePotionEffect(PotionEffectType.DARKNESS);
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, head, 1, 0.25, 0.1, 0.25, 0.01);
                }
            }
            case "et_halo_valkyrie" -> {
                if (!player.isOnGround() && player.isSneaking() && player.getVelocity().getY() < -0.10) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 30, 0, true, false, false));
                }
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.END_ROD, head, 2, 0.30, 0.1, 0.30, 0.01);
                }
            }
            case "et_crown_starlight" -> {
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.END_ROD, head, 2, 0.30, 0.12, 0.30, 0.01);
                    player.getWorld().spawnParticle(Particle.ENCHANT, head, 2, 0.30, 0.12, 0.30, 0.04);
                }
            }
            case "et_crown_overlord" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false, false));
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.DRAGON_BREATH, head, 2, 0.30, 0.12, 0.30, 0.01);
                }
            }
            case "et_hat_demon_horns" -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false, false));
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.FLAME, head, 2, 0.28, 0.1, 0.28, 0.01);
                }
            }
            case "et_hat_witch" -> {
                if (player.hasPotionEffect(PotionEffectType.POISON)) {
                    player.removePotionEffect(PotionEffectType.POISON);
                }
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.WITCH, head, 2, 0.28, 0.1, 0.28, 0.02);
                }
            }
            case "et_hat_chef" -> {
                if (chefFeedTick && player.getFoodLevel() < 20) {
                    player.setFoodLevel(Math.min(20, player.getFoodLevel() + 1));
                    player.setSaturation(Math.min(player.getFoodLevel(), player.getSaturation() + 0.5f));
                }
                if (emitParticles) {
                    player.getWorld().spawnParticle(Particle.CLOUD, head, 1, 0.2, 0.08, 0.2, 0.005);
                }
            }
            default -> {}
        }
    }

    public void cleanup(UUID uuid) {
        lastEquippedCrown.remove(uuid);
    }

    public void shutdown() {
        if (passiveTask != null) {
            passiveTask.cancel();
            passiveTask = null;
        }
        lastEquippedCrown.clear();
    }
}
