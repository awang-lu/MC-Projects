package com.awang.rpgcore.data;

import com.awang.rpgcore.RPGCore;
import com.awang.rpgcore.profession.RpgClass;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private static final MapCodec<PlayerRpgData> PLAYER_RPG_DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("level", 1).forGetter(PlayerRpgData::level),
            Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerRpgData::xp),
            Codec.INT.optionalFieldOf("totalXp", 0).forGetter(PlayerRpgData::totalXp),
            Codec.STRING.optionalFieldOf("rpgClass", RpgClass.NONE.id()).forGetter(data -> data.rpgClass().id())
    ).apply(instance, (level, xp, totalXp, rpgClassId) ->
            new PlayerRpgData(level, xp, totalXp, RpgClass.fromId(rpgClassId))));

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RPGCore.MOD_ID);

    public static final Supplier<AttachmentType<PlayerRpgData>> PLAYER_RPG_DATA =
            ATTACHMENT_TYPES.register("player_rpg_data", () -> AttachmentType.builder(PlayerRpgData::new)
                    .serialize(PLAYER_RPG_DATA_CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
