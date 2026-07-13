package com.awang.rpgcore.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerRpgDataTest {
    @Test
    void newDataStartsAtLevelOneWithZeroXp() {
        PlayerRpgData data = new PlayerRpgData();

        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }

    @Test
    void constructorClampsInvalidValuesToSafeDefaults() {
        PlayerRpgData data = new PlayerRpgData(0, -5, -20);

        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }

    @Test
    void settersClampInvalidValuesToSafeDefaults() {
        PlayerRpgData data = new PlayerRpgData();

        data.setLevel(-10);
        data.setXp(-30);
        data.setTotalXp(-40);

        assertEquals(1, data.level());
        assertEquals(0, data.xp());
        assertEquals(0, data.totalXp());
    }

    @Test
    void copyReturnsIndependentDataWithSameValues() {
        PlayerRpgData original = new PlayerRpgData(4, 50, 650);
        PlayerRpgData copy = original.copy();

        copy.setLevel(8);
        copy.setXp(20);
        copy.setTotalXp(1200);

        assertEquals(4, original.level());
        assertEquals(50, original.xp());
        assertEquals(650, original.totalXp());
        assertEquals(8, copy.level());
        assertEquals(20, copy.xp());
        assertEquals(1200, copy.totalXp());
    }
}
