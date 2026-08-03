package com.awang.rpgcore.data;

import com.awang.rpgcore.profession.RpgClass;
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
        PlayerRpgData original = new PlayerRpgData(4, 50, 650, RpgClass.SWORDSMAN);
        PlayerRpgData copy = original.copy();

        copy.setLevel(8);
        copy.setXp(20);
        copy.setTotalXp(1200);
        copy.setRpgClass(RpgClass.MAGE);

        assertEquals(4, original.level());
        assertEquals(50, original.xp());
        assertEquals(650, original.totalXp());
        assertEquals(RpgClass.SWORDSMAN, original.rpgClass());
        assertEquals(8, copy.level());
        assertEquals(20, copy.xp());
        assertEquals(1200, copy.totalXp());
        assertEquals(RpgClass.MAGE, copy.rpgClass());
    }

    @Test
    void newDataStartsWithoutSelectedClass() {
        PlayerRpgData data = new PlayerRpgData();

        assertEquals(RpgClass.NONE, data.rpgClass());
    }

    @Test
    void constructorStoresSelectedClass() {
        PlayerRpgData data = new PlayerRpgData(3, 50, 350, RpgClass.MAGE);

        assertEquals(3, data.level());
        assertEquals(50, data.xp());
        assertEquals(350, data.totalXp());
        assertEquals(RpgClass.MAGE, data.rpgClass());
    }

    @Test
    void nullClassFallsBackToNone() {
        PlayerRpgData data = new PlayerRpgData(2, 10, 110, null);

        assertEquals(RpgClass.NONE, data.rpgClass());
    }

    @Test
    void setterStoresSelectedClassAndRejectsNull() {
        PlayerRpgData data = new PlayerRpgData();

        data.setRpgClass(RpgClass.SWORDSMAN);
        assertEquals(RpgClass.SWORDSMAN, data.rpgClass());

        data.setRpgClass(null);
        assertEquals(RpgClass.NONE, data.rpgClass());
    }

    @Test
    void newDataStartsWithZeroManaAndUninitialized() {
        PlayerRpgData data = new PlayerRpgData();

        assertEquals(0, data.currentMana());
        assertEquals(false, data.manaInitialized());
    }

    @Test
    void sixArgConstructorStoresAllFields() {
        PlayerRpgData data = new PlayerRpgData(3, 50, 350, RpgClass.MAGE, 30, true);

        assertEquals(3, data.level());
        assertEquals(50, data.xp());
        assertEquals(350, data.totalXp());
        assertEquals(RpgClass.MAGE, data.rpgClass());
        assertEquals(30, data.currentMana());
        assertEquals(true, data.manaInitialized());
    }

    @Test
    void copyPreservesManaFieldsIndependently() {
        PlayerRpgData original = new PlayerRpgData(2, 100, 200, RpgClass.MAGE, 25, true);
        PlayerRpgData copy = original.copy();

        copy.setCurrentMana(10);
        copy.setManaInitialized(false);

        assertEquals(25, original.currentMana());
        assertEquals(true, original.manaInitialized());
        assertEquals(10, copy.currentMana());
        assertEquals(false, copy.manaInitialized());
    }

    @Test
    void setCurrentManaClampsNegativeToZero() {
        PlayerRpgData data = new PlayerRpgData();
        data.setCurrentMana(-5);
        assertEquals(0, data.currentMana());
    }
}
