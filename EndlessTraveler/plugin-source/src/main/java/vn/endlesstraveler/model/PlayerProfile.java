package vn.endlesstraveler.model;

import java.util.*;

public class PlayerProfile {
    private final UUID uuid;
    private String playerName;
    private final Set<String> unlockedChapters = new LinkedHashSet<>();
    private final Map<String, Integer> questProgress = new LinkedHashMap<>();
    private final Set<String> completedQuests = new LinkedHashSet<>();
    private final Set<String> claimedQuests = new LinkedHashSet<>();
    private final Map<String, Integer> bossesSlain = new LinkedHashMap<>();
    private final Set<String> unlockedTitles = new LinkedHashSet<>();
    private final Set<String> unlockedRealms = new LinkedHashSet<>();
    private final Map<String, String> equippedAccessories = new LinkedHashMap<>();
    private final Set<String> discoveredBiomes = new LinkedHashSet<>();
    private final Map<String, String> waystones = new LinkedHashMap<>();
    private final Set<String> ownedPets = new LinkedHashSet<>();
    private String activeTitle = "";
    private int coins;
    private double mana;
    private double maxMana;
    private boolean hudEnabled = true;
    private boolean regionTitlesEnabled = true;
    private int titleFontScale = 0;
    private String petType = "";
    private int petLevel = 1;
    private boolean petActive = false;
    private long petReviveAt = 0L;
    private String backpackData = "";
    private String relicPouchData = "";
    private int backpackRows = 1;
    private int waystoneSlots = 2;
    private String originType = "";
    private String elementType = "";
    private String secondaryElementType = "";
    private long foodManaBuffUntil = 0L;
    private double foodManaBonusRegen = 0.0;
    private boolean dirty = false;

    public PlayerProfile(UUID uuid, String playerName, int startingCoins, double maxMana, boolean hudEnabled) {
        this.uuid = uuid;
        this.playerName = playerName;
        this.coins = startingCoins;
        this.maxMana = maxMana;
        this.mana = maxMana;
        this.hudEnabled = hudEnabled;
    }

    public UUID getUuid() { return uuid; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public Set<String> getUnlockedChapters() { return unlockedChapters; }
    public Map<String, Integer> getQuestProgress() { return questProgress; }
    public Set<String> getCompletedQuests() { return completedQuests; }
    public Set<String> getClaimedQuests() { return claimedQuests; }
    public Map<String, Integer> getBossesSlain() { return bossesSlain; }
    public Set<String> getUnlockedTitles() { return unlockedTitles; }
    public Set<String> getUnlockedRealms() { return unlockedRealms; }
    public Map<String, String> getEquippedAccessories() { return equippedAccessories; }
    public Set<String> getDiscoveredBiomes() { return discoveredBiomes; }
    public Map<String, String> getWaystones() { return waystones; }
    public Set<String> getOwnedPets() { return ownedPets; }

    public String getBackpackData() { return backpackData; }
    public void setBackpackData(String backpackData) {
        this.backpackData = backpackData == null ? "" : backpackData;
        this.dirty = true;
    }

    public String getRelicPouchData() { return relicPouchData; }
    public void setRelicPouchData(String relicPouchData) {
        this.relicPouchData = relicPouchData == null ? "" : relicPouchData;
        this.dirty = true;
    }

    public String getOriginType() { return originType; }
    public void setOriginType(String originType) {
        this.originType = originType == null ? "" : originType;
        this.dirty = true;
    }

    public String getElementType() { return elementType; }
    public void setElementType(String elementType) {
        this.elementType = elementType == null ? "" : elementType;
        this.dirty = true;
    }

    public String getSecondaryElementType() { return secondaryElementType; }
    public void setSecondaryElementType(String secondaryElementType) {
        this.secondaryElementType = secondaryElementType == null ? "" : secondaryElementType;
        this.dirty = true;
    }

    public String getActiveTitle() { return activeTitle; }
    public void setActiveTitle(String activeTitle) {
        this.activeTitle = activeTitle == null ? "" : activeTitle;
        this.dirty = true;
    }

    public int getCoins() { return coins; }
    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
        this.dirty = true;
    }
    public void addCoins(int delta) {
        this.coins = Math.max(0, this.coins + delta);
        this.dirty = true;
    }

    public double getMana() { return mana; }
    public void setMana(double mana) {
        this.mana = Math.max(0.0, Math.min(maxMana, mana));
    }

    public double getMaxMana() { return maxMana; }
    public void setMaxMana(double maxMana) {
        this.maxMana = Math.max(10.0, maxMana);
        if (this.mana > this.maxMana) this.mana = this.maxMana;
        this.dirty = true;
    }

    public boolean isHudEnabled() { return hudEnabled; }
    public void setHudEnabled(boolean hudEnabled) {
        this.hudEnabled = hudEnabled;
        this.dirty = true;
    }

    public boolean isRegionTitlesEnabled() { return regionTitlesEnabled; }
    public void setRegionTitlesEnabled(boolean regionTitlesEnabled) {
        this.regionTitlesEnabled = regionTitlesEnabled;
        this.dirty = true;
    }

    public String getPetType() { return petType; }
    public void setPetType(String petType) {
        this.petType = petType == null ? "" : petType;
        this.dirty = true;
    }

    public int getPetLevel() { return petLevel; }
    public void setPetLevel(int petLevel) {
        this.petLevel = Math.max(1, Math.min(5, petLevel));
        this.dirty = true;
    }

    public boolean isPetActive() { return petActive; }
    public void setPetActive(boolean petActive) {
        this.petActive = petActive;
        this.dirty = true;
    }

    public long getPetReviveAt() { return petReviveAt; }
    public void setPetReviveAt(long petReviveAt) {
        this.petReviveAt = Math.max(0L, petReviveAt);
        this.dirty = true;
    }

    public int getBackpackRows() { return backpackRows; }
    public void setBackpackRows(int backpackRows) {
        this.backpackRows = Math.max(1, Math.min(6, backpackRows));
        this.dirty = true;
    }

    public int getWaystoneSlots() { return waystoneSlots; }
    public void setWaystoneSlots(int waystoneSlots) {
        this.waystoneSlots = Math.max(2, Math.min(vn.endlesstraveler.manager.WaystoneManager.MAX_WAYSTONES, waystoneSlots));
        this.dirty = true;
    }

    public int getTitleFontScale() { return titleFontScale; }
    public void setTitleFontScale(int titleFontScale) {
        this.titleFontScale = Math.max(0, Math.min(3, titleFontScale));
        this.dirty = true;
    }

    public void setFoodManaBuff(double bonusPerSecond, long durationMillis) {
        this.foodManaBonusRegen = Math.max(0.0, bonusPerSecond);
        this.foodManaBuffUntil = System.currentTimeMillis() + Math.max(0L, durationMillis);
    }

    public double getActiveFoodManaBonus() {
        if (System.currentTimeMillis() > foodManaBuffUntil) {
            foodManaBonusRegen = 0.0;
            return 0.0;
        }
        return foodManaBonusRegen;
    }

    public int getTotalBossesSlain() {
        int sum = 0;
        for (int v : bossesSlain.values()) sum += v;
        return sum;
    }

    public boolean isDirty() { return dirty; }
    public void markDirty() { this.dirty = true; }
    public void clearDirty() { this.dirty = false; }
}
