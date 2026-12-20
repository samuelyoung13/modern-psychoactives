package org.example.lsdtrip;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.example.lsdtrip.client.CreativeTabScreen;
import org.example.lsdtrip.client.TripOverlay;

@Mod(LsdTripMod.MOD_ID)
public final class LsdTripMod {
    public static final String MOD_ID = "psychoactives";

    public LsdTripMod(FMLJavaModLoadingContext context) {
        var modBus = context.getModBusGroup();
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TripOverlay.register();
            CreativeTabScreen.register();
        }
    }
}
