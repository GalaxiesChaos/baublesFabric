package me.chaos.blaubles.menu;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import me.chaos.blaubles.BlaublesHolderAttachment;
import me.chaos.blaubles.api.BaubleType;
import me.chaos.blaubles.api.Blaubles;
import me.chaos.blaubles.api.BlaublesEvents;
import me.chaos.blaubles.api.IBauble;

public class BaubleSlot extends Slot {

	private final BlaublesHolderAttachment holder;
	private final BaubleType type;

	/** Stack that was already reported as unequipped by a swap, so the follow-up {@link #onTake} does not report it twice. */
	private @Nullable ItemStack unequipReported;

	public BaubleSlot(BlaublesHolderAttachment holder, int index, int xPosition, int yPosition) {
		super(holder, index, xPosition, yPosition);
		this.holder = holder;
		this.type = BaubleType.bySlotId(index);
	}

	public BaubleType type() {
		return type;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		if (!type.isItemValid(stack))
			return false;
		if (stack.isEmpty())
			return true;
		Player player = holder.getPlayer();
		if (player == null)
			return true;
		IBauble impl = Blaubles.API.getBaubleImplementation(stack);
		if (impl != null && !impl.canEquip(type, stack, player))
			return false;
		return player.level().isClientSide() || BlaublesEvents.EQUIP.invoker().allowEquip(type, stack, player);
	}

	@Override
	public boolean mayPickup(Player player) {
		ItemStack current = getItem();
		if (current.isEmpty())
			return false;
		IBauble impl = Blaubles.API.getBaubleImplementation(current);
		if (impl != null && !impl.canUnequip(type, current, player))
			return false;
		return player.level().isClientSide() || BlaublesEvents.UNEQUIP.invoker().allowUnequip(type, current, player);
	}

	@Override
	public void onTake(Player player, ItemStack stack) {
		setChanged();
		if (stack.isEmpty())
			return;
		if (unequipReported == stack) {
			unequipReported = null;
			return;
		}
		notifyUnequipped(player, stack);
	}

	@Override
	public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
		boolean same = ItemStack.isSameItemSameComponents(oldStack, newStack);
		super.setByPlayer(newStack, oldStack);
		if (same || newStack.isEmpty())
			return; // Removals are reported through onTake, with the stack that was taken.
		Player player = holder.getPlayer();
		if (player == null)
			return;
		if (!oldStack.isEmpty()) {
			notifyUnequipped(player, oldStack);
			unequipReported = oldStack;
		}
		IBauble impl = Blaubles.API.getBaubleImplementation(newStack);
		if (impl != null)
			impl.onEquipped(type, newStack, player);
	}

	/** Called by the menu when a bauble was moved out of this slot by shift-clicking. */
	public void notifyUnequipped(Player player, ItemStack stack) {
		IBauble impl = Blaubles.API.getBaubleImplementation(stack);
		if (impl != null)
			impl.onUnequipped(type, stack, player);
	}

	@Override
	public @Nullable Identifier getNoItemIcon() {
		return type.getPlaceholderTexture();
	}
}
