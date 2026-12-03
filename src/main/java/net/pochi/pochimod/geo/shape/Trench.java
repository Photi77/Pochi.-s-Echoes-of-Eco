package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * Ocean trenches (see docs/landforms/trench.md). Where an oceanic plate bends down under another plate,
 * the sea floor drops into a long narrow trough just off the edge: 7 to 11 km deep against some 4 km for
 * the ocean floor around it. GeoMap says how much of a trench each place is (GeoSample.trench); this
 * lowers the ocean floor by that much, never near a coast and never below the floor of the settings.
 */
public final class Trench implements ShapeModule {
    public static final String ID = "trench";

    private final TrenchSettings set;
    private final double sea;
    private final long seed;

    public Trench(HeightSource base, TrenchSettings settings) {
        this.set = settings;
        this.sea = base.settings().seaLevel();
        this.seed = Noise.hash(base.settings().seed(), 91, 3);
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        if (s.trench() <= 0.001 || s.y() > sea - 15) return s.y();
        // deep water only: no trench cuts up into a shelf or a coast
        double open = Noise.smoothstep(sea - 15, sea - 45, s.y());
        double along = 0.8 + 0.4 * (0.5 + 0.5 * Noise.fbm(seed, x / 2500.0, z / 2500.0, 2));     // deeper and shallower stretches
        double y = s.y() - set.depth() * s.trench() * open * along;
        return Math.max(Math.min(s.y(), set.floor()), y);
    }
}
