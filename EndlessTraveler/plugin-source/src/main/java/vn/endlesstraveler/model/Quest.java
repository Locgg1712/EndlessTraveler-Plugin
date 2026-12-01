package vn.endlesstraveler.model;

import org.bukkit.Material;

import java.util.List;

public record Quest(
        String id,
        String chapterId,
        String title,
        List<String> description,
        Material icon,
        String iconOraxenId,
        QuestType type,
        String target,
        int amount,
        boolean consumeItems,
        double rewardVault,
        int rewardCoins,
        int rewardXp,
        String unlockTitle,
        List<String> rewardItems,
        List<String> prerequisiteQuests
) {
}
