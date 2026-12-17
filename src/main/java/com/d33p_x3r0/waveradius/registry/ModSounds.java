package com.d33p_x3r0.waveradius.registry;

import com.d33p_x3r0.waveradius.WaveRadiusMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, WaveRadiusMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> RADAR_PING = SOUNDS.register(
            "radar_ping",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(WaveRadiusMod.MOD_ID, "radar_ping")
            )
    );

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}