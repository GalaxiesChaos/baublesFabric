package me.chaos.blaubles;

import net.minecraft.world.Container;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import me.chaos.blaubles.api.BlaubleType;
import me.chaos.blaubles.api.IBlaublesHolder;

/**
 * A lightweight view onto the {@link ModRegistry#ATTACHMENT_BLAUBLES} attachment of an {@link Avatar}. It is both the
 * public {@link IBlaublesHolder} API object and the {@link Container} that backs the blauble slots of the expanded
 * inventory menu. All state lives in the attachment, so any number of views of the same avatar are consistent.
 */
public class BlaublesHolderAttachment implements IBlaublesHolder, Container {

	public static final int INVENTORY_SIZE = IBlaublesHolder.INVENTORY_SIZE;

	private final Avatar avatar;

	public BlaublesHolderAttachment(Avatar avatar) {
		this.avatar = avatar;
	}

	private BlaublesData data() {
		return avatar.getAttachedOrCreate(ModRegistry.ATTACHMENT_BLAUBLES);
	}

	private void publish(BlaublesData data) {
		// Setting a new object makes Fabric sync the attachment (server) and persist it.
		avatar.setAttached(ModRegistry.ATTACHMENT_BLAUBLES, data);
	}

	public Avatar getAvatar() {
		return avatar;
	}

	/** The owner as a {@link Player}, or {@code null} for other avatars (e.g. mannequins). */
	public @Nullable Player getPlayer() {
		return avatar instanceof Player player ? player : null;
	}

	// IBlaublesHolder

	@Override
	public ItemStack getBlaubleInSlot(BlaubleType type) {
		return data().get(type.ordinal());
	}

	@Override
	public boolean setBlaubleInSlot(BlaubleType type, ItemStack stack) {
		if (!type.isItemValid(stack))
			return false;
		setItem(type.ordinal(), stack);
		return true;
	}

	@Override
	public ItemStack[] getAllSlots() {
		return data().toArray();
	}

	// Container

	@Override
	public int getContainerSize() {
		return INVENTORY_SIZE;
	}

	@Override
	public boolean isEmpty() {
		return data().isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return slot >= 0 && slot < INVENTORY_SIZE ? data().get(slot) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		if (slot < 0 || slot >= INVENTORY_SIZE || count <= 0)
			return ItemStack.EMPTY;
		ItemStack stack = data().get(slot);
		if (stack.isEmpty())
			return ItemStack.EMPTY;
		ItemStack removed = stack.split(count);
		// If the stack became empty it has to be replaced by the canonical empty stack.
		publish(stack.isEmpty() ? data().with(slot, ItemStack.EMPTY) : data().touch());
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		if (slot < 0 || slot >= INVENTORY_SIZE)
			return ItemStack.EMPTY;
		ItemStack stack = data().get(slot);
		if (!stack.isEmpty())
			publish(data().with(slot, ItemStack.EMPTY));
		return stack;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot < 0 || slot >= INVENTORY_SIZE)
			return;
		publish(data().with(slot, stack));
	}

	@Override
	public void setChanged() {
		// Stacks may have been modified in place: publish a fresh instance so the change is synced and saved.
		publish(data().touch());
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		publish(BlaublesData.empty());
	}
}
