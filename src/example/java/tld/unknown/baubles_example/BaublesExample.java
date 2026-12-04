package me.chaos.blaubles_example;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import me.chaos.blaubles.api.BaubleType;
import me.chaos.blaubles.api.blaubles;

import java.util.List;

/**
 * Example addon showing how to add blaubles. Only loaded in the development environment.
 */
public class blaublesExample implements ModInitializer {

	public static final String MOD_ID = "blaubles_example";

	public static final Identifier ID = Identifier.fromNamespaceAndPath(MOD_ID, "ring");
	public static final Identifier ID_2 = Identifier.fromNamespaceAndPath(MOD_ID, "ring_2");

	// A bauble item implementing IBauble directly. Its slots are assigned through the datapack tags in data/blaubles/tags/item.
	public static final Item ITEM_RING = register(ID, key -> new TestRingItem(new Item.Properties().setId(key)));

	// A plain item that is made a bauble through the blaubles:bauble data component (body + amulet slot).
	public static final Item ITEM_RING_2 = register(ID_2, key -> new Item(new Item.Properties()
			.setId(key)
			.rarity(Rarity.RARE)
			.component(blaubles.COMPONENT_BAUBLE, List.of(BaubleType.BODY, BaubleType.AMULET))));

	private static Item register(Identifier id, java.util.function.Function<ResourceKey<Item>, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(key));
	}

	@Override
	public void onInitialize() {
		// Items are registered by the static initialiser above; touching the class is enough.
	}
}
