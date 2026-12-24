package dev.framepilot;

import java.util.Arrays;

/**
 * Keeps roughly the nearest N objects. The cutoff comes from all candidates of the previous frame,
 * including the ones that were hidden, so it stays stable instead of flickering.
 */
public final class NearestLimit {
	private static final double ALWAYS_KEEP_SQR = 6 * 6;

	private double[] distances = new double[512];
	private int count;
	private double cutoffSqr = Double.MAX_VALUE;

	public boolean test(double distanceSqr) {
		if (count == distances.length) {
			distances = Arrays.copyOf(distances, count * 2);
		}
		distances[count++] = distanceSqr;
		return distanceSqr <= cutoffSqr || distanceSqr <= ALWAYS_KEEP_SQR;
	}

	public void endFrame(int limit) {
		if (count <= limit) {
			cutoffSqr = Double.MAX_VALUE;
		} else {
			Arrays.sort(distances, 0, count);
			double wanted = distances[limit - 1];
			if (Math.abs(wanted - cutoffSqr) > cutoffSqr * 0.05) {
				cutoffSqr = wanted;
			}
		}
		count = 0;
	}

	public void reset() {
		count = 0;
		cutoffSqr = Double.MAX_VALUE;
	}
}
