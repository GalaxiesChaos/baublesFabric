package me.chaos.blaubles.client.rendering;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import me.chaos.blaubles.api.BlaubleRenderContext;
import me.chaos.blaubles.api.BlaubleType;
import me.chaos.blaubles.api.Blaubles;
import me.chaos.blaubles.api.client.BlaublesClientAPI;
import me.chaos.blaubles.api.client.IBlaubleRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Client helper: debug state of the blauble renderers and render state extraction.
 */
public final class BlaubleRenderers {

	private BlaubleRenderers() { }

	public static boolean renderDebugMode = false;

	public static void toggleRenderDebugMode() {
		renderDebugMode = !renderDebugMode;
		if (Minecraft.getInstance().player != null)
			Minecraft.getInstance().player.sendOverlayMessage(Component.translatable("msg.blaubles.debug_" + (renderDebugMode ? "on" : "off")));
	}

	/**
	 * Called at the end of {@code AvatarRenderer#extractRenderState}: lets every registered {@link IBlaubleRenderer}
	 * prepare its {@link BlaubleRenderContext} for the avatar and stores the result on the render state.
	 */
	public static void extractRenderState(Avatar avatar, AvatarRenderState state) {
		List<BlaublesClientAPI.RenderEntry> entries = new ArrayList<>();
		ItemStack[] slots = Blaubles.API.getBlaublesInventory(avatar).getAllSlots();
		for (BlaubleType slot : BlaubleType.values()) {
			ItemStack blaubleItem = slots[slot.ordinal()];
			if (blaubleItem.isEmpty() || !Blaubles.API.isBlaubleItem(blaubleItem))
				continue;
			Identifier itemId = BuiltInRegistries.ITEM.getKey(blaubleItem.getItem());
			IBlaubleRenderer<? extends BlaubleRenderContext> renderer = BlaublesClientAPI.getRenderer(itemId);
			if (renderer == null)
				continue;
			entries.add(new BlaublesClientAPI.RenderEntry(itemId, renderer.prepareRenderState(blaubleItem, slot, avatar, avatar.level())));
		}
		state.setData(BlaublesClientAPI.CONTEXT_BLAUBLES, entries);
	}
}
