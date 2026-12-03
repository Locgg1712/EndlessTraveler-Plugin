package vn.endlesstraveler.manager;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapCursor;
import org.bukkit.map.MapCursorCollection;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.StructureSearchResult;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.hook.OraxenHook;
import vn.endlesstraveler.model.BossVisualSpec;
import vn.endlesstraveler.model.Chapter;
import vn.endlesstraveler.model.PlayerProfile;
import vn.endlesstraveler.util.InventoryUtil;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class DungeonBossManager {
    public record StructureRule(String primaryBoss, String secondaryBoss) {}

    public record RitualSpec(
            String bossId,
            String requiredChapter,
            String questId,
            World.Environment dimension,
            Material offering1,
            int amount1,
            Material offering2,
            int amount2,
            double manaCost
    ) {
        public boolean matchesDimension(World.Environment env) {
            if ("ET_SunSpirit".equals(bossId)) {
                return env == World.Environment.NORMAL || env == World.Environment.THE_END;
            }
            return env == dimension;
        }

        public String formatRequirementPlain() {
            StringBuilder sb = new StringBuilder();
            if (offering1 != null && amount1 > 0) {
                sb.append(amount1).append("x ").append(OraxenHook.resolveFriendlyName(offering1.name()));
            }
            if (offering2 != null && amount2 > 0) {
                if (!sb.isEmpty()) sb.append(" + ");
                sb.append(amount2).append("x ").append(OraxenHook.resolveFriendlyName(offering2.name()));
            }
            if (manaCost > 0) {
                if (!sb.isEmpty()) sb.append(" + ");
                sb.append((int) Math.round(manaCost)).append(" Mana");
            }
            return sb.toString();
        }
    }

    public static class ActiveBossRecord {
        final UUID entityUuid;
        final String bossId;
        final String instanceKey;
        final UUID ownerUuid;
        long lastPlayerNearbyMs;

        ActiveBossRecord(UUID entityUuid, String bossId, String instanceKey, UUID ownerUuid, long now) {
            this.entityUuid = entityUuid;
            this.bossId = bossId;
            this.instanceKey = instanceKey;
            this.ownerUuid = ownerUuid;
            this.lastPlayerNearbyMs = now;
        }
    }

    private static final Map<String, StructureRule> STRUCTURE_RULES = new LinkedHashMap<>();
    private static final Map<String, String> BOSS_REQUIRED_CHAPTER = new LinkedHashMap<>();
    private static final Map<String, List<String>> BOSS_ALLOWED_STRUCTURES = new LinkedHashMap<>();
    private static final List<String> STORYLINE_BOSS_ORDER = new ArrayList<>();
    private static final Map<String, RitualSpec> RITUAL_SPECS = new LinkedHashMap<>();

    static {
        // Tier 1 (Chương I)
        addRule("minecraft:pillager_outpost", "ET_ForestGuardian", null);
        addRule("nova_structures:illager_hideout", "ET_ForestGuardian", null);
        addRule("terralith:underground/giant_bee_hive", "ET_HoneyQueen", null);
        addRule("minecraft:desert_pyramid", "ET_HoneyQueen", null);
        addRule("terralith:mage_complex", "ET_KingSlime", null);

        // Tier 2 (Chương II & II-C)
        addRule("minecraft:monument", "ET_TwilightNaga", null);
        addRule("nova_structures:illager_manor", "ET_TwilightLich", null);
        addRule("nova_structures:lone_citadel", "ET_SnowQueen", null);
        addRule("minecraft:mansion", "ET_CellWarden", null);

        // Tier 3 (Chương III)
        addRule("nova_structures:catacomb", "ET_ForgottenGuardian", "ET_AncientEcho");
        addRule("nova_structures:undead_crypt", "ET_ForgottenGuardian", null);
        addRule("minecraft:ancient_city", "ET_AncientEcho", null);
        addRule("incendium:sanctum", "ET_PumpkinLord", null);
        addRule("structory_towers:sacred_relic_temple", "ET_Wroughtnaut", null);

        // Tier 4 (Chương IV & IV-B) & Tier 5 (Chương V)
        addRule("incendium:forbidden_castle", "ET_FireDragon", "ET_FrostfireLord");
        addRule("terralith:underground/frosted_dungeon", "ET_FrostDragon", null);
        addRule("nova_structures:stray_fort", "ET_FrostDragon", null);
        addRule("structory_towers:end/end_tower", "ET_ValkyrieQueen", null);
        addRule("structory_towers:ancient_temple", "ET_SunSpirit", null);
        addRule("stellarity:chapel_of_light", "ET_SunSpirit", null);
        addRule("nova_structures:end_castle", "ET_StarlightGolem", "ET_EndlessOverlord");

        // Tier 5 dedicated structures
        addRule("minecraft:fortress", "ET_FrostfireLord", null);
        addRule("incendium:nether_reactor", "ET_FrostfireLord", null);
        addRule("minecraft:end_city", "ET_EndlessOverlord", null);

        BOSS_REQUIRED_CHAPTER.put("ET_ForestGuardian", "ch1_origin");
        BOSS_REQUIRED_CHAPTER.put("ET_HoneyQueen", "ch2b_bumblezone");
        BOSS_REQUIRED_CHAPTER.put("ET_KingSlime", "ch2_twilight");
        BOSS_REQUIRED_CHAPTER.put("ET_TwilightNaga", "ch2_twilight");
        BOSS_REQUIRED_CHAPTER.put("ET_TwilightLich", "ch2_twilight");
        BOSS_REQUIRED_CHAPTER.put("ET_SnowQueen", "ch2_twilight");
        BOSS_REQUIRED_CHAPTER.put("ET_CellWarden", "ch2c_minecells");
        BOSS_REQUIRED_CHAPTER.put("ET_ForgottenGuardian", "ch3_undergarden");
        BOSS_REQUIRED_CHAPTER.put("ET_AncientEcho", "ch3_undergarden");
        BOSS_REQUIRED_CHAPTER.put("ET_PumpkinLord", "ch3_undergarden");
        BOSS_REQUIRED_CHAPTER.put("ET_Wroughtnaut", "ch3_undergarden");
        BOSS_REQUIRED_CHAPTER.put("ET_FireDragon", "ch4_aether");
        BOSS_REQUIRED_CHAPTER.put("ET_FrostDragon", "ch4_aether");
        BOSS_REQUIRED_CHAPTER.put("ET_ValkyrieQueen", "ch4_aether");
        BOSS_REQUIRED_CHAPTER.put("ET_SunSpirit", "ch4_aether");
        BOSS_REQUIRED_CHAPTER.put("ET_StarlightGolem", "ch4b_starlight");
        BOSS_REQUIRED_CHAPTER.put("ET_FrostfireLord", "ch5_cataclysm");
        BOSS_REQUIRED_CHAPTER.put("ET_EndlessOverlord", "ch5_cataclysm");

        addRitual("ET_ForestGuardian", "ch1_origin", "q1_guardian", World.Environment.NORMAL, Material.IRON_INGOT, 4, null, 0, 20.0);
        addRitual("ET_HoneyQueen", "ch2b_bumblezone", "q2b_queen", World.Environment.NORMAL, Material.HONEYCOMB, 4, null, 0, 25.0);
        addRitual("ET_KingSlime", "ch2_twilight", "qcf_slime", World.Environment.NORMAL, Material.SLIME_BALL, 8, null, 0, 25.0);
        addRitual("ET_TwilightNaga", "ch2_twilight", "q2_naga", World.Environment.NORMAL, Material.PRISMARINE_SHARD, 4, null, 0, 30.0);
        addRitual("ET_TwilightLich", "ch2_twilight", "q2_lich", World.Environment.NORMAL, Material.BONE, 4, Material.ENDER_PEARL, 2, 30.0);
        addRitual("ET_SnowQueen", "ch2_twilight", "q2_snowqueen", World.Environment.NORMAL, Material.PACKED_ICE, 8, null, 0, 35.0);
        addRitual("ET_CellWarden", "ch2c_minecells", "q2c_warden", World.Environment.NORMAL, Material.IRON_BARS, 4, null, 0, 35.0);
        addRitual("ET_ForgottenGuardian", "ch3_undergarden", "q3_forgotten", World.Environment.NORMAL, Material.DIAMOND, 2, null, 0, 40.0);
        addRitual("ET_AncientEcho", "ch3_undergarden", "q3_echo", World.Environment.NORMAL, Material.ECHO_SHARD, 2, null, 0, 45.0);
        addRitual("ET_Wroughtnaut", "ch3_undergarden", "qcf_wroughtnaut", World.Environment.NORMAL, Material.IRON_BLOCK, 2, null, 0, 45.0);
        addRitual("ET_PumpkinLord", "ch3_undergarden", "qcf_pumpkin", World.Environment.NETHER, Material.CARVED_PUMPKIN, 1, Material.BLAZE_ROD, 4, 40.0);
        addRitual("ET_FrostDragon", "ch4_aether", "qci_frost", World.Environment.NORMAL, Material.BLUE_ICE, 4, Material.DIAMOND, 2, 50.0);
        addRitual("ET_FireDragon", "ch4_aether", "qci_fire", World.Environment.NETHER, Material.BLAZE_ROD, 6, Material.MAGMA_CREAM, 4, 50.0);
        addRitual("ET_ValkyrieQueen", "ch4_aether", "q4_valkyrie", World.Environment.THE_END, Material.FEATHER, 4, Material.GOLDEN_APPLE, 2, 55.0);
        addRitual("ET_SunSpirit", "ch4_aether", "q4_sunspirit", World.Environment.NORMAL, Material.GLOWSTONE_DUST, 8, Material.GOLDEN_APPLE, 2, 55.0);
        addRitual("ET_StarlightGolem", "ch4b_starlight", "q4b_starlight", World.Environment.THE_END, Material.AMETHYST_SHARD, 4, Material.ENDER_EYE, 2, 60.0);
        addRitual("ET_FrostfireLord", "ch5_cataclysm", "q5_frostfire", World.Environment.NETHER, Material.BLUE_ICE, 4, Material.BLAZE_ROD, 4, 65.0);
        addRitual("ET_EndlessOverlord", "ch5_cataclysm", "q5_overlord", World.Environment.THE_END, Material.ENDER_EYE, 4, null, 0, 75.0);
    }

    private static void addRitual(String bossId, String ch, String questId, World.Environment dim,
                                  Material m1, int a1, Material m2, int a2, double mana) {
        STORYLINE_BOSS_ORDER.add(bossId);
        RITUAL_SPECS.put(bossId, new RitualSpec(bossId, ch, questId, dim, m1, a1, m2, a2, mana));
    }

    private static void addRule(String structKey, String primary, String secondary) {
        STRUCTURE_RULES.put(structKey, new StructureRule(primary, secondary));
        if (primary != null) {
            BOSS_ALLOWED_STRUCTURES.computeIfAbsent(primary, k -> new ArrayList<>()).add(structKey);
        }
        if (secondary != null) {
            BOSS_ALLOWED_STRUCTURES.computeIfAbsent(secondary, k -> new ArrayList<>()).add(structKey);
        }
    }

    public static String getRequiredChapterForBoss(String bossId) {
        return BOSS_REQUIRED_CHAPTER.getOrDefault(bossId, "ch1_origin");
    }

    public static List<String> getAllowedStructuresForBoss(String bossId) {
        return BOSS_ALLOWED_STRUCTURES.getOrDefault(bossId, List.of());
    }

    public static RitualSpec getRitualSpec(String bossId) {
        return RITUAL_SPECS.get(bossId);
    }

    public static Collection<RitualSpec> getAllRitualSpecs() {
        return Collections.unmodifiableCollection(RITUAL_SPECS.values());
    }

    public static String getNextStorylineBoss(PlayerProfile profile) {
        if (profile == null) return "ET_ForestGuardian";
        Set<String> unlocked = profile.getUnlockedChapters();
        Set<String> claimed = profile.getClaimedQuests();
        Map<String, Integer> slain = profile.getBossesSlain();

        // First priority: unlocked boss whose quest isn't claimed and hasn't been slain yet
        for (String bossId : STORYLINE_BOSS_ORDER) {
            RitualSpec r = RITUAL_SPECS.get(bossId);
            if (r == null) continue;
            if (!unlocked.contains(r.requiredChapter())) continue;
            if (!claimed.contains(r.questId()) && slain.getOrDefault(bossId, 0) <= 0) {
                return bossId;
            }
        }
        // Second priority: unlocked boss whose quest isn't claimed yet
        for (String bossId : STORYLINE_BOSS_ORDER) {
            RitualSpec r = RITUAL_SPECS.get(bossId);
            if (r != null && unlocked.contains(r.requiredChapter()) && !claimed.contains(r.questId())) {
                return bossId;
            }
        }
        // Fallback: latest unlocked storyline boss
        String lastUnlocked = "ET_ForestGuardian";
        for (String bossId : STORYLINE_BOSS_ORDER) {
            RitualSpec r = RITUAL_SPECS.get(bossId);
            if (r != null && unlocked.contains(r.requiredChapter())) {
                lastUnlocked = bossId;
            }
        }
        return lastUnlocked;
    }

    public record NewMapSelection(String bossId, boolean randomized, String nextStoryBoss) {}

    public static boolean hasPendingStorylineBoss(PlayerProfile profile) {
        if (profile == null) return true;
        Set<String> unlocked = profile.getUnlockedChapters();
        Set<String> claimed = profile.getClaimedQuests();
        Map<String, Integer> slain = profile.getBossesSlain();
        for (String bossId : STORYLINE_BOSS_ORDER) {
            RitualSpec r = RITUAL_SPECS.get(bossId);
            if (r == null || !unlocked.contains(r.requiredChapter())) continue;
            if (!claimed.contains(r.questId()) || slain.getOrDefault(bossId, 0) <= 0) {
                return true;
            }
        }
        return false;
    }

    public static NewMapSelection selectBossForNewMap(PlayerProfile profile, Set<String> alreadyMappedBosses, Random random) {
        List<String> unlocked = getUnlockedStorylineBosses(profile);
        String nextStory = getNextStorylineBoss(profile);
        Set<String> mapped = alreadyMappedBosses != null ? alreadyMappedBosses : Set.of();

        if (!mapped.contains(nextStory) && hasPendingStorylineBoss(profile)) {
            return new NewMapSelection(nextStory, false, nextStory);
        }

        if (unlocked.size() <= 1) {
            return new NewMapSelection(nextStory, false, nextStory);
        }

        Random rng = random != null ? random : ThreadLocalRandom.current();
        boolean hasNextMapAlready = mapped.contains(nextStory);

        List<String> preferred = new ArrayList<>();
        for (String b : unlocked) {
            if (!mapped.contains(b) && (!hasNextMapAlready || !b.equals(nextStory))) {
                preferred.add(b);
            }
        }
        if (!preferred.isEmpty()) {
            return new NewMapSelection(preferred.get(rng.nextInt(preferred.size())), true, nextStory);
        }

        List<String> fallback = new ArrayList<>();
        for (String b : unlocked) {
            if (!hasNextMapAlready || !b.equals(nextStory)) {
                fallback.add(b);
            }
        }
        if (fallback.isEmpty()) {
            fallback = unlocked;
        }
        return new NewMapSelection(fallback.get(rng.nextInt(fallback.size())), true, nextStory);
    }

    public static List<String> getUnlockedStorylineBosses(PlayerProfile profile) {
        List<String> list = new ArrayList<>();
        if (profile == null) return List.of("ET_ForestGuardian");
        Set<String> unlocked = profile.getUnlockedChapters();
        for (String bossId : STORYLINE_BOSS_ORDER) {
            RitualSpec r = RITUAL_SPECS.get(bossId);
            if (r != null && unlocked.contains(r.requiredChapter())) {
                list.add(bossId);
            }
        }
        return list.isEmpty() ? List.of("ET_ForestGuardian") : list;
    }

    public UUID getActiveBossOwner(UUID entityUuid) {
        ActiveBossRecord rec = activeBosses.get(entityUuid);
        return rec != null ? rec.ownerUuid : null;
    }

    private final EndlessTravelerPlugin plugin;
    private final Map<String, Long> structureCooldowns = new HashMap<>();
    private final Map<UUID, ActiveBossRecord> activeBosses = new HashMap<>();
    private final Map<UUID, Long> chapterHintCooldowns = new HashMap<>();
    private final Map<UUID, Long> ritualHintCooldowns = new HashMap<>();
    private final NamespacedKey mapBossKey;
    private final NamespacedKey mapXKey;
    private final NamespacedKey mapZKey;
    private BukkitTask task;

    public DungeonBossManager(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
        this.mapBossKey = new NamespacedKey(plugin, "et_map_boss");
        this.mapXKey = new NamespacedKey(plugin, "et_map_x");
        this.mapZKey = new NamespacedKey(plugin, "et_map_z");
        startTask();
    }

    public void restartTask() {
        if (task != null) task.cancel();
        startTask();
    }

    private void startTask() {
        this.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            pruneAndDespawnIdleBosses();

            var cfg = plugin.getConfigManager().getConfig();
            if (!cfg.getBoolean("dungeon-boss.enabled", true)) return;
            if (!plugin.getMythicMobsHook().isAvailable()) return;

            long cooldownMs = Math.max(5L, cfg.getLong("dungeon-boss.respawn-minutes", 360L)) * 60_000L;
            boolean onePerStruct = cfg.getBoolean("dungeon-boss.one-boss-per-structure", true);
            int maxPerPlayer = Math.max(1, cfg.getInt("dungeon-boss.max-active-bosses-per-player", 1));
            int maxServer = Math.max(1, cfg.getInt("dungeon-boss.max-active-bosses-server", 3));
            boolean requireChapter = cfg.getBoolean("dungeon-boss.require-chapter", true);
            double triggerRadius = Math.max(12.0, cfg.getDouble("dungeon-boss.trigger-radius-block", 40.0));
            long now = System.currentTimeMillis();

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (activeBosses.size() >= maxServer) break;
                if (countActiveForPlayer(player.getUniqueId()) >= maxPerPlayer) continue;

                Location loc = player.getLocation();
                if (!loc.getWorld().isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) continue;
                Collection<GeneratedStructure> structures = loc.getChunk().getStructures();
                if (structures.isEmpty()) continue;

                PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
                plugin.getQuestManager().ensureDefaultUnlocked(profile);

                for (GeneratedStructure gs : structures) {
                    String structKey = gs.getStructure().getKey().toString().toLowerCase(Locale.ROOT);
                    StructureRule rule = STRUCTURE_RULES.get(structKey);
                    if (rule == null) continue;

                    BoundingBox box = gs.getBoundingBox().clone().expand(Math.min(16.0, triggerRadius * 0.4));
                    if (!box.contains(loc.getX(), loc.getY(), loc.getZ())) continue;

                    String instanceKey = buildInstanceKey(loc, structKey, box);
                    if (onePerStruct && isStructureOccupied(instanceKey)) continue;

                    long lastSlain = structureCooldowns.getOrDefault(instanceKey, 0L);
                    if (now - lastSlain < cooldownMs) continue;

                    String bossId = selectBossForRule(rule, profile, requireChapter);
                    if (bossId == null) {
                        if (requireChapter) {
                            notifyChapterLocked(player, rule.primaryBoss(), now);
                        }
                        continue;
                    }

                    boolean autoSpawn = cfg.getBoolean("dungeon-boss.auto-spawn-on-enter", false);
                    if (autoSpawn) {
                        spawnGuardianForStructure(player, bossId, structKey, instanceKey, loc);
                    } else {
                        notifyRitualAvailable(player, bossId, structKey, now);
                    }
                    break;
                }
            }
        }, 60L, 40L);
    }

    private void notifyRitualAvailable(Player player, String bossId, String structKey, long now) {
        long lastHint = ritualHintCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - lastHint < 20_000L) return;
        ritualHintCooldowns.put(player.getUniqueId(), now);

        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String bossName = spec != null ? spec.displayName() : bossId;
        RitualSpec ritual = RITUAL_SPECS.get(bossId);
        String reqStr = ritual != null ? ritual.formatRequirementPlain() : "Chuột phải Bản Đồ";
        plugin.getMessages().send(player, "dungeon-ritual-available", Map.of(
                "boss", bossName,
                "structure", prettifyStruct(structKey),
                "ritual", reqStr
        ));
    }

    public boolean tryPerformRitualFromCommand(Player player) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);
        ItemStack mapStack = findBestBossMapInInventory(player);
        if (mapStack == null) {
            plugin.getMessages().send(player, "ritual-need-map");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }
        return handleBossMapUse(player, mapStack, false);
    }

    public boolean handleBossMapUse(Player player, ItemStack mapItem, boolean sneaking) {
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);

        if (!sneaking) {
            Location loc = player.getLocation();
            Collection<GeneratedStructure> structures = loc.getChunk().getStructures();
            for (GeneratedStructure gs : structures) {
                String structKey = gs.getStructure().getKey().toString().toLowerCase(Locale.ROOT);
                StructureRule rule = STRUCTURE_RULES.get(structKey);
                if (rule == null) continue;
                BoundingBox box = gs.getBoundingBox().clone().expand(16.0);
                if (!box.contains(loc.getX(), loc.getY(), loc.getZ())) continue;

                boolean requireChapter = plugin.getConfigManager().getConfig().getBoolean("dungeon-boss.require-chapter", true);
                String boundBoss = getBoundBoss(mapItem);
                String bossId;
                if (boundBoss != null) {
                    if (!boundBoss.equals(rule.primaryBoss()) && !boundBoss.equals(rule.secondaryBoss())) {
                        BossVisualSpec boundSpec = plugin.getBossVisualManager().getByBossId(boundBoss);
                        String boundName = boundSpec != null ? boundSpec.displayName() : boundBoss;
                        plugin.getMessages().send(player, "boss-map-wrong-structure", Map.of(
                                "boss", boundName,
                                "structure", prettifyStruct(structKey)
                        ));
                        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                        return false;
                    }
                    if (requireChapter && !hasUnlockedBossChapter(profile, boundBoss)) {
                        notifyChapterLocked(player, boundBoss, System.currentTimeMillis());
                        return false;
                    }
                    bossId = boundBoss;
                } else {
                    bossId = selectBossForRule(rule, profile, requireChapter);
                    if (bossId == null) {
                        notifyChapterLocked(player, rule.primaryBoss(), System.currentTimeMillis());
                        return false;
                    }
                }
                String instanceKey = buildInstanceKey(loc, structKey, box);
                return tryPerformRitualSummon(player, profile, bossId, instanceKey, mapItem);
            }
        }

        // Outside structure or sneaking: locate/cycle storyline or random unlocked boss structure
        List<String> unlockedBosses = getUnlockedStorylineBosses(profile);
        String currentBound = getBoundBoss(mapItem);

        String targetBoss;
        NewMapSelection rolledSelection = null;
        if (sneaking) {
            int idx = currentBound != null ? unlockedBosses.indexOf(currentBound) : -1;
            targetBoss = unlockedBosses.get((idx + 1) % unlockedBosses.size());
        } else if (currentBound != null && unlockedBosses.contains(currentBound)) {
            targetBoss = currentBound;
        } else {
            Set<String> alreadyMapped = collectMappedBossesInInventory(player, mapItem);
            rolledSelection = selectBossForNewMap(profile, alreadyMapped, ThreadLocalRandom.current());
            targetBoss = rolledSelection.bossId();
        }

        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(targetBoss);
        String bossName = spec != null ? spec.displayName() : targetBoss;
        RitualSpec ritual = RITUAL_SPECS.get(targetBoss);
        String reqStr = ritual != null ? ritual.formatRequirementPlain() : "Chuột phải tại công trình";

        if (sneaking) {
            plugin.getMessages().send(player, "boss-map-switched", Map.of(
                    "boss", bossName,
                    "ritual", reqStr
            ));
        }

        boolean splitStack = !sneaking && mapItem != null && mapItem.getAmount() > 1 && currentBound == null;

        World world = player.getWorld();
        if (ritual != null && !ritual.matchesDimension(world.getEnvironment())) {
            ItemStack targetMap = mapItem;
            if (splitStack) {
                mapItem.setAmount(mapItem.getAmount() - 1);
                targetMap = mapItem.clone();
                targetMap.setAmount(1);
            }
            String dimName = formatDimensionName(ritual.dimension());
            updateMapMetadata(targetMap, targetBoss, bossName, dimName + " (Chưa tới chiều không gian)", 0, 0, reqStr, false);
            if (splitStack) {
                InventoryUtil.giveOrDrop(plugin, player, targetMap);
            }
            if (rolledSelection != null && rolledSelection.randomized()) {
                notifyRandomRolled(player, rolledSelection.nextStoryBoss(), bossName, reqStr);
            }
            plugin.getMessages().send(player, "ritual-wrong-dimension", Map.of(
                    "boss", bossName,
                    "dimension", dimName,
                    "ritual", reqStr
            ));
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.9f, 0.9f);
            return true;
        }

        List<String> allowed = getAllowedStructuresForBoss(targetBoss);
        Location playerLoc = player.getLocation();
        StructureSearchResult bestResult = null;
        String bestStructKey = null;
        double bestDistSq = Double.MAX_VALUE;

        var structRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.STRUCTURE);
        for (String sk : allowed) {
            if (!isStructureLikelyInWorld(sk, world.getEnvironment())) continue;
            NamespacedKey nk = NamespacedKey.fromString(sk);
            if (nk == null) continue;
            Structure struct = structRegistry.get(nk);
            if (struct == null) continue;
            StructureSearchResult res = world.locateNearestStructure(playerLoc, struct, 120, false);
            if (res != null) {
                double dSq = res.getLocation().distanceSquared(playerLoc);
                if (dSq < bestDistSq) {
                    bestDistSq = dSq;
                    bestResult = res;
                    bestStructKey = sk;
                }
            }
        }

        if (bestResult == null || bestStructKey == null) {
            plugin.getMessages().send(player, "ritual-structure-not-found", Map.of("boss", bossName));
            player.playSound(playerLoc, Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
            return false;
        }

        Location targetLoc = bestResult.getLocation();
        int tx = targetLoc.getBlockX();
        int tz = targetLoc.getBlockZ();
        int dist = (int) Math.round(Math.hypot(tx - playerLoc.getX(), tz - playerLoc.getZ()));
        String dir = cardinalDirection(tx - playerLoc.getX(), tz - playerLoc.getZ());
        String prettyStruct = prettifyStruct(bestStructKey);

        ItemStack targetMap = mapItem;
        if (splitStack) {
            mapItem.setAmount(mapItem.getAmount() - 1);
            targetMap = mapItem.clone();
            targetMap.setAmount(1);
        }
        attachMapView(world, targetMap, tx, tz);
        updateMapMetadata(targetMap, targetBoss, bossName, prettyStruct, tx, tz, reqStr, true);
        if (splitStack) {
            InventoryUtil.giveOrDrop(plugin, player, targetMap);
        }

        player.playSound(playerLoc, Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0f, 1.1f);
        if (rolledSelection != null && rolledSelection.randomized()) {
            notifyRandomRolled(player, rolledSelection.nextStoryBoss(), bossName, reqStr);
        }
        plugin.getMessages().send(player, "boss-map-located", Map.of(
                "boss", bossName,
                "structure", prettyStruct,
                "x", String.valueOf(tx),
                "z", String.valueOf(tz),
                "distance", String.valueOf(dist),
                "direction", dir,
                "ritual", reqStr
        ));
        return true;
    }

    private void notifyRandomRolled(Player player, String nextStoryBoss, String rolledBossName, String reqStr) {
        BossVisualSpec nextSpec = plugin.getBossVisualManager().getByBossId(nextStoryBoss);
        String nextName = nextSpec != null ? nextSpec.displayName() : nextStoryBoss;
        plugin.getMessages().send(player, "boss-map-random-rolled", Map.of(
                "boss", rolledBossName,
                "next", nextName,
                "ritual", reqStr
        ));
    }

    private boolean tryPerformRitualSummon(Player player, PlayerProfile profile, String bossId, String instanceKey, ItemStack mapItem) {
        var cfg = plugin.getConfigManager().getConfig();
        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String bossName = spec != null ? spec.displayName() : bossId;

        if (spec == null) return false;

        long cooldownMs = Math.max(5L, cfg.getLong("dungeon-boss.respawn-minutes", 360L)) * 60_000L;
        long lastSlain = structureCooldowns.getOrDefault(instanceKey, 0L);
        long now = System.currentTimeMillis();
        if (now - lastSlain < cooldownMs) {
            long remMin = Math.max(1L, ((cooldownMs - (now - lastSlain)) + 59_999L) / 60_000L);
            plugin.getMessages().send(player, "ritual-cooldown", Map.of("minutes", String.valueOf(remMin)));
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.8f, 0.9f);
            return false;
        }

        if (cfg.getBoolean("dungeon-boss.one-boss-per-structure", true) && isStructureOccupied(instanceKey)) {
            plugin.getMessages().send(player, "summon-structure-occupied", Map.of("boss", bossName));
            return false;
        }

        int maxServer = Math.max(1, cfg.getInt("dungeon-boss.max-active-bosses-server", 3));
        if (activeBosses.size() >= maxServer) {
            plugin.getMessages().send(player, "summon-boss-cap", Map.of("max", String.valueOf(maxServer)));
            return false;
        }
        int maxPerPlayer = Math.max(1, cfg.getInt("dungeon-boss.max-active-bosses-per-player", 1));
        if (countActiveForPlayer(player.getUniqueId()) >= maxPerPlayer) {
            plugin.getMessages().send(player, "summon-boss-cap", Map.of("max", String.valueOf(maxPerPlayer)));
            return false;
        }

        RitualSpec ritual = RITUAL_SPECS.get(bossId);
        if (ritual != null) {
            List<String> missing = new ArrayList<>();
            if (ritual.offering1() != null && ritual.amount1() > 0 && countMaterial(player, ritual.offering1()) < ritual.amount1()) {
                missing.add(ritual.amount1() + "x " + OraxenHook.resolveFriendlyName(ritual.offering1().name()));
            }
            if (ritual.offering2() != null && ritual.amount2() > 0 && countMaterial(player, ritual.offering2()) < ritual.amount2()) {
                missing.add(ritual.amount2() + "x " + OraxenHook.resolveFriendlyName(ritual.offering2().name()));
            }
            if (ritual.manaCost() > 0 && profile.getMana() < ritual.manaCost()) {
                missing.add((int) Math.round(ritual.manaCost()) + " Mana");
            }
            if (!missing.isEmpty()) {
                plugin.getMessages().send(player, "ritual-missing-requirements", Map.of(
                        "boss", bossName,
                        "missing", String.join(" + ", missing)
                ));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return false;
            }

            if (ritual.offering1() != null && ritual.amount1() > 0) consumeMaterial(player, ritual.offering1(), ritual.amount1());
            if (ritual.offering2() != null && ritual.amount2() > 0) consumeMaterial(player, ritual.offering2(), ritual.amount2());
            if (ritual.manaCost() > 0) {
                profile.setMana(profile.getMana() - ritual.manaCost());
                plugin.getSpellManager().sendManaActionBar(player, profile);
            }
        }

        if (mapItem != null && mapItem.getAmount() > 0) {
            mapItem.setAmount(mapItem.getAmount() - 1);
        }
        return plugin.getSpellManager().trySummonBoss(player, spec, true, instanceKey);
    }

    private String getBoundBoss(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR || !stack.hasItemMeta()) return null;
        String val = stack.getItemMeta().getPersistentDataContainer().get(mapBossKey, PersistentDataType.STRING);
        return (val != null && !val.isBlank()) ? val : null;
    }

    private Set<String> collectMappedBossesInInventory(Player player, ItemStack exclude) {
        Set<String> mapped = new LinkedHashSet<>();
        if (player == null) return mapped;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null || item == exclude) continue;
            if (!plugin.getOraxenHook().matchesId(item, "et_boss_map")) continue;
            String bound = getBoundBoss(item);
            if (bound != null) {
                mapped.add(bound);
            }
        }
        return mapped;
    }

    private ItemStack findBestBossMapInInventory(Player player) {
        StructureRule currentRule = null;
        Location loc = player.getLocation();
        for (GeneratedStructure gs : loc.getChunk().getStructures()) {
            String structKey = gs.getStructure().getKey().toString().toLowerCase(Locale.ROOT);
            StructureRule rule = STRUCTURE_RULES.get(structKey);
            if (rule == null) continue;
            BoundingBox box = gs.getBoundingBox().clone().expand(16.0);
            if (box.contains(loc.getX(), loc.getY(), loc.getZ())) {
                currentRule = rule;
                break;
            }
        }

        ItemStack hand = player.getInventory().getItemInMainHand();
        boolean handIsMap = plugin.getOraxenHook().matchesId(hand, "et_boss_map");
        if (handIsMap) {
            String handBound = getBoundBoss(hand);
            if (currentRule == null) return hand;
            if (handBound == null || handBound.equals(currentRule.primaryBoss()) || handBound.equals(currentRule.secondaryBoss())) {
                return hand;
            }
        }

        ItemStack blankFallback = null;
        ItemStack anyFallback = handIsMap ? hand : null;
        for (ItemStack item : player.getInventory().getContents()) {
            if (!plugin.getOraxenHook().matchesId(item, "et_boss_map")) continue;
            String bound = getBoundBoss(item);
            if (currentRule != null && bound != null
                    && (bound.equals(currentRule.primaryBoss()) || bound.equals(currentRule.secondaryBoss()))) {
                return item;
            }
            if (bound == null && blankFallback == null) {
                blankFallback = item;
            }
            if (anyFallback == null) {
                anyFallback = item;
            }
        }
        return blankFallback != null ? blankFallback : anyFallback;
    }

    private void attachMapView(World world, ItemStack mapItem, int targetX, int targetZ) {
        if (mapItem == null || mapItem.getType() != Material.FILLED_MAP) return;
        ItemMeta rawMeta = mapItem.getItemMeta();
        if (!(rawMeta instanceof MapMeta mapMeta)) return;

        MapView view = Bukkit.createMap(world);
        view.setCenterX(targetX);
        view.setCenterZ(targetZ);
        view.setScale(MapView.Scale.FAR);
        view.setTrackingPosition(true);
        view.setUnlimitedTracking(true);
        view.addRenderer(new MapRenderer(false) {
            private boolean drawn = false;

            @Override
            public void render(MapView mapView, MapCanvas canvas, Player viewer) {
                if (drawn) return;
                drawn = true;
                MapCursorCollection cursors = canvas.getCursors();
                cursors.addCursor(new MapCursor((byte) 0, (byte) 0, (byte) 8, MapCursor.Type.RED_X, true));
            }
        });
        mapMeta.setMapView(view);
        mapItem.setItemMeta(mapMeta);
    }

    private void updateMapMetadata(ItemStack mapItem, String bossId, String bossName, String structLabel,
                                   int tx, int tz, String ritualStr, boolean hasCoords) {
        if (mapItem == null) return;
        ItemMeta meta = mapItem.getItemMeta();
        if (meta == null) return;

        meta.getPersistentDataContainer().set(mapBossKey, PersistentDataType.STRING, bossId);
        meta.getPersistentDataContainer().set(mapXKey, PersistentDataType.INTEGER, tx);
        meta.getPersistentDataContainer().set(mapZKey, PersistentDataType.INTEGER, tz);

        List<Component> lore = new ArrayList<>();
        lore.add(plugin.getMessages().parse("<gold>▸ Mục tiêu: " + bossName));
        lore.add(plugin.getMessages().parse("<gray>▸ Công trình: <aqua>" + structLabel + "</aqua>"));
        if (hasCoords) {
            lore.add(plugin.getMessages().parse("<gray>▸ Tọa độ: <yellow>X: " + tx + ", Z: " + tz + "</yellow>"));
        }
        lore.add(plugin.getMessages().parse("<gray>▸ Nghi thức tại nơi: <white>" + ritualStr + "</white>"));
        lore.add(plugin.getMessages().parse("<dark_gray>Shift+Chuột phải: Đổi Boss | Chuột phải trong công trình: Triệu hồi"));
        meta.lore(lore);
        mapItem.setItemMeta(meta);
    }

    private static boolean isStructureLikelyInWorld(String structKey, World.Environment env) {
        return switch (env) {
            case NETHER -> structKey.startsWith("incendium:") || structKey.equals("minecraft:fortress");
            case THE_END -> structKey.contains("end/") || structKey.contains("end_") || structKey.startsWith("stellarity:");
            default -> !structKey.startsWith("incendium:") && !structKey.equals("minecraft:fortress")
                    && !structKey.contains("end/") && !structKey.contains("end_") && !structKey.startsWith("stellarity:");
        };
    }

    private static String formatDimensionName(World.Environment env) {
        return switch (env) {
            case NETHER -> "Nether (Địa Ngục)";
            case THE_END -> "The End";
            default -> "Overworld (Thế Giới Chính)";
        };
    }

    private static String cardinalDirection(double dx, double dz) {
        double angle = Math.toDegrees(Math.atan2(dz, dx)); // 0=East(+X), 90=South(+Z), -90=North(-Z)
        if (angle < 0) angle += 360.0;
        if (angle >= 337.5 || angle < 22.5) return "Đông (+X)";
        if (angle < 67.5) return "Đông Nam";
        if (angle < 112.5) return "Nam (+Z)";
        if (angle < 157.5) return "Tây Nam";
        if (angle < 202.5) return "Tây (-X)";
        if (angle < 247.5) return "Tây Bắc";
        if (angle < 292.5) return "Bắc (-Z)";
        return "Đông Bắc";
    }

    private int countMaterial(Player player, Material mat) {
        int total = 0;
        for (ItemStack it : player.getInventory().getContents()) {
            if (it != null && it.getType() == mat && plugin.getOraxenHook().getCustomItemId(it) == null) {
                total += it.getAmount();
            }
        }
        return total;
    }

    private void consumeMaterial(Player player, Material mat, int amount) {
        int rem = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && rem > 0; i++) {
            ItemStack it = contents[i];
            if (it != null && it.getType() == mat && plugin.getOraxenHook().getCustomItemId(it) == null) {
                int take = Math.min(rem, it.getAmount());
                it.setAmount(it.getAmount() - take);
                if (it.getAmount() <= 0) {
                    player.getInventory().setItem(i, null);
                }
                rem -= take;
            }
        }
    }

    private String selectBossForRule(StructureRule rule, PlayerProfile profile, boolean requireChapter) {
        if (rule.secondaryBoss() != null && profile.getBossesSlain().getOrDefault(rule.primaryBoss(), 0) > 0) {
            if (!requireChapter || hasUnlockedBossChapter(profile, rule.secondaryBoss())) {
                return rule.secondaryBoss();
            }
        }
        if (!requireChapter || hasUnlockedBossChapter(profile, rule.primaryBoss())) {
            return rule.primaryBoss();
        }
        return null;
    }

    private boolean hasUnlockedBossChapter(PlayerProfile profile, String bossId) {
        String req = getRequiredChapterForBoss(bossId);
        return req == null || req.isEmpty() || profile.getUnlockedChapters().contains(req);
    }

    private void notifyChapterLocked(Player player, String bossId, long now) {
        long lastHint = chapterHintCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - lastHint < 15_000L) return;
        chapterHintCooldowns.put(player.getUniqueId(), now);

        String reqChapId = getRequiredChapterForBoss(bossId);
        Chapter ch = plugin.getQuestManager().getChapter(reqChapId);
        String chapTitle = ch != null ? ch.title() : reqChapId;
        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String bossName = spec != null ? spec.displayName() : bossId;
        plugin.getMessages().send(player, "dungeon-chapter-locked", Map.of(
                "boss", bossName,
                "chapter", chapTitle
        ));
    }

    public String validateManualSummon(Player player, String bossId) {
        var cfg = plugin.getConfigManager().getConfig();
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getQuestManager().ensureDefaultUnlocked(profile);

        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String bossName = spec != null ? spec.displayName() : bossId;

        if (cfg.getBoolean("dungeon-boss.require-chapter", true) && !hasUnlockedBossChapter(profile, bossId)) {
            String reqChapId = getRequiredChapterForBoss(bossId);
            Chapter ch = plugin.getQuestManager().getChapter(reqChapId);
            plugin.getMessages().send(player, "summon-need-chapter", Map.of(
                    "boss", bossName,
                    "chapter", ch != null ? ch.title() : reqChapId
            ));
            return null;
        }

        pruneAndDespawnIdleBosses();
        int maxServer = Math.max(1, cfg.getInt("dungeon-boss.max-active-bosses-server", 3));
        if (activeBosses.size() >= maxServer) {
            plugin.getMessages().send(player, "summon-boss-cap", Map.of("max", String.valueOf(maxServer)));
            return null;
        }
        int maxPerPlayer = Math.max(1, cfg.getInt("dungeon-boss.max-active-bosses-per-player", 1));
        if (countActiveForPlayer(player.getUniqueId()) >= maxPerPlayer) {
            plugin.getMessages().send(player, "summon-boss-cap", Map.of("max", String.valueOf(maxPerPlayer)));
            return null;
        }

        String matchedInstanceKey = "";
        if (cfg.getBoolean("dungeon-boss.summon-stone-only-inside-structure", true)) {
            List<String> allowed = getAllowedStructuresForBoss(bossId);
            if (!allowed.isEmpty()) {
                Location loc = player.getLocation();
                for (GeneratedStructure gs : loc.getChunk().getStructures()) {
                    String sk = gs.getStructure().getKey().toString().toLowerCase(Locale.ROOT);
                    if (allowed.contains(sk)) {
                        BoundingBox box = gs.getBoundingBox().clone().expand(16.0);
                        if (box.contains(loc.getX(), loc.getY(), loc.getZ())) {
                            matchedInstanceKey = buildInstanceKey(loc, sk, box);
                            break;
                        }
                    }
                }
                if (matchedInstanceKey.isEmpty()) {
                    String prettyAllowed = String.join(" / ", allowed.stream().map(this::prettifyStruct).toList());
                    plugin.getMessages().send(player, "summon-need-structure", Map.of(
                            "boss", bossName,
                            "structures", prettyAllowed
                    ));
                    return null;
                }
                if (cfg.getBoolean("dungeon-boss.one-boss-per-structure", true) && isStructureOccupied(matchedInstanceKey)) {
                    plugin.getMessages().send(player, "summon-structure-occupied", Map.of("boss", bossName));
                    return null;
                }
            }
        }
        return matchedInstanceKey.isEmpty() ? ("manual:" + player.getUniqueId() + ":" + bossId) : matchedInstanceKey;
    }

    public void registerActiveBoss(Entity entity, String bossId, String instanceKey, UUID ownerUuid) {
        if (entity == null) return;
        activeBosses.put(entity.getUniqueId(),
                new ActiveBossRecord(entity.getUniqueId(), bossId, instanceKey == null ? "" : instanceKey, ownerUuid, System.currentTimeMillis()));
    }

    public void handleBossDeath(UUID entityUuid) {
        ActiveBossRecord rec = activeBosses.remove(entityUuid);
        if (rec != null && rec.instanceKey != null && !rec.instanceKey.isEmpty() && !rec.instanceKey.startsWith("manual:")) {
            structureCooldowns.put(rec.instanceKey, System.currentTimeMillis());
        }
    }

    private void pruneAndDespawnIdleBosses() {
        var cfg = plugin.getConfigManager().getConfig();
        long despawnSec = cfg.getLong("dungeon-boss.despawn-no-player-seconds", 120L);
        double triggerRadius = Math.max(16.0, cfg.getDouble("dungeon-boss.trigger-radius-block", 40.0));
        double keepAliveDistSq = Math.pow(triggerRadius + 16.0, 2);
        long now = System.currentTimeMillis();

        Iterator<Map.Entry<UUID, ActiveBossRecord>> it = activeBosses.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ActiveBossRecord> entry = it.next();
            ActiveBossRecord rec = entry.getValue();
            Entity ent = Bukkit.getEntity(rec.entityUuid);
            if (ent == null || !ent.isValid() || ent.isDead()) {
                it.remove();
                continue;
            }
            boolean nearPlayer = false;
            Location bLoc = ent.getLocation();
            for (Player p : bLoc.getWorld().getPlayers()) {
                if (p.getLocation().distanceSquared(bLoc) <= keepAliveDistSq) {
                    nearPlayer = true;
                    break;
                }
            }
            if (nearPlayer) {
                rec.lastPlayerNearbyMs = now;
            } else if (despawnSec > 0 && (now - rec.lastPlayerNearbyMs) >= despawnSec * 1000L) {
                ent.remove();
                it.remove();
            }
        }
    }

    private int countActiveForPlayer(UUID uuid) {
        int count = 0;
        for (ActiveBossRecord rec : activeBosses.values()) {
            if (uuid.equals(rec.ownerUuid)) count++;
        }
        return count;
    }

    private boolean isStructureOccupied(String instanceKey) {
        if (instanceKey == null || instanceKey.isEmpty()) return false;
        for (ActiveBossRecord rec : activeBosses.values()) {
            if (instanceKey.equals(rec.instanceKey)) return true;
        }
        return false;
    }

    private String buildInstanceKey(Location loc, String structKey, BoundingBox box) {
        return loc.getWorld().getName() + ":" + structKey + ":"
                + ((int) box.getCenterX() >> 5) + ":" + ((int) box.getCenterZ() >> 5);
    }

    private void spawnGuardianForStructure(Player player, String bossId, String structKey, String instanceKey, Location near) {
        Location spawnLoc = findSpawnPos(near);
        Entity spawned = plugin.getMythicMobsHook().spawnMob(bossId, spawnLoc);
        if (spawned == null) return;

        plugin.getBossVisualManager().applyBossVisuals(bossId, spawned);
        registerActiveBoss(spawned, bossId, instanceKey, player.getUniqueId());

        BossVisualSpec spec = plugin.getBossVisualManager().getByBossId(bossId);
        String bossName = spec != null ? spec.displayName() : bossId;
        String prettyStruct = prettifyStruct(structKey);

        PlayerProfile bossProfile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        plugin.getMessages().showScaledBanner(
                player,
                bossProfile,
                "<red>⚔ " + bossName + " <dark_gray>·</dark_gray> <gold>" + prettyStruct + "</gold>",
                false,
                Duration.ofMillis(350), Duration.ofSeconds(3), Duration.ofMillis(600)
        );
        player.playSound(near, Sound.EVENT_RAID_HORN, 1.2f, 0.9f);
        plugin.getMessages().send(player, "dungeon-boss-triggered", Map.of(
                "boss", bossName,
                "structure", prettyStruct
        ));
    }

    private Location findSpawnPos(Location base) {
        Location offset = base.clone().add(base.getDirection().setY(0).normalize().multiply(5.0));
        if (offset.getBlock().isPassable() && offset.clone().add(0, 1, 0).getBlock().isPassable()) {
            return offset;
        }
        return base.clone().add(0, 0.5, 0);
    }

    private String prettifyStruct(String key) {
        String name = key.contains(":") ? key.substring(key.indexOf(':') + 1) : key;
        if (name.contains("/")) name = name.substring(name.lastIndexOf('/') + 1);
        String[] parts = name.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }

    public void shutdown() {
        if (task != null) task.cancel();
        structureCooldowns.clear();
        activeBosses.clear();
        chapterHintCooldowns.clear();
        ritualHintCooldowns.clear();
    }
}
