package com.awang.rpgcore.attributes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RpgHealthServiceTest {
    @Test
    void vanillaBaseHealthReturnsZeroModifier() {
        assertEquals(0.0, RpgHealthService.maxHealthModifierAmount(20.0));
    }

    @Test
    void higherThanBaseReturnsDifference() {
        assertEquals(8.0, RpgHealthService.maxHealthModifierAmount(28.0));
    }

    @Test
    void belowBaseHealthReturnsZeroModifier() {
        assertEquals(0.0, RpgHealthService.maxHealthModifierAmount(10.0));
    }
}
