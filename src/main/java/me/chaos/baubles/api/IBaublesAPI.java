package me.chaos.baubles.api;

import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The main API Class for baubles 2. Access via {@link Baubles#API}.
 * @see <a href=https://github.com/Tanticle/baubles/wiki>baubles 2 Wiki</a>
 * @author Tom Tanticle (Fabric port)
 * @version 1.0
 */
public interface IBaublesAPI {

	/**
	 * Whether the {@link ItemStack} has an {@link IBauble} implementation via the interface or {@link Baubles#LOOKUP_BAUBLE}.
	 */
	boolean hasBaubleImplementation(ItemStack stack);

	/**
	 * Gets the {@link IBauble} implementation present on this {@link ItemStack}, or null when neither the item nor the lookup provide one.
	 */
	@Nullable IBauble getBaubleImplementation(ItemStack stack);

	/**
	 * Whether this {@link ItemStack} can be put into any bauble slot, regardless of implementation.
	 */
	boolean isBaubleItem(ItemStack stack);

	/**
	 * Collects a list of valid {@link BaubleType} values for this {@link ItemStack}, can be empty when no slots are valid.
	 */
	List<BaubleType> getBaubleTypes(ItemStack stack);

	/**
	 * Returns the {@link IBaublesHolder} for the given {@link Avatar}.
	 */
	IBaublesHolder getBaublesInventory(Avatar player);
}
