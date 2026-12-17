package com.d33p_x3r0.waveradius.item;

import com.d33p_x3r0.waveradius.config.RadarConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;
import java.util.Locale;

public class WaveRadarItem extends Item {
    public WaveRadarItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        tooltipComponents.add(Component.translatable("tooltip.waveradius.wave_radar.description")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.waveradius.wave_radar.hint")
                .withStyle(ChatFormatting.DARK_GRAY));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            double radius = RadarConfig.BASE_RADIUS.get();
            double seconds = RadarConfig.PULSE_INTERVAL.get() / 20.0;

            String radiusText = Math.abs(radius - Math.round(radius)) < 0.05
                    ? String.valueOf(Math.round(radius))
                    : String.format(Locale.ROOT, "%.1f", radius);
            String secondsText = String.format(Locale.ROOT, "%.1f", seconds);

            tooltipComponents.add(Component.translatable(
                    "tooltip.waveradius.wave_radar.stats", radiusText, secondsText
            ).withStyle(ChatFormatting.AQUA));
        }
    }
}