package ru.romych.vapormotion;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    public static final Identifier VAPOR_INHALE_ID = Identifier.fromNamespaceAndPath(
            VaporMotion.MOD_ID, "vapor_inhale");
    public static final SoundEvent VAPOR_INHALE = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            VAPOR_INHALE_ID,
            SoundEvent.createVariableRangeEvent(VAPOR_INHALE_ID)
    );

    private ModSounds() {
    }

    public static void initialize() {
        // Загрузка класса регистрирует звуковое событие.
    }
}
