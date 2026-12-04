package me.chaos.blaubles.api;

import net.minecraft.world.item.ItemStack;

/**
 * A dataclass used to pass information to the rendering pass of the blaubles render layer.
 * If additional information is needed, extend this class and return an instance from
 * {@code IBlaubleRenderer#prepareRenderState}. Alternatively, if no additional data is needed,
 * {@link BlaubleRenderContext#create(ItemStack, BlaubleType)} may be used for a default implementation.
 * @author Tom Tanticle (Fabric port)
 */
public abstract class BlaubleRenderContext {

	private final ItemStack blaubleStack;
	private final BlaubleType blaubleType;

	public BlaubleRenderContext(ItemStack blaubleStack, BlaubleType blaubleType) {
		this.blaubleStack = blaubleStack;
		this.blaubleType = blaubleType;
	}

	/**
	 * Convenience method to create a default implementation of {@link BlaubleRenderContext} only containing the necessary
	 * {@link BlaubleType} slot and the given blauble {@link ItemStack}.
	 */
	public static BlaubleRenderContext create(ItemStack blaubleStack, BlaubleType blaubleType) {
		return new BlaubleRenderContext(blaubleStack, blaubleType) { };
	}

	public BlaubleType blaubleType() {
		return blaubleType;
	}

	public ItemStack blaubleStack() {
		return blaubleStack;
	}
}
