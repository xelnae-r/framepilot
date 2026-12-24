package dev.framepilot.selftest;

import dev.framepilot.Benchmark;
import dev.framepilot.FramePilot;
import dev.framepilot.Governor;
import dev.framepilot.Limits;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//#if >=1.21.2
import net.minecraft.client.InactivityFpsLimit;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Creates a flat world, builds a mob farm scene and runs the mod against it. Lines start with SELFTEST. */
public final class Selftest implements ClientModInitializer {
	/** Checks every function but skips the long measurements. */
	private static final boolean QUICK = Boolean.getBoolean("framepilot.quick");
	private int step;
	private int wait;
	private int ticksInStep;
	private boolean busy;
	private boolean failed;
	private boolean particles;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private void tick(Minecraft mc) {
		if (particles) {
			command(mc, "particle minecraft:flame 0 -58 12 4 2 4 0.01 400 force");
		}
		// About 75 s at 20 ticks per second.
		if (++ticksInStep > 1500) {
			System.out.println("SELFTEST FAILED stuck in step " + step + ", screen " + screen(mc));
			mc.stop();
			return;
		}
		if (step > 1 && screen(mc) instanceof PauseScreen) {
			System.out.println("SELFTEST FAILED game was paused, pauseOnLostFocus=" + mc.options.pauseOnLostFocus);
			mc.stop();
			return;
		}
		if (busy || wait-- > 0) {
			return;
		}
		switch (step) {
			case 0 -> {
				if (!(screen(mc) instanceof TitleScreen) || loading(mc)) {
					return;
				}
				mc.options.pauseOnLostFocus = false;
				//#if >=1.21.2
				mc.options.inactivityFpsLimit().set(InactivityFpsLimit.MINIMIZED);
				//#endif
				mc.options.renderDistance().set(8);
				//#if >=26.1
				var settings = new LevelSettings("selftest", GameType.CREATIVE,
					new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), true, WorldDataConfiguration.DEFAULT);
				//#elif >=1.21.11
				//$$ var settings = new LevelSettings("selftest", GameType.CREATIVE, false, Difficulty.NORMAL, true,
				//$$ 	new net.minecraft.world.level.gamerules.GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
				//#elif >=1.21.2
				//$$ var settings = new LevelSettings("selftest", GameType.CREATIVE, false, Difficulty.NORMAL, true,
				//$$ 	new net.minecraft.world.level.GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
				//#else
				//$$ var settings = new LevelSettings("selftest", GameType.CREATIVE, false, Difficulty.NORMAL, true,
				//$$ 	new net.minecraft.world.level.GameRules(), WorldDataConfiguration.DEFAULT);
				//#endif
				mc.createWorldOpenFlows().createFreshLevel("selftest_" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
					r -> r.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), screen(mc));
			}
			case 1 -> {
				if (mc.player == null || screen(mc) != null) {
					return;
				}
				command(mc, "tp @a 0 -60 0 0 10");
				wait = 100;
			}
			case 2 -> {
				if (!QUICK) {
					bench("empty world", false);
				}
			}
			case 3 -> {
				command(mc, "gamerule minecraft:max_entity_cramming 0");
				command(mc, "gamerule maxEntityCramming 0");
				for (int i = 0; i < 300; i++) {
					command(mc, "summon cow " + (i % 3) + ".5 -60 " + (10 + i / 3 % 3) + ".5 {NoAI:1b}");
				}
				for (int i = 0; i < 600; i++) {
					command(mc, "summon item " + (-6 + i % 4) + ".5 -60 " + (8 + i / 4 % 2)
						+ ".5 {Item:{id:\"minecraft:diamond_sword\"},Age:-32768s,PickupDelay:32767s}");
				}
				for (int y = 0; y < 5; y++) {
					command(mc, "fill -20 " + (-60 + y) + " " + (20 + y * 2) + " 20 " + (-60 + y) + " " + (21 + y * 2) + " chest");
				}
				particles = true;
				wait = 100;
			}
			case 4 -> {
				check("scene loaded, entities: " + mc.level.getEntityCount(), mc.level.getEntityCount() > 850);
				bench("farm", true);
			}
			case 5 -> {
				FramePilot.config.enabled = true;
				FramePilot.config.targetFps = 1000;
				mc.options.framerateLimit().set(260);
				mc.options.enableVsync().set(false);
				wait = 200;
			}
			case 6 -> {
				check("entities hidden: " + Limits.lastHiddenEntities, Limits.lastHiddenEntities > 100);
				check("block entities hidden: " + Limits.lastHiddenBlockEntities, Limits.lastHiddenBlockEntities > 0);
				check("particles skipped: " + Limits.skippedParticles, Limits.skippedParticles > 0);
				check("quality drops below target: " + Governor.quality() + " at " + mc.getFps() + " FPS",
					mc.getFps() >= 920 || Governor.quality() < 0.9);
				screenshot(mc, "on.png");
				FramePilot.config.targetFps = 10;
			}
			case 7 -> {
				// Depends on the frame rate, so give a busy computer up to 40 s.
				if (Governor.quality() <= 0.99 && ticksInStep < 800) {
					return;
				}
				check("quality recovers: " + Governor.quality(), Governor.quality() > 0.99);
				FramePilot.config.enabled = false;
				wait = 10;
			}
			case 8 -> {
				Limits.endFrame();
				check("nothing hidden when off: " + Limits.lastHiddenEntities, Limits.lastHiddenEntities == 0);
				screenshot(mc, "off.png");
				wait = 20;
			}
			case 9 -> {
				System.out.println("SELFTEST " + (failed ? "FAILED" : "PASSED"));
				particles = false;
				mc.stop();
			}
			default -> {
				return;
			}
		}
		step++;
		ticksInStep = 0;
	}

	private void bench(String name, boolean expectGain) {
		busy = true;
		Benchmark.start(QUICK ? 1 : 3, QUICK ? 3 : Benchmark.WARMUP_SECONDS, r -> {
			System.out.println("SELFTEST bench " + name + ": " + r + " gain=" + r.gainPercent() + "% noise=" + r.withinNoise());
			check(name + (expectGain ? " shows a gain" : " shows no false gain"), expectGain ? !r.withinNoise() && r.gainPercent() > 0 : r.withinNoise() || Math.abs(r.gainPercent()) < 5);
			busy = false;
		});
	}

	private static Screen screen(Minecraft mc) {
		//#if >=26.2
		return mc.gui.screen();
		//#else
		//$$ return mc.screen;
		//#endif
	}

	private static boolean loading(Minecraft mc) {
		//#if >=26.2
		return mc.gui.overlay() != null;
		//#else
		//$$ return mc.getOverlay() != null;
		//#endif
	}

	private static void screenshot(Minecraft mc, String file) {
		//#if >=26.2
		var target = mc.gameRenderer.mainRenderTarget();
		//#else
		//$$ var target = mc.getMainRenderTarget();
		//#endif
		//#if >=1.21.6
		Screenshot.grab(mc.gameDirectory, file, target, 1, text -> System.out.println("SELFTEST screenshot " + text.getString()));
		//#else
		//$$ Screenshot.grab(mc.gameDirectory, file, target, text -> System.out.println("SELFTEST screenshot " + text.getString()));
		//#endif
	}

	private void check(String name, boolean ok) {
		failed |= !ok;
		System.out.println("SELFTEST " + (ok ? "ok   " : "FAIL ") + name);
	}

	private static void command(Minecraft mc, String command) {
		var server = mc.getSingleplayerServer();
		if (server != null) {
			server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command));
		}
	}
}
