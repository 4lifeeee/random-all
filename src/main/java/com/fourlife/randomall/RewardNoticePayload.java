package com.fourlife.randomall;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RewardNoticePayload(int spinId, boolean block, Component name) implements CustomPacketPayload {
	public static final Type<RewardNoticePayload> TYPE = new Type<>(RandomAllBy4life.id("roulette_reward"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RewardNoticePayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, RewardNoticePayload::spinId,
		ByteBufCodecs.BOOL, RewardNoticePayload::block,
		ComponentSerialization.STREAM_CODEC, RewardNoticePayload::name,
		RewardNoticePayload::new
	);

	@Override
	public Type<RewardNoticePayload> type() {
		return TYPE;
	}
}
