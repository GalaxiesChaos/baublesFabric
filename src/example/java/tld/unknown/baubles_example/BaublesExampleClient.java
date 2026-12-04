package me.chaos.blaubles_example;

import net.fabricmc.api.ClientModInitializer;
import me.chaos.blaubles.api.client.blaublesClientAPI;

public class blaublesExampleClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Replaces NeoForge's blaublesEvent.RendererRegistration: register renderers directly.
		blaublesClientAPI.registerRenderer(blaublesExample.ID, new TestRingRenderer());
		blaublesClientAPI.registerRenderer(blaublesExample.ID_2, new TestRingRenderer());
	}
}
