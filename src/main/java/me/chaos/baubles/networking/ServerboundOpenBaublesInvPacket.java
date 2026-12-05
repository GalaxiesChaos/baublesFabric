package me.chaos.baubles.networking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import me.chaos.baubles.api.Baubles;

public record ServerboundOpenBaublesInvPacket() implements CustomPacketPayload {

	public static final Type<ServerboundOpenBaublesInvPacket> TYPE = new Type<>(Baubles.Networking.OPEN_INV);
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundOpenBaublesInvPacket> STREAM_CODEC =
			StreamCodec.unit(new ServerboundOpenBaublesInvPacket());

	@Override
	public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
