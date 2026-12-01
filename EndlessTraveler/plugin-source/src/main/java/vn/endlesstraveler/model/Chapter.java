package vn.endlesstraveler.model;

import org.bukkit.Material;

import java.util.List;

public record Chapter(
        String id,
        String branch,
        int order,
        String title,
        String subtitle,
        List<String> storyLore,
        Material icon,
        boolean unlockedByDefault,
        String prerequisiteChapter,
        List<String> nextChapters,
        List<Quest> quests
) {
}
