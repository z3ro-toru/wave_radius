package com.d33p_x3r0.waveradius.client.hud;

import com.d33p_x3r0.waveradius.client.RadarClientState;
import com.d33p_x3r0.waveradius.client.render.RadarRenderer;
import com.d33p_x3r0.waveradius.config.RadarConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.util.Mth;

import java.util.Locale;

public class RadarHudLayer implements LayeredDraw.Layer {

    private static final int BASE_HUD_RADIUS = 42;
    private static final float BG_PADDING = 4.0f;
    private static final int MARGIN = 16;
    private static final float CARDINAL_OFFSET = 8.5f;
    private static final float CARDINAL_TEXT_SCALE = 0.85f;
    private static final float CARDINAL_TEXT_PADDING = 4.5f;
    private static final float LABEL_TEXT_SCALE = 0.75f;

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        RadarClientState state = RadarClientState.get();

        if (mc.player == null
                || mc.player.isSpectator()
                || mc.player.isDeadOrDying()
                || !state.isRadarPresent()) {
            return;
        }

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        float hudScale = RadarConfig.HUD_SCALE.get().floatValue();
        boolean showCardinals = RadarConfig.SHOW_CARDINALS.get();

        float fullLocalRadius = BASE_HUD_RADIUS + BG_PADDING;
        if (showCardinals) {
            float cardinalExtent = BASE_HUD_RADIUS + CARDINAL_OFFSET + CARDINAL_TEXT_PADDING;
            fullLocalRadius = Math.max(fullLocalRadius, cardinalExtent);
        }

        int physicalFull = (int) Math.ceil(fullLocalRadius * hudScale);

        int offsetX = RadarConfig.getHudOffsetX();
        int offsetY = RadarConfig.getHudOffsetY();
        RadarConfig.HudCorner corner = RadarConfig.getHudCorner();

        int desiredCx;
        int desiredCy;
        switch (corner) {
            case TOP_LEFT -> {
                desiredCx = physicalFull + MARGIN + offsetX;
                desiredCy = physicalFull + MARGIN + offsetY;
            }
            case BOTTOM_RIGHT -> {
                desiredCx = screenWidth - physicalFull - MARGIN + offsetX;
                desiredCy = screenHeight - physicalFull - MARGIN + offsetY;
            }
            case BOTTOM_LEFT -> {
                desiredCx = physicalFull + MARGIN + offsetX;
                desiredCy = screenHeight - physicalFull - MARGIN + offsetY;
            }
            case TOP_RIGHT -> {
                desiredCx = screenWidth - physicalFull - MARGIN + offsetX;
                desiredCy = physicalFull + MARGIN + offsetY;
            }
            default -> {
                desiredCx = screenWidth - physicalFull - MARGIN + offsetX;
                desiredCy = physicalFull + MARGIN + offsetY;
            }
        }

        int cx = clampCenter(desiredCx, physicalFull, screenWidth);
        int cy = clampCenter(desiredCy, physicalFull, screenHeight);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(cx, cy, 0);
        guiGraphics.pose().scale(hudScale, hudScale, 1.0f);

        RadarRenderer.fillCircle(guiGraphics, 0f, 0f, BASE_HUD_RADIUS + BG_PADDING, 0x88000000);

        int ringCount = RadarConfig.getRingCount();
        for (int i = 1; i <= ringCount; i++) {
            float fraction = (float) i / ringCount;
            float ringRadius = BASE_HUD_RADIUS * fraction;
            boolean isOuter = (i == ringCount);
            float thickness = isOuter ? 1.2f : 1.0f;
            int color = isOuter ? 0x33FFFFFF : 0x22FFFFFF;
            RadarRenderer.fillCircleOutline(guiGraphics, 0f, 0f, ringRadius, thickness, color);
        }

        double effectiveRange = RadarConfig.getEffectiveRange();
        Font font = mc.font;
        for (int i = 1; i <= ringCount; i++) {
            float fraction = (float) i / ringCount;
            int ringY = Math.round(BASE_HUD_RADIUS * fraction);
            double labelDist = effectiveRange * i / ringCount;
            drawRingLabel(guiGraphics, font, 0, ringY, labelDist);
        }

