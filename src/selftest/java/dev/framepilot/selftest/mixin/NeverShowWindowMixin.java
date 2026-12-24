package dev.framepilot.selftest.mixin;

//#if >=26.4
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
//#endif
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Window.class)
abstract class NeverShowWindowMixin {
	//#if >=26.4
	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_ShowWindow(J)Z"))
	private boolean framepilot$stayHidden(long window, Operation<Boolean> original) {
		return true;
	}
	//#endif
}
