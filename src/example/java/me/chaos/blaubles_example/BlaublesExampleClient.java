package me.chaos.blaubles_example;

import net.fabricmc.api.ClientModInitializer;
import me.chaos.blaubles.api.client.BlaublesClientAPI;

public class BlaublesExampleClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Replaces NeoForge's blaublesEvent.RendererRegistration: register renderers directly.
		BlaublesClientAPI.registerRenderer(BlaublesExample.ID, new TestRingRenderer());
		BlaublesClientAPI.registerRenderer(BlaublesExample.ID_2, new TestRingRenderer());
	}
}
