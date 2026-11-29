package com.fourlife.randomall;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class RewardDistributionTest {
	private static final int SAMPLE_SIZE = 100_000;

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();

		RewardPool pool = RewardPool.fromRegistry(FeatureFlags.DEFAULT_FLAGS);
		RandomSource random = RandomSource.create(0x411FEL);
		Map<Item, Integer> counts = new HashMap<>();
		int blocks = 0;
		for (int trial = 0; trial < SAMPLE_SIZE; trial++) {
			Item reward = pool.pick(random);
			if (reward == null || reward == Items.AIR || reward == Items.COMMAND_BLOCK) {
				throw new AssertionError("Invalid reward: " + reward);
			}
			if (RewardPool.isBlockReward(reward)) {
				blocks++;
			}
			counts.merge(reward, 1, Integer::sum);
		}

		int otherItems = SAMPLE_SIZE - blocks;
		System.out.printf(Locale.ROOT, "%d draws: %d blocks (%.3f%%), %d other items (%.3f%%)%n",
			SAMPLE_SIZE, blocks, blocks * 100.0 / SAMPLE_SIZE, otherItems, otherItems * 100.0 / SAMPLE_SIZE);
		if (blocks < 97_800 || blocks > 98_200) {
			throw new AssertionError("Block rate outside 97.8% to 98.2%: " + blocks);
		}
		assertUniform("blocks", pool.blocks(), counts, blocks);
		assertUniform("other items", pool.otherItems(), counts, otherItems);
		assertMixedStrip(pool, Items.STONE, random);
		assertMixedStrip(pool, Items.DIAMOND, random);
	}

	private static void assertMixedStrip(RewardPool pool, Item winner, RandomSource random) {
		List<Item> previews = pool.previews(winner, random);
		if (previews.get(RouletteStartPayload.WINNER_INDEX) != winner
			|| previews.stream().noneMatch(RewardPool::isBlockReward)
			|| previews.stream().allMatch(RewardPool::isBlockReward)) {
			throw new AssertionError("Mixed roulette must show both categories and preserve the exact winner");
		}
	}

	private static void assertUniform(String name, List<Item> category, Map<Item, Integer> counts, int draws) {
		double expectedPerItem = (double) draws / category.size();
		double chiSquared = 0;
		for (Item item : category) {
			double difference = counts.getOrDefault(item, 0) - expectedPerItem;
			chiSquared += difference * difference / expectedPerItem;
		}
		int degreesOfFreedom = category.size() - 1;
		double upperLimit = degreesOfFreedom + 6 * Math.sqrt(2.0 * degreesOfFreedom);
		System.out.printf(Locale.ROOT, "%s: %d eligible, chi-squared %.2f (limit %.2f)%n",
			name, category.size(), chiSquared, upperLimit);
		if (chiSquared > upperLimit) {
			throw new AssertionError("Non-uniform selection of " + name);
		}
	}
}
