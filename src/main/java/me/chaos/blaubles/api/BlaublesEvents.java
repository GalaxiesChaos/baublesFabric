package me.chaos.blaubles.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric events related to the blaubles mod. Replaces the NeoForge {@code blaublesEvent} classes.
 * <p>
 * "Cancellable" events use a boolean return value: return {@code false} to cancel (the first listener that returns
 * {@code false} wins), {@code true} to let the action proceed.
 * @author Tom Tanticle (Fabric port)
 */
public final class BlaublesEvents {

	private BlaublesEvents() { }

	/**
	 * Fired whenever it is checked whether an {@link ItemStack} may be put into a blauble slot. Return {@code false}
	 * to deny. This is a pure permission check and may be called more than once per attempt (for example while
	 * hovering or shift-clicking), so listeners must be free of side effects.
	 * <p>
	 * Only fires on the server and runs in addition to {@link IBlauble#canEquip(BlaubleType, ItemStack, Player)}.
	 */
	public static final Event<Equip> EQUIP = EventFactory.createArrayBacked(Equip.class, callbacks -> (type, stack, player) -> {
		for (Equip callback : callbacks)
			if (!callback.allowEquip(type, stack, player))
				return false;
		return true;
	});

	/**
	 * Fired whenever it is checked whether an {@link ItemStack} may be removed from a blauble slot. Return {@code false}
	 * to deny. Like {@link #EQUIP} this is a side-effect free permission check.
	 * <p>
	 * Only fires on the server and runs in addition to {@link IBlauble#canUnequip(BlaubleType, ItemStack, Player)}.
	 */
	public static final Event<Unequip> UNEQUIP = EventFactory.createArrayBacked(Unequip.class, callbacks -> (type, stack, player) -> {
		for (Unequip callback : callbacks)
			if (!callback.allowUnequip(type, stack, player))
				return false;
		return true;
	});

	/**
	 * Fired every tick for each {@link ItemStack} currently equipped in a blauble slot, before
	 * {@link IBlauble#onWornTick(BlaubleType, ItemStack, Player)}. Fires on the client and server.
	 */
	public static final Event<WornTick> WORN_TICK = EventFactory.createArrayBacked(WornTick.class, callbacks -> (type, stack, player) -> {
		for (WornTick callback : callbacks)
			callback.onWornTick(type, stack, player);
	});

	@FunctionalInterface
	public interface Equip {
		boolean allowEquip(BlaubleType type, ItemStack stack, Player player);
	}

	@FunctionalInterface
	public interface Unequip {
		boolean allowUnequip(BlaubleType type, ItemStack stack, Player player);
	}

	@FunctionalInterface
	public interface WornTick {
		void onWornTick(BlaubleType type, ItemStack stack, Player player);
	}
}
