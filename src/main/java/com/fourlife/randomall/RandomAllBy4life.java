package com.fourlife.randomall;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RandomAllBy4life implements ModInitializer {
	public static final String MOD_ID = "random_all";
	private static final double FIREWORK_RANGE = 48.0;
	private final Deque<PendingReward> pendingRewards = new ArrayDeque<>();
	private RewardPool rewardPool;
	private int nextSpinId;

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Block RANDOM_ALL_BLOCK = Registry.register(
		BuiltInRegistries.BLOCK,
		id("random_all"),
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(0.3F, 6.0F)
			.noLootTable()
			.sound(SoundType.AMETHYST))
	);

	public static final Item RANDOM_ALL_ITEM = Registry.register(
		BuiltInRegistries.ITEM,
		id("random_all"),
		new BlockItem(RANDOM_ALL_BLOCK, new Item.Properties()) {
			@Override
			public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
				super.appendHoverText(stack, context, lines, flag);
				lines.add(Component.translatable("tooltip.random_all.random_all").withStyle(ChatFormatting.GRAY));
			}
		}
	);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(FireworkBurstPayload.TYPE, FireworkBurstPayload.STREAM_CODEC);
		PayloadTypeRegistry.playS2C().register(RewardNoticePayload.TYPE, RewardNoticePayload.STREAM_CODEC);
		PayloadTypeRegistry.playS2C().register(RouletteStartPayload.TYPE, RouletteStartPayload.STREAM_CODEC);

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
			.register(entries -> entries.accept(RANDOM_ALL_ITEM));

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (state.is(RANDOM_ALL_BLOCK)
				&& level instanceof ServerLevel serverLevel
				&& player instanceof ServerPlayer serverPlayer
				&& serverPlayer.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) {
				startRoulette(serverLevel, serverPlayer, pos);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(this::tickRoulette);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			// Finish pending drops before the world is saved on a normal shutdown.
			while (!pendingRewards.isEmpty()) {
				dropReward(pendingRewards.removeFirst(), false);
			}
			rewardPool = null;
		});

		LOGGER.info("Random All by 4life initialized");
	}

	private void startRoulette(ServerLevel level, ServerPlayer player, BlockPos pos) {
		if (rewardPool == null) {
			rewardPool = RewardPool.fromRegistry(level.enabledFeatures());
			LOGGER.info("Random All reward pool contains {} blocks and {} other items",
				rewardPool.blocks().size(), rewardPool.otherItems().size());
		}

		Item rewardItem = rewardPool.pick(level.getRandom());
		if (rewardItem == null) {
			LOGGER.warn("No eligible rewards were found in the item registry");
			return;
		}

		int spinId = nextSpinId++;
		long dueTick = (long) level.getServer().getTickCount() + RouletteStartPayload.DURATION_TICKS;
		pendingRewards.addLast(new PendingReward(level, pos.immutable(), player.getUUID(), rewardItem, spinId, dueTick));

		ServerPlayNetworking.send(player, new RouletteStartPayload(spinId, rewardPool.previews(rewardItem, level.getRandom())));
	}

	private void tickRoulette(MinecraftServer server) {
		while (!pendingRewards.isEmpty() && pendingRewards.getFirst().dueTick() <= server.getTickCount()) {
			dropReward(pendingRewards.removeFirst(), true);
		}
	}

	private static void dropReward(PendingReward pending, boolean playEffects) {
		ServerLevel level = pending.level();
		BlockPos pos = pending.pos();
		level.getChunkAt(pos);
		ItemStack reward = pending.item().getDefaultInstance().copyWithCount(1);
		Vec3 center = Vec3.atCenterOf(pos);
		ItemEntity drop = new ItemEntity(level, center.x, center.y, center.z, reward, 0.0, 0.31, 0.0);
		// Keep the drop visible long enough to complete its arc near the player.
		drop.setPickUpDelay(20);
		if (!level.addFreshEntity(drop) || !playEffects) {
			return;
		}

		ServerPlayer player = level.getServer().getPlayerList().getPlayer(pending.playerId());
		if (player != null) {
			ServerPlayNetworking.send(player,
				new RewardNoticePayload(pending.spinId(), RewardPool.isBlockReward(pending.item()), reward.getHoverName()));
		}

		FireworkBurstPayload firework = new FireworkBurstPayload(pos);
		for (ServerPlayer viewer : PlayerLookup.around(level, center, FIREWORK_RANGE)) {
			ServerPlayNetworking.send(viewer, firework);
		}
	}

	private record PendingReward(ServerLevel level, BlockPos pos, UUID playerId, Item item, int spinId, long dueTick) {
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
