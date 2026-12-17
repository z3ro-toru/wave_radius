package com.d33p_x3r0.waveradius;

import com.d33p_x3r0.waveradius.client.hud.RadarHudLayer;
import com.d33p_x3r0.waveradius.config.RadarConfig;
import com.d33p_x3r0.waveradius.registry.ModItems;
import com.d33p_x3r0.waveradius.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(WaveRadiusMod.MOD_ID)
public class WaveRadiusMod {
    public static final String MOD_ID = "waveradius";

    public WaveRadiusMod(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.register(modEventBus);
        ModSounds.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.CLIENT, RadarConfig.SPEC);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }

        modEventBus.addListener(this::addCreativeTab);
        modEventBus.addListener(this::registerGuiLayers);
    }

    private void addCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.WAVE_RADAR.get());
        }
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "radar"),
                new RadarHudLayer()
        );
    }
}