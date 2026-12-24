package dev.framepilot;

//#if >=26.3
import com.mojang.blaze3d.platform.Monitor;
//#endif
import net.minecraft.client.Minecraft;

/** Scales the limits down while the game misses the target FPS and back up once there is headroom. */
public final class Governor {
	private static final long INTERVAL_NS = 500_000_000L;
	private static double quality = 1.0;
	private static long elapsed;
	private static int frames;

	private Governor() {
	}

	public static double quality() {
		return quality;
	}

	public static void onFrame(long durationNs) {
		elapsed += durationNs;
		frames++;
		if (elapsed < INTERVAL_NS) {
			return;
		}
		double fps = frames * 1e9 / elapsed;
		elapsed = 0;
		frames = 0;
		if (!FramePilot.config.adaptive) {
			quality = 1.0;
			return;
		}

		// A frame limit or VSync caps the FPS, so don't chase a target above that cap
		// and accept reaching the cap as proof of headroom.
		int cap = frameCap(Minecraft.getInstance());
		double target = Math.min(FramePilot.config.targetFps, cap);
		if (fps < target * 0.92) {
			quality -= fps < target * 0.6 ? 0.15 : 0.05;
		} else if (fps > target * 1.15 || cap <= target * 1.15 && fps > target * 0.97) {
			quality += 0.03;
		}
		quality = Math.clamp(quality, FramePilot.config.minQuality, 1.0);
	}

	private static int frameCap(Minecraft minecraft) {
		//#if >=1.21.2
		int cap = minecraft.getFramerateLimitTracker().getFramerateLimit();
		//#else
		//$$ int cap = minecraft.options.framerateLimit().get();
		//#endif
		if (cap >= Benchmark.UNLIMITED) {
			cap = Integer.MAX_VALUE;
		}
		if (!minecraft.options.enableVsync().get()) {
			return cap;
		}
		//#if >=26.3
		Monitor monitor = minecraft.getWindow().findBestMonitor();
		int refreshRate = monitor == null ? 0 : Math.round(monitor.currentMode().getRefreshRate());
		//#else
		//$$ int refreshRate = minecraft.getWindow().getRefreshRate();
		//#endif
		return refreshRate > 0 ? Math.min(cap, refreshRate) : cap;
	}

	public static void reset() {
		quality = 1.0;
		elapsed = 0;
		frames = 0;
	}
}
