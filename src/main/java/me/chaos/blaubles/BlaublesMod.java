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
	public boolean hasBlaubleImplementation(ItemStack stack) {
		return getBlaubleImplementation(stack) != null;
	}

	@Override
	public @Nullable IBlauble getBlaubleImplementation(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		return stack.getItem() instanceof IBlauble b ? b : Blaubles.LOOKUP_BLAUBLE.find(stack, null);
	}

	@Override
	public boolean isBlaubleItem(ItemStack stack) {
		return !stack.isEmpty() && (hasBlaubleImplementation(stack) || BlaubleType.hasBlaubleData(stack));
	}

	@Override
	public List<BlaubleType> getBlaubleTypes(ItemStack stack) {
		if (!isBlaubleItem(stack))
			return new ArrayList<>();
		List<BlaubleType> fromComponent = stack.get(Blaubles.COMPONENT_BLAUBLE);
		if (fromComponent != null)
			return fromComponent;
		List<BlaubleType> list = new ArrayList<>();
		for (BlaubleType blaubleType : BlaubleType.values())
			if (blaubleType.isItemValid(stack))
				list.add(blaubleType);
		return list;
	}

	@Override
	public IBlaublesHolder getBlaublesInventory(Avatar player) {
		return new BlaublesHolderAttachment(player);
	}
}
