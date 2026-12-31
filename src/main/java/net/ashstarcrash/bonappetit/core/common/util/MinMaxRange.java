package net.ashstarcrash.bonappetit.core.common.util;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * A number range used for drop counts.
 *
 * @param min lower bound
 * @param max upper bound
 */
public record MinMaxRange(float min, float max) {
    /**
     * Validates that {@code min} does not exceed {@code max}.
     *
     * @throws IllegalArgumentException if {@code min} is greater than {@code max}
     */
    public MinMaxRange {
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") > max (" + max + ")");
        }
    }

    /**
     * Returns a new range shifted by {@code delta} on both bounds.
     *
     * @param delta amount added to both {@link #min} and {@link #max}
     * @return offset range
     */
    public MinMaxRange offset(float delta) {
        return new MinMaxRange(this.min + delta, this.max + delta);
    }

    /**
     * Returns a new range with independent adjustments to {@link #min} and {@link #max}.
     *
     * @param minDelta amount added to {@link #min}
     * @param maxDelta amount added to {@link #max}
     * @return adjusted range
     */
    public MinMaxRange offset(float minDelta, float maxDelta) {
        return new MinMaxRange(this.min + minDelta, this.max + maxDelta);
    }

    /**
     * Samples an integer from this range by rounding both bounds and picking randomly.
     *
     * @param random random source
     * @return sampled integer in {@code [round(min), round(max)]}
     */
    public int sampleInt(RandomSource random) {
        int low = Math.round(this.min);
        int high = Math.round(this.max);
        return Mth.nextInt(random, low, Math.max(low, high));
    }
}