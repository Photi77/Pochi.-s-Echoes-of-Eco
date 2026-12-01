package net.pochi.pochimod.geo;

/** Ground height before rivers. A pure function of (x, z): same result from any thread, in any order. */
public interface HeightSource {
    GeoSettings settings();

    GeoSample sample(double x, double z);
}
