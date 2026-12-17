package com.d33p_x3r0.waveradius.client;

import com.d33p_x3r0.waveradius.config.RadarConfig;
import com.d33p_x3r0.waveradius.registry.ModItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class RadarScanner {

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
        Set<ResourceLocation> ids = new HashSet<>();
        ids.add(ModItems.WAVE_RADAR.getId());

        for (String raw : RadarConfig.EXTRA_TRIGGER_ITEMS.get()) {
            if (raw == null || raw.isEmpty()) continue;
            ResourceLocation id = ResourceLocation.tryParse(raw);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }

    private static boolean isTriggerItem(ItemStack stack, Set<ResourceLocation> triggerIds) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return triggerIds.contains(id);
    }

    public static List<RadarClientState.Blip> scan(LocalPlayer player, Map<UUID, Vec3> prevRelPositions) {
        List<RadarClientState.Blip> result = new ArrayList<>();
        Vec3 playerPos = player.position();

        double baseRadius = RadarConfig.BASE_RADIUS.get();
        double threshold = RadarConfig.MOVEMENT_THRESHOLD.get();
        double speedReference = RadarConfig.SPEED_REFERENCE.get();
        double exponent = RadarConfig.RADIUS_EXPONENT.get();

        for (Player target : player.level().players()) {
            if (target == player || target.isSpectator()) {
                continue;
            }

            Vec3 currentRel = target.position().subtract(playerPos);
            Vec3 prevRel = prevRelPositions.get(target.getUUID());
            prevRelPositions.put(target.getUUID(), currentRel);

            double dist2D = Math.sqrt(currentRel.x * currentRel.x + currentRel.z * currentRel.z);
            if (dist2D > baseRadius) {
                continue;
            }

            double d;
            if (prevRel == null) {
                d = speedReference;
            } else {
                d = currentRel.distanceTo(prevRel);
            }

            if (d < threshold) {
                continue;
            }

            double speedFactor = Mth.clamp(d / speedReference, 0.0, 1.0);
            double effectiveRadius = baseRadius * Math.pow(speedFactor, exponent);

            if (dist2D > effectiveRadius) {
                continue;
            }

            double deltaY = currentRel.y;
            result.add(new RadarClientState.Blip(
                    target.getUUID(),
                    currentRel.x,
                    currentRel.z,
                    deltaY,
                    (float) speedFactor
            ));
        }

        return result;
    }
}