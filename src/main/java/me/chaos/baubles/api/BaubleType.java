package me.chaos.blaubles.api;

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
 * An enum representing the 7 slots present in blaubles 2.
 * @author Tom Tanticle (Fabric port)
 */
public enum BaubleType {

	AMULET(blaubles.Tags.ITEM_AMULET, blaubles.Textures.PLACEHOLDER_AMULET, "name.blaubles.amulet"),
	RING_RIGHT(blaubles.Tags.ITEM_RING, blaubles.Textures.PLACEHOLDER_RING, "name.blaubles.ring"),
	RING_LEFT(blaubles.Tags.ITEM_RING, blaubles.Textures.PLACEHOLDER_RING, "name.blaubles.ring"),
	BELT(blaubles.Tags.ITEM_BELT, blaubles.Textures.PLACEHOLDER_BELT, "name.blaubles.belt"),
	HEAD(blaubles.Tags.ITEM_HEAD, blaubles.Textures.PLACEHOLDER_HEAD, "name.blaubles.head"),
	BODY(blaubles.Tags.ITEM_BODY, blaubles.Textures.PLACEHOLDER_CHEST, "name.blaubles.body"),
	CHARM(blaubles.Tags.ITEM_CHARM, blaubles.Textures.PLACEHOLDER_CHARM, "name.blaubles.charm");

	/**
	 * Translatable {@link Component} slot prefix for tooltips.
	 */
	public static final Component NAME_PREFIX = Component.translatable("name.blaubles.bauble").withStyle(ChatFormatting.GOLD).append(" - ");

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
	 * Returns the {@link BaubleType} slot from the provided {@link IblaublesHolder} slot id. May be null if out of bounds.
	 * @param slotId The enum constant ordinal based on the {@link IblaublesHolder} slot id.
	 * @return The {@link BaubleType} corresponding to the {@link IblaublesHolder} slot id, or null if out of bounds.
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
		if (stack.isEmpty() || stack.is(blaubles.Tags.ITEM_TRINKET))
			return true;
		return stack.is(this.slotTag) || stack.getOrDefault(blaubles.COMPONENT_BAUBLE, List.of()).contains(this);
	}

	/**
	 * Returns a pre-formatted {@link Component} for this {@link BaubleType}.
	 * @return The pre-formatted {@link Component}.
	 */
	public Component getDisplayName() {
		return NAME_PREFIX.copy().append(Component.translatable(this.nameKey));
	}
}
