package me.chaos.blaubles.menu;

import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import me.chaos.blaubles.BlaublesHolderAttachment;
import me.chaos.blaubles.ModRegistry;
import me.chaos.blaubles.api.BlaubleType;
import me.chaos.blaubles.api.Blaubles;

import java.util.List;
import java.util.Optional;

public class ExpandedInventoryMenu extends AbstractCraftingMenu {

	private static final Identifier[] TEXTURE_EMPTY_SLOTS = new Identifier[] {
			InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
			InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
			InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
			InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
	};
	private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[] {
			EquipmentSlot.HEAD,
			EquipmentSlot.CHEST,
			EquipmentSlot.LEGS,
			EquipmentSlot.FEET
	};

	private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 2, 2);
	private final ResultContainer resultSlots = new ResultContainer();
	private final Player player;

	private final int blaublesInvIdStart;

	/**
	 * Used by both the server (via the {@code MenuProvider}) and the client (via the {@code MenuType}). The blaubles
	 * container is a view onto the attachment of the inventory's player, which is correct on both sides.
	 */
	public ExpandedInventoryMenu(int containerId, Inventory playerInventory) {
		super(ModRegistry.MENU_EXPANDED_INVENTORY, containerId, 2, 2);
		this.player = playerInventory.player;
		BlaublesHolderAttachment holder = new BlaublesHolderAttachment(playerInventory.player);

		// Crafting Slots
		this.addSlot(new ResultSlot(playerInventory.player, this.craftSlots, this.resultSlots, 0, 154, 28));
		for (int i = 0; i < 2; ++i)
			for (int ii = 0; ii < 2; ++ii)
				this.addSlot(new Slot(this.craftSlots, ii + i * 2, 116 + ii * 18, 18 + i * 18));

		// Armor Slots
		for (int i = 0; i < 4; ++i) {
			final EquipmentSlot equipmentslot = SLOT_IDS[i];
			this.addSlot(new Slot(playerInventory, 36 + (3 - i), 8, 8 + i * 18) {
				@Override
				public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
					playerInventory.player.onEquipItem(equipmentslot, oldStack, newStack);
					super.setByPlayer(newStack, oldStack);
				}

				@Override
				public int getMaxStackSize() {
					return 1;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return playerInventory.player.getEquipmentSlotForItem(stack) == equipmentslot;
				}

				@Override
				public boolean mayPickup(Player p) {
					ItemStack itemstack = this.getItem();
					return (itemstack.isEmpty() || p.isCreative() || !EnchantmentHelper.has(itemstack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(p);
				}

				@Override
				public Identifier getNoItemIcon() {
					return TEXTURE_EMPTY_SLOTS[equipmentslot.getIndex()];
				}
			});
		}

		// Main Inventory
		for (int i = 0; i < 3; ++i)
			for (int ii = 0; ii < 9; ++ii)
				this.addSlot(new Slot(playerInventory, ii + (i + 1) * 9, 8 + ii * 18, 84 + i * 18));

		// Hotbar
		for (int i = 0; i < 9; ++i)
			this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));

		// Offhand
		this.addSlot(new Slot(playerInventory, 40, 96, 62) {
			@Override
			public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
				playerInventory.player.onEquipItem(EquipmentSlot.OFFHAND, oldStack, newStack);
				super.setByPlayer(newStack, oldStack);
			}

			@Override
			public Identifier getNoItemIcon() {
				return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
			}
		});

		// blaubles
		this.blaublesInvIdStart = this.slots.size();
		for (int i = 0; i < 2; i++)
			for (int ii = 0; ii < 4; ii++) {
				int slot = i * 4 + ii;
				if (slot >= BlaublesHolderAttachment.INVENTORY_SIZE)
					break;
				this.addSlot(new BlaubleSlot(holder, slot, i * 19 + 77, ii * 18 + 8));
			}
	}

	/**
	 * Tries to merge {@code stack} into the blauble slot with the given menu index.
	 * @return {@code true} if the stack still has to be handled (not or only partially moved), {@code false} if it was fully moved.
	 */
	private boolean blaubleMoveStack(ItemStack stack, int slotId) {
		Slot slot = getSlot(slotId);
		if (!slot.hasItem()) {
			if (!slot.mayPlace(stack))
				return true;
			slot.setByPlayer(stack.copy());
			stack.setCount(0);
			return false;
		}
		ItemStack old = slot.getItem();
		if (old.isStackable() && ItemStack.isSameItemSameComponents(stack, old)) {
			int totalAmount = old.getCount() + stack.getCount();
			if (totalAmount <= old.getMaxStackSize()) {
				old.setCount(totalAmount);
				slot.setChanged();
				stack.setCount(0);
				return false;
			} else {
				int difference = totalAmount - old.getMaxStackSize();
				old.setCount(old.getMaxStackSize());
				slot.setChanged();
				stack.setCount(difference);
				return true;
			}
		}
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = this.slots.get(pIndex);
		if (slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();

			// blaubles -> inventory
			if (slot instanceof BlaubleSlot blaubleSlot) {
				if (!blaubleSlot.mayPickup(pPlayer))
					return ItemStack.EMPTY;
				if (this.moveItemStackTo(itemstack1, 9, 45, false)) {
					if (itemstack1.isEmpty()) {
						slot.set(ItemStack.EMPTY);
						blaubleSlot.notifyUnequipped(pPlayer, itemstack);
					} else {
						slot.setChanged();
					}
				}
				return ItemStack.EMPTY;
			}

			EquipmentSlot equipmentslot = pPlayer.getEquipmentSlotForItem(itemstack);

			// Inventory -> blaubles
			if (Blaubles.API.isBlaubleItem(itemstack1)) {
				if (itemstack1.is(Blaubles.Tags.ITEM_TRINKET)) {
					for (int i = 0; i < BlaublesHolderAttachment.INVENTORY_SIZE && !itemstack1.isEmpty(); i++)
						if (!blaubleMoveStack(itemstack1, blaublesInvIdStart + i))
							break;
				} else {
					for (BlaubleType type : Blaubles.API.getBlaubleTypes(itemstack1)) {
						if (itemstack1.isEmpty())
							break;
						if (!blaubleMoveStack(itemstack1, blaublesInvIdStart + type.ordinal()))
							break;
					}
				}
				if (itemstack1.isEmpty()) {
					slot.set(ItemStack.EMPTY);
					return ItemStack.EMPTY;
				}
				slot.setChanged();
				// Anything that did not fit into a blauble slot falls through to the vanilla behaviour.
				itemstack = itemstack1.copy();
			}

			if (pIndex == 0) {
				if (!this.moveItemStackTo(itemstack1, 9, 45, true)) {
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(itemstack1, itemstack);
			} else if (pIndex >= 1 && pIndex < 5) {
				if (!this.moveItemStackTo(itemstack1, 9, 45, false)) {
					return ItemStack.EMPTY;
				}
			} else if (pIndex >= 5 && pIndex < 9) {
				if (!this.moveItemStackTo(itemstack1, 9, 45, false)) {
					return ItemStack.EMPTY;
				}
			} else if (equipmentslot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !this.slots.get(8 - equipmentslot.getIndex()).hasItem()) {
				int i = 8 - equipmentslot.getIndex();
				if (!this.moveItemStackTo(itemstack1, i, i + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (equipmentslot == EquipmentSlot.OFFHAND && !this.slots.get(45).hasItem()) {
				if (!this.moveItemStackTo(itemstack1, 45, 46, false)) {
					return ItemStack.EMPTY;
				}
			} else if (pIndex >= 9 && pIndex < 36) {
				if (!this.moveItemStackTo(itemstack1, 36, 45, false)) {
					return ItemStack.EMPTY;
				}
			} else if (pIndex >= 36 && pIndex < 45) {
				if (!this.moveItemStackTo(itemstack1, 9, 36, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(itemstack1, 9, 45, false)) {
				return ItemStack.EMPTY;
			}

			if (itemstack1.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY, itemstack);
			} else {
				slot.setChanged();
			}

			if (itemstack1.getCount() == itemstack.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(pPlayer, itemstack1);
			if (pIndex == 0 && !itemstack1.isEmpty()) {
				pPlayer.getInventory().placeItemBackInInventory(itemstack1, Prediction.SERVER_ONLY);
			}
		}

		return itemstack;
	}

	@Override
	public void slotsChanged(Container inventory) {
		if (this.player.level() instanceof ServerLevel level && this.player instanceof ServerPlayer serverplayer) {
			CraftingInput craftinginput = craftSlots.asCraftInput();
			ItemStack itemstack = ItemStack.EMPTY;
			Optional<RecipeHolder<CraftingRecipe>> optional = level.getServer()
					.getRecipeManager()
					.getRecipeFor(RecipeType.CRAFTING, craftinginput, level, (RecipeHolder<CraftingRecipe>) null);
			if (optional.isPresent()) {
				RecipeHolder<CraftingRecipe> recipeholder = optional.get();
				CraftingRecipe craftingrecipe = recipeholder.value();
				if (resultSlots.setRecipeUsed(serverplayer, recipeholder)) {
					ItemStack itemstack1 = craftingrecipe.assemble(craftinginput);
					if (itemstack1.isItemEnabled(level.enabledFeatures())) {
						itemstack = itemstack1;
					}
				}
			}

			resultSlots.setItem(0, itemstack);
			setRemoteSlot(0, itemstack);
			serverplayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, itemstack));
		}
	}

	/**
	 * Called when the container is closed.
	 */
	@Override
	public void removed(Player player) {
		super.removed(player);
		this.resultSlots.clearContent();
		if (!player.level().isClientSide()) {
			this.clearContainer(player, this.craftSlots);
		}
	}

	@Override
	public boolean stillValid(Player pPlayer) {
		return true;
	}

	// Recipe Book

	@Override
	public Slot getResultSlot() {
		return this.slots.getFirst();
	}

	@Override
	protected Player owner() {
		return this.player;
	}

	@Override
	public List<Slot> getInputGridSlots() {
		return this.slots.subList(1, 5);
	}

	@Override
	public RecipeBookType getRecipeBookType() {
		return RecipeBookType.CRAFTING;
	}
}
