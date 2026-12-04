package me.chaos.blaubles;

import me.chaos.blaubles.api.BaubleType;
import me.chaos.blaubles.api.blaubles;
import me.chaos.blaubles.api.blaublesEvents;
import me.chaos.blaubles.api.IBauble;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import me.chaos.blaubles.api.*;

/**
 * Common (server + client) event wiring. Client tick wiring lives in {@code blaublesClient}.
 */
public final class blaublesEventHandlers {

	private blaublesEventHandlers() { }

	public static void register() {
		// Server side tick for every player in every level.
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			for (ServerPlayer player : level.players())
				tickPlayer(player);
		});

		// When tags/datapacks (re)load, move items that are no longer valid for their slot back into the inventory.
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
			blaublesHolderAttachment holder = new blaublesHolderAttachment(player);
			for (BaubleType type : BaubleType.values()) {
				ItemStack stack = holder.getBaubleInSlot(type);
				if (!stack.isEmpty() && !type.isItemValid(stack)) {
					ItemStack copy = stack.copy();
					holder.setItem(type.ordinal(), ItemStack.EMPTY);
					player.getInventory().placeItemBackInInventory(copy, Prediction.SERVER_ONLY);
				}
			}
		});
	}

	/** Fires the worn tick event and {@link IBauble#onWornTick} for all equipped blaubles of this player. Runs on both sides. */
	public static void tickPlayer(Player player) {
		blaublesHolderAttachment holder = new blaublesHolderAttachment(player);
		for (BaubleType type : BaubleType.values()) {
			ItemStack stack = holder.getBaubleInSlot(type);
			if (stack.isEmpty())
				continue;
			blaublesEvents.WORN_TICK.invoker().onWornTick(type, stack, player);
			IBauble impl = blaubles.API.getBaubleImplementation(stack);
			if (impl != null)
				impl.onWornTick(type, stack, player);
		}
	}
}
