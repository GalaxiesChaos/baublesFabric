package me.chaos.blaubles.api.client;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import me.chaos.blaubles.api.BaubleRenderContext;
import me.chaos.blaubles.api.Blaubles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client-only part of the blaubles 2 API: registration of {@link IBaubleRenderer}s.
 * Replaces the NeoForge {@code blaublesEvent.RendererRegistration} event; simply call
 * {@link #registerRenderer(Identifier, IBaubleRenderer)} from your {@code ClientModInitializer}.
 */
public final class BlaublesClientAPI {

	private BlaublesClientAPI() { }

	private static final Map<Identifier, IBaubleRenderer<? extends BaubleRenderContext>> RENDERERS = new HashMap<>();

	/**
	 * One prepared bauble to be rendered: the item id (to find the renderer) and the context from
	 * {@link IBaubleRenderer#prepareRenderState}.
	 */
	public record RenderEntry(Identifier itemId, BaubleRenderContext context) { }

	/**
	 * {@link RenderStateDataKey} to retrieve the prepared blaubles from the
	 * {@link net.minecraft.client.renderer.entity.state.AvatarRenderState} during rendering.
	 */
	public static final RenderStateDataKey<List<RenderEntry>> CONTEXT_BLAUBLES = RenderStateDataKey.create(() -> Blaubles.id("blaubles_context").toString());

	/**
	 * Registers a new {@link IBaubleRenderer} for the given item {@link Identifier}. Will not replace existing registrations.
	 * @param key The {@link Identifier} of the item referencing this {@link IBaubleRenderer}.
	 * @param renderer The instance of the {@link IBaubleRenderer} to be registered.
	 */
	public static synchronized <CTX extends BaubleRenderContext> void registerRenderer(Identifier key, IBaubleRenderer<CTX> renderer) {
		registerRenderer(key, renderer, false);
	}

	/**
	 * Registers a new {@link IBaubleRenderer} for the given item {@link Identifier}.
	 * @param key The {@link Identifier} of the item referencing this {@link IBaubleRenderer}.
	 * @param renderer The instance of the {@link IBaubleRenderer} to be registered.
	 * @param replace Whether to replace an already existing registration for this item {@link Identifier}.
	 */
	public static synchronized <CTX extends BaubleRenderContext> void registerRenderer(Identifier key, IBaubleRenderer<CTX> renderer, boolean replace) {
		if (replace)
			RENDERERS.put(key, renderer);
		else
			RENDERERS.putIfAbsent(key, renderer);
	}

	public static synchronized @Nullable IBaubleRenderer<? extends BaubleRenderContext> getRenderer(Identifier key) {
		return RENDERERS.get(key);
	}
}
