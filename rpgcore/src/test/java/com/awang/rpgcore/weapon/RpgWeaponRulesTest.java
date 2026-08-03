package com.awang.rpgcore.weapon;

import com.awang.rpgcore.profession.RpgClass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RpgWeaponRulesTest {
    @Test
    void weaponTypeDisplayNamesAreChinese() {
        assertEquals("无", RpgWeaponType.NONE.displayName());
        assertEquals("剑", RpgWeaponType.SWORD.displayName());
        assertEquals("法杖", RpgWeaponType.STAFF.displayName());
    }

    @Test
    void swordsmanRequiresSword() {
        assertEquals(RpgWeaponType.SWORD, RpgWeaponRules.requiredWeaponFor(RpgClass.SWORDSMAN));
    }

    @Test
    void mageRequiresStaff() {
        assertEquals(RpgWeaponType.STAFF, RpgWeaponRules.requiredWeaponFor(RpgClass.MAGE));
    }

    @Test
    void noneRequiresNone() {
        assertEquals(RpgWeaponType.NONE, RpgWeaponRules.requiredWeaponFor(RpgClass.NONE));
    }

    @Test
    void isCorrectWeaponFalseForWrongWeapon() {
        assertFalse(RpgWeaponRules.isCorrectWeapon(RpgClass.SWORDSMAN, RpgWeaponType.STAFF));
        assertFalse(RpgWeaponRules.isCorrectWeapon(RpgClass.MAGE, RpgWeaponType.SWORD));
    }

    @Test
    void isCorrectWeaponTrueWhenMatch() {
        assertTrue(RpgWeaponRules.isCorrectWeapon(RpgClass.SWORDSMAN, RpgWeaponType.SWORD));
        assertTrue(RpgWeaponRules.isCorrectWeapon(RpgClass.MAGE, RpgWeaponType.STAFF));
    }

    @Test
    void isCorrectWeaponFalseForNoneClass() {
        assertFalse(RpgWeaponRules.isCorrectWeapon(RpgClass.NONE, RpgWeaponType.SWORD));
    }

    @Test
    void nullWeaponTypeHandledSafely() {
        assertFalse(RpgWeaponRules.isCorrectWeapon(RpgClass.SWORDSMAN, null));
    }
}
