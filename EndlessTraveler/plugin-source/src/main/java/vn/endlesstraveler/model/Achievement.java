package vn.endlesstraveler.model;

public record Achievement(
        String id,
        String title,
        String description,
        String unlockTitle,
        int requiredBossesSlain,
        int requiredQuestsDone
) {
}
