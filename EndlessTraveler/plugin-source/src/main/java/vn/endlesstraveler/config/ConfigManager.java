package vn.endlesstraveler.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import vn.endlesstraveler.EndlessTravelerPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ConfigManager {
    private final EndlessTravelerPlugin plugin;
    private YamlConfiguration config;
    private YamlConfiguration messages;
    private YamlConfiguration quests;
    private YamlConfiguration shop;
    private YamlConfiguration realms;
    private YamlConfiguration bosses;
    private YamlConfiguration fishingRarities;
    private YamlConfiguration fishingFish;
    private YamlConfiguration fishingRods;
    private YamlConfiguration fishingBaits;
    private YamlConfiguration fishingTrophy;
    private YamlConfiguration cookingIngredients;
    private YamlConfiguration cookingRecipes;
    private YamlConfiguration cookingHiddenRecipes;
    private YamlConfiguration cookingQuality;
    private YamlConfiguration cookingBuffs;
    private YamlConfiguration farmingCrops;
    private YamlConfiguration farmingMachines;
    private YamlConfiguration ranchingConfig;

    public ConfigManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        reloadAll();
    }

    public void reloadAll() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = loadYaml("config.yml");
        this.messages = loadYaml("messages.yml");
        this.quests = loadYaml("quests.yml");
        this.shop = loadYaml("shop.yml");
        this.realms = loadYaml("realms.yml");
        this.bosses = loadYaml("bosses.yml");
        reloadFishingConfigs();
        reloadCookingConfigs();
        reloadFarmingConfigs();
        reloadRanchingConfigs();
    }

    public void reloadFishingConfigs() {
        this.fishingRarities = loadYaml("fishing/rarities.yml");
        this.fishingFish = loadYaml("fishing/fish.yml");
        this.fishingRods = loadYaml("fishing/rods.yml");
        this.fishingBaits = loadYaml("fishing/baits.yml");
        this.fishingTrophy = loadYaml("fishing/trophy.yml");
    }

    public void reloadCookingConfigs() {
        this.cookingIngredients = loadYaml("cooking/ingredients.yml");
        this.cookingRecipes = loadYaml("cooking/recipes.yml");
        this.cookingHiddenRecipes = loadYaml("cooking/hidden_recipes.yml");
        this.cookingQuality = loadYaml("cooking/quality.yml");
        this.cookingBuffs = loadYaml("cooking/buffs.yml");
    }

    public void reloadFarmingConfigs() {
        this.farmingCrops = loadYaml("farming/crops.yml");
        this.farmingMachines = loadYaml("farming/machines.yml");
    }

    public void reloadRanchingConfigs() {
        this.ranchingConfig = loadYaml("ranching/ranching.yml");
    }

    private YamlConfiguration loadYaml(String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            plugin.saveResource(fileName, false);
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        try (InputStream defStream = plugin.getResource(fileName)) {
            if (defStream != null) {
                YamlConfiguration defCfg = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defStream, StandardCharsets.UTF_8));
                // Merge BEFORE calling setDefaults so contains()/isConfigurationSection() don't falsely hit defaults!
                boolean dirty = false;
                if ("messages.yml".equals(fileName)
                        || "cooking/recipes.yml".equals(fileName)
                        || "cooking/buffs.yml".equals(fileName)
                        || "cooking/hidden_recipes.yml".equals(fileName)
                        || "fishing/trophy.yml".equals(fileName)
                        || "farming/crops.yml".equals(fileName)
                        || "farming/machines.yml".equals(fileName)
                        || "ranching/ranching.yml".equals(fileName)) {
                    dirty = mergeMissingKeys(cfg, defCfg, "");
                } else if ("shop.yml".equals(fileName)) {
                    dirty = mergeShopDefaults(cfg, defCfg);
                }
                cfg.setDefaults(defCfg);
                if (dirty) {
                    try {
                        cfg.save(file);
                        plugin.getLogger().info("[Config] Da tu dong bo sung muc moi vao " + fileName);
                    } catch (IOException ex) {
                        plugin.getLogger().warning("Khong the luu " + fileName + ": " + ex.getMessage());
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return cfg;
    }

    public static boolean mergeMissingKeys(YamlConfiguration target, YamlConfiguration defaults, String prefix) {
        boolean changed = false;
        ConfigurationSection section = prefix.isEmpty() ? defaults : defaults.getConfigurationSection(prefix);
        if (section == null) return false;
        for (String key : section.getKeys(false)) {
            String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
            if (defaults.isConfigurationSection(fullKey)) {
                if (mergeMissingKeys(target, defaults, fullKey)) {
                    changed = true;
                }
            } else if (!target.contains(fullKey)) {
                target.set(fullKey, defaults.get(fullKey));
                changed = true;
            }
        }
        return changed;
    }

    public static boolean mergeShopDefaults(YamlConfiguration target, YamlConfiguration defaults) {
        ConfigurationSection defShop = defaults.getConfigurationSection("shop");
        if (defShop == null) return false;
        ConfigurationSection targetShop = target.getConfigurationSection("shop");
        if (targetShop == null) {
            targetShop = target.createSection("shop");
        }
        boolean changed = false;
        for (String existingId : new java.util.ArrayList<>(targetShop.getKeys(false))) {
            String itemId = targetShop.getString(existingId + ".item-id", "");
            if ("util_elytra".equalsIgnoreCase(existingId)
                    || "mat_netherite_scrap".equalsIgnoreCase(existingId)
                    || "mat_netherite_ingot".equalsIgnoreCase(existingId)
                    || "ELYTRA".equalsIgnoreCase(itemId)
                    || "NETHERITE_SCRAP".equalsIgnoreCase(itemId)
                    || "NETHERITE_INGOT".equalsIgnoreCase(itemId)) {
                targetShop.set(existingId, null);
                changed = true;
            }
        }
        for (String id : defShop.getKeys(false)) {
            ConfigurationSection defEntry = defShop.getConfigurationSection(id);
            if (defEntry == null) continue;
            if (!targetShop.isConfigurationSection(id)) {
                targetShop.createSection(id, defEntry.getValues(true));
                changed = true;
                continue;
            }
            ConfigurationSection existing = targetShop.getConfigurationSection(id);
            if (existing != null) {
                for (String subKey : defEntry.getKeys(false)) {
                    if (!existing.contains(subKey)) {
                        existing.set(subKey, defEntry.get(subKey));
                        changed = true;
                    }
                }
                String curIcon = existing.getString("icon-material", "");
                String defIcon = defEntry.getString("icon-material", "");
                if ("PAPER".equalsIgnoreCase(curIcon) && !defIcon.isEmpty() && !"PAPER".equalsIgnoreCase(defIcon)) {
                    existing.set("icon-material", defIcon);
                    changed = true;
                }
            }
        }
        return changed;
    }

    public void saveRealms() {
        File file = new File(plugin.getDataFolder(), "realms.yml");
        try {
            realms.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Không thể lưu realms.yml: " + e.getMessage());
        }
    }

    public YamlConfiguration getConfig() { return config; }
    public YamlConfiguration getMessages() { return messages; }
    public YamlConfiguration getQuests() { return quests; }
    public YamlConfiguration getShop() { return shop; }
    public YamlConfiguration getRealms() { return realms; }
    public YamlConfiguration getBosses() { return bosses; }
    public YamlConfiguration getFishingRarities() { return fishingRarities; }
    public YamlConfiguration getFishingFish() { return fishingFish; }
    public YamlConfiguration getFishingRods() { return fishingRods; }
    public YamlConfiguration getFishingBaits() { return fishingBaits; }
    public YamlConfiguration getFishingTrophy() { return fishingTrophy; }
    public YamlConfiguration getCookingIngredients() { return cookingIngredients; }
    public YamlConfiguration getCookingRecipes() { return cookingRecipes; }
    public YamlConfiguration getCookingHiddenRecipes() { return cookingHiddenRecipes; }
    public YamlConfiguration getCookingQuality() { return cookingQuality; }
    public YamlConfiguration getCookingBuffs() { return cookingBuffs; }
    public YamlConfiguration getFarmingCrops() { return farmingCrops; }
    public YamlConfiguration getFarmingMachines() { return farmingMachines; }
    public YamlConfiguration getRanchingConfig() { return ranchingConfig; }
}
