package com.example.psychoactives;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.example.psychoactives.client.PsychoactivesConfigScreen;
import com.example.psychoactives.client.TripApiClientRegistration;

@Mod(LsdTripMod.MOD_ID)
public final class LsdTripMod {
    public static final String MOD_ID = "psychoactives";

    public LsdTripMod(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, ModConfigs.CLIENT_SPEC);
        context.registerConfig(ModConfig.Type.COMMON, ModConfigs.COMMON_SPEC);
        var modBus = context.getModBusGroup();
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory(
                            (mc, lastScreen) -> new PsychoactivesConfigScreen(lastScreen)));
            TripApiClientRegistration.register();
        }
    }
}
