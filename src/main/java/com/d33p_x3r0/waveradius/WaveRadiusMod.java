/*
 * Copyright (C) 2026 d33p_x3r0
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.d33p_x3r0.waveradius;

import com.d33p_x3r0.waveradius.client.RadarScanner;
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
import net.neoforged.fml.event.config.ModConfigEvent;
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
        modEventBus.addListener(this::onConfigReload);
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

    private void onConfigReload(ModConfigEvent event) {
        if (MOD_ID.equals(event.getConfig().getModId())) {
            RadarScanner.invalidateCache();
        }
    }
}