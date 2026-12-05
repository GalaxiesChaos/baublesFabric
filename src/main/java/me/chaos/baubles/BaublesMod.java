package me.chaos.baubles;

import me.chaos.baubles.api.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import me.chaos.baubles.api.*;
import me.chaos.baubles.networking.NetworkHandler;

import java.util.ArrayList;
import java.util.List;

public class BaublesMod implements ModInitializer, IBaublesAPI {

	@Override
	public void onInitialize() {
		Baubles.API = this;
		ModRegistry.init();
		NetworkHandler.register();
		BaublesEventHandlers.register();
	}

	// baubles API Implementation

	@Override
	public boolean hasBaubleImplementation(ItemStack stack) {
		return getBaubleImplementation(stack) != null;
	}

	@Override
	public @Nullable IBauble getBaubleImplementation(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		return stack.getItem() instanceof IBauble b ? b : Baubles.LOOKUP_BAUBLE.find(stack, null);
	}

	@Override
	public boolean isBaubleItem(ItemStack stack) {
		return !stack.isEmpty() && (hasBaubleImplementation(stack) || BaubleType.hasBaubleData(stack));
	}

	@Override
	public List<BaubleType> getBaubleTypes(ItemStack stack) {
		if (!isBaubleItem(stack))
			return new ArrayList<>();
		List<BaubleType> fromComponent = stack.get(Baubles.COMPONENT_BAUBLE);
		if (fromComponent != null)
			return fromComponent;
		List<BaubleType> list = new ArrayList<>();
		for (BaubleType baubleType : BaubleType.values())
			if (baubleType.isItemValid(stack))
				list.add(baubleType);
		return list;
	}

	@Override
	public IBaublesHolder getBaublesInventory(Avatar player) {
		return new BaublesHolderAttachment(player);
	}
}
