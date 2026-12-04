package me.chaos.blaubles.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.sdl.SDLScancode;
import me.chaos.blaubles.blaublesEventHandlers;
import me.chaos.blaubles.ModRegistry;
import me.chaos.blaubles.api.BaubleType;
import me.chaos.blaubles.api.blaubles;
import me.chaos.blaubles.client.gui.blaublesButton;
import me.chaos.blaubles.client.gui.ExpandedInventoryScreen;
import me.chaos.blaubles.client.rendering.BaubleRenderers;
import me.chaos.blaubles.client.rendering.blaublesRenderLayer;
import me.chaos.blaubles.menu.ExpandedInventoryMenu;
import me.chaos.blaubles.networking.ServerboundOpenblaublesInvPacket;


public final class blaublesClient implements ClientModInitializer {

	public static final KeyMapping KEY_INVENTORY = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.blaubles.inventory",
			InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_B, KeyMapping.Category.MISC));

	/** Development environment only. Was Shift+B on NeoForge; Fabric has no key modifiers, so it is its own key now. */
	public static final KeyMapping KEY_DEBUG = FabricLoader.getInstance().isDevelopmentEnvironment()
			? KeyMappingHelper.registerKeyMapping(new KeyMapping("key.blaubles.toggle_debug",
					InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_F8, KeyMapping.Category.MISC))
			: null;

	@Override
	public void onInitializeClient() {
		registerScreens();
		registerRenderLayers();
		registerInput();
		registerGuiButton();
		registerTooltips();
	}

	private static void registerScreens() {
		MenuScreens.register(ModRegistry.MENU_EXPANDED_INVENTORY, new MenuScreens.ScreenConstructor<ExpandedInventoryMenu, ExpandedInventoryScreen>() {
			@Override
			public ExpandedInventoryScreen create(ExpandedInventoryMenu menu, Inventory inventory, Component title) {
				return new ExpandedInventoryScreen(menu, inventory.player, title);
			}
		});
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void registerRenderLayers() {
		// Fires for the player renderers (wide + slim) and every other living entity renderer; we only need Avatar renderers.
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer avatarRenderer)
				registrationHelper.register(new blaublesRenderLayer(avatarRenderer));
		});
	}

	private static void registerInput() {
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			while (KEY_INVENTORY.consumeClick()) {
				if (client.player != null)
					ClientPlayNetworking.send(new ServerboundOpenblaublesInvPacket());
			}
			if (KEY_DEBUG != null)
				while (KEY_DEBUG.consumeClick())
					BaubleRenderers.toggleRenderDebugMode();
		});

		// Worn ticks on the client for the local player and all other tracked players.
		ClientTickEvents.END_LEVEL_TICK.register(level -> {
			for (Player player : level.players())
				blaublesEventHandlers.tickPlayer(player);
		});
	}

	private static void registerGuiButton() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			boolean isExpandedInv = screen instanceof ExpandedInventoryScreen;
			if (screen instanceof InventoryScreen || isExpandedInv)
				Screens.getWidgets(screen).add(new blaublesButton((AbstractContainerScreen<?>) screen, 64, 9, isExpandedInv));
		});
	}

	private static void registerTooltips() {
		ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipFlag, lines) -> {
			if (!blaubles.API.isBaubleItem(stack))
				return;
			if (stack.is(blaubles.Tags.ITEM_TRINKET)) {
				lines.add(BaubleType.NAME_PREFIX.copy().append(Component.translatable("name.blaubles.any")));
				return;
			}
			boolean ringAdded = false;
			for (BaubleType type : blaubles.API.getBaubleTypes(stack)) {
				if (type == BaubleType.RING_LEFT || type == BaubleType.RING_RIGHT) {
					if (ringAdded)
						continue;
					ringAdded = true;
				}
				lines.add(type.getDisplayName());
			}
		});
	}
}
