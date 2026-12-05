package me.chaos.baubles.api;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * An enum representing the 7 slots present in baubles 2.
 * @author Tom Tanticle (Fabric port)
 */
public enum BaubleType {

	AMULET(Baubles.Tags.ITEM_AMULET, Baubles.Textures.PLACEHOLDER_AMULET, "name.baubles.amulet"),
	RING_RIGHT(Baubles.Tags.ITEM_RING, Baubles.Textures.PLACEHOLDER_RING, "name.baubles.ring"),
	RING_LEFT(Baubles.Tags.ITEM_RING, Baubles.Textures.PLACEHOLDER_RING, "name.baubles.ring"),
	BELT(Baubles.Tags.ITEM_BELT, Baubles.Textures.PLACEHOLDER_BELT, "name.baubles.belt"),
	HEAD(Baubles.Tags.ITEM_HEAD, Baubles.Textures.PLACEHOLDER_HEAD, "name.baubles.head"),
	BODY(Baubles.Tags.ITEM_BODY, Baubles.Textures.PLACEHOLDER_CHEST, "name.baubles.body"),
	CHARM(Baubles.Tags.ITEM_CHARM, Baubles.Textures.PLACEHOLDER_CHARM, "name.baubles.charm");

	/**
	 * Translatable {@link Component} slot prefix for tooltips.
	 */
	public static final Component NAME_PREFIX = Component.translatable("name.baubles.bauble").withStyle(ChatFormatting.GOLD).append(" - ");

	private final TagKey<Item> slotTag;
	private final Identifier placeholderTexture;
	private final String nameKey;

	BaubleType(TagKey<Item> slotTag, Identifier placeholderTexture, String nameKey) {
		this.slotTag = slotTag;
		this.placeholderTexture = placeholderTexture;
		this.nameKey = nameKey;
	}

	/**
	 * Whether the given {@link ItemStack} has any {@link TagKey} assignments or {@link DataComponentType} that mark it as a bauble slot compatible item.
	 * @param stack The {@link ItemStack} to check.
	 * @return Whether the given {@link ItemStack} has any valid {@link TagKey} assignments or {@link DataComponentType}.
	 */
	public static boolean hasBaubleData(ItemStack stack) {
		for (BaubleType type : BaubleType.values())
			if (type.isItemValid(stack))
				return true;
		return false;
	}

	/**
	 * Returns the {@link BaubleType} slot from the provided {@link IBaublesHolder} slot id. May be null if out of bounds.
	 * @param slotId The enum constant ordinal based on the {@link IBaublesHolder} slot id.
	 * @return The {@link BaubleType} corresponding to the {@link IBaublesHolder} slot id, or null if out of bounds.
	 */
	public static @Nullable BaubleType bySlotId(int slotId) {
		BaubleType[] values = values();
		return slotId >= 0 && slotId < values.length ? values[slotId] : null;
	}

	/**
	 * Returns a {@link Identifier} to the placeholder texture of this {@link BaubleType} slot.
	 * @return The {@link Identifier} of the texture.
	 */
	public Identifier getPlaceholderTexture() {
		return this.placeholderTexture;
	}

	/**
	 * Whether the given {@link ItemStack} is valid for this {@link BaubleType}. Empty stacks are always valid.
	 * @param stack The {@link ItemStack} to check.
	 * @return Whether the given {@link ItemStack} is valid.
	 */
	public boolean isItemValid(ItemStack stack) {
		if (stack.isEmpty() || stack.is(Baubles.Tags.ITEM_TRINKET))
			return true;
		return stack.is(this.slotTag) || stack.getOrDefault(Baubles.COMPONENT_BAUBLE, List.of()).contains(this);
	}

	/**
	 * Returns a pre-formatted {@link Component} for this {@link BaubleType}.
	 * @return The pre-formatted {@link Component}.
	 */
	public Component getDisplayName() {
		return NAME_PREFIX.copy().append(Component.translatable(this.nameKey));
	}
}
