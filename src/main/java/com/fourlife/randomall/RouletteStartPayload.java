package com.fourlife.randomall;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;

public record RouletteStartPayload(int spinId, List<Item> items) implements CustomPacketPayload {
	static final int DURATION_TICKS = 48;
	static final int PREVIEW_COUNT = 24;
	static final int WINNER_INDEX = PREVIEW_COUNT - 4;
	public static final Type<RouletteStartPayload> TYPE = new Type<>(RandomAllBy4life.id("roulette_start"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RouletteStartPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, RouletteStartPayload::spinId,
		ByteBufCodecs.registry(Registries.ITEM).apply(ByteBufCodecs.list(PREVIEW_COUNT)), RouletteStartPayload::items,
		RouletteStartPayload::new
	);

	public RouletteStartPayload {
		if (items.size() != PREVIEW_COUNT) {
			throw new IllegalArgumentException("Invalid roulette preview length: " + items.size());
		}
		items = List.copyOf(items);
	}

	@Override
	public Type<RouletteStartPayload> type() {
		return TYPE;
	}
}
