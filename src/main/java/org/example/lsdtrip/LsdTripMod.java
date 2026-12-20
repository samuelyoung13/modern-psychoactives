package org.example.lsdtrip;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.example.lsdtrip.client.CreativeTabScreen;
import org.example.lsdtrip.client.TripOverlay;

@Mod(LsdTripMod.MOD_ID)
public final class LsdTripMod {
    public static final String MOD_ID = "psychoactives";

    public LsdTripMod(IEventBus modBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            TripOverlay.register(modBus);
            CreativeTabScreen.register();
        }
    }
}
