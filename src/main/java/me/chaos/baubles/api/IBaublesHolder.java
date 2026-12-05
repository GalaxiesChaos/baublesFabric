package me.chaos.baubles.api;

import net.minecraft.world.item.ItemStack;

/**
 * A view onto the baubles inventory of an {@link net.minecraft.world.entity.Avatar} (player or mannequin).
 * Obtain it through {@link IBaublesAPI#getBaublesInventory(net.minecraft.world.entity.Avatar)}.
 * <p>
 * The underlying storage is a Fabric data attachment; the returned holder is a lightweight, always up-to-date view,
 * so it is safe to keep around, but it is cheap enough to re-query.
 * @author Tom Tanticle (Fabric port)
 */
public interface IBaublesHolder {

	/**
	 * The maximum size of the baubles inventory.
	 */
	int INVENTORY_SIZE = 7;

	/**
	 * Gets the current {@link ItemStack} in the given {@link IBaublesHolder} slot {@link BaubleType}.
	 * @return The {@link ItemStack} in the slot. Can be an empty {@link ItemStack}. Treat it as read-only; use
	 * {@link #setBaubleInSlot(BaubleType, ItemStack)} to change the slot.
	 */
	ItemStack getBaubleInSlot(BaubleType type);

	/**
	 * Puts the given {@link ItemStack} into the defined slot if it is valid for it.
	 * @return {@code true} if the stack was valid for the slot and has been set.
	 */
	boolean setBaubleInSlot(BaubleType type, ItemStack stack);

	/**
	 * Returns an array copy of all {@link ItemStack} entries in this {@link IBaublesHolder}, following the ordinal order of {@link BaubleType}.
	 */
	ItemStack[] getAllSlots();
}
