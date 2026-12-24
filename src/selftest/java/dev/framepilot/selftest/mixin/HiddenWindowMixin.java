package dev.framepilot.selftest.mixin;

//#if >=26.3
import com.mojang.renderpearl.backend.opengl.GlBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//#else
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//$$ import com.mojang.blaze3d.platform.Window;
//$$ import org.lwjgl.glfw.GLFW;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps the test window invisible so it never takes focus. */
//#if >=26.3
@Mixin({GlBackend.class, VulkanBackend.class})
//#else
//$$ @Mixin(Window.class)
//#endif
abstract class HiddenWindowMixin {
	//#if >=26.3
	private static final long SDL_WINDOW_HIDDEN = 8L;

	@ModifyArg(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_CreateWindow(Ljava/lang/CharSequence;IIJ)J"), index = 3)
	private long framepilot$hide(long flags) {
		return flags | SDL_WINDOW_HIDDEN;
	}
	//#elif >=26.1
	//$$ @WrapOperation(method = "createGlfwWindow", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J"))
	//$$ private static long framepilot$hide(int width, int height, CharSequence title, long monitor, long share, Operation<Long> original) {
	//$$ 	GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
	//$$ 	return original.call(width, height, title, monitor, share);
	//$$ }
	//#else
	//$$ @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J"))
	//$$ private long framepilot$hide(int width, int height, CharSequence title, long monitor, long share, Operation<Long> original) {
	//$$ 	GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
	//$$ 	return original.call(width, height, title, monitor, share);
	//$$ }
	//#endif
}
