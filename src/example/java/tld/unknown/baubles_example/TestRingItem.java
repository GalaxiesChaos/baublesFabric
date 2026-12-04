package me.chaos.blaubles_example;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import me.chaos.blaubles.api.BaubleType;
import me.chaos.blaubles.api.IBauble;

public class TestRingItem extends Item implements IBauble {

	public TestRingItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public void onEquipped(BaubleType type, ItemStack stack, Player player) {
		String side = player.level().isClientSide() ? "Client" : "Server";
		System.out.printf("Equipped a %s on the %s.%n", type.name(), side);
	}

	@Override
	public void onUnequipped(BaubleType type, ItemStack stack, Player player) {
		String side = player.level().isClientSide() ? "Client" : "Server";
		System.out.printf("Unequipped a %s on the %s.%n", type.name(), side);
	}
}
