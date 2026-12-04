package me.chaos.blaubles.api;

import net.minecraft.world.item.ItemStack;

/**
 * A dataclass used to pass information to the rendering pass of the blaubles render layer.
 * If additional information is needed, extend this class and return an instance from
 * {@code IBaubleRenderer#prepareRenderState}. Alternatively, if no additional data is needed,
 * {@link BaubleRenderContext#create(ItemStack, BaubleType)} may be used for a default implementation.
 * @author Tom Tanticle (Fabric port)
 */
public abstract class BaubleRenderContext {

	private final ItemStack blaublestack;
	private final BaubleType baubleType;

	public BaubleRenderContext(ItemStack blaublestack, BaubleType baubleType) {
		this.blaublestack = blaublestack;
		this.baubleType = baubleType;
	}

	/**
	 * Convenience method to create a default implementation of {@link BaubleRenderContext} only containing the necessary
	 * {@link BaubleType} slot and the given bauble {@link ItemStack}.
	 */
	public static BaubleRenderContext create(ItemStack blaublestack, BaubleType baubleType) {
		return new BaubleRenderContext(blaublestack, baubleType) { };
	}

	public BaubleType baubleType() {
		return baubleType;
	}

	public ItemStack blaublestack() {
		return blaublestack;
	}
}
