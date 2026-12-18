package com.d33p_x3r0.waveradius.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Locale;

public class RadarConfig {
    public enum RingCount {
        ONE(1),
        TWO(2),
        THREE(3),
        FOUR(4),
        FIVE(5);

        public final int count;

        RingCount(int count) {
            this.count = count;
        }
    }

    public enum BlipMode {
        SNAPSHOT,
        LIVE
    }

    public enum HudCorner {
        TOP_RIGHT,
        TOP_LEFT,
        BOTTOM_RIGHT,
        BOTTOM_LEFT
    }

    public enum SpeedMode {
        PER_PULSE,
        PER_SECOND
    }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue BASE_RADIUS;
    public static final ModConfigSpec.IntValue PULSE_INTERVAL;
    public static final ModConfigSpec.EnumValue<SpeedMode> SPEED_MODE;
    public static final ModConfigSpec.DoubleValue MOVEMENT_THRESHOLD;
    public static final ModConfigSpec.DoubleValue SPEED_REFERENCE;
    public static final ModConfigSpec.DoubleValue MOVEMENT_THRESHOLD_BPS;
    public static final ModConfigSpec.DoubleValue SPEED_REFERENCE_BPS;
    public static final ModConfigSpec.DoubleValue RADIUS_EXPONENT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_TRIGGER_ITEMS;

    public static final ModConfigSpec.DoubleValue BLIP_SIZE_BASE;
    public static final ModConfigSpec.DoubleValue BLIP_HEIGHT_RANGE;
    public static final ModConfigSpec.DoubleValue BLIP_SIZE_ABOVE_FACTOR;
    public static final ModConfigSpec.DoubleValue BLIP_SIZE_BELOW_FACTOR;
    public static final ModConfigSpec.DoubleValue BLIP_HEIGHT_NEUTRAL;
    public static final ModConfigSpec.BooleanValue HALO_ENABLED;
    public static final ModConfigSpec.BooleanValue ROTATE_WITH_PLAYER;
    public static final ModConfigSpec.EnumValue<BlipMode> BLIP_MODE;

    public static final ModConfigSpec.EnumValue<HudCorner> HUD_CORNER;
    public static final ModConfigSpec.ConfigValue<String> HUD_OFFSET_X;
    public static final ModConfigSpec.ConfigValue<String> HUD_OFFSET_Y;
    public static final ModConfigSpec.DoubleValue HUD_SCALE;
    public static final ModConfigSpec.DoubleValue DISPLAY_RANGE;
    public static final ModConfigSpec.BooleanValue SHOW_CARDINALS;
    public static final ModConfigSpec.EnumValue<RingCount> RING_COUNT;

    public static final ModConfigSpec.BooleanValue SOUND_ENABLED;
    public static final ModConfigSpec.DoubleValue SOUND_VOLUME;
    public static final ModConfigSpec.DoubleValue SOUND_PITCH;
    public static final ModConfigSpec.BooleanValue SOUND_ONLY_WHEN_TARGETS;

    public static final ModConfigSpec.BooleanValue ERROR_ENABLED;
    public static final ModConfigSpec.DoubleValue ERROR_STRENGTH;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("radar");
        BASE_RADIUS = builder
                .comment("Максимальный радиус обнаружения в блоках.")
                .defineInRange("baseRadius", 48.0, 4.0, 256.0);
        PULSE_INTERVAL = builder
                .comment("Период между импульсами в тиках (20 тиков = 1 секунда).")
                .defineInRange("pulseInterval", 60, 10, 1200);
        SPEED_MODE = builder
                .comment("Единицы скорости: PER_PULSE — блоки за импульс (зависит от периода), PER_SECOND — блоки в секунду.")
                .defineEnum("speedMode", SpeedMode.PER_PULSE);
        MOVEMENT_THRESHOLD = builder
                .comment("Режим PER_PULSE: минимальное смещение цели за один импульс (в блоках), чтобы считать её движущейся.")
                .defineInRange("movementThreshold", 0.1, 0.0, 10.0);
        SPEED_REFERENCE = builder
                .comment("Режим PER_PULSE: смещение за импульс, при котором эффективный радиус достигает базового. 17 ≈ бег при периоде 60 тиков.")
                .defineInRange("speedReference", 17.0, 1.0, 100.0);
        MOVEMENT_THRESHOLD_BPS = builder
                .comment("Режим PER_SECOND: минимальная скорость цели (блоки/сек), чтобы считать её движущейся.")
                .defineInRange("movementThresholdBps", 0.1, 0.0, 50.0);
        SPEED_REFERENCE_BPS = builder
                .comment("Режим PER_SECOND: скорость (блоки/сек), при которой эффективный радиус достигает базового. 5.6 ≈ бег.")
                .defineInRange("speedReferenceBps", 5.6, 0.1, 100.0);
        RADIUS_EXPONENT = builder
                .comment("Насколько резко эффективный радиус падает для медленных целей. 2.0 — хардкор, 1.5 — мягче.")
                .defineInRange("radiusExponent", 2.0, 1.0, 4.0);
        EXTRA_TRIGGER_ITEMS = builder
                .comment("Дополнительные ID предметов (namespace:path), которые тоже включают HUD.")
                .defineListAllowEmpty(
                        "extraTriggerItems",
                        List.of(),
                        () -> "",
                        o -> o instanceof String s && (s.isEmpty() || ResourceLocation.tryParse(s) != null)
                );
        builder.pop();

