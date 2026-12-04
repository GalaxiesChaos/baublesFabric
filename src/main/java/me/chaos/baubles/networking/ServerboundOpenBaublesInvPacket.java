package me.chaos.blaubles.networking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import me.chaos.blaubles.api.blaubles;

public record ServerboundOpenblaublesInvPacket() implements CustomPacketPayload {

	public static final Type<ServerboundOpenblaublesInvPacket> TYPE = new Type<>(blaubles.Networking.OPEN_INV);
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundOpenblaublesInvPacket> STREAM_CODEC =
			StreamCodec.unit(new ServerboundOpenblaublesInvPacket());

	@Override
	public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
