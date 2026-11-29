package com.fourlife.randomall;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FireworkBurstPayload(BlockPos pos) implements CustomPacketPayload {
	public static final Type<FireworkBurstPayload> TYPE = new Type<>(RandomAllBy4life.id("firework_burst"));
	public static final StreamCodec<ByteBuf, FireworkBurstPayload> STREAM_CODEC =
		BlockPos.STREAM_CODEC.map(FireworkBurstPayload::new, FireworkBurstPayload::pos);

	@Override
	public Type<FireworkBurstPayload> type() {
		return TYPE;
	}
}
