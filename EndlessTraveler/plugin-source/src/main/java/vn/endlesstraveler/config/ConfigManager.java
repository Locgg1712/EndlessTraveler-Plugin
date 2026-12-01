package vn.endlesstraveler.config;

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
    }

    private YamlConfiguration loadYaml(String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        try (InputStream defStream = plugin.getResource(fileName)) {
            if (defStream != null) {
                YamlConfiguration defCfg = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defStream, StandardCharsets.UTF_8));
                cfg.setDefaults(defCfg);
            }
        } catch (IOException ignored) {
        }
        return cfg;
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
}
