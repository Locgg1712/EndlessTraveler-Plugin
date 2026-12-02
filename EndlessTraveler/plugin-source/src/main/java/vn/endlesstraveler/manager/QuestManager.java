package vn.endlesstraveler.manager;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.*;
import vn.endlesstraveler.util.InventoryUtil;

import java.time.Duration;
import java.util.*;

public class QuestManager {
    public static final Key CHAPTER_FONT = Key.key("endlesstraveler", "chapter_title");

    private final EndlessTravelerPlugin plugin;
    private final Map<String, Chapter> chapters = new LinkedHashMap<>();
    private final Map<String, Quest> questsById = new LinkedHashMap<>();

    public QuestManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        chapters.clear();
        questsById.clear();
        YamlConfiguration cfg = plugin.getConfigManager().getQuests();
        ConfigurationSection chapSec = cfg.getConfigurationSection("chapters");
        if (chapSec == null) return;

        for (String chapId : chapSec.getKeys(false)) {
            ConfigurationSection c = chapSec.getConfigurationSection(chapId);
            if (c == null) continue;
            String branch = c.getString("branch", "MAIN").toUpperCase(Locale.ROOT);
            int order = c.getInt("order", 1);
            String title = c.getString("title", chapId);
            String subtitle = c.getString("subtitle", "");
            List<String> storyLore = c.getStringList("story-lore");
            Material icon = Material.matchMaterial(c.getString("icon", "BOOK"));
            if (icon == null) icon = Material.BOOK;
            boolean unlockedDefault = c.getBoolean("unlocked-by-default", false);
            String prereq = c.getString("prerequisite-chapter", "");

            List<String> nextList = new ArrayList<>();
            if (c.isList("next-chapters")) {
                nextList.addAll(c.getStringList("next-chapters"));
            }
            String singleNext = c.getString("next-chapter", "");
            if (!singleNext.isEmpty() && !nextList.contains(singleNext)) {
                nextList.add(singleNext);
            }

            List<Quest> qList = new ArrayList<>();
            ConfigurationSection qSec = c.getConfigurationSection("quests");
            if (qSec != null) {
                for (String qId : qSec.getKeys(false)) {
                    ConfigurationSection q = qSec.getConfigurationSection(qId);
                    if (q == null) continue;
                    QuestType type;
                    try {
                        type = QuestType.valueOf(q.getString("type", "COLLECT_ITEM").toUpperCase(Locale.ROOT));
                    } catch (IllegalArgumentException e) {
                        type = QuestType.COLLECT_ITEM;
                    }
                    Material qIcon = Material.matchMaterial(q.getString("icon", "PAPER"));
                    if (qIcon == null) qIcon = Material.PAPER;
                    String qIconOraxen = q.getString("icon-oraxen", "");

                    ConfigurationSection rew = q.getConfigurationSection("rewards");
                    double rVault = rew != null ? rew.getDouble("vault", 0.0) : 0.0;
                    int rCoins = rew != null ? rew.getInt("coins", 0) : 0;
                    int rXp = rew != null ? rew.getInt("xp", 0) : 0;
                    String unlockTitle = rew != null ? rew.getString("unlock-title", "") : "";
                    List<String> rItems = rew != null ? rew.getStringList("items") : List.of();
                    List<String> prereqQuests = q.getStringList("prerequisite-quests");

                    Quest quest = new Quest(
                            qId,
                            chapId,
                            q.getString("title", qId),
                            q.getStringList("description"),
                            qIcon,
                            qIconOraxen,
                            type,
                            q.getString("target", "ANY"),
                            Math.max(1, q.getInt("amount", 1)),
                            q.getBoolean("consume-items", false),
                            rVault,
                            rCoins,
                            rXp,
                            unlockTitle,
                            rItems,
                            prereqQuests
                    );
                    qList.add(quest);
                    questsById.put(qId, quest);
                }
            }
            chapters.put(chapId, new Chapter(chapId, branch, order, title, subtitle, storyLore, icon,
                    unlockedDefault, prereq, List.copyOf(nextList), qList));
        }
    }

    public void ensureDefaultUnlocked(PlayerProfile profile) {
        boolean changed = false;
        for (Chapter ch : chapters.values()) {
            if (ch.unlockedByDefault() && profile.getUnlockedChapters().add(ch.id())) {
                changed = true;
            }
        }
        // Migrate/auto-unlock side or newly added chapters when prerequisite chapter is completed
        for (Chapter ch : chapters.values()) {
            if (profile.getUnlockedChapters().contains(ch.id())) continue;
            if (ch.prerequisiteChapter() != null && !ch.prerequisiteChapter().isEmpty()) {
                Chapter prereq = chapters.get(ch.prerequisiteChapter());
                if (prereq != null && isChapterCompleted(profile, prereq)) {
                    if (profile.getUnlockedChapters().add(ch.id())) {
                        changed = true;
                    }
                }
            }
        }
        // Re-lock legacy v2.2.0 pre-unlocked chapters whose prerequisite is incomplete and have 0 claimed quests
        for (Chapter ch : chapters.values()) {
            if (ch.unlockedByDefault()) continue;
            String prereqId = ch.prerequisiteChapter();
            if (prereqId == null || prereqId.isEmpty()) continue;
            if (!profile.getUnlockedChapters().contains(ch.id())) continue;
            Chapter prereq = chapters.get(prereqId);
            if (prereq != null && !isChapterCompleted(profile, prereq)) {
                boolean hasClaimedInChapter = false;
                for (Quest q : ch.quests()) {
                    if (profile.getClaimedQuests().contains(q.id())) {
                        hasClaimedInChapter = true;
                        break;
                    }
                }
                if (!hasClaimedInChapter && profile.getUnlockedChapters().remove(ch.id())) {
                    changed = true;
                }
            }
        }
        if (changed) profile.markDirty();
    }

    public List<Chapter> getChaptersByBranch(String branch) {
        return chapters.values().stream()
                .filter(c -> c.branch().equalsIgnoreCase(branch))
                .sorted(Comparator.comparingInt(Chapter::order))
                .toList();
    }

    public Collection<Chapter> getAllChapters() {
        return chapters.values();
    }

    public Chapter getChapter(String id) {
        return chapters.get(id);
    }

    public Quest getQuest(String id) {
        return questsById.get(id);
    }

    public int getTotalQuests() {
        return questsById.size();
    }

    public boolean isChapterUnlocked(PlayerProfile profile, Chapter chapter) {
        ensureDefaultUnlocked(profile);
        return profile.getUnlockedChapters().contains(chapter.id());
    }

    public boolean isQuestUnlocked(PlayerProfile profile, Quest quest) {
        if (quest.prerequisiteQuests() == null || quest.prerequisiteQuests().isEmpty()) return true;
        for (String reqId : quest.prerequisiteQuests()) {
            if (!profile.getClaimedQuests().contains(reqId)) {
                return false;
            }
        }
        return true;
    }

    public boolean isChapterCompleted(PlayerProfile profile, Chapter chapter) {
        if (chapter.quests().isEmpty()) return false;
        for (Quest q : chapter.quests()) {
            if (!profile.getClaimedQuests().contains(q.id())) return false;
        }
        return true;
    }

    public String getHighestUnlockedChapterTitle(PlayerProfile profile) {
        ensureDefaultUnlocked(profile);
        Chapter best = null;
        for (Chapter ch : getChaptersByBranch("MAIN")) {
            if (profile.getUnlockedChapters().contains(ch.id())) {
                best = ch;
            }
        }
        return best != null ? best.title() : "Chương I";
    }

    public void handleProgress(Player player, QuestType type, String target, int delta) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        ensureDefaultUnlocked(profile);

        for (Chapter ch : chapters.values()) {
            if (!profile.getUnlockedChapters().contains(ch.id())) continue;
            for (Quest q : ch.quests()) {
                if (q.type() != type) continue;
                if (!isQuestUnlocked(profile, q)) continue;
                if (profile.getCompletedQuests().contains(q.id()) || profile.getClaimedQuests().contains(q.id())) continue;
                if (!q.target().equalsIgnoreCase("ANY") && !q.target().equalsIgnoreCase(target)) continue;

                int current = profile.getQuestProgress().getOrDefault(q.id(), 0);
                int updated = type == QuestType.REACH_LEVEL
                        ? Math.min(q.amount(), Math.max(current, delta))
                        : Math.min(q.amount(), current + delta);

                if (updated != current) {
                    profile.getQuestProgress().put(q.id(), updated);
                    profile.markDirty();
                    if (updated >= q.amount()) {
                        profile.getCompletedQuests().add(q.id());
                        plugin.getMessages().send(player, "quest-completed", Map.of("quest", q.title()));
                        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.3f);
                    } else if (type == QuestType.KILL_MYTHIC_BOSS || type == QuestType.FISH_COUNT
                            || type == QuestType.KILL_MOB || type == QuestType.DISCOVER_BIOME) {
                        if (updated % 5 == 0 || updated == q.amount() - 1) {
                            plugin.getMessages().send(player, "quest-progress", Map.of(
                                    "quest", q.title(),
                                    "current", String.valueOf(updated),
                                    "target", String.valueOf(q.amount())
                            ));
                        }
                    }
                }
            }
        }
    }

    public void syncCompletedBossQuests(Player player, PlayerProfile profile) {
        if (profile == null) return;
        ensureDefaultUnlocked(profile);
        boolean changed = false;
        for (Chapter ch : chapters.values()) {
            if (!profile.getUnlockedChapters().contains(ch.id())) continue;
            for (Quest q : ch.quests()) {
                if (q.type() != QuestType.KILL_MYTHIC_BOSS) continue;
                if (q.target().equalsIgnoreCase("ANY")) continue;
                if (!isQuestUnlocked(profile, q)) continue;
                if (profile.getCompletedQuests().contains(q.id()) || profile.getClaimedQuests().contains(q.id())) continue;

                int slain = profile.getBossesSlain().getOrDefault(q.target(), 0);
                if (slain >= q.amount()) {
                    profile.getQuestProgress().put(q.id(), q.amount());
                    profile.getCompletedQuests().add(q.id());
                    changed = true;
                    if (player != null && player.isOnline()) {
                        plugin.getMessages().send(player, "quest-completed", Map.of("quest", q.title()));
                    }
                }
            }
        }
        if (changed) {
            profile.markDirty();
        }
    }

    public void tryTurnInOrClaim(Player player, Quest quest) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        syncCompletedBossQuests(player, profile);
        Chapter ch = chapters.get(quest.chapterId());
        if (ch == null || !isChapterUnlocked(profile, ch)) {
            plugin.getMessages().send(player, "chapter-locked");
            return;
        }
        if (!isQuestUnlocked(profile, quest)) {
            plugin.getMessages().send(player, "quest-locked");
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.8f, 1.0f);
            return;
        }
        if (profile.getClaimedQuests().contains(quest.id())) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 0.8f);
            return;
        }

        List<ItemStack> rewardStacks = new ArrayList<>();
        for (String spec : quest.rewardItems()) {
            String[] parts = spec.split(":");
            String itemId = parts[0].trim();
            int amt = parts.length > 1 ? parseSafeInt(parts[1].trim(), 1) : 1;
            ItemStack reward = plugin.getOraxenHook().createItem(itemId, amt);
            if (reward != null) {
                rewardStacks.add(reward);
            }
        }

        if (!profile.getCompletedQuests().contains(quest.id())) {
            if (quest.type() == QuestType.COLLECT_ITEM) {
                int count = countMatchingItems(player, quest.target());
                if (count < quest.amount()) {
                    plugin.getMessages().send(player, "quest-need-items", Map.of(
                            "amount", String.valueOf(quest.amount()),
                            "item", plugin.getOraxenHook().friendlyName(quest.target())
                    ));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                    return;
                }
                if (!rewardStacks.isEmpty() && !InventoryUtil.canFit(player, rewardStacks)) {
                    plugin.getMessages().send(player, "inventory-full-need-slots", Map.of(
                            "needed", String.valueOf(InventoryUtil.missingSlots(player, rewardStacks))
                    ));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                    return;
                }
                if (quest.consumeItems()) {
                    consumeMatchingItems(player, quest.target(), quest.amount());
                }
                profile.getQuestProgress().put(quest.id(), quest.amount());
                profile.getCompletedQuests().add(quest.id());
            } else if (quest.type() == QuestType.REACH_LEVEL) {
                if (player.getLevel() < quest.amount()) {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                    return;
                }
                if (!rewardStacks.isEmpty() && !InventoryUtil.canFit(player, rewardStacks)) {
                    plugin.getMessages().send(player, "inventory-full-need-slots", Map.of(
                            "needed", String.valueOf(InventoryUtil.missingSlots(player, rewardStacks))
                    ));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                    return;
                }
                profile.getQuestProgress().put(quest.id(), quest.amount());
                profile.getCompletedQuests().add(quest.id());
            } else {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 0.8f);
                return;
            }
        } else if (!rewardStacks.isEmpty() && !InventoryUtil.canFit(player, rewardStacks)) {
            plugin.getMessages().send(player, "inventory-full-need-slots", Map.of(
                    "needed", String.valueOf(InventoryUtil.missingSlots(player, rewardStacks))
            ));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return;
        }

        // Grant rewards
        profile.getClaimedQuests().add(quest.id());
        if (quest.rewardVault() > 0 && plugin.getVaultHook().isAvailable()) {
            plugin.getVaultHook().deposit(player, quest.rewardVault());
        }
        int bonusCoins = plugin.getOriginManager().getBonusQuestCoins(profile);
        if (quest.rewardCoins() > 0 || bonusCoins > 0) {
            profile.addCoins(quest.rewardCoins() + bonusCoins);
        }
        if (quest.rewardXp() > 0) {
            player.giveExp(quest.rewardXp());
        }
        for (ItemStack reward : rewardStacks) {
            InventoryUtil.giveOrDrop(plugin, player, reward);
        }
        if (quest.unlockTitle() != null && !quest.unlockTitle().isEmpty()) {
            profile.getUnlockedTitles().add(quest.unlockTitle());
            if (profile.getActiveTitle().isEmpty()) {
                profile.setActiveTitle(quest.unlockTitle());
            }
        }
        profile.markDirty();

        plugin.getMessages().send(player, "quest-claimed", Map.of("quest", quest.title()));
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.15f);

        if (plugin.getRecipeManager() != null) {
            plugin.getRecipeManager().unlockForQuest(player, quest.id());
        }

        if (isChapterCompleted(profile, ch)) {
            List<Chapter> newlyUnlocked = new ArrayList<>();
            Set<String> seenIds = new LinkedHashSet<>();
            if (ch.nextChapters() != null) {
                for (String nextId : ch.nextChapters()) {
                    if (seenIds.add(nextId)) {
                        Chapter nextCh = chapters.get(nextId);
                        if (nextCh != null && !profile.getUnlockedChapters().contains(nextId)) {
                            newlyUnlocked.add(nextCh);
                        }
                    }
                }
            }
            for (Chapter candidate : chapters.values()) {
                if (ch.id().equalsIgnoreCase(candidate.prerequisiteChapter()) && seenIds.add(candidate.id())) {
                    if (!profile.getUnlockedChapters().contains(candidate.id())) {
                        newlyUnlocked.add(candidate);
                    }
                }
            }
            if (!newlyUnlocked.isEmpty()) {
                String bannerId = newlyUnlocked.stream()
                        .filter(c -> "MAIN".equalsIgnoreCase(c.branch()))
                        .map(Chapter::id)
                        .findFirst()
                        .orElse(newlyUnlocked.get(0).id());
                for (Chapter nextCh : newlyUnlocked) {
                    unlockChapter(player, profile, nextCh.id(), nextCh.id().equals(bannerId));
                }
            }
        }

        syncCompletedBossQuests(player, profile);
        plugin.getAchievementManager().checkAchievements(player, profile);
    }

    public void unlockChapter(Player player, PlayerProfile profile, String chapterId) {
        unlockChapter(player, profile, chapterId, true);
    }

    public void unlockChapter(Player player, PlayerProfile profile, String chapterId, boolean showScreenBanner) {
        Chapter next = chapters.get(chapterId);
        if (next == null) return;
        if (profile.getUnlockedChapters().add(chapterId)) {
            profile.markDirty();
            plugin.getMessages().send(player, "chapter-unlocked", Map.of("chapter", next.title()));
            if (next.subtitle() != null && !next.subtitle().isEmpty() && player != null) {
                player.sendMessage(plugin.getMessages().parse("<gray>  ↳ " + next.subtitle() + "</gray>"));
            }
            if (showScreenBanner && player != null && player.isOnline()) {
                String compactTitle = next.title().replace("<bold>", "").replace("</bold>", "");
                player.showTitle(Title.title(
                        Component.empty(),
                        plugin.getMessages().parse(compactTitle).font(CHAPTER_FONT),
                        Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(2200), Duration.ofMillis(500))
                ));
                player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.7f, 1.3f);
            }
        }
    }

    public int countMatchingItems(Player player, String targetId) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (plugin.getOraxenHook().matchesId(item, targetId)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    private void consumeMatchingItems(Player player, String targetId, int amountToConsume) {
        int remaining = amountToConsume;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (plugin.getOraxenHook().matchesId(item, targetId)) {
                int take = Math.min(remaining, item.getAmount());
                item.setAmount(item.getAmount() - take);
                if (item.getAmount() <= 0) {
                    player.getInventory().setItem(i, null);
                }
                remaining -= take;
            }
        }
    }

    private static int parseSafeInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
