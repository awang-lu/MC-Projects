package com.awang.rpgcore.skill;

import com.awang.rpgcore.combat.CombatService;
import com.awang.rpgcore.profession.RpgClass;
import com.awang.rpgcore.weapon.RpgWeaponType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillRulesTest {
    @Test
    void allConditionsMetReturnsSuccess() {
        assertEquals(SkillCastResult.SUCCESS,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.STAFF, false, 45));
    }

    @Test
    void nonMageReturnsWrongClass() {
        assertEquals(SkillCastResult.WRONG_CLASS,
                SkillRules.checkPreconditions(RpgClass.SWORDSMAN, RpgWeaponType.STAFF, false, 45));
    }

    @Test
    void noneClassReturnsWrongClass() {
        assertEquals(SkillCastResult.WRONG_CLASS,
                SkillRules.checkPreconditions(RpgClass.NONE, RpgWeaponType.STAFF, false, 45));
    }

    @Test
    void wrongWeaponReturnsWrongWeapon() {
        assertEquals(SkillCastResult.WRONG_WEAPON,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.SWORD, false, 45));
    }

    @Test
    void onCooldownReturnsCooldown() {
        assertEquals(SkillCastResult.COOLDOWN,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.STAFF, true, 45));
    }

    @Test
    void notEnoughManaReturnsNotEnoughMana() {
        assertEquals(SkillCastResult.NOT_ENOUGH_MANA,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.STAFF, false, 19));
    }

    @Test
    void exactly20ManaSucceeds() {
        assertEquals(SkillCastResult.SUCCESS,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.STAFF, false, 20));
    }

    @Test
    void classPriorityOverMana() {
        assertEquals(SkillCastResult.WRONG_CLASS,
                SkillRules.checkPreconditions(RpgClass.SWORDSMAN, RpgWeaponType.STAFF, false, 0));
    }

    @Test
    void weaponPriorityOverCooldown() {
        assertEquals(SkillCastResult.WRONG_WEAPON,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.NONE, true, 45));
    }

    @Test
    void cooldownPriorityOverMana() {
        assertEquals(SkillCastResult.COOLDOWN,
                SkillRules.checkPreconditions(RpgClass.MAGE, RpgWeaponType.STAFF, true, 10));
    }

    @Test
    void nullClassIsSafe() {
        assertEquals(SkillCastResult.WRONG_CLASS,
                SkillRules.checkPreconditions(null, RpgWeaponType.STAFF, false, 45));
    }

    @Test
    void nullWeaponIsSafe() {
        assertEquals(SkillCastResult.WRONG_WEAPON,
                SkillRules.checkPreconditions(RpgClass.MAGE, null, false, 45));
    }

    @Test
    void checkTargetFalseReturnsNoTarget() {
        assertEquals(SkillCastResult.NO_TARGET, SkillRules.checkTarget(false));
    }

    @Test
    void checkTargetTrueReturnsSuccess() {
        assertEquals(SkillCastResult.SUCCESS, SkillRules.checkTarget(true));
    }

    @Test
    void arcaneBoltBaseDamageWithMagicAttackEqualsExpectedLevel1Damage() {
        double bonus = CombatService.damageBonus(RpgClass.MAGE, RpgWeaponType.STAFF, 1, false);
        double totalDamage = SkillRules.ARCANE_BOLT_BASE_DAMAGE + bonus;
        assertEquals(6.5, totalDamage, 0.001);
    }

    @Test
    void combatServiceApplyDamageBonusWithBaseDamageProducesExpectedValue() {
        float result = CombatService.applyDamageBonus(
                (float) SkillRules.ARCANE_BOLT_BASE_DAMAGE,
                RpgClass.MAGE,
                RpgWeaponType.STAFF,
                1,
                false);
        assertEquals(6.5f, result, 0.001f);
    }
}
