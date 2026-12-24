package dev.framepilot.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.framepilot.Limits;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderDispatcher.class)
abstract class BlockEntityRenderDispatcherMixin {
	@Shadow
	private Vec3 cameraPos;

	@ModifyExpressionValue(
		method = "tryExtractRenderState",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;shouldRender(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/phys/Vec3;)Z")
	)
	private boolean framepilot$limitBlockEntities(boolean visible, @Local(argsOnly = true) BlockEntity blockEntity, @Local(argsOnly = true) boolean isGloballyRendered) {
		// Beacon beams and the like are meant to be seen from far away.
		return visible && (isGloballyRendered || Limits.showBlockEntity(Vec3.atCenterOf(blockEntity.getBlockPos()).distanceToSqr(cameraPos)));
	}
}
