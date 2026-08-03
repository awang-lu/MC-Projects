package com.awang.rpgcore.data;

import com.awang.rpgcore.profession.RpgClass;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerRpgDataCodecTest {

    private static final com.mojang.serialization.Codec<PlayerRpgData> CODEC =
            PlayerRpgDataCodec.MAP_CODEC.codec();

    @Test
    void decodesPhase3DataWithoutManaFields() {
        // A real Phase 3 save JSON: no currentMana / manaInitialized keys.
        com.google.gson.JsonObject json = new com.google.gson.JsonObject();
        json.addProperty("level", 5);
        json.addProperty("xp", 120);
        json.addProperty("totalXp", 620);
        json.addProperty("rpgClass", "mage");

        var result = CODEC.parse(JsonOps.INSTANCE, json);
        var data = result.getOrThrow();

        assertEquals(5, data.level());
        assertEquals(120, data.xp());
        assertEquals(620, data.totalXp());
        assertEquals(RpgClass.MAGE, data.rpgClass());
        assertEquals(0, data.currentMana());
        assertEquals(false, data.manaInitialized());
    }

    @Test
    void decodesPhase3DataWithSwordsmanClassAndNoManaFields() {
        com.google.gson.JsonObject json = new com.google.gson.JsonObject();
        json.addProperty("level", 3);
        json.addProperty("xp", 0);
        json.addProperty("totalXp", 300);
        json.addProperty("rpgClass", "swordsman");

        var data = CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();

        assertEquals(RpgClass.SWORDSMAN, data.rpgClass());
        assertEquals(0, data.currentMana());
        assertEquals(false, data.manaInitialized());
    }

    @Test
    void roundTripsLegitimateZeroManaWithInitializedFlag() {
        PlayerRpgData data = new PlayerRpgData(4, 50, 650, RpgClass.MAGE, 0, true);

        var encoded = CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
        var decoded = CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();

        assertEquals(0, decoded.currentMana());
        assertEquals(true, decoded.manaInitialized());
    }

    @Test
    void roundTripsPositiveCurrentMana() {
        PlayerRpgData data = new PlayerRpgData(6, 100, 1000, RpgClass.MAGE, 30, true);

        var encoded = CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
        var decoded = CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();

        assertEquals(6, decoded.level());
        assertEquals(RpgClass.MAGE, decoded.rpgClass());
        assertEquals(30, decoded.currentMana());
        assertEquals(true, decoded.manaInitialized());
    }

    @Test
    void roundTripsUninitializedZeroMana() {
        // manaInitialized=false with currentMana=0 must survive a round-trip unchanged.
        PlayerRpgData data = new PlayerRpgData(1, 0, 0, RpgClass.NONE, 0, false);

        var encoded = CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
        var decoded = CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();

        assertEquals(0, decoded.currentMana());
        assertEquals(false, decoded.manaInitialized());
        assertEquals(RpgClass.NONE, decoded.rpgClass());
    }
}
