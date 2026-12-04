package me.chaos.blaubles.api;

import io.netty.buffer.ByteBuf;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * A static utility class providing all sorts of constants and values for blaubles 2.
 * <p>
 * Client-only API (renderers) lives in {@code me.chaos.blaubles.api.client.BlaublesClientAPI}.
 * @author Tom Tanticle (Fabric port)
 * @version 1.0
 */
public final class Blaubles {

	/**
	 * The main {@link IBlaublesAPI} instance. Set once the mod has been initialised.
	 */
	public static IBlaublesAPI API;

	/**
	 * The mod id for blaubles 2.
	 */
	public static final String MOD_ID = "blaubles";

	/**
	 * The current API version. As long as the API version matches, mismatching versions of the mod will work.
	 */
	public static final String API_VERSION = "1.0";

	/**
	 * {@link Identifier} that identifies the {@link IBlaublesHolder} attachment.
	 */
	public static final Identifier ID_ATTACHMENT_BLAUBLES = id("blaubles");

	/**
	 * Fabric {@link ItemApiLookup} that lets you attach an {@link IBlauble} implementation to items that do not
	 * implement {@link IBlauble} themselves. Replaces the NeoForge {@code ItemCapability}.
	 * <p>
	 * Use {@code Blaubles.LOOKUP_BLAUBLE.registerForItems((stack, ctx) -> ..., MyItems.RING)} or
	 * {@code registerSelf(...)}. The context type is {@link Void}, always pass {@code null}.
	 */
	public static final ItemApiLookup<IBlauble, Void> LOOKUP_BLAUBLE = ItemApiLookup.get(id("blauble"), IBlauble.class, Void.class);

	/**
	 * {@link DataComponentType} used to create an {@link ItemStack} equipable in the given {@link BlaubleType}.
	 * Registered by blaubles 2 as {@code blaubles:blauble}.
	 */
	public static final DataComponentType<List<BlaubleType>> COMPONENT_BLAUBLE = DataComponentType.<List<BlaubleType>>builder()
			.persistent(enumCodec(BlaubleType.class).listOf())
			.networkSynchronized(ByteBufCodecs.<ByteBuf, BlaubleType>list().apply(enumStreamCodec(BlaubleType.class)))
			.build();

	/**
	 * Slot assignment {@link TagKey} definitions for blaubles 2.
	 * @see <a href=https://github.com/Tanticle/blaubles/wiki/Datapack-Configuration>blaubles 2 Wiki on Datapack Configuration</a>
	 */
	public static final class Tags {

		public static final TagKey<Item> ITEM_AMULET = item("amulet");
		public static final TagKey<Item> ITEM_RING = item("ring");
		public static final TagKey<Item> ITEM_BELT = item("belt");
		public static final TagKey<Item> ITEM_HEAD = item("head");
		public static final TagKey<Item> ITEM_BODY = item("body");
		public static final TagKey<Item> ITEM_CHARM = item("charm");
		public static final TagKey<Item> ITEM_TRINKET = item("any");

		private static TagKey<Item> item(String path) {
			return TagKey.create(Registries.ITEM, id(path));
		}
	}

	/**
	 * Texture path constants as {@link Identifier} for blaubles 2.
	 */
	public static final class Textures {

		public static final Identifier PLACEHOLDER_AMULET = id("container/slot/amulet");
		public static final Identifier PLACEHOLDER_BELT = id("container/slot/belt");
		public static final Identifier PLACEHOLDER_CHARM = id("container/slot/charm");
		public static final Identifier PLACEHOLDER_CHEST = id("container/slot/chest");
		public static final Identifier PLACEHOLDER_HEAD = id("container/slot/head");
		public static final Identifier PLACEHOLDER_RING = id("container/slot/ring");

		public static final Identifier UI_EXPANDED_INV = id("textures/gui/expanded_inventory.png");
		public static final Identifier UI_BLAUBLES_BUTTON = id("textures/gui/blaubles_button.png");
	}

	/**
	 * Network Packet ids as {@link Identifier} for blaubles 2.
	 */
	public static final class Networking {

		public static final Identifier OPEN_INV = id("open_inv");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static <E extends Enum<E>> Codec<E> enumCodec(Class<E> clazz) {
		return Codec.INT.xmap(i -> clazz.getEnumConstants()[i], Enum::ordinal);
	}

	private static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumStreamCodec(Class<E> clazz) {
		return new StreamCodec<>() {
			public E decode(ByteBuf buffer) { return clazz.getEnumConstants()[buffer.readInt()]; }
			public void encode(ByteBuf buffer, E value) { buffer.writeInt(value.ordinal()); }
		};
	}
}
