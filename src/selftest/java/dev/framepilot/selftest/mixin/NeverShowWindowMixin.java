package dev.framepilot.selftest.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Window.class)
abstract class NeverShowWindowMixin {
	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_ShowWindow(J)Z"))
	private boolean framepilot$stayHidden(long window, Operation<Boolean> original) {
		return true;
	}

	/** The field starts as true, which would let the hidden game grab the mouse. */
	@ModifyReturnValue(method = "isFocused", at = @At("RETURN"))
	private boolean framepilot$neverFocused(boolean focused) {
		return false;
	}
}
