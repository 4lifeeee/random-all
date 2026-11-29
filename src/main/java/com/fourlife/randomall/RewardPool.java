package com.fourlife.randomall;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;

import org.jetbrains.annotations.Nullable;

record RewardPool(List<Item> blocks, List<Item> otherItems) {
	private static final int BLOCK_CHANCE_PERCENT = 98;
	private static final Set<ResourceLocation> EXCLUDED_ITEMS = Set.of(
		ResourceLocation.parse("random_all:random_all"),
		ResourceLocation.withDefaultNamespace("air"),
		ResourceLocation.withDefaultNamespace("barrier"),
		ResourceLocation.withDefaultNamespace("light"),
		ResourceLocation.withDefaultNamespace("structure_void"),
		ResourceLocation.withDefaultNamespace("structure_block"),
		ResourceLocation.withDefaultNamespace("jigsaw"),
		ResourceLocation.withDefaultNamespace("command_block"),
		ResourceLocation.withDefaultNamespace("chain_command_block"),
		ResourceLocation.withDefaultNamespace("repeating_command_block"),
		ResourceLocation.withDefaultNamespace("command_block_minecart"),
		ResourceLocation.withDefaultNamespace("debug_stick"),
		ResourceLocation.withDefaultNamespace("knowledge_book")
	);

	static RewardPool fromRegistry(FeatureFlagSet enabledFeatures) {
		List<Item> blocks = new ArrayList<>();
		List<Item> otherItems = new ArrayList<>();
		for (Item item : BuiltInRegistries.ITEM) {
			if (!item.isEnabled(enabledFeatures)
				|| EXCLUDED_ITEMS.contains(BuiltInRegistries.ITEM.getKey(item))
				|| item.getDefaultInstance().isEmpty()
				|| (item instanceof BlockItem blockItem && !blockItem.getBlock().isEnabled(enabledFeatures))) {
				continue;
			}
			(isBlockReward(item) ? blocks : otherItems).add(item);
		}
		return new RewardPool(List.copyOf(blocks), List.copyOf(otherItems));
	}

	static boolean isBlockReward(Item item) {
		return item instanceof BlockItem && !(item instanceof ItemNameBlockItem);
	}

	@Nullable Item pick(RandomSource random) {
		List<Item> category = categoryOrFallback(random.nextInt(100) < BLOCK_CHANCE_PERCENT);
		return category.isEmpty() ? null : category.get(random.nextInt(category.size()));
	}

	List<Item> previews(Item winner, RandomSource random) {
		List<Item> result = new ArrayList<>(RouletteStartPayload.PREVIEW_COUNT);
		for (int i = 0; i < RouletteStartPayload.PREVIEW_COUNT; i++) {
			// Mix both categories visibly in the strip. Only pick() sets the reward odds.
			List<Item> category = categoryOrFallback(i % 4 != 1);
			result.add(i == RouletteStartPayload.WINNER_INDEX ? winner : category.get(random.nextInt(category.size())));
		}
		return result;
	}

	private List<Item> categoryOrFallback(boolean block) {
		List<Item> category = block ? blocks : otherItems;
		return category.isEmpty() ? (block ? otherItems : blocks) : category;
	}
}
