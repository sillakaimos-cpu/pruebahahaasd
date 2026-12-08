package com.bleedmsg;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/**
 * Cada tick comprueba si el jugador esta sangrando (dato persistente de PlayerRevive).
 * Al empezar a sangrar envia un subtitulo rojo con letras que parpadean (texto ofuscado)
 * y que se van estabilizando; despues queda limpio y se desvanece.
 */
@Mod.EventBusSubscriber(modid = BleedMsg.MODID)
public final class BleedHandler {
    private static final int TEST_TICKS = 100;
    private static final Map<UUID, State> STATES = new HashMap<>();

    private static final class State {
        int ticks = 0;
        boolean test = false;
    }

    private BleedHandler() {
    }

    // ------------------------------------------------------------------ eventos

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        UUID id = player.getUUID();
        State st = STATES.get(id);
        boolean active = player.isAlive() && ((st != null && st.test) || isBleeding(player));

        if (!active) {
            if (st != null) {
                STATES.remove(id);
                stop(player);
            }
            return;
        }

        if (st == null) {
            st = new State();
            STATES.put(id, st);
            begin(player);
        }

        if (st.test && st.ticks >= TEST_TICKS) {
            STATES.remove(id);
            stop(player);
            return;
        }

        show(player, st.ticks);
        if (st.ticks < 1_000_000) {
            st.ticks++;
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().getUUID());
    }

    // ------------------------------------------------------------------ API para comandos

    /** Muestra el efecto 5 segundos sin necesitar estar caido. */
    public static void startTest(ServerPlayer player) {
        if (STATES.remove(player.getUUID()) != null) {
            stop(player);
        }
        State st = new State();
        st.test = true;
        STATES.put(player.getUUID(), st);
        begin(player);
    }

    public static boolean isBleeding(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        String key = BleedConfig.BLEEDING_KEY.get();
        return data.contains(key) && data.getBoolean(key);
    }

    // ------------------------------------------------------------------ logica

    private static void begin(ServerPlayer player) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(
                0, BleedConfig.STAY_TICKS.get(), BleedConfig.FADE_OUT_TICKS.get()));

        int radius = BleedConfig.NEARBY_RADIUS.get();
        if (radius > 0) {
            Component msg = buildMessage(player, 0f);
            double maxSqr = (double) radius * radius;
            for (ServerPlayer other : player.serverLevel().players()) {
                if (other != player && other.distanceToSqr(player) <= maxSqr) {
                    other.displayClientMessage(msg, true);
                }
            }
        }
    }

    private static void show(ServerPlayer player, int ticks) {
        int glitch = BleedConfig.GLITCH_TICKS.get();
        if (ticks > glitch) {
            return; // el texto limpio ya esta en pantalla y el cliente lo mantiene
        }
        float chance = (glitch <= 0 || ticks >= glitch)
                ? 0f
                : 0.95f * (float) Math.pow(1.0 - (double) ticks / glitch, 1.3);

        // Un subtitulo solo se dibuja si hay titulo, asi que mandamos uno vacio.
        player.connection.send(new ClientboundSetSubtitleTextPacket(buildMessage(player, chance)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.empty()));
    }

    private static void stop(ServerPlayer player) {
        player.connection.send(new ClientboundClearTitlesPacket(true));
    }

    private static MutableComponent buildMessage(ServerPlayer player, float glitchChance) {
        String text = BleedConfig.MESSAGE.get().replace("%s", player.getGameProfile().getName());
        MutableComponent root = Component.empty().withStyle(baseStyle());
        RandomSource random = player.getRandom();

        text.codePoints().forEach(cp -> {
            MutableComponent ch = Component.literal(new String(Character.toChars(cp)));
            if (glitchChance > 0f && !Character.isWhitespace(cp) && random.nextFloat() < glitchChance) {
                ch.withStyle(style -> style.withObfuscated(true));
            }
            root.append(ch);
        });
        return root;
    }

    private static Style baseStyle() {
        Style style = Style.EMPTY.withColor(TextColor.fromRgb(parseColor(BleedConfig.COLOR.get())));
        String fontId = BleedConfig.FONT.get().trim();
        if (!fontId.isEmpty()) {
            ResourceLocation font = ResourceLocation.tryParse(fontId);
            if (font != null) {
                style = style.withFont(font);
            }
        }
        return style;
    }

    private static int parseColor(String hex) {
        try {
            return Integer.parseInt(hex.trim().replace("#", ""), 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xE6002F;
        }
    }
}
