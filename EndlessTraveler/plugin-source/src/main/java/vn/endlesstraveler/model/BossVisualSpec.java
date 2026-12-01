package vn.endlesstraveler.model;

import org.bukkit.Particle;

public record BossVisualSpec(
        String mythicId,
        String displayName,
        double scale,
        String helmetOraxenId,
        String mainHandOraxenId,
        boolean glowing,
        Particle auraParticle,
        String summonItemId
) {
}
