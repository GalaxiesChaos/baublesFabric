package me.chaos.blaubles;

import me.chaos.blaubles.api.BlaubleType;
import me.chaos.blaubles.api.Blaubles;
import me.chaos.blaubles.api.BlaublesEvents;
import me.chaos.blaubles.api.IBlauble;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import me.chaos.blaubles.api.*;

/**
 * Common (server + client) event wiring. Client tick wiring lives in {@code BlaublesClient}.
 */
public final class BlaublesEventHandlers {

	private BlaublesEventHandlers() { }

	public static void register() {
		// Server side tick for every player in every level.
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			for (ServerPlayer player : level.players())
				tickPlayer(player);
		});

		// When tags/datapacks (re)load, move items that are no longer valid for their slot back into the inventory.
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
			BlaublesHolderAttachment holder = new BlaublesHolderAttachment(player);
			for (BlaubleType type : BlaubleType.values()) {
				ItemStack stack = holder.getBlaubleInSlot(type);
				if (!stack.isEmpty() && !type.isItemValid(stack)) {
					ItemStack copy = stack.copy();
					holder.setItem(type.ordinal(), ItemStack.EMPTY);
					player.getInventory().placeItemBackInInventory(copy, Prediction.SERVER_ONLY);
				}
			}
		});
	}

	/** Fires the worn tick event and {@link IBlauble#onWornTick} for all equipped blaubles of this player. Runs on both sides. */
	public static void tickPlayer(Player player) {
		BlaublesHolderAttachment holder = new BlaublesHolderAttachment(player);
		for (BlaubleType type : BlaubleType.values()) {
			ItemStack stack = holder.getBlaubleInSlot(type);
			if (stack.isEmpty())
				continue;
			BlaublesEvents.WORN_TICK.invoker().onWornTick(type, stack, player);
			IBlauble impl = Blaubles.API.getBlaubleImplementation(stack);
			if (impl != null)
				impl.onWornTick(type, stack, player);
		}
	}
}
