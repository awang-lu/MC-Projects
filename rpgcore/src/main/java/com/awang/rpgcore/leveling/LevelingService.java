package com.awang.rpgcore.leveling;

import com.awang.rpgcore.data.PlayerRpgData;

public final class LevelingService {
    private static final int XP_PER_LEVEL_MULTIPLIER = 100;

    private LevelingService() {
    }

    public static int requiredXpForLevel(int level) {
        return XP_PER_LEVEL_MULTIPLIER * Math.max(1, level);
    }

    public static LevelingResult addXp(PlayerRpgData data, int amount) {
        int oldLevel = data.level();
        int oldXp = data.xp();

        if (amount <= 0) {
            return new LevelingResult(0, oldLevel, oldLevel, oldXp, oldXp, data.totalXp(), false);
        }

        int newXp = data.xp() + amount;
        int newTotalXp = data.totalXp() + amount;
        int newLevel = data.level();

        while (newXp >= requiredXpForLevel(newLevel)) {
            newXp -= requiredXpForLevel(newLevel);
            newLevel++;
        }

        data.setLevel(newLevel);
        data.setXp(newXp);
        data.setTotalXp(newTotalXp);

        return new LevelingResult(amount, oldLevel, newLevel, oldXp, newXp, newTotalXp, newLevel > oldLevel);
    }

    public static String feedbackText(LevelingResult result) {
        if (result.leveledUp()) {
            return "RPG Level Up! " + result.oldLevel() + " -> " + result.newLevel();
        }

        return "+" + result.xpAdded() + " RPG XP";
    }
}
