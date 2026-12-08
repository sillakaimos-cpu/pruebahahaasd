package com.bleedmsg;

import net.minecraftforge.common.ForgeConfigSpec;

/** Se genera en config/bleedmsg-common.toml la primera vez que arranca. */
public final class BleedConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.ConfigValue<String> BLEEDING_KEY;
    public static final ForgeConfigSpec.ConfigValue<String> MESSAGE;
    public static final ForgeConfigSpec.ConfigValue<String> COLOR;
    public static final ForgeConfigSpec.ConfigValue<String> FONT;
    public static final ForgeConfigSpec.IntValue GLITCH_TICKS;
    public static final ForgeConfigSpec.IntValue STAY_TICKS;
    public static final ForgeConfigSpec.IntValue FADE_OUT_TICKS;
    public static final ForgeConfigSpec.IntValue NEARBY_RADIUS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("deteccion");
        BLEEDING_KEY = b
                .comment("Clave que PlayerRevive guarda en los datos persistentes del jugador mientras sangra.",
                        "Compruebala con /bleedmsg debug estando en el suelo. Si es distinta, cambiala aqui.")
                .define("bleedingKey", "playerrevive:bleeding");
        b.pop();

        b.push("mensaje");
        MESSAGE = b
                .comment("Texto del mensaje. %s se reemplaza por el nombre del jugador.")
                .define("message", "¡%s se está desangrando!");
        COLOR = b
                .comment("Color en hexadecimal.")
                .define("color", "#E6002F");
        FONT = b
                .comment("Fuente de Minecraft. minecraft:illageralt = runas del video. Vacio = fuente normal.")
                .define("font", "minecraft:illageralt");
        GLITCH_TICKS = b
                .comment("Ticks (20 = 1 s) que dura el parpadeo de letras antes de quedar limpio.")
                .defineInRange("glitchTicks", 30, 0, 200);
        STAY_TICKS = b
                .comment("Ticks que se queda visible el texto limpio, despues del parpadeo.")
                .defineInRange("stayTicks", 55, 0, 1200);
        FADE_OUT_TICKS = b
                .comment("Ticks que tarda en desvanecerse.")
                .defineInRange("fadeOutTicks", 10, 0, 200);
        NEARBY_RADIUS = b
                .comment("Si es mayor que 0, los jugadores a esta distancia (bloques) ven el aviso en la barra de acciones.",
                        "0 = solo lo ve el jugador caido (como en el video).")
                .defineInRange("nearbyRadius", 0, 0, 256);
        b.pop();

        SPEC = b.build();
    }

    private BleedConfig() {
    }
}
