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

	private final ItemStack baubleStack;
	private final BaubleType baubleType;

	public BaubleRenderContext(ItemStack baubleStack, BaubleType baubleType) {
		this.baubleStack = baubleStack;
		this.baubleType = baubleType;
	}

	/**
	 * Convenience method to create a default implementation of {@link BaubleRenderContext} only containing the necessary
	 * {@link BaubleType} slot and the given bauble {@link ItemStack}.
	 */
	public static BaubleRenderContext create(ItemStack baubleStack, BaubleType baubleType) {
		return new BaubleRenderContext(baubleStack, baubleType) { };
	}

	public BaubleType baubleType() {
		return baubleType;
	}

	public ItemStack baubleStack() {
		return baubleStack;
	}
}
