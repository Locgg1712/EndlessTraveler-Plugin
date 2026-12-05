package vn.endlesstraveler;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import vn.endlesstraveler.command.EndlessTravelerCommand;
import vn.endlesstraveler.config.ConfigManager;
import vn.endlesstraveler.config.MessageManager;
import vn.endlesstraveler.gui.GuiListener;
import vn.endlesstraveler.hook.MythicMobsHook;
import vn.endlesstraveler.hook.OraxenHook;
import vn.endlesstraveler.hook.PapiExpansion;
import vn.endlesstraveler.hook.VaultHook;
import vn.endlesstraveler.listener.CustomEnchantListener;
import vn.endlesstraveler.listener.CustomItemProtectionListener;
import vn.endlesstraveler.listener.MythicMobsListener;
import vn.endlesstraveler.listener.PlayerActivityListener;
import vn.endlesstraveler.manager.*;
import vn.endlesstraveler.storage.DatabaseManager;

public class EndlessTravelerPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private MessageManager messageManager;
    private DatabaseManager databaseManager;
    private VaultHook vaultHook;
    private OraxenHook oraxenHook;
    private MythicMobsHook mythicMobsHook;
    private QuestManager questManager;
    private AchievementManager achievementManager;
    private BossVisualManager bossVisualManager;
    private AccessoryManager accessoryManager;
    private DatapackRelicManager datapackRelicManager;
    private ForgeManager forgeManager;
    private CompanionManager companionManager;
    private SpellManager spellManager;
    private CombatManager combatManager;
    private FishingManager fishingManager;
    private FishTrophyManager fishTrophyManager;
    private CookingManager cookingManager;
    private CookingStationManager cookingStationManager;
    private FeastDisplayManager feastDisplayManager;
    private FarmingManager farmingManager;
    private RanchingManager ranchingManager;
    private SurvivalManager survivalManager;
    private RegionTitleManager regionTitleManager;
    private WorldBossManager worldBossManager;
    private DungeonBossManager dungeonBossManager;
    private BackpackManager backpackManager;
    private WaystoneManager waystoneManager;
    private ElementManager elementManager;
    private OriginManager originManager;
    private RecipeManager recipeManager;
    private ShopManager shopManager;
    private CrownManager crownManager;
    private EndDragonFixManager endDragonFixManager;
    private RetiredItemRecallManager retiredItemRecallManager;
    private MarketManager marketManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.messageManager = new MessageManager(configManager);
        this.databaseManager = new DatabaseManager(this);

        this.vaultHook = new VaultHook(this);
        this.oraxenHook = new OraxenHook(this);
        this.mythicMobsHook = new MythicMobsHook(this);

        this.questManager = new QuestManager(this);
        this.achievementManager = new AchievementManager(this);
        this.bossVisualManager = new BossVisualManager(this);
        this.accessoryManager = new AccessoryManager(this);
        this.datapackRelicManager = new DatapackRelicManager(this);
        this.forgeManager = new ForgeManager(this);
        this.companionManager = new CompanionManager(this);
        this.spellManager = new SpellManager(this);
        this.combatManager = new CombatManager(this);
        this.fishingManager = new FishingManager(this);
        this.fishTrophyManager = new FishTrophyManager(this);
        this.cookingManager = new CookingManager(this);
        this.cookingStationManager = new CookingStationManager(this);
        this.feastDisplayManager = new FeastDisplayManager(this);
        this.farmingManager = new FarmingManager(this);
        this.ranchingManager = new RanchingManager(this);
        this.survivalManager = new SurvivalManager(this);
        this.regionTitleManager = new RegionTitleManager(this);
        this.worldBossManager = new WorldBossManager(this);
        this.dungeonBossManager = new DungeonBossManager(this);
        this.backpackManager = new BackpackManager(this);
        this.waystoneManager = new WaystoneManager(this);
        this.elementManager = new ElementManager(this);
        this.originManager = new OriginManager(this);
        this.recipeManager = new RecipeManager(this);
        this.recipeManager.registerAll();
        if (this.recipeManager.getRegisteredKeys().isEmpty()) {
            Bukkit.getScheduler().runTaskLater(this, () -> this.recipeManager.registerAll(), 40L);
        }
        this.shopManager = new ShopManager(this);
        this.marketManager = new MarketManager(this);
        this.crownManager = new CrownManager(this);
        this.endDragonFixManager = new EndDragonFixManager(this);
        this.retiredItemRecallManager = new RetiredItemRecallManager(this);

        var pm = getServer().getPluginManager();
        pm.registerEvents(new GuiListener(), this);
        pm.registerEvents(combatManager, this);
        pm.registerEvents(companionManager, this);
        pm.registerEvents(backpackManager, this);
        pm.registerEvents(datapackRelicManager, this);
        pm.registerEvents(waystoneManager, this);
        pm.registerEvents(elementManager, this);
        pm.registerEvents(originManager, this);
        pm.registerEvents(recipeManager, this);
        pm.registerEvents(crownManager, this);
        pm.registerEvents(cookingStationManager, this);
        pm.registerEvents(fishTrophyManager, this);
        pm.registerEvents(feastDisplayManager, this);
        pm.registerEvents(farmingManager, this);
        pm.registerEvents(ranchingManager, this);
        pm.registerEvents(new CustomItemProtectionListener(this), this);
        pm.registerEvents(new CustomEnchantListener(this), this);
        pm.registerEvents(endDragonFixManager, this);
        pm.registerEvents(retiredItemRecallManager, this);
        pm.registerEvents(new PlayerActivityListener(this), this);
        if (mythicMobsHook.isAvailable()) {
            pm.registerEvents(new MythicMobsListener(this), this);
        }

        if (pm.isPluginEnabled("PlaceholderAPI")) {
            new PapiExpansion(this).register();
            getLogger().info("Đã đăng ký PlaceholderAPI (%et_*%).");
        }

        EndlessTravelerCommand cmdHandler = new EndlessTravelerCommand(this);
        PluginCommand cmd = getCommand("endlesstraveler");
        if (cmd != null) {
            cmd.setExecutor(cmdHandler);
            cmd.setTabCompleter(cmdHandler);
        }

        long autosaveTicks = configManager.getConfig().getLong("storage.autosave-interval-seconds", 120L) * 20L;
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> databaseManager.saveAllDirty(), autosaveTicks, autosaveTicks);

        getLogger().info("EndlessTraveler v" + getPluginMeta().getVersion() + " đã khởi chạy thành công trên Paper 26.3!");
    }

    @Override
    public void onDisable() {
        if (companionManager != null) companionManager.shutdown();
        if (accessoryManager != null) accessoryManager.shutdown();
        if (datapackRelicManager != null) datapackRelicManager.shutdown();
        if (crownManager != null) crownManager.shutdown();
        if (regionTitleManager != null) regionTitleManager.shutdown();
        if (worldBossManager != null) worldBossManager.shutdown();
        if (dungeonBossManager != null) dungeonBossManager.shutdown();
        if (originManager != null) originManager.shutdown();
        if (endDragonFixManager != null) endDragonFixManager.shutdown();
        if (fishingManager != null) fishingManager.shutdown();
        if (fishTrophyManager != null) fishTrophyManager.shutdown();
        if (feastDisplayManager != null) feastDisplayManager.shutdown();
        if (farmingManager != null) farmingManager.shutdown();
        if (ranchingManager != null) ranchingManager.shutdown();
        if (cookingStationManager != null) cookingStationManager.shutdown();
        if (recipeManager != null) recipeManager.clearRegistered();
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("EndlessTraveler đã lưu dữ liệu và tắt an toàn.");
    }

    public void reloadAllSystems() {
        configManager.reloadAll();
        questManager.reload();
        achievementManager.reload();
        bossVisualManager.reload();
        if (fishingManager != null) fishingManager.reload();
        if (fishTrophyManager != null) fishTrophyManager.reload();
        if (cookingManager != null) cookingManager.reload();
        if (farmingManager != null) {
            farmingManager.reload();
            farmingManager.restartTask();
        }
        if (ranchingManager != null) {
            ranchingManager.reload();
            ranchingManager.restartTask();
        }
        shopManager.reload();
        spellManager.restartTask();
        worldBossManager.restartTimer();
        dungeonBossManager.restartTask();
        if (endDragonFixManager != null) endDragonFixManager.restartTask();
        recipeManager.registerAll();
        vaultHook.setup();
    }

    public ConfigManager getConfigManager() { return configManager; }
    public MessageManager getMessages() { return messageManager; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public VaultHook getVaultHook() { return vaultHook; }
    public OraxenHook getOraxenHook() { return oraxenHook; }
    public MythicMobsHook getMythicMobsHook() { return mythicMobsHook; }
    public QuestManager getQuestManager() { return questManager; }
    public AchievementManager getAchievementManager() { return achievementManager; }
    public BossVisualManager getBossVisualManager() { return bossVisualManager; }
    public AccessoryManager getAccessoryManager() { return accessoryManager; }
    public DatapackRelicManager getDatapackRelicManager() { return datapackRelicManager; }
    public ForgeManager getForgeManager() { return forgeManager; }
    public CompanionManager getCompanionManager() { return companionManager; }
    public SpellManager getSpellManager() { return spellManager; }
    public CombatManager getCombatManager() { return combatManager; }
    public FishingManager getFishingManager() { return fishingManager; }
    public FishTrophyManager getFishTrophyManager() { return fishTrophyManager; }
    public CookingManager getCookingManager() { return cookingManager; }
    public CookingStationManager getCookingStationManager() { return cookingStationManager; }
    public FeastDisplayManager getFeastDisplayManager() { return feastDisplayManager; }
    public FarmingManager getFarmingManager() { return farmingManager; }
    public RanchingManager getRanchingManager() { return ranchingManager; }
    public SurvivalManager getSurvivalManager() { return survivalManager; }
    public RegionTitleManager getRegionTitleManager() { return regionTitleManager; }
    public WorldBossManager getWorldBossManager() { return worldBossManager; }
    public DungeonBossManager getDungeonBossManager() { return dungeonBossManager; }
    public BackpackManager getBackpackManager() { return backpackManager; }
    public WaystoneManager getWaystoneManager() { return waystoneManager; }
    public ElementManager getElementManager() { return elementManager; }
    public OriginManager getOriginManager() { return originManager; }
    public RecipeManager getRecipeManager() { return recipeManager; }
    public MarketManager getMarketManager() { return marketManager; }
    public ShopManager getShopManager() { return shopManager; }
    public CrownManager getCrownManager() { return crownManager; }
    public EndDragonFixManager getEndDragonFixManager() { return endDragonFixManager; }
    public RetiredItemRecallManager getRetiredItemRecallManager() { return retiredItemRecallManager; }
}
