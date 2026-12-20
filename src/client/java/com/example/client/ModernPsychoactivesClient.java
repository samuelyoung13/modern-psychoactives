package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import org.example.lsdtrip.client.CreativeTabScreen;
import org.example.lsdtrip.client.TripOverlay;

public class ModernPsychoactivesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		TripOverlay.register();
		CreativeTabScreen.register();
	}
}