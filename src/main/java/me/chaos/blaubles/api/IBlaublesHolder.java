package me.chaos.blaubles.api;

import net.minecraft.world.item.ItemStack;

/**
 * A view onto the blaubles inventory of an {@link net.minecraft.world.entity.Avatar} (player or mannequin).
 * Obtain it through {@link IBlaublesAPI#getBlaublesInventory(net.minecraft.world.entity.Avatar)}.
 * <p>
 * The underlying storage is a Fabric data attachment; the returned holder is a lightweight, always up-to-date view,
 * so it is safe to keep around, but it is cheap enough to re-query.
 * @author Tom Tanticle (Fabric port)
 */
public interface IBlaublesHolder {

	/**
	 * The maximum size of the blaubles inventory.
	 */
	int INVENTORY_SIZE = 7;

	/**
	 * Gets the current {@link ItemStack} in the given {@link IBlaublesHolder} slot {@link BlaubleType}.
	 * @return The {@link ItemStack} in the slot. Can be an empty {@link ItemStack}. Treat it as read-only; use
	 * {@link #setBlaubleInSlot(BlaubleType, ItemStack)} to change the slot.
	 */
	ItemStack getBlaubleInSlot(BlaubleType type);

	/**
	 * Puts the given {@link ItemStack} into the defined slot if it is valid for it.
	 * @return {@code true} if the stack was valid for the slot and has been set.
	 */
	boolean setBlaubleInSlot(BlaubleType type, ItemStack stack);

	/**
	 * Returns an array copy of all {@link ItemStack} entries in this {@link IBlaublesHolder}, following the ordinal order of {@link BlaubleType}.
	 */
	ItemStack[] getAllSlots();
}
