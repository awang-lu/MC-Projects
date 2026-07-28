package com.awang.rpgcore.combat;

import com.awang.rpgcore.profession.RpgClass;
import com.awang.rpgcore.weapon.RpgWeaponType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CombatServiceTest {
    @Test
    void swordsmanLevelOneWithSwordGetsPhysicalBonus() {
        assertEquals(2.5, CombatService.damageBonus(RpgClass.SWORDSMAN, RpgWeaponType.SWORD, 1, false));
    }

    @Test
    void mageLevelOneWithStaffGetsMagicBonus() {
        assertEquals(2.5, CombatService.damageBonus(RpgClass.MAGE, RpgWeaponType.STAFF, 1, false));
    }

    @Test
    void swordsmanWithStaffGetsNoBonus() {
        assertEquals(0.0, CombatService.damageBonus(RpgClass.SWORDSMAN, RpgWeaponType.STAFF, 1, false));
    }

    @Test
    void mageWithSwordGetsNoBonus() {
        assertEquals(0.0, CombatService.damageBonus(RpgClass.MAGE, RpgWeaponType.SWORD, 1, false));
    }

    @Test
    void noneClassGetsNoBonus() {
        assertEquals(0.0, CombatService.damageBonus(RpgClass.NONE, RpgWeaponType.SWORD, 1, false));
    }

    @Test
    void targetPlayerGetsNoBonus() {
        assertEquals(0.0, CombatService.damageBonus(RpgClass.SWORDSMAN, RpgWeaponType.SWORD, 1, true));
    }

    @Test
    void applyDamageBonusAddsCorrectly() {
        assertEquals(3.5f, CombatService.applyDamageBonus(1.0f, RpgClass.SWORDSMAN, RpgWeaponType.SWORD, 1, false));
    }
}
