package com.moonwatch.slendytubbies.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class SlendyConfig {
    public enum ScreamerMode { OFF, REDUCED, FULL }

    public static final Client CLIENT;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Common COMMON;
    public static final ModConfigSpec COMMON_SPEC;

    static {
        var c = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = c.getLeft(); CLIENT_SPEC = c.getRight();
        var s = new ModConfigSpec.Builder().configure(Common::new);
        COMMON = s.getLeft(); COMMON_SPEC = s.getRight();
    }

    /** Opciones del jugador (accesibilidad). */
    public static class Client {
        public final ModConfigSpec.EnumValue<ScreamerMode> screamerMode;
        public final ModConfigSpec.BooleanValue showSanityHud;
        public final ModConfigSpec.BooleanValue sanityVignette;

        Client(ModConfigSpec.Builder b) {
            screamerMode = b.comment("OFF = sin screamers | REDUCED = flash suave y sonido bajo | FULL = completo")
                    .defineEnum("screamerMode", ScreamerMode.FULL);
            showSanityHud = b.define("showSanityHud", true);
            sanityVignette = b.comment("Vineta oscura segun el nivel de insomnio").define("sanityVignette", true);
        }
    }

    /** Balance del gameplay (lo decide el servidor). */
    public static class Common {
        public final ModConfigSpec.IntValue screamerCooldownSeconds;
        public final ModConfigSpec.DoubleValue darknessDrain;
        public final ModConfigSpec.DoubleValue lookDrain;
        public final ModConfigSpec.DoubleValue hitDrain;
        public final ModConfigSpec.DoubleValue safeRegen;

        Common(ModConfigSpec.Builder b) {
            screamerCooldownSeconds = b.defineInRange("screamerCooldownSeconds", 120, 10, 3600);
            darknessDrain = b.comment("Cordura perdida por segundo en la oscuridad").defineInRange("darknessDrain", 1.0, 0, 20);
            lookDrain = b.comment("Cordura perdida por segundo al mirar un Slendytubby").defineInRange("lookDrain", 3.0, 0, 20);
            hitDrain = b.comment("Cordura perdida por golpe de un Slendytubby").defineInRange("hitDrain", 8.0, 0, 100);
            safeRegen = b.comment("Cordura recuperada por segundo con luz y sin Slendytubbies a la vista").defineInRange("safeRegen", 0.25, 0, 5);
        }
    }
}
