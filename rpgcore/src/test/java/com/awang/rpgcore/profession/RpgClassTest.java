package com.awang.rpgcore.profession;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RpgClassTest {
    @Test
    void idsAreStableLowercaseStrings() {
        assertEquals("none", RpgClass.NONE.id());
        assertEquals("swordsman", RpgClass.SWORDSMAN.id());
        assertEquals("mage", RpgClass.MAGE.id());
    }

    @Test
    void displayNamesArePlayerReadable() {
        assertEquals("None", RpgClass.NONE.displayName());
        assertEquals("Swordsman", RpgClass.SWORDSMAN.displayName());
        assertEquals("Mage", RpgClass.MAGE.displayName());
    }

    @Test
    void fromIdFindsKnownClassesAndFallsBackToNone() {
        assertEquals(RpgClass.SWORDSMAN, RpgClass.fromId("swordsman"));
        assertEquals(RpgClass.MAGE, RpgClass.fromId("mage"));
        assertEquals(RpgClass.NONE, RpgClass.fromId("missing"));
        assertEquals(RpgClass.NONE, RpgClass.fromId(""));
        assertEquals(RpgClass.NONE, RpgClass.fromId(null));
    }

    @Test
    void onlySwordsmanAndMageArePlayable() {
        assertFalse(RpgClass.NONE.isPlayable());
        assertTrue(RpgClass.SWORDSMAN.isPlayable());
        assertTrue(RpgClass.MAGE.isPlayable());
    }
}
