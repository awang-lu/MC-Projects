package com.awang.rpgcore.attributes;

import com.awang.rpgcore.profession.RpgClass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttributeServiceTest {
    @Test
    void noneClassHasOnlyVanillaBaseHealth() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.NONE, 1);

        assertEquals(0, attributes.strength());
        assertEquals(0, attributes.intelligence());
        assertEquals(0, attributes.vitality());
        assertEquals(20.0, attributes.maxHealth());
        assertEquals(0.0, attributes.physicalAttack());
        assertEquals(0.0, attributes.magicAttack());
    }

    @Test
    void swordsmanLevelOneHasStrengthAndVitality() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.SWORDSMAN, 1);

        assertEquals(5, attributes.strength());
        assertEquals(0, attributes.intelligence());
        assertEquals(4, attributes.vitality());
        assertEquals(28.0, attributes.maxHealth());
        assertEquals(2.5, attributes.physicalAttack());
        assertEquals(0.0, attributes.magicAttack());
    }

    @Test
    void swordsmanScalesWithLevel() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.SWORDSMAN, 3);

        assertEquals(11, attributes.strength());
        assertEquals(0, attributes.intelligence());
        assertEquals(8, attributes.vitality());
        assertEquals(36.0, attributes.maxHealth());
        assertEquals(5.5, attributes.physicalAttack());
        assertEquals(0.0, attributes.magicAttack());
    }

    @Test
    void mageLevelOneHasIntelligenceAndLowerVitality() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.MAGE, 1);

        assertEquals(0, attributes.strength());
        assertEquals(5, attributes.intelligence());
        assertEquals(2, attributes.vitality());
        assertEquals(24.0, attributes.maxHealth());
        assertEquals(0.0, attributes.physicalAttack());
        assertEquals(2.5, attributes.magicAttack());
    }

    @Test
    void mageScalesWithLevel() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.MAGE, 3);

        assertEquals(0, attributes.strength());
        assertEquals(11, attributes.intelligence());
        assertEquals(4, attributes.vitality());
        assertEquals(28.0, attributes.maxHealth());
        assertEquals(0.0, attributes.physicalAttack());
        assertEquals(5.5, attributes.magicAttack());
    }

    @Test
    void levelBelowOneIsClampedToOne() {
        RpgAttributes attributes = AttributeService.calculate(RpgClass.SWORDSMAN, -5);

        assertEquals(5, attributes.strength());
        assertEquals(4, attributes.vitality());
    }
}
