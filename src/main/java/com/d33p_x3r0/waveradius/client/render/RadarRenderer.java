package com.d33p_x3r0.waveradius.client.render;

import com.d33p_x3r0.waveradius.client.RadarClientState;
import com.d33p_x3r0.waveradius.config.RadarConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class RadarRenderer {

    public static void renderBlips(
            GuiGraphics g, int hudRadius,
            int ticksSincePulse, int pulseInterval,
            float playerYawDeg, boolean rotateWithPlayer,
            double playerX, double playerY, double playerZ
    ) {
        RadarClientState state = RadarClientState.get();
        if (state.getBlips().isEmpty()) {
            return;
        }

        double worldRange = RadarConfig.getEffectiveRange();
        float scale = (float) (hudRadius / worldRange);

        float fade = 1.0f - Mth.clamp(ticksSincePulse / (float) Math.max(1, pulseInterval), 0.0f, 1.0f);
        if (fade <= 0.01f) {
            return;
        }

        float neutral = RadarConfig.BLIP_HEIGHT_NEUTRAL.get().floatValue();
        float heightRange = RadarConfig.BLIP_HEIGHT_RANGE.get().floatValue();
        float baseSize = RadarConfig.BLIP_SIZE_BASE.get().floatValue();
        float aboveFactor = RadarConfig.BLIP_SIZE_ABOVE_FACTOR.get().floatValue();
        float belowFactor = RadarConfig.BLIP_SIZE_BELOW_FACTOR.get().floatValue();
        boolean haloEnabled = RadarConfig.HALO_ENABLED.get();
        RadarConfig.BlipMode blipMode = RadarConfig.getBlipMode();

        double yawRad = Math.toRadians(playerYawDeg);
        double sinYaw = Math.sin(yawRad);
        double cosYaw = Math.cos(yawRad);

        for (RadarClientState.Blip blip : state.getBlips().values()) {
            double relX;
            double relZ;
            double deltaY;

            if (blipMode == RadarConfig.BlipMode.LIVE) {
                relX = blip.worldX - playerX;
                relZ = blip.worldZ - playerZ;
                deltaY = blip.worldY - playerY;
            } else {
                relX = blip.snapshotRelX;
                relZ = blip.snapshotRelZ;
                deltaY = blip.snapshotDeltaY;
            }

            double screenX;
            double screenY;
            if (rotateWithPlayer) {
                double right = -(relX * cosYaw + relZ * sinYaw);
                double forward = -relX * sinYaw + relZ * cosYaw;
                screenX = right;
                screenY = -forward;
            } else {
                screenX = relX;
                screenY = relZ;
            }

            double dist = Math.sqrt(screenX * screenX + screenY * screenY);
            if (dist > worldRange && dist > 0.0) {
                double clampFactor = (worldRange * 0.98) / dist;
                screenX *= clampFactor;
                screenY *= clampFactor;
            }

            float bx = (float) (screenX * scale);
            float bz = (float) (screenY * scale);

            float dy = (float) deltaY;
            float absY = Math.abs(dy);

            float tY = Mth.clamp((absY - neutral) / Math.max(1.0f, heightRange - neutral), 0.0f, 1.0f);

            float hue;
            float saturation;
            if (absY < neutral) {
                hue = 0.33f;
                saturation = 0.65f;
            } else if (dy > 0) {
                hue = 0.33f - 0.33f * tY;
                saturation = 0.65f + 0.35f * tY;
            } else {
                hue = 0.33f + 0.45f * tY;
                saturation = 0.65f + 0.35f * tY;
            }

            int rgb = Mth.hsvToRgb(hue, saturation, 1.0f) & 0xFFFFFF;
            int alpha = (int) (fade * 255.0f);
            int color = (alpha << 24) | rgb;

            float sizeFactor = 1.0f;
            if (dy > neutral) {
                sizeFactor = 1.0f + (aboveFactor - 1.0f) * tY;
            } else if (dy < -neutral) {
                sizeFactor = 1.0f + (belowFactor - 1.0f) * tY;
            }

            float radius = Math.max(0.8f, (baseSize * sizeFactor) * 0.5f);

            float distPx = (float) Math.sqrt(bx * bx + bz * bz);
            float maxRadius = Math.max(0.5f, hudRadius - 0.5f - distPx);
            radius = Math.min(radius, maxRadius);

            if (haloEnabled && blip.speedFactor > 0.05f) {
                float speedSq = blip.speedFactor * blip.speedFactor;
                float haloRadius = radius + 2.0f + radius * 1.2f * speedSq;
                float maxHaloRadius = Math.max(0f, hudRadius - 0.5f - distPx);
                haloRadius = Math.min(haloRadius, maxHaloRadius);
                if (haloRadius > 0.5f) {
                    int haloAlpha = Mth.clamp((int) (fade * 140.0f * blip.speedFactor), 0, 255);
                    int haloColor = (haloAlpha << 24) | 0xC8C8C8;
                    fillCircleOutline(g, bx, bz, haloRadius, 1.2f, haloColor);
                }
            }

            fillCircle(g, bx, bz, radius, color);
        }
    }

    public static void fillCircle(GuiGraphics g, float cx, float cy, float radius, int color) {
        if (radius <= 0) return;
        int minY = (int) Math.floor(cy - radius);
        int maxY = (int) Math.ceil(cy + radius);
        float r2 = radius * radius;

        for (int y = minY; y <= maxY; y++) {
            float dy = (y + 0.5f) - cy;
            float dxSq = r2 - dy * dy;
            if (dxSq < 0) continue;
            float dx = (float) Math.sqrt(dxSq);
            int minX = (int) Math.ceil(cx - dx - 0.5f);
            int maxX = (int) Math.floor(cx + dx - 0.5f) + 1;
            if (maxX > minX) {
                g.fill(minX, y, maxX, y + 1, color);
            }
        }
    }

    public static void fillCircleOutline(GuiGraphics g, float cx, float cy, float radius, float thickness, int color) {
        if (radius <= 0 || thickness <= 0) return;
        int minY = (int) Math.floor(cy - radius);
        int maxY = (int) Math.ceil(cy + radius);
        float outer2 = radius * radius;
        float innerR = Math.max(0.0f, radius - thickness);
        float inner2 = innerR * innerR;

        for (int y = minY; y <= maxY; y++) {
            float dy = (y + 0.5f) - cy;
            float outerDxSq = outer2 - dy * dy;
            if (outerDxSq < 0) continue;
            float outerDx = (float) Math.sqrt(outerDxSq);
            int leftOuter = (int) Math.ceil(cx - outerDx - 0.5f);
            int rightOuter = (int) Math.floor(cx + outerDx - 0.5f) + 1;

            float innerDxSq = inner2 - dy * dy;
            if (innerDxSq > 0) {
                float innerDx = (float) Math.sqrt(innerDxSq);
                int leftInner = (int) Math.ceil(cx - innerDx - 0.5f);
                int rightInner = (int) Math.floor(cx + innerDx - 0.5f) + 1;

                if (leftInner > leftOuter) g.fill(leftOuter, y, leftInner, y + 1, color);
                if (rightOuter > rightInner) g.fill(rightInner, y, rightOuter, y + 1, color);
            } else {
                if (rightOuter > leftOuter) g.fill(leftOuter, y, rightOuter, y + 1, color);
            }
        }
    }
}