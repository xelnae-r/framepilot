package dev.framepilot.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.framepilot.Limits;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherMixin {
	@ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
	private boolean framepilot$limitEntities(boolean visible, Entity entity, Frustum culler, double camX, double camY, double camZ, float partialTicks) {
		return visible && Limits.showEntity(entity, culler, camX, camY, camZ);
	}
}
