package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * Transform faults, after the San Andreas fault (see docs/landforms/plates.md). Where two plates slide
 * past each other, everything that crosses the fault is torn and carried sideways: ridges and valleys
 * end at the fault and go on further along it, and streams make a dog-leg there (Wallace Creek, 130 m).
 * The fault itself is a straight valley, worn into the crushed rock, with sag ponds along it.
 *
 * GeoMap says how near a transform fault a column is, on which side, and which way that side moves.
 * Here the ground on each side is read from a point moved back along the fault: half the offset on one
 * side, half the other way on the other, over a narrow strip at the fault and fading out with the fault.
 * Rivers are routed afterwards, so they follow the offset valleys and bend at the fault.
 * Applied before the other shapes: it reads the plain ground again, and would wipe out a volcano.
 */
public final class Fault implements ShapeModule {
    public static final String ID = "fault";
    private static final double DRAG = 30;            // the offset builds up over this distance from the fault

    private final HeightSource base;
    private final FaultSettings set;
    private final double sea;
    private final long seed;

    public Fault(HeightSource base, FaultSettings settings) {
        this.base = base;
        this.set = settings;
        this.sea = base.settings().seaLevel();
        this.seed = Noise.hash(base.settings().seed(), 93, 5);
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        if (s.fault() < 0.02) return s.y();
        double dx = Math.cos(s.faultAngle()), dz = Math.sin(s.faultAngle());
        double half = 0.5 * set.offset() * s.fault() * Math.tanh(s.faultSide() / DRAG);
        double y = base.sample(x - dx * half, z - dz * half).y();
        // the valley along the fault, deeper in sag ponds here and there; only on land, never below the sea
        if (y > sea + 2) {
            double along = x * dx + z * dz;
            double pond = Noise.smoothstep(0.45, 0.8, Noise.fbm(seed, along / 110.0, 0.5, 2));
            double cut = set.depth() * (1 + 1.2 * pond) * s.fault() * Math.exp(-sq(s.faultSide() / (set.width() * (1 + 0.6 * pond))));
            y = Math.max(y - cut, Math.min(y, sea + 1));
        }
        return y;
    }

    private static double sq(double v) { return v * v; }
}
