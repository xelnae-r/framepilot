package dev.framepilot.mixin;

import dev.framepilot.FramePilot;
import dev.framepilot.Limits;
import java.util.Map;
import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
//#if >=1.21.9
import net.minecraft.client.particle.ParticleGroup;
//#endif
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
abstract class ParticleEngineMixin {
	@Shadow
	@Final
	//#if >=1.21.9
	private Map<ParticleRenderType, ParticleGroup<?>> particles;
	//#else
	//$$ private Map<ParticleRenderType, Queue<Particle>> particles;
	//#endif
	@Shadow
	@Final
	private Queue<Particle> particlesToAdd;
	@Unique
	private int framepilot$alive;

	@Inject(method = "tick", at = @At("TAIL"))
	private void framepilot$count(CallbackInfo ci) {
		int alive = 0;
		for (var group : particles.values()) {
			alive += group.size();
		}
		framepilot$alive = alive;
	}

	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void framepilot$limitParticles(Particle particle, CallbackInfo ci) {
		// Item pickup animations and the elder guardian are gameplay feedback, not decoration.
		if (FramePilot.active() && framepilot$isDecoration(particle)
			&& framepilot$alive + particlesToAdd.size() >= Limits.particleLimit()) {
			Limits.skippedParticles++;
			ci.cancel();
		}
	}

	@Unique
	private static boolean framepilot$isDecoration(Particle particle) {
		//#if >=1.21.9
		return particle.getGroup() == ParticleRenderType.SINGLE_QUADS;
		//#else
		//$$ return particle.getRenderType() != ParticleRenderType.CUSTOM && particle.getRenderType() != ParticleRenderType.NO_RENDER;
		//#endif
	}
}
