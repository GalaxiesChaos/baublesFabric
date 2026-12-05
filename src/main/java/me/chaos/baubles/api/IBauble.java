package me.chaos.baubles.api;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The main interface for defining bauble behaviour. Implement it on your {@link net.minecraft.world.item.Item}
 * or provide it through {@link Baubles#LOOKUP_BAUBLE}.
 * @see <a href=https://github.com/Tanticle/baubles/wiki/Creating-a-Bauble>baubles 2 Wiki on implementing a Bauble</a>
 * @author Tom Tanticle (Fabric port)
 */
public interface IBauble {

	/**
	 * Called every tick when this {@link ItemStack} is present in the given {@link IBaublesHolder} slot.
	 */
	default void onWornTick(BaubleType type, ItemStack stack, Player player) { }

	/**
	 * Called when this {@link ItemStack} is put into the given {@link IBaublesHolder} slot.
	 */
	default void onEquipped(BaubleType type, ItemStack stack, Player player) { }

	/**
	 * Called when this {@link ItemStack} is removed from the given {@link IBaublesHolder} slot.
	 */
	default void onUnequipped(BaubleType type, ItemStack stack, Player player) { }

	/**
	 * Whether this {@link ItemStack} can be put into the given {@link IBaublesHolder} slot.
	 */
	default boolean canEquip(BaubleType type, ItemStack stack, Player player) { return true; }

	/**
	 * Whether this {@link ItemStack} can be removed from the given {@link IBaublesHolder} slot.
	 */
	default boolean canUnequip(BaubleType type, ItemStack stack, Player player) { return true; }
}
