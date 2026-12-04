package me.chaos.blaubles.networking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import me.chaos.blaubles.api.Blaubles;

public record ServerboundOpenBlaublesInvPacket() implements CustomPacketPayload {

	public static final Type<ServerboundOpenBlaublesInvPacket> TYPE = new Type<>(Blaubles.Networking.OPEN_INV);
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundOpenBlaublesInvPacket> STREAM_CODEC =
			StreamCodec.unit(new ServerboundOpenBlaublesInvPacket());

	@Override
	public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
