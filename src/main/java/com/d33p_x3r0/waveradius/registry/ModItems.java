package com.d33p_x3r0.waveradius.registry;

import com.d33p_x3r0.waveradius.WaveRadiusMod;
import com.d33p_x3r0.waveradius.item.WaveRadarItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(WaveRadiusMod.MOD_ID);

    public static final DeferredItem<Item> WAVE_RADAR = ITEMS.register(
            "wave_radar",
            () -> new WaveRadarItem(new Item.Properties().stacksTo(1))
    );

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}