package me.chaos.blaubles;

import me.chaos.blaubles.api.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import me.chaos.blaubles.api.*;
import me.chaos.blaubles.networking.NetworkHandler;

import java.util.ArrayList;
import java.util.List;

public class BlaublesMod implements ModInitializer, IBlaublesAPI {

	@Override
	public void onInitialize() {
		Blaubles.API = this;
		ModRegistry.init();
		NetworkHandler.register();
		BlaublesEventHandlers.register();
	}

	// blaubles API Implementation

	@Override
	public boolean hasBaubleImplementation(ItemStack stack) {
		return getBaubleImplementation(stack) != null;
	}

	@Override
	public @Nullable IBauble getBaubleImplementation(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		return stack.getItem() instanceof IBauble b ? b : Blaubles.LOOKUP_BAUBLE.find(stack, null);
	}

	@Override
	public boolean isBaubleItem(ItemStack stack) {
		return !stack.isEmpty() && (hasBaubleImplementation(stack) || BaubleType.hasBaubleData(stack));
	}

	@Override
	public List<BaubleType> getBaubleTypes(ItemStack stack) {
		if (!isBaubleItem(stack))
			return new ArrayList<>();
		List<BaubleType> fromComponent = stack.get(Blaubles.COMPONENT_BAUBLE);
		if (fromComponent != null)
			return fromComponent;
		List<BaubleType> list = new ArrayList<>();
		for (BaubleType baubleType : BaubleType.values())
			if (baubleType.isItemValid(stack))
				list.add(baubleType);
		return list;
	}

	@Override
	public IBlaublesHolder getBlaublesInventory(Avatar player) {
		return new BlaublesHolderAttachment(player);
	}
}
