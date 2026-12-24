package dev.framepilot.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.framepilot.Limits;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderDispatcher.class)
abstract class BlockEntityRenderDispatcherMixin {
	@WrapOperation(
		//#if >=1.21.9
		method = "tryExtractRenderState",
		//#else
		//$$ method = "render",
		//#endif
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;shouldRender(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/phys/Vec3;)Z")
	)
	//#if >=1.21.9
	private boolean framepilot$limitBlockEntities(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity, Vec3 cameraPos, Operation<Boolean> original) {
	//#elif >=1.21.6
	//$$ private boolean framepilot$limitBlockEntities(BlockEntityRenderer<?> renderer, BlockEntity blockEntity, Vec3 cameraPos, Operation<Boolean> original) {
	//#else
	//$$ private boolean framepilot$limitBlockEntities(BlockEntityRenderer<BlockEntity> renderer, BlockEntity blockEntity, Vec3 cameraPos, Operation<Boolean> original) {
	//#endif
		if (!original.call(renderer, blockEntity, cameraPos)) {
			return false;
		}
		// Beacon beams and the like are meant to be seen from far away.
		//#if >=1.21.6
		boolean seenFromAfar = renderer.shouldRenderOffScreen();
		//#else
		//$$ boolean seenFromAfar = renderer.shouldRenderOffScreen(blockEntity);
		//#endif
		return seenFromAfar || Limits.showBlockEntity(Vec3.atCenterOf(blockEntity.getBlockPos()).distanceToSqr(cameraPos));
	}
}
