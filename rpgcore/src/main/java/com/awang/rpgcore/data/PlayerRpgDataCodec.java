package com.awang.rpgcore.data;

import com.awang.rpgcore.profession.RpgClass;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Holds the {@link PlayerRpgData} codec in a pure-Java class so it can be
 * tested on the JUnit classpath without the full NeoForge/Minecraft stack.
 * The serialization codec only depends on {@code com.mojang.serialization}
 * (datafixerupper), {@link PlayerRpgData} and {@link RpgClass}.
 *
 * <p>Phase 3 saves that predate the mana fields decode safely because both
 * {@code currentMana} and {@code manaInitialized} are optional with defaults
 * {@code 0} and {@code false}. The {@code manaInitialized} flag distinguishes
 * a legitimate exhausted mana pool ({@code true}) from legacy data that has
 * never been initialized ({@code false}).
 */
final class PlayerRpgDataCodec {
    private PlayerRpgDataCodec() {
    }

    static final MapCodec<PlayerRpgData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("level", 1).forGetter(PlayerRpgData::level),
            Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerRpgData::xp),
            Codec.INT.optionalFieldOf("totalXp", 0).forGetter(PlayerRpgData::totalXp),
            Codec.STRING.optionalFieldOf("rpgClass", RpgClass.NONE.id()).forGetter(data -> data.rpgClass().id()),
            Codec.INT.optionalFieldOf("currentMana", 0).forGetter(PlayerRpgData::currentMana),
            Codec.BOOL.optionalFieldOf("manaInitialized", false).forGetter(PlayerRpgData::manaInitialized)
    ).apply(instance, (level, xp, totalXp, rpgClassId, currentMana, manaInitialized) ->
            new PlayerRpgData(level, xp, totalXp, RpgClass.fromId(rpgClassId), currentMana, manaInitialized)));
}
