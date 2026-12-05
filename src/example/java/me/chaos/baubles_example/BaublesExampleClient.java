package me.chaos.baubles_example;

import net.fabricmc.api.ClientModInitializer;
import me.chaos.baubles.api.client.BaublesClientAPI;

public class BaublesExampleClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Replaces NeoForge's baublesEvent.RendererRegistration: register renderers directly.
		BaublesClientAPI.registerRenderer(BaublesExample.ID, new TestRingRenderer());
		BaublesClientAPI.registerRenderer(BaublesExample.ID_2, new TestRingRenderer());
	}
}
