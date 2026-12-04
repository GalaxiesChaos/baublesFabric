package me.chaos.blaubles_example;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import me.chaos.blaubles.api.BlaubleType;
import me.chaos.blaubles.api.IBlauble;

public class TestRingItem extends Item implements IBlauble {

	public TestRingItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public void onEquipped(BlaubleType type, ItemStack stack, Player player) {
		String side = player.level().isClientSide() ? "Client" : "Server";
		System.out.printf("Equipped a %s on the %s.%n", type.name(), side);
	}

	@Override
	public void onUnequipped(BlaubleType type, ItemStack stack, Player player) {
		String side = player.level().isClientSide() ? "Client" : "Server";
		System.out.printf("Unequipped a %s on the %s.%n", type.name(), side);
	}
}
