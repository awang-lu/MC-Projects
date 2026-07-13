package com.awang.rpgcore.leveling;

import com.awang.rpgcore.data.PlayerRpgData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelingServiceTest {
    @Test
    void requiredXpIsOneHundredTimesCurrentLevel() {
        assertEquals(100, LevelingService.requiredXpForLevel(1));
        assertEquals(200, LevelingService.requiredXpForLevel(2));
        assertEquals(500, LevelingService.requiredXpForLevel(5));
    }

    @Test
    void addingSmallXpDoesNotLevelUp() {
        PlayerRpgData data = new PlayerRpgData();

        LevelingResult result = LevelingService.addXp(data, 10);

        assertFalse(result.leveledUp());
        assertEquals(1, data.level());
        assertEquals(10, data.xp());
        assertEquals(10, data.totalXp());
        assertEquals("+10 RPG XP", LevelingService.feedbackText(result));
    }

    @Test
    void addingEnoughXpLevelsOnceAndKeepsOverflowXp() {
        PlayerRpgData data = new PlayerRpgData();

        LevelingResult result = LevelingService.addXp(data, 250);

        assertTrue(result.leveledUp());
        assertEquals(1, result.oldLevel());
        assertEquals(2, result.newLevel());
        assertEquals(2, data.level());
        assertEquals(150, data.xp());
        assertEquals(250, data.totalXp());
        assertEquals("RPG Level Up! 1 -> 2", LevelingService.feedbackText(result));
    }

    @Test
    void addingLargeXpCanLevelMultipleTimes() {
        PlayerRpgData data = new PlayerRpgData();

        LevelingResult result = LevelingService.addXp(data, 350);

        assertTrue(result.leveledUp());
        assertEquals(1, result.oldLevel());
        assertEquals(3, result.newLevel());
        assertEquals(3, data.level());
        assertEquals(50, data.xp());
        assertEquals(350, data.totalXp());
    }

    @Test
    void addingZeroOrNegativeXpDoesNothing() {
        PlayerRpgData data = new PlayerRpgData(2, 40, 140);

        LevelingResult zero = LevelingService.addXp(data, 0);
        LevelingResult negative = LevelingService.addXp(data, -20);

        assertFalse(zero.leveledUp());
        assertFalse(negative.leveledUp());
        assertEquals(2, data.level());
        assertEquals(40, data.xp());
        assertEquals(140, data.totalXp());
    }
}
