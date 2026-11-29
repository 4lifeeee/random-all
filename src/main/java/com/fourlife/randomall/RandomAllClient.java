package com.fourlife.randomall;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class RandomAllClient implements ClientModInitializer {
	private static final int ROSE = 0xE88AAA;
	private static final int LIGHT_PINK = 0xFFC6DC;
	private static final int PALE_PINK = 0xFFE6EF;

	@Override
	public void onInitializeClient() {
		RouletteHud roulette = new RouletteHud();
		ClientTickEvents.END_CLIENT_TICK.register(roulette::tick);
		HudRenderCallback.EVENT.register(roulette::render);
		ClientPlayNetworking.registerGlobalReceiver(RouletteStartPayload.TYPE, (payload, context) -> roulette.start(payload));
		ClientPlayNetworking.registerGlobalReceiver(RewardNoticePayload.TYPE, (payload, context) -> {
			roulette.finish(payload.spinId());
			String key = payload.block() ? "message.random_all.reward.block" : "message.random_all.reward.item";
			context.client().gui.setOverlayMessage(Component.translatable(key, payload.name()), false);
		});

		ClientPlayNetworking.registerGlobalReceiver(FireworkBurstPayload.TYPE, (payload, context) -> {
			ClientLevel level = context.client().level;
			if (level != null) {
				playFirework(context.client(), level, Vec3.atCenterOf(payload.pos()));
			}
		});
	}

	private static void playFirework(Minecraft client, ClientLevel level, Vec3 center) {
		int ringCount = switch (client.options.particles().get()) {
			case ALL -> 16;
			case DECREASED -> 10;
			case MINIMAL -> 5;
		};
		for (int i = 0; i < ringCount; i++) {
			double angle = 2.0 * Math.PI * i / ringCount;
			double x = Math.cos(angle);
			double z = Math.sin(angle);
			boolean light = i % 2 == 0;
			spawnSpark(client.particleEngine, center.add(x * 0.12, 0.0, z * 0.12),
				new Vec3(x * 0.09, light ? 0.05 : 0.035, z * 0.09), light ? LIGHT_PINK : ROSE, 18 + i % 5);
		}

		// A few sparks rise inside the ring alongside the launched reward.
		int risingCount = Math.max(2, ringCount / 3);
		for (int i = 0; i < risingCount; i++) {
			double angle = 2.0 * Math.PI * i / risingCount;
			spawnSpark(client.particleEngine, center,
				new Vec3(Math.cos(angle) * 0.035, 0.13 + 0.013 * i, Math.sin(angle) * 0.035), LIGHT_PINK, 20 + i);
		}

		level.playLocalSound(center.x, center.y, center.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 0.35F, 1.2F, false);
	}

	private static void spawnSpark(ParticleEngine particles, Vec3 position, Vec3 velocity, int color, int lifetime) {
		if (particles.createParticle(ParticleTypes.FIREWORK, position.x, position.y, position.z,
			velocity.x, velocity.y, velocity.z) instanceof SimpleAnimatedParticle spark) {
			spark.setColor(color);
			spark.setFadeColor(PALE_PINK);
			spark.setLifetime(lifetime);
			spark.scale(0.72F);
		}
	}
}
