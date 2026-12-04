package me.chaos.blaubles.api;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The main interface for defining blauble behaviour. Implement it on your {@link net.minecraft.world.item.Item}
 * or provide it through {@link Blaubles#LOOKUP_BLAUBLE}.
 * @see <a href=https://github.com/Tanticle/blaubles/wiki/Creating-a-Blauble>blaubles 2 Wiki on implementing a Blauble</a>
 * @author Tom Tanticle (Fabric port)
 */
public interface IBlauble {

	/**
	 * Called every tick when this {@link ItemStack} is present in the given {@link IBlaublesHolder} slot.
	 */
	default void onWornTick(BlaubleType type, ItemStack stack, Player player) { }

	/**
	 * Called when this {@link ItemStack} is put into the given {@link IBlaublesHolder} slot.
	 */
	default void onEquipped(BlaubleType type, ItemStack stack, Player player) { }

	/**
	 * Called when this {@link ItemStack} is removed from the given {@link IBlaublesHolder} slot.
	 */
	default void onUnequipped(BlaubleType type, ItemStack stack, Player player) { }

	/**
	 * Whether this {@link ItemStack} can be put into the given {@link IBlaublesHolder} slot.
	 */
	default boolean canEquip(BlaubleType type, ItemStack stack, Player player) { return true; }

	/**
	 * Whether this {@link ItemStack} can be removed from the given {@link IBlaublesHolder} slot.
	 */
	default boolean canUnequip(BlaubleType type, ItemStack stack, Player player) { return true; }
}
