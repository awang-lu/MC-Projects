package com.awang.rpgcore.leveling;

public record LevelingResult(
        int xpAdded,
        int oldLevel,
        int newLevel,
        int oldXp,
        int newXp,
        int totalXp,
        boolean leveledUp
) {
}
