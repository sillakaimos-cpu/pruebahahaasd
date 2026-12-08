package com.bleedmsg;

import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * /bleedmsg test   -> muestra el efecto 5 s sobre ti (sin caer)
 * /bleedmsg debug  -> muestra tus datos persistentes y si el mod te detecta como "sangrando"
 */
@Mod.EventBusSubscriber(modid = BleedMsg.MODID)
public final class BleedCommands {
    private BleedCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("bleedmsg")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("test").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            BleedHandler.startTest(player);
                            ctx.getSource().sendSuccess(() -> Component.literal("Mostrando la prueba 5 segundos."), false);
                            return 1;
                        }))
                        .then(Commands.literal("debug").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            CompoundTag data = player.getPersistentData();
                            boolean bleeding = BleedHandler.isBleeding(player);
                            String key = BleedConfig.BLEEDING_KEY.get();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Clave '" + key + "' -> detectado sangrando: " + bleeding), false);
                            ctx.getSource().sendSuccess(() -> Component.literal("ForgeData: " + data), false);
                            return 1;
                        })));
    }
}
