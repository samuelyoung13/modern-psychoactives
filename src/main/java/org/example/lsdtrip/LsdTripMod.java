package org.example.lsdtrip;

import net.fabricmc.api.ModInitializer;

public final class LsdTripMod implements ModInitializer {
    public static final String MOD_ID = "psychoactives";

    @Override
    public void onInitialize() {
        ModEffects.initialize();
        ModItems.initialize();
    }
}
