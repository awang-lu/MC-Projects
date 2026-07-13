package com.awang.rpgcore;

import com.awang.rpgcore.data.ModAttachments;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(RPGCore.MOD_ID)
public class RPGCore {
    public static final String MOD_ID = "rpgcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RPGCore(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Loading RPGCore");
        ModAttachments.register(modEventBus);
    }
}
