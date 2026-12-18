package com.d33p_x3r0.waveradius.client;

import com.d33p_x3r0.waveradius.config.RadarConfig;
import com.d33p_x3r0.waveradius.registry.ModItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class RadarScanner {

    private static Set<ResourceLocation> cachedTriggerIds = null;
    private static final RandomSource RANDOM = RandomSource.create();

    public static void invalidateCache() {
        cachedTriggerIds = null;
    }

    public static boolean hasRadar(Player player) {
        Set<ResourceLocation> triggerIds = collectTriggerIds();

        for (ItemStack stack : player.getInventory().items) {
            if (isTriggerItem(stack, triggerIds)) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isTriggerItem(stack, triggerIds)) {
                return true;
            }
        }
        return false;
    }

    private static Set<ResourceLocation> collectTriggerIds() {
        if (cachedTriggerIds != null) {
            return cachedTriggerIds;
        }
        Set<ResourceLocation> ids = new HashSet<>();
        ids.add(ModItems.WAVE_RADAR.getId());

        for (String raw : RadarConfig.EXTRA_TRIGGER_ITEMS.get()) {
            if (raw == null || raw.isEmpty()) continue;
            ResourceLocation id = ResourceLocation.tryParse(raw);
            if (id != null) {
                ids.add(id);
            }
        }
        cachedTriggerIds = Collections.unmodifiableSet(ids);
        return cachedTriggerIds;
    }

    private static boolean isTriggerItem(ItemStack stack, Set<ResourceLocation> triggerIds) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return triggerIds.contains(id);
    }

    public static List<RadarClientState.Blip> scan(
            LocalPlayer player,
            Map<UUID, Vec3> prevRelPositions,
            boolean detect
    ) {
        List<RadarClientState.Blip> result = new ArrayList<>();
        Map<UUID, Vec3> nextPositions = new HashMap<>();
        Vec3 playerPos = player.position();

        double baseRadius = RadarConfig.BASE_RADIUS.get();
        double exponent = RadarConfig.RADIUS_EXPONENT.get();

        RadarConfig.SpeedMode speedMode = RadarConfig.getSpeedMode();
        double thresholdPerPulse = RadarConfig.MOVEMENT_THRESHOLD.get();
        double referencePerPulse = RadarConfig.SPEED_REFERENCE.get();
        double thresholdBps = RadarConfig.MOVEMENT_THRESHOLD_BPS.get();
        double referenceBps = RadarConfig.SPEED_REFERENCE_BPS.get();
        double pulseSeconds = Math.max(0.05, RadarConfig.PULSE_INTERVAL.get() / 20.0);

        boolean errorEnabled = RadarConfig.isErrorEnabled();
        double errorStrength = RadarConfig.getErrorStrength();

        for (Player target : player.level().players()) {
            if (target == player || target.isSpectator()) {
                continue;
            }

            Vec3 currentRel = target.position().subtract(playerPos);
            double dist2D = Math.sqrt(currentRel.x * currentRel.x + currentRel.z * currentRel.z);
            if (dist2D > baseRadius) {
                continue;
            }

            nextPositions.put(target.getUUID(), currentRel);

            if (!detect) {
                continue;
            }

            Vec3 prevRel = prevRelPositions.get(target.getUUID());
            if (prevRel == null) {
                continue;
            }

            double rawD = currentRel.distanceTo(prevRel);

            double measured;
            double threshold;
            double reference;
            if (speedMode == RadarConfig.SpeedMode.PER_SECOND) {
                measured = rawD / pulseSeconds;
                threshold = thresholdBps;
                reference = referenceBps;
            } else {
                measured = rawD;
                threshold = thresholdPerPulse;
                reference = referencePerPulse;
            }

            if (errorEnabled && errorStrength > 0.0) {
                double noise = (RANDOM.nextDouble() * 2.0 - 1.0) * errorStrength;
                measured *= (1.0 + noise);
            }

            if (measured < threshold) {
                continue;
            }

            double speedFactor = Mth.clamp(measured / Math.max(0.0001, reference), 0.0, 1.0);
            double effectiveRadius = baseRadius * Math.pow(speedFactor, exponent);

            if (errorEnabled && errorStrength > 0.0) {
                double noise = (RANDOM.nextDouble() * 2.0 - 1.0) * errorStrength;
                effectiveRadius *= (1.0 + noise);
            }

            if (dist2D > effectiveRadius) {
                continue;
            }

            result.add(new RadarClientState.Blip(
                    target.getUUID(),
                    target.getX(),
                    target.getY(),
                    target.getZ(),
                    currentRel.x,
                    currentRel.z,
                    currentRel.y,
                    (float) speedFactor
            ));
        }

        prevRelPositions.clear();
        prevRelPositions.putAll(nextPositions);
        return result;
    }
}