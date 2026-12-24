package dev.framepilot.selftest.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//#if >=26.3
//#elif >=26.2
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//#endif
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class NeverFocusedMixin {
	/** The game assumes focus at first, which would let the hidden window grab the mouse. */
	@ModifyReturnValue(method = "isWindowActive", at = @At("RETURN"))
	private boolean framepilot$neverFocused(boolean active) {
		return false;
	}
	//#if >=26.3
	//#elif >=26.2
	//$$
	//$$ @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwShowWindow(J)V"))
	//$$ private void framepilot$stayHidden(long window, Operation<Void> original) {
	//$$ }
	//#endif
}