        if (showCardinals) {
            drawCardinals(guiGraphics, font, BASE_HUD_RADIUS, mc.player.getYRot(), RadarConfig.ROTATE_WITH_PLAYER.get());
        }

        int ticksSince = state.getTicksSinceLastPulse();
        int interval = RadarConfig.PULSE_INTERVAL.get();
        int waveDuration = Math.min(15, interval);
        if (ticksSince < waveDuration) {
            float progress = ticksSince / (float) waveDuration;
            float waveR = progress * BASE_HUD_RADIUS;
            int alpha = (int) ((1.0f - progress) * 110);
            int color = (alpha << 24) | 0x00FFAA;
            RadarRenderer.fillCircleOutline(guiGraphics, 0f, 0f, waveR, 1.5f, color);
        }

        RadarRenderer.renderBlips(
                guiGraphics, BASE_HUD_RADIUS, ticksSince, interval,
                mc.player.getYRot(), RadarConfig.ROTATE_WITH_PLAYER.get(),
                mc.player.getX(), mc.player.getY(), mc.player.getZ()
        );

        RadarRenderer.fillCircle(guiGraphics, 0f, 0f, 2.5f, 0xFF00FF88);

        guiGraphics.pose().popPose();
    }

    private static int clampCenter(int desired, int halfExtent, int screenSize) {
        if (halfExtent * 2 > screenSize) {
            return screenSize / 2;
        }
        return Mth.clamp(desired, halfExtent, screenSize - halfExtent);
    }

    private static void drawCardinals(GuiGraphics g, Font font, int hudRadius, float playerYawDeg, boolean rotateWithPlayer) {
        String[] names = {"N", "E", "S", "W"};
        double[][] worldDirs = {
                {0.0, -1.0},
                {1.0, 0.0},
                {0.0, 1.0},
                {-1.0, 0.0}
        };

        double yawRad = Math.toRadians(playerYawDeg);
        double sinYaw = Math.sin(yawRad);
        double cosYaw = Math.cos(yawRad);

        for (int i = 0; i < 4; i++) {
            double relX = worldDirs[i][0];
            double relZ = worldDirs[i][1];

            double sx;
            double sy;
            if (rotateWithPlayer) {
                double right = -(relX * cosYaw + relZ * sinYaw);
                double forward = -relX * sinYaw + relZ * cosYaw;
                sx = right;
                sy = -forward;
            } else {
                sx = relX;
                sy = relZ;
            }

            for (float t = hudRadius - 2.0f; t <= hudRadius + 2.0f; t += 1.0f) {
                RadarRenderer.fillCircle(g, (float) (sx * t), (float) (sy * t), 1.1f, 0xCCFFFFFF);
            }

            float labelRadius = hudRadius + CARDINAL_OFFSET;
            g.pose().pushPose();
            g.pose().translate((float) (sx * labelRadius), (float) (sy * labelRadius), 0);
            g.pose().scale(CARDINAL_TEXT_SCALE, CARDINAL_TEXT_SCALE, 1.0f);
            String text = names[i];
            int width = font.width(text);
            g.drawString(font, text, -width / 2, -font.lineHeight / 2, 0xFFFFFFFF, true);
            g.pose().popPose();
        }
    }

    private static void drawRingLabel(GuiGraphics g, Font font, int cx, int ringY, double distance) {
        String text = formatDistance(distance);

        g.pose().pushPose();
        g.pose().translate(cx, ringY, 0);
        g.pose().scale(LABEL_TEXT_SCALE, LABEL_TEXT_SCALE, 1.0f);

        int width = font.width(text);
        g.drawString(font, text, -width / 2, -font.lineHeight / 2, 0xA8FFFFFF, true);

        g.pose().popPose();
    }

    private static String formatDistance(double dist) {
        if (dist >= 1.0) {
            return String.valueOf(Math.round(dist));
        }
        return String.format(Locale.ROOT, "%.1f", dist);
    }
}