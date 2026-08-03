package com.awang.rpgcore.mana;

import com.awang.rpgcore.data.PlayerRpgData;
import com.awang.rpgcore.profession.RpgClass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManaServiceTest {
    @Test
    void mageLevelOneMaxManaIs45() {
        assertEquals(45, ManaService.maxMana(RpgClass.MAGE, 1));
    }

    @Test
    void mageLevelTwoMaxManaIs60() {
        assertEquals(60, ManaService.maxMana(RpgClass.MAGE, 2));
    }

    @Test
    void swordsmanMaxManaIsZero() {
        assertEquals(0, ManaService.maxMana(RpgClass.SWORDSMAN, 1));
        assertEquals(0, ManaService.maxMana(RpgClass.SWORDSMAN, 10));
    }

    @Test
    void noneMaxManaIsZero() {
        assertEquals(0, ManaService.maxMana(RpgClass.NONE, 1));
        assertEquals(0, ManaService.maxMana(RpgClass.NONE, 5));
    }

    @Test
    void nullClassMaxManaIsZero() {
        assertEquals(0, ManaService.maxMana(null, 1));
    }

    @Test
    void initializeIfNeededRefillsWhenUninitialized() {
        PlayerRpgData data = new PlayerRpgData();
        ManaService.initializeIfNeeded(data, RpgClass.MAGE, 1);

        assertEquals(45, data.currentMana());
        assertTrue(data.manaInitialized());
    }

    @Test
    void initializeIfNeededDoesNotRefillWhenAlreadyInitialized() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 10, true);
        ManaService.initializeIfNeeded(data, RpgClass.MAGE, 1);

        assertEquals(10, data.currentMana());
        assertTrue(data.manaInitialized());
    }

    @Test
    void initializedZeroManaStaysZeroAfterInitializeIfNeeded() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 0, true);
        ManaService.initializeIfNeeded(data, RpgClass.MAGE, 1);

        assertEquals(0, data.currentMana());
        assertTrue(data.manaInitialized());
    }

    @Test
    void refillSetsToMax() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 5, true);
        ManaService.refill(data, RpgClass.MAGE, 2);

        assertEquals(60, data.currentMana());
    }

    @Test
    void refillSetsToZeroForNonMage() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.SWORDSMAN, 999, true);
        ManaService.refill(data, RpgClass.SWORDSMAN, 1);

        assertEquals(0, data.currentMana());
    }

    @Test
    void spendSucceedsWithEnoughMana() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 45, true);
        assertTrue(ManaService.spend(data, 20));
        assertEquals(25, data.currentMana());
    }

    @Test
    void spendFailsWhenNotEnoughMana() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 10, true);
        assertFalse(ManaService.spend(data, 20));
        assertEquals(10, data.currentMana());
    }

    @Test
    void spendFailsForZeroOrNegativeAmount() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 45, true);
        assertFalse(ManaService.spend(data, 0));
        assertFalse(ManaService.spend(data, -5));
        assertEquals(45, data.currentMana());
    }

    @Test
    void spendExactly20With20ManaSucceeds() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 20, true);
        assertTrue(ManaService.spend(data, 20));
        assertEquals(0, data.currentMana());
    }

    @Test
    void mageRegeneratesAndClamps() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 25, true);
        ManaService.regenerate(data, RpgClass.MAGE, 1, 1);
        assertEquals(26, data.currentMana());
    }

    @Test
    void regenerationDoesNotExceedMax() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 44, true);
        ManaService.regenerate(data, RpgClass.MAGE, 1, 3);
        assertEquals(45, data.currentMana());
    }

    @Test
    void nonMageRegenerationDoesNothing() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.SWORDSMAN, 0, true);
        ManaService.regenerate(data, RpgClass.SWORDSMAN, 1, 1);
        assertEquals(0, data.currentMana());
    }

    @Test
    void clampReducesExcessMana() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 100, true);
        ManaService.clamp(data, RpgClass.MAGE, 1);
        assertEquals(45, data.currentMana());
    }

    @Test
    void clampLeavesValidManaUnchanged() {
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.MAGE, 25, true);
        ManaService.clamp(data, RpgClass.MAGE, 1);
        assertEquals(25, data.currentMana());
    }
}
