package me.chaos.blaubles.networking;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import me.chaos.blaubles.menu.ExpandedInventoryMenu;

public final class NetworkHandler {

	private NetworkHandler() { }

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(ServerboundOpenblaublesInvPacket.TYPE, ServerboundOpenblaublesInvPacket.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ServerboundOpenblaublesInvPacket.TYPE,
				(packet, context) -> serverHandleOpenInv(context.player()));
	}

	private static void serverHandleOpenInv(ServerPlayer player) {
		player.openMenu(new MenuProvider() {
			@Override
			public Component getDisplayName() {
				return Component.translatable("container.crafting");
			}

			@Override
			public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
				return new ExpandedInventoryMenu(containerId, inventory);
			}

			// Fabric Menu API (FabricMenuProvider, interface-injected into MenuProvider): keep the currently open
			// inventory screen on the client instead of closing it first. Replaces NeoForge's
			// shouldTriggerClientSideContainerClosingOnOpen() = false.
			public boolean shouldCloseCurrentScreen() {
				return false;
			}
		});
	}
}
