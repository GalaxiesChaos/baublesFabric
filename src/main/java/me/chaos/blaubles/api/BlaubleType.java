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
public enum BlaubleType {

	AMULET(Blaubles.Tags.ITEM_AMULET, Blaubles.Textures.PLACEHOLDER_AMULET, "name.blaubles.amulet"),
	RING_RIGHT(Blaubles.Tags.ITEM_RING, Blaubles.Textures.PLACEHOLDER_RING, "name.blaubles.ring"),
	RING_LEFT(Blaubles.Tags.ITEM_RING, Blaubles.Textures.PLACEHOLDER_RING, "name.blaubles.ring"),
	BELT(Blaubles.Tags.ITEM_BELT, Blaubles.Textures.PLACEHOLDER_BELT, "name.blaubles.belt"),
	HEAD(Blaubles.Tags.ITEM_HEAD, Blaubles.Textures.PLACEHOLDER_HEAD, "name.blaubles.head"),
	BODY(Blaubles.Tags.ITEM_BODY, Blaubles.Textures.PLACEHOLDER_CHEST, "name.blaubles.body"),
	CHARM(Blaubles.Tags.ITEM_CHARM, Blaubles.Textures.PLACEHOLDER_CHARM, "name.blaubles.charm");

	/**
	 * Translatable {@link Component} slot prefix for tooltips.
	 */
	public static final Component NAME_PREFIX = Component.translatable("name.blaubles.blauble").withStyle(ChatFormatting.GOLD).append(" - ");

	private final TagKey<Item> slotTag;
	private final Identifier placeholderTexture;
	private final String nameKey;

	BlaubleType(TagKey<Item> slotTag, Identifier placeholderTexture, String nameKey) {
		this.slotTag = slotTag;
		this.placeholderTexture = placeholderTexture;
		this.nameKey = nameKey;
	}

	/**
	 * Whether the given {@link ItemStack} has any {@link TagKey} assignments or {@link DataComponentType} that mark it as a blauble slot compatible item.
	 * @param stack The {@link ItemStack} to check.
	 * @return Whether the given {@link ItemStack} has any valid {@link TagKey} assignments or {@link DataComponentType}.
	 */
	public static boolean hasBlaubleData(ItemStack stack) {
		for (BlaubleType type : BlaubleType.values())
			if (type.isItemValid(stack))
				return true;
		return false;
	}

	/**
	 * Returns the {@link BlaubleType} slot from the provided {@link IBlaublesHolder} slot id. May be null if out of bounds.
	 * @param slotId The enum constant ordinal based on the {@link IBlaublesHolder} slot id.
	 * @return The {@link BlaubleType} corresponding to the {@link IBlaublesHolder} slot id, or null if out of bounds.
	 */
	public static @Nullable BlaubleType bySlotId(int slotId) {
		BlaubleType[] values = values();
		return slotId >= 0 && slotId < values.length ? values[slotId] : null;
	}

	/**
	 * Returns a {@link Identifier} to the placeholder texture of this {@link BlaubleType} slot.
	 * @return The {@link Identifier} of the texture.
	 */
	public Identifier getPlaceholderTexture() {
		return this.placeholderTexture;
	}

	/**
	 * Whether the given {@link ItemStack} is valid for this {@link BlaubleType}. Empty stacks are always valid.
	 * @param stack The {@link ItemStack} to check.
	 * @return Whether the given {@link ItemStack} is valid.
	 */
	public boolean isItemValid(ItemStack stack) {
		if (stack.isEmpty() || stack.is(Blaubles.Tags.ITEM_TRINKET))
			return true;
		return stack.is(this.slotTag) || stack.getOrDefault(Blaubles.COMPONENT_BLAUBLE, List.of()).contains(this);
	}

	/**
	 * Returns a pre-formatted {@link Component} for this {@link BlaubleType}.
	 * @return The pre-formatted {@link Component}.
	 */
	public Component getDisplayName() {
		return NAME_PREFIX.copy().append(Component.translatable(this.nameKey));
	}
}
