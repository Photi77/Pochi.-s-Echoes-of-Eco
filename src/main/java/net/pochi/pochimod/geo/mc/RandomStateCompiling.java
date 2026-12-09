package net.pochi.pochimod.geo.mc;

import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * The GeoWorld of the RandomState that is compiling density functions on this thread.
 *
 * Since 26.3 a density function is compiled to a sampler inside RandomState#getSampler, and nothing in the
 * compile context tells which world it is for. RandomStateMixin sets this around getSampler, so that
 * pochimod:geo_field and pochimod:geo_climate compile to samplers bound to that world's GeoWorld — wherever they
 * are used from (noise router, aquifers, spawn target, material rules).
 */
public final class RandomStateCompiling {
    private static final ThreadLocal<GeoWorld> CURRENT = new ThreadLocal<>();

    private RandomStateCompiling() {}

    /** Null when no RandomState is compiling, or its world does not use geo_field. */
    public static GeoWorld current() {
        return CURRENT.get();
    }

    /** Returns the previous value, to give back to {@link #restore}. */
    public static GeoWorld enter(GeoWorld world) {
        GeoWorld previous = CURRENT.get();
        CURRENT.set(world);
        return previous;
    }

    public static void restore(GeoWorld previous) {
        if (previous == null) CURRENT.remove();
        else CURRENT.set(previous);
    }
}
