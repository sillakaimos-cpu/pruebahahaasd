package com.bleedmsg;

import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.NetworkConstants;

/**
 * Muestra "¡NOMBRE se está desangrando!" al jugador que cae por PlayerRevive.
 * Mod solo de servidor: los clientes sin el mod pueden conectarse igual.
 */
@Mod(BleedMsg.MODID)
public class BleedMsg {
    public static final String MODID = "bleedmsg";

    public BleedMsg() {
        ModLoadingContext ctx = ModLoadingContext.get();
        ctx.registerConfig(ModConfig.Type.COMMON, BleedConfig.SPEC);

        // Marca el mod como "solo servidor" para que los clientes sin el mod no sean rechazados.
        ctx.registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (remote, isServer) -> true));
    }
}
