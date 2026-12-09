package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;

/**
 * A large landform (volcano, basin, ...) that changes the ground before rivers are routed, so that
 * rivers follow it. Must be a pure function of its arguments.
 */
public interface ShapeModule {
    /** New ground height (Y) at (x, z). Return s.y() exactly where the module has no effect. */
    double height(double x, double z, GeoSample s);
}
