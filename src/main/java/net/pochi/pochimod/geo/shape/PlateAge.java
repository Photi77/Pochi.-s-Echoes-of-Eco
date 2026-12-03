package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * The ocean floor deepens with its age (see docs/landforms/plate_age.md). New floor forms hot at a
 * spreading ridge, about 2500 m down, and sinks as it cools while the plate carries it away: depth grows
 * as the square root of age (Parsons and Sclater 1977), then levels off near 6000 m.
 *
 * GeoMap gives the age of the floor (GeoSample.age, from the distance to the plate's own ridges). Here
 * the depth of the sea is scaled from `ridge` of itself at age 0 to all of itself at age 1. Shelves and
 * coasts, which are not deep ocean floor, are left alone.
 */
public final class PlateAge implements ShapeModule {
    public static final String ID = "plate_age";

    private final PlateAgeSettings set;
    private final double sea;

    public PlateAge(HeightSource base, PlateAgeSettings settings) {
        this.set = settings;
        this.sea = base.settings().seaLevel();
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        if (s.continental() || s.age() >= 1 || s.y() > sea - 20) return s.y();
        double depth = sea - s.y();
        double f = set.ridge() + (1 - set.ridge()) * Math.sqrt(Math.max(0, s.age()));
        double open = Noise.smoothstep(20, 50, depth);              // only the deep floor, not shelves
        return sea - depth * (1 - (1 - f) * open);
    }
}
