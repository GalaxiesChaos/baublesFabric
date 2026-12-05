package me.chaos.baubles.client.rendering;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import me.chaos.baubles.api.BaubleRenderContext;
import me.chaos.baubles.api.BaubleType;
import me.chaos.baubles.api.Baubles;
import me.chaos.baubles.api.client.BaublesClientAPI;
import me.chaos.baubles.api.client.IBaubleRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Client helper: debug state of the bauble renderers and render state extraction.
 */
public final class BaubleRenderers {

	private BaubleRenderers() { }

	public static boolean renderDebugMode = false;

	public static void toggleRenderDebugMode() {
		renderDebugMode = !renderDebugMode;
		if (Minecraft.getInstance().player != null)
			Minecraft.getInstance().player.sendOverlayMessage(Component.translatable("msg.baubles.debug_" + (renderDebugMode ? "on" : "off")));
	}

	/**
	 * Called at the end of {@code AvatarRenderer#extractRenderState}: lets every registered {@link IBaubleRenderer}
	 * prepare its {@link BaubleRenderContext} for the avatar and stores the result on the render state.
	 */
	public static void extractRenderState(Avatar avatar, AvatarRenderState state) {
		List<BaublesClientAPI.RenderEntry> entries = new ArrayList<>();
		ItemStack[] slots = Baubles.API.getBaublesInventory(avatar).getAllSlots();
		for (BaubleType slot : BaubleType.values()) {
			ItemStack baubleItem = slots[slot.ordinal()];
			if (baubleItem.isEmpty() || !Baubles.API.isBaubleItem(baubleItem))
				continue;
			Identifier itemId = BuiltInRegistries.ITEM.getKey(baubleItem.getItem());
			IBaubleRenderer<? extends BaubleRenderContext> renderer = BaublesClientAPI.getRenderer(itemId);
			if (renderer == null)
				continue;
			entries.add(new BaublesClientAPI.RenderEntry(itemId, renderer.prepareRenderState(baubleItem, slot, avatar, avatar.level())));
		}
		state.setData(BaublesClientAPI.CONTEXT_BAUBLES, entries);
	}
}
