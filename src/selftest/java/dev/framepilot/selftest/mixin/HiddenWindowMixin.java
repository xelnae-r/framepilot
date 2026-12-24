package dev.framepilot.selftest.mixin;

import com.mojang.renderpearl.backend.opengl.GlBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Keeps the test window invisible so it never takes focus. */
@Mixin({GlBackend.class, VulkanBackend.class})
abstract class HiddenWindowMixin {
	private static final long SDL_WINDOW_HIDDEN = 8L;

	@ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_CreateWindow(Ljava/lang/CharSequence;IIJ)J"), index = 3)
	private long framepilot$hide(long flags) {
		return flags | SDL_WINDOW_HIDDEN;
	}
}
