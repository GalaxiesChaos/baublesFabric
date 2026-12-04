package me.chaos.blaubles.api;

import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The main API Class for blaubles 2. Access via {@link Blaubles#API}.
 * @see <a href=https://github.com/Tanticle/blaubles/wiki>blaubles 2 Wiki</a>
 * @author Tom Tanticle (Fabric port)
 * @version 1.0
 */
public interface IBlaublesAPI {

	/**
	 * Whether the {@link ItemStack} has an {@link IBlauble} implementation via the interface or {@link Blaubles#LOOKUP_BLAUBLE}.
	 */
	boolean hasBlaubleImplementation(ItemStack stack);

	/**
	 * Gets the {@link IBlauble} implementation present on this {@link ItemStack}, or null when neither the item nor the lookup provide one.
	 */
	@Nullable IBlauble getBlaubleImplementation(ItemStack stack);

	/**
	 * Whether this {@link ItemStack} can be put into any blauble slot, regardless of implementation.
	 */
	boolean isBlaubleItem(ItemStack stack);

	/**
	 * Collects a list of valid {@link BlaubleType} values for this {@link ItemStack}, can be empty when no slots are valid.
	 */
	List<BlaubleType> getBlaubleTypes(ItemStack stack);

	/**
	 * Returns the {@link IBlaublesHolder} for the given {@link Avatar}.
	 */
	IBlaublesHolder getBlaublesInventory(Avatar player);
}
