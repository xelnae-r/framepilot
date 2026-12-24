package dev.framepilot;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArrays;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Compares FPS with and without the mod in interleaved phases, so slow drift hits both sides equally. */
public final class Benchmark {
	private static final boolean[] ORDER = {false, true, true, false, true, false, false, true};
	/** The game treats a frame limit of 260 as "unlimited". */
	static final int UNLIMITED = 260;
	/** The game keeps getting faster for a while after loading a world, which must not count for either side. */
	public static final int WARMUP_SECONDS = 10;
	private static final long SETTLE_NS = 1_000_000_000L;
	private static Benchmark running;

	/** Low is the average over the slowest 1% of frames. */
	public record Side(double fps, double low, double slowestPhase, double fastestPhase) {
	}

	public record Result(Side off, Side on) {
		public double gainPercent() {
			return (on.fps / off.fps - 1) * 100;
		}

		/** True if the phase results of both sides overlap, so the difference proves nothing. */
		public boolean withinNoise() {
			return on.slowestPhase <= off.fastestPhase && off.slowestPhase <= on.fastestPhase;
		}
	}

	private final long phaseNs;
	private final Consumer<Result> callback;
	private final LongArrayList[] samples = new LongArrayList[ORDER.length];
	private final int oldLimit;
	private final boolean oldVsync;
	private int phase;
	private long phaseTime;

	private Benchmark(int phaseSeconds, int warmupSeconds, Consumer<Result> callback) {
		this.phaseTime = -warmupSeconds * 1_000_000_000L;
		this.phaseNs = phaseSeconds * 1_000_000_000L;
		this.callback = callback;
		for (int i = 0; i < samples.length; i++) {
			samples[i] = new LongArrayList();
		}
		var options = Minecraft.getInstance().options;
		oldLimit = options.framerateLimit().get();
		oldVsync = options.enableVsync().get();
		options.framerateLimit().set(UNLIMITED);
		options.enableVsync().set(false);
	}

	public static int totalSeconds(int phaseSeconds) {
		return WARMUP_SECONDS + ORDER.length * (phaseSeconds + 1);
	}

	public static boolean start(int phaseSeconds, int warmupSeconds, Consumer<Result> callback) {
		if (running != null) {
			return false;
		}
		running = new Benchmark(phaseSeconds, warmupSeconds, callback);
		Governor.reset();
		return true;
	}

	/** Overrides the enabled setting while running; null means no override. */
	public static Boolean override() {
		return running == null ? null : ORDER[running.phase];
	}

	public static void cancel() {
		if (running != null) {
			running.restore();
			running = null;
		}
	}

	private void restore() {
		var options = Minecraft.getInstance().options;
		options.framerateLimit().set(oldLimit);
		options.enableVsync().set(oldVsync);
	}

	public static void onFrame(long durationNs) {
		Benchmark b = running;
		if (b == null) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.isPaused()) {
			cancel();
			FramePilot.message(Component.translatable("framepilot.bench.cancelled"));
			return;
		}
		b.phaseTime += durationNs;
		if (b.phaseTime > SETTLE_NS) {
			b.samples[b.phase].add(durationNs);
		}
		if (b.phaseTime < SETTLE_NS + b.phaseNs) {
			return;
		}
		b.phaseTime = 0;
		if (b.phase + 1 < ORDER.length) {
			b.phase++;
			return;
		}
		cancel();
		for (int i = 0; i < ORDER.length; i++) {
			FramePilot.LOGGER.info("Benchmark phase {} ({}): {} FPS", i + 1, ORDER[i] ? "on" : "off", number(fps(b.samples[i].toLongArray(), 0)));
		}
		b.callback.accept(new Result(b.side(false), b.side(true)));
	}

	private Side side(boolean on) {
		LongArrayList all = new LongArrayList();
		double min = Double.MAX_VALUE;
		double max = 0;
		for (int i = 0; i < ORDER.length; i++) {
			if (ORDER[i] == on) {
				double fps = fps(samples[i].toLongArray(), 0);
				min = Math.min(min, fps);
				max = Math.max(max, fps);
				all.addAll(samples[i]);
			}
		}
		long[] sorted = all.toLongArray();
		LongArrays.quickSort(sorted);
		int slowest = Math.max(1, sorted.length / 100);
		return new Side(fps(sorted, 0), fps(sorted, sorted.length - slowest), min, max);
	}

	private static double fps(long[] durations, int from) {
		long sum = 0;
		for (int i = from; i < durations.length; i++) {
			sum += durations[i];
		}
		return (durations.length - from) * 1e9 / sum;
	}

	public static void report(Result r) {
		FramePilot.message(Component.translatable("framepilot.bench.off", number(r.off.fps), number(r.off.low)));
		FramePilot.message(Component.translatable("framepilot.bench.on", number(r.on.fps), number(r.on.low)));
		FramePilot.message(r.withinNoise()
			? Component.translatable("framepilot.bench.noise", signed(r.gainPercent()))
			: Component.translatable("framepilot.bench.gain", signed(r.gainPercent())));
	}

	private static String number(double value) {
		return String.format(Locale.ROOT, "%.0f", value);
	}

	private static String signed(double value) {
		return String.format(Locale.ROOT, "%+.1f", value);
	}
}
