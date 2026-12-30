package ru.romych.vapormotion;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VaporMotion implements ModInitializer {
    public static final String MOD_ID = "vapormotion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModSounds.initialize();
        ModItems.initialize();
        LOGGER.info("VaporMotion loaded: refined hand poses, inhale audio and optimized smoke are ready.");
    }
}