        builder.push("visual");
        HALO_ENABLED = builder
                .comment("Показывать серое кольцо скорости вокруг быстрых целей.")
                .define("haloEnabled", true);
        ROTATE_WITH_PLAYER = builder
                .comment("Поворачивать радар по направлению взгляда игрока.")
                .define("rotateWithPlayer", true);
        BLIP_MODE = builder
                .comment("Положение меток: снимок на момент импульса или слежение за целями в реальном времени.")
                .defineEnum("blipMode", BlipMode.SNAPSHOT);
        BLIP_SIZE_BASE = builder
                .comment("Базовый (медианный) диаметр точки в пикселях.")
                .defineInRange("blipSizeBase", 5.0, 2.0, 20.0);
        BLIP_HEIGHT_RANGE = builder
                .comment("Разница высоты (|ΔY| в блоках), при которой цвет и размер точки достигают максимума.")
                .defineInRange("blipHeightRange", 32.0, 4.0, 256.0);
        BLIP_SIZE_ABOVE_FACTOR = builder
                .comment("Во сколько раз увеличивается точка, если цель выше вас.")
                .defineInRange("blipSizeAboveFactor", 1.6, 1.0, 4.0);
        BLIP_SIZE_BELOW_FACTOR = builder
                .comment("Во сколько раз уменьшается точка, если цель ниже вас.")
                .defineInRange("blipSizeBelowFactor", 0.4, 0.1, 1.0);
        BLIP_HEIGHT_NEUTRAL = builder
                .comment("Разница высоты (в блоках), которая считается нейтральной.")
                .defineInRange("blipHeightNeutral", 3.0, 0.0, 16.0);
        builder.pop();

        builder.push("hud");
        HUD_CORNER = builder
                .comment("К какому углу экрана привязан HUD радара.")
                .defineEnum("hudCorner", HudCorner.TOP_RIGHT);
        HUD_OFFSET_X = builder
                .comment("Дополнительный сдвиг HUD по горизонтали в пикселях (положительный — вправо).")
                .define("hudOffsetX", "0");
        HUD_OFFSET_Y = builder
                .comment("Дополнительный сдвиг HUD по вертикали в пикселях (положительный — вниз).")
                .define("hudOffsetY", "0");
        HUD_SCALE = builder
                .comment("Масштаб виджета радара на экране.")
                .defineInRange("hudScale", 1.0, 0.5, 2.5);
        DISPLAY_RANGE = builder
                .comment("Зум HUD: какой радиус мира показан до края виджета. 0 = равен радиусу обнаружения.")
                .defineInRange("displayRange", 0.0, 0.0, 256.0);
        SHOW_CARDINALS = builder
                .comment("Показывать буквы N/E/S/W и риски сторон света.")
                .define("showCardinals", true);
        RING_COUNT = builder
                .comment("Сколько концентрических колец дистанции рисовать (от 1 до 5).")
                .defineEnum("ringCount", RingCount.THREE);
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
                .defineInRange("soundPitch", 1.0, 0.5, 2.0);
        SOUND_ONLY_WHEN_TARGETS = builder
                .comment("Проигрывать звук только если импульс обнаружил хотя бы одну цель.")
                .define("soundOnlyWhenTargets", true);
        builder.pop();

        builder.push("error");
        ERROR_ENABLED = builder
                .comment("Включить случайную погрешность обнаружения.")
                .define("errorEnabled", true);
        ERROR_STRENGTH = builder
                .comment("Сила погрешности (0.0–0.5). Применяется к измеренному смещению и эффективному радиусу. 0.03 — лёгкий шум.")
                .defineInRange("errorStrength", 0.03, 0.0, 0.5);
        builder.pop();

        SPEC = builder.build();
    }

    public static double getEffectiveRange() {
        double base = BASE_RADIUS.get();
        double configured = DISPLAY_RANGE.get();
        if (configured <= 0.0) {
            return base;
        }
        return Math.min(configured, base);
    }

    public static int getRingCount() {
        RingCount rc = RING_COUNT.get();
        return rc == null ? 3 : rc.count;
    }

    public static BlipMode getBlipMode() {
        BlipMode mode = BLIP_MODE.get();
        return mode == null ? BlipMode.SNAPSHOT : mode;
    }

    public static HudCorner getHudCorner() {
        HudCorner corner = HUD_CORNER.get();
        return corner == null ? HudCorner.TOP_RIGHT : corner;
    }

    public static SpeedMode getSpeedMode() {
        SpeedMode mode = SPEED_MODE.get();
        return mode == null ? SpeedMode.PER_PULSE : mode;
    }

    public static boolean isErrorEnabled() {
        return ERROR_ENABLED.get();
    }

    public static double getErrorStrength() {
        return ERROR_STRENGTH.get();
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