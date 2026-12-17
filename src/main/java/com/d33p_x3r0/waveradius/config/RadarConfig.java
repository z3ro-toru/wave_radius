package com.d33p_x3r0.waveradius.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Locale;

public class RadarConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue BASE_RADIUS;
    public static final ModConfigSpec.IntValue PULSE_INTERVAL;
    public static final ModConfigSpec.DoubleValue MOVEMENT_THRESHOLD;
    public static final ModConfigSpec.DoubleValue SPEED_REFERENCE;
    public static final ModConfigSpec.DoubleValue RADIUS_EXPONENT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_TRIGGER_ITEMS;

    public static final ModConfigSpec.DoubleValue BLIP_SIZE_BASE;
    public static final ModConfigSpec.DoubleValue BLIP_HEIGHT_RANGE;
    public static final ModConfigSpec.DoubleValue BLIP_SIZE_ABOVE_FACTOR;
    public static final ModConfigSpec.DoubleValue BLIP_SIZE_BELOW_FACTOR;
    public static final ModConfigSpec.DoubleValue BLIP_HEIGHT_NEUTRAL;
    public static final ModConfigSpec.BooleanValue HALO_ENABLED;
    public static final ModConfigSpec.BooleanValue ROTATE_WITH_PLAYER;

    public static final ModConfigSpec.ConfigValue<String> HUD_CORNER;
    public static final ModConfigSpec.ConfigValue<String> HUD_OFFSET_X;
    public static final ModConfigSpec.ConfigValue<String> HUD_OFFSET_Y;
    public static final ModConfigSpec.DoubleValue HUD_SCALE;
    public static final ModConfigSpec.DoubleValue DISPLAY_RANGE;
    public static final ModConfigSpec.BooleanValue SHOW_CARDINALS;

    public static final ModConfigSpec.BooleanValue SOUND_ENABLED;
    public static final ModConfigSpec.DoubleValue SOUND_VOLUME;
    public static final ModConfigSpec.DoubleValue SOUND_PITCH;
    public static final ModConfigSpec.BooleanValue SOUND_ONLY_WHEN_TARGETS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("radar");
        BASE_RADIUS = builder
                .comment("Максимальный радиус импульса в блоках.")
                .defineInRange("baseRadius", 128, 4.0, 256.0);
        PULSE_INTERVAL = builder
                .comment("Интервал между импульсами в тиках (20 тиков = 1 сек).")
                .defineInRange("pulseInterval", 120, 10, 1200);
        MOVEMENT_THRESHOLD = builder
                .comment("Минимальное относительное смещение (в блоках за импульс), чтобы цель считалась движущейся.")
                .defineInRange("movementThreshold", 0.1, 0.0, 10.0);
        SPEED_REFERENCE = builder
                .comment("Смещение за импульс, при котором effectiveRadius достигает baseRadius. 17 ~ бег.")
                .defineInRange("speedReference", 17.0, 1.0, 100.0);
        RADIUS_EXPONENT = builder
                .comment("Степень геометрического масштабирования радиуса. 2.0 = хардкор, 1.5 = мягче.")
                .defineInRange("radiusExponent", 2.0, 1.0, 4.0);
        EXTRA_TRIGGER_ITEMS = builder
                .comment("Дополнительные ID предметов (namespace:path), которые тоже активируют HUD радара.")
                .defineListAllowEmpty(
                        "extraTriggerItems",
                        List.of("pulseradar:pulse_radar"),
                        () -> "",
                        o -> o instanceof String s && (s.isEmpty() || ResourceLocation.tryParse(s) != null)
                );
        builder.pop();

        builder.push("visual");
        BLIP_SIZE_BASE = builder
                .comment("Базовый (медианный) диаметр точки в пикселях.")
                .defineInRange("blipSizeBase", 5.0, 2.0, 20.0);
        BLIP_HEIGHT_RANGE = builder
                .comment("|ΔY|, при котором цвет/размер упирается в максимум.")
                .defineInRange("blipHeightRange", 32.0, 4.0, 256.0);
        BLIP_SIZE_ABOVE_FACTOR = builder
                .comment("Множитель размера при максимальном превышении цели.")
                .defineInRange("blipSizeAboveFactor", 1.6, 1.0, 4.0);
        BLIP_SIZE_BELOW_FACTOR = builder
                .comment("Множитель размера при максимальном понижении цели.")
                .defineInRange("blipSizeBelowFactor", 0.4, 0.1, 1.0);
        BLIP_HEIGHT_NEUTRAL = builder
                .comment("|ΔY| меньше этого значения считается нейтральной высотой.")
                .defineInRange("blipHeightNeutral", 3.0, 0.0, 16.0);
        HALO_ENABLED = builder
                .comment("Показывать ли кольцо скорости вокруг быстрых целей.")
                .define("haloEnabled", true);
        ROTATE_WITH_PLAYER = builder
                .comment("Поворачивать радар так, чтобы верх совпадал с направлением взгляда игрока.")
                .define("rotateWithPlayer", true);
        builder.pop();

        builder.push("hud");
        HUD_CORNER = builder
                .comment("Угол экрана: TOP_RIGHT, TOP_LEFT, BOTTOM_RIGHT, BOTTOM_LEFT")
                .define("hudCorner", "TOP_RIGHT");
        HUD_OFFSET_X = builder
                .comment("Сдвиг по X в пикселях (целое число, например 0 или -110).")
                .define("hudOffsetX", "0");
        HUD_OFFSET_Y = builder
                .comment("Сдвиг по Y в пикселях (целое число, например 0 или 50).")
                .define("hudOffsetY", "0");
        HUD_SCALE = builder
                .comment("Масштаб виджета радара на экране.")
                .defineInRange("hudScale", 1.0, 0.5, 2.5);
        DISPLAY_RANGE = builder
                .comment("Радиус мира, отображаемый на HUD. 0 = равен baseRadius.")
                .defineInRange("displayRange", 0.0, 0.0, 256.0);
        SHOW_CARDINALS = builder
                .comment("Показывать буквы N/E/S/W и риски сторон света.")
                .define("showCardinals", true);
        builder.pop();

        builder.push("sound");
        SOUND_ENABLED = builder
                .comment("Включить звуковой сигнал импульса.")
                .define("soundEnabled", true);
        SOUND_VOLUME = builder
                .comment("Громкость звука импульса (0.0–1.0).")
                .defineInRange("soundVolume", 0.6, 0.0, 1.0);
        SOUND_PITCH = builder
                .comment("Высота тона звука импульса (0.5–2.0).")
                .defineInRange("soundPitch", 0.5, 0.5, 2.0);
        SOUND_ONLY_WHEN_TARGETS = builder
                .comment("Проигрывать звук только если импульс обнаружил хотя бы одну цель.")
                .define("soundOnlyWhenTargets", true);
        builder.pop();

        SPEC = builder.build();
    }

    public static String getHudCornerName() {
        String raw = HUD_CORNER.get();
        if (raw == null || raw.isBlank()) {
            return "TOP_RIGHT";
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }

    public static int getHudOffsetX() {
        return parseIntSafe(HUD_OFFSET_X.get(), 0);
    }

    public static int getHudOffsetY() {
        return parseIntSafe(HUD_OFFSET_Y.get(), 0);
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}