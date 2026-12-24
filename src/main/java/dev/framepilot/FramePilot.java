package dev.framepilot;

//#if >=26.1
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//#else
//$$ import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
//$$ import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
//#endif

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//#if >=26.1
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//#else
//$$ import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#endif
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FramePilot implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("FramePilot");
	private static final int BENCH_SECONDS = 5;
	public static Config config = new Config();

	@Override
	public void onInitializeClient() {
		config = Config.load();
		//#if >=1.21.9
		KeyMapping toggle = new KeyMapping("key.framepilot.toggle", InputConstants.KEY_F9, KeyMapping.Category.MISC);
		//#else
		//$$ KeyMapping toggle = new KeyMapping("key.framepilot.toggle", InputConstants.KEY_F9, KeyMapping.CATEGORY_MISC);
		//#endif
		//#if >=26.1
		KeyMappingHelper.registerKeyMapping(toggle);
		//#else
		//$$ KeyBindingHelper.registerKeyBinding(toggle);
		//#endif
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			while (toggle.consumeClick()) {
				setEnabled(!config.enabled);
			}
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> Benchmark.cancel());
		registerCommands();
	}

	private static void registerCommands() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(literal("framepilot")
			.executes(c -> run(FramePilot::status))
			.then(literal("on").executes(c -> run(() -> setEnabled(true))))
			.then(literal("off").executes(c -> run(() -> setEnabled(false))))
			.then(literal("reload").executes(c -> run(() -> {
				config = Config.load();
				Governor.reset();
				status();
			})))
			.then(literal("target").then(argument("fps", IntegerArgumentType.integer(10, 1000)).executes(c -> run(() -> {
				config.targetFps = IntegerArgumentType.getInteger(c, "fps");
				config.save();
				status();
			}))))
			.then(literal("bench").executes(c -> run(() -> {
				if (Benchmark.start(BENCH_SECONDS, Benchmark.WARMUP_SECONDS, Benchmark::report)) {
					message(Component.translatable("framepilot.bench.start", Benchmark.totalSeconds(BENCH_SECONDS)));
				} else {
					message(Component.translatable("framepilot.bench.running"));
				}
			})))));
	}

	private static int run(Runnable action) {
		action.run();
		return 1;
	}

	private static void setEnabled(boolean enabled) {
		config.enabled = enabled;
		config.save();
		Governor.reset();
		message(Component.translatable(enabled ? "framepilot.on" : "framepilot.off"));
	}

	private static void status() {
		message(Component.translatable(config.enabled ? "framepilot.on" : "framepilot.off"));
		message(Component.translatable("framepilot.status", Minecraft.getInstance().getFps(), config.targetFps,
			Math.round(Governor.quality() * 100), Limits.lastHiddenEntities, Limits.lastHiddenBlockEntities, Limits.skippedParticles));
	}

	public static void message(Component text) {
		var player = Minecraft.getInstance().player;
		if (player != null) {
			//#if >=26.1
			player.sendSystemMessage(text);
			//#else
			//$$ player.displayClientMessage(text, false);
			//#endif
		}
	}

	public static boolean active() {
		Boolean override = Benchmark.override();
		return override != null ? override : config.enabled;
	}

	/** Called once per rendered frame with the full frame duration. */
	public static void onFrame(long durationNs) {
		if (Minecraft.getInstance().level == null) {
			Governor.reset();
		} else if (active()) {
			Governor.onFrame(durationNs);
		}
		if (active()) {
			Limits.endFrame();
		} else {
			Limits.reset();
		}
		Benchmark.onFrame(durationNs);
	}
}
