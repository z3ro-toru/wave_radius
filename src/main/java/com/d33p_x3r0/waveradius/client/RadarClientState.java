package com.d33p_x3r0.waveradius.client;

import com.d33p_x3r0.waveradius.config.RadarConfig;
import com.d33p_x3r0.waveradius.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public final class RadarClientState {
    public static class Blip {
        public final UUID uuid;
        public final double worldX;
        public final double worldY;
        public final double worldZ;
        public final double snapshotRelX;
        public final double snapshotRelZ;
        public final double snapshotDeltaY;
        public final float speedFactor;

        public Blip(UUID uuid,
                    double worldX, double worldY, double worldZ,
                    double snapshotRelX, double snapshotRelZ, double snapshotDeltaY,
                    float speedFactor) {
            this.uuid = uuid;
            this.worldX = worldX;
            this.worldY = worldY;
            this.worldZ = worldZ;
            this.snapshotRelX = snapshotRelX;
            this.snapshotRelZ = snapshotRelZ;
            this.snapshotDeltaY = snapshotDeltaY;
            this.speedFactor = speedFactor;
        }
    }

    private static final RadarClientState INSTANCE = new RadarClientState();

    public static RadarClientState get() {
        return INSTANCE;
    }

    private final Map<UUID, Vec3> prevRelPositions = new HashMap<>();
    private final Map<UUID, Blip> blips = new HashMap<>();

    private int ticksSinceLastPulse = 0;
    private boolean wasActive = false;
    private boolean radarPresent = false;
    private ResourceKey<Level> lastDimension = null;

    private RadarClientState() {
    }

    public Map<UUID, Blip> getBlips() {
        return blips;
    }

    public int getTicksSinceLastPulse() {
        return ticksSinceLastPulse;
    }

    public boolean isRadarPresent() {
        return radarPresent;
    }

    public void reset() {
        prevRelPositions.clear();
        blips.clear();
        ticksSinceLastPulse = 0;
        wasActive = false;
        radarPresent = false;
        lastDimension = null;
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;

        if (player == null || level == null) {
            reset();
            return;
        }

        if (mc.isPaused()) {
            return;
        }

        if (lastDimension != null && !lastDimension.equals(level.dimension())) {
            prevRelPositions.clear();
            blips.clear();
            ticksSinceLastPulse = 0;
            wasActive = false;
        }
        lastDimension = level.dimension();

        radarPresent = RadarScanner.hasRadar(player);

        if (!radarPresent) {
            if (wasActive || !blips.isEmpty()) {
                reset();
                lastDimension = level.dimension();
            }
            return;
        }

        if (!wasActive) {
            wasActive = true;
            ticksSinceLastPulse = 0;
            prevRelPositions.clear();
            blips.clear();
            // Тихий скан: заполняем историю позиций, но не показываем цели и не играем звук.
            RadarScanner.scan(player, prevRelPositions, false);
        }

        ticksSinceLastPulse++;

        int interval = RadarConfig.PULSE_INTERVAL.get();
        if (ticksSinceLastPulse >= interval) {
            ticksSinceLastPulse = 0;
            performPulse(player);
        }
    }

    private void performPulse(LocalPlayer player) {
        List<Blip> found = RadarScanner.scan(player, prevRelPositions, true);
        blips.clear();
        for (Blip b : found) {
            blips.put(b.uuid, b);
        }

        boolean shouldPlaySound = RadarConfig.SOUND_ENABLED.get()
                && (!RadarConfig.SOUND_ONLY_WHEN_TARGETS.get() || !found.isEmpty());

        if (shouldPlaySound && player.level() instanceof ClientLevel clientLevel) {
            clientLevel.playLocalSound(
                    player.getX(), player.getY(), player.getZ(),
                    ModSounds.RADAR_PING.get(),
                    SoundSource.PLAYERS,
                    RadarConfig.SOUND_VOLUME.get().floatValue(),
                    RadarConfig.SOUND_PITCH.get().floatValue(),
                    false
            );
        }
    }
}