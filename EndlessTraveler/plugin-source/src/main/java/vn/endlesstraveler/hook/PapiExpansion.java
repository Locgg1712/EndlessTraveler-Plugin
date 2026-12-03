package vn.endlesstraveler.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vn.endlesstraveler.EndlessTravelerPlugin;
import vn.endlesstraveler.model.ElementType;
import vn.endlesstraveler.model.OriginType;
import vn.endlesstraveler.model.PlayerProfile;

public class PapiExpansion extends PlaceholderExpansion {
    private final EndlessTravelerPlugin plugin;

    public PapiExpansion(EndlessTravelerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "et";
    }

    @Override
    public @NotNull String getAuthor() {
        return "EndlessTravelerTeam";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";
        PlayerProfile profile = plugin.getDatabaseManager().getOrLoad(player.getUniqueId(), player.getName());
        return switch (params.toLowerCase()) {
            case "coins" -> String.valueOf(profile.getCoins());
            case "mana" -> String.valueOf((int) profile.getMana());
            case "max_mana" -> String.valueOf((int) profile.getMaxMana());
            case "mana_bar" -> plugin.getSpellManager().formatManaBar(profile);
            case "quests_done" -> String.valueOf(profile.getClaimedQuests().size());
            case "quests_total" -> String.valueOf(plugin.getQuestManager().getTotalQuests());
            case "bosses_slain" -> String.valueOf(profile.getTotalBossesSlain());
            case "title" -> profile.getActiveTitle();
            case "chapter" -> plugin.getQuestManager().getHighestUnlockedChapterTitle(profile);
            case "pet" -> profile.getPetType().isEmpty() ? "Chưa có" : profile.getPetType();
            case "pet_level" -> String.valueOf(profile.getPetLevel());
            case "accessories_count" -> String.valueOf(profile.getEquippedAccessories().size());
            case "biomes_discovered" -> String.valueOf(profile.getDiscoveredBiomes().size());
            case "waystones_count" -> String.valueOf(profile.getWaystones().size());
            case "origin" -> {
                OriginType o = OriginType.fromString(profile.getOriginType());
                yield o != null ? o.displayName() : "Chưa chọn";
            }
            case "element" -> plugin.getElementManager().formatElementsPlain(player.isOnline() ? player.getPlayer() : null, profile);
            case "cooking_level" -> plugin.getCookingManager() != null
                    ? String.valueOf(plugin.getCookingManager().getStats(player.getUniqueId()).cookingLevel) : "1";
            case "fish_codex" -> plugin.getFishingManager() != null
                    ? plugin.getFishingManager().getCodex(player.getUniqueId()).size() + "/" + plugin.getFishingManager().getAllFish().size() : "0/0";
            case "fish_caught" -> plugin.getFishingManager() != null
                    ? String.valueOf(plugin.getFishingManager().getStats(player.getUniqueId()).totalCaught) : "0";
            default -> null;
        };
    }
}
