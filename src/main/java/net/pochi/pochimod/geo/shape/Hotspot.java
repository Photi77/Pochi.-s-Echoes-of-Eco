package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hotspot island chains, after Hawaii (see docs/landforms/hotspot.md).
 *
 * A plume of hot mantle stays where it is while the plate moves over it, about 10 cm a year. Each time
 * the plate has carried the last volcano away, a new one grows over the plume; so the islands lie in a
 * line along the plate's motion, the youngest and highest over the plume, the older ones further on,
 * lower and lower as they cool, sink and wear away, until they are seamounts under the sea.
 *
 * Here, in the middle of oceanic plates, one plume per few squares of CELL; its chain runs from the plume
 * along the plate's velocity, and ends where the plate or the ocean does. Islands are shield volcanoes:
 * broad, gently domed, with ridges along two or three rift zones from the summit; the youngest has a
 * pit crater at its top.
 */
public final class Hotspot implements ShapeModule {
    public static final String ID = "hotspot";
    private static final int CELL = 14000;
    private static final double BLEND = 6;

    /** One island or seamount: centre, radius at the floor, the floor, its top, age in the chain, rift zones. */
    public record Island(double x, double z, double radius, double floor, double top, int age, double[] rifts, long seed) {}

    private record Cell(long cx, long cz) {}

    private final HeightSource base;
    private final HotspotSettings set;
    private final double chance;
    private final long salt;
    private final double sea;
    private final ConcurrentHashMap<Cell, List<Island>> chains = new ConcurrentHashMap<>();

    /** @param chance share of the squares with a plume, before the conditions (an ocean plate, far from its edges) */
    public Hotspot(HeightSource base, HotspotSettings settings, double chance) {
        this.base = base;
        this.set = settings;
        this.chance = chance;
        this.salt = Noise.hash(base.settings().seed(), 81, 7);
        this.sea = base.settings().seaLevel();
    }

    // ------------------------------------------------------------------ chains

    /** The islands of the plume in this square, youngest first (empty if there is none). */
    public List<Island> chain(long cx, long cz) {
        Cell k = new Cell(cx, cz);
        List<Island> c = chains.get(k);
        if (c == null) {
            c = find(cx, cz);
            if (chains.size() > 512) chains.clear();
            chains.put(k, c);
        }
        return c;
    }

    private List<Island> find(long cx, long cz) {
        if (Noise.hash01(salt, cx, cz) >= chance) return List.of();
        double x = (cx + 0.2 + 0.6 * Noise.hash01(salt + 1, cx, cz)) * CELL;
        double z = (cz + 0.2 + 0.6 * Noise.hash01(salt + 2, cx, cz)) * CELL;
        GeoSample at = base.sample(x, z);
        if (at.continental() || at.edgeDist() < 900 || at.y() > sea - 20) return List.of();
        double v = Math.hypot(at.vx(), at.vz());
        if (v < 1e-6) return List.of();
        double ux = at.vx() / v, uz = at.vz() / v;
        long seed = Noise.hash(salt + 3, cx, cz);
        double hTop = set.heightMax() * (0.7 + 0.3 * Noise.hash01(seed, 1, 0));
        List<Island> out = new ArrayList<>();
        int n = (int) Math.round(set.islands());
        for (int k = 0; k < n; k++) {
            // carried along the plate's motion, with a little sideways wander
            double along = k * set.spacing() * (0.85 + 0.3 * Noise.hash01(seed, 10, k));
            double side = set.spacing() * 0.25 * (Noise.hash01(seed, 11, k) * 2 - 1);
            double ix = x + ux * along - uz * side, iz = z + uz * along + ux * side;
            GeoSample s = base.sample(ix, iz);
            if (s.plateId() != at.plateId() || s.continental() || s.y() > sea - 10) break;      // the chain ends with the ocean
            double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 12, k);
            r *= 1 + 0.05 * k;                                         // older shields have spread a little
            // older and older: lower, until under the sea
            double top = sea + hTop * Math.max(-0.45, 1 - 0.24 * k) * (0.85 + 0.3 * Noise.hash01(seed, 13, k));
            int nr = 2 + (int) (2 * Noise.hash01(seed, 14, k));
            double[] rifts = new double[nr];
            double a0 = 2 * Math.PI * Noise.hash01(seed, 15, k);
            for (int i = 0; i < nr; i++) rifts[i] = a0 + 2 * Math.PI * i / nr + 0.6 * (Noise.hash01(seed, 16 + i, k) - 0.5);
            out.add(new Island(ix, iz, r, s.y(), top, k, rifts, Noise.hash(seed, 20, k)));
        }
        return List.copyOf(out);
    }

    /** Every island whose foot may reach (x, z). */
    public List<Island> islandsNear(double x, double z) {
        double reach = set.spacing() * set.islands() * 1.2 + set.radiusMax() * 1.5;
        List<Island> found = new ArrayList<>();
        for (long cz = (long) Math.floor((z - reach) / CELL); cz <= (long) Math.floor((z + reach) / CELL); cz++)
            for (long cx = (long) Math.floor((x - reach) / CELL); cx <= (long) Math.floor((x + reach) / CELL); cx++)
                for (Island i : chain(cx, cz))
                    if (Math.abs(x - i.x) < i.radius * 1.3 && Math.abs(z - i.z) < i.radius * 1.3) found.add(i);
        return found;
    }

    // ------------------------------------------------------------------ height

    @Override
    public double height(double x, double z, GeoSample s) {
        double y = s.y();
        boolean hit = false;
        for (Island i : islandsNear(x, z)) {
            double v = shield(i, x, z);
            if (v <= y - BLEND) continue;
            y = smoothMax(y, v);
            hit = true;
        }
        return hit ? y : s.y();
    }

    /** A shield volcano: broad and gently domed, a ridge along each rift zone, a pit crater on the youngest. */
    private static double shield(Island i, double x, double z) {
        double dx = x - i.x, dz = z - i.z, r = Math.hypot(dx, dz);
        double th = Math.atan2(dz, dx);
        double lobe = 1 + 0.16 * Noise.fbm(i.seed, 1.8 * Math.cos(th), 1.3 * Math.sin(th), 3);
        double ridge = 0;
        for (double a : i.rifts) {
            double d = Math.atan2(Math.sin(th - a), Math.cos(th - a));
            ridge = Math.max(ridge, Math.exp(-sq(d / 0.22)));
        }
        double rad = i.radius * lobe * (1 + 0.1 * ridge);                  // the rift zones reach further out
        double t = r / rad;
        if (t >= 1) return Double.NEGATIVE_INFINITY;
        double h = i.top - i.floor;
        double v = i.floor + h * Math.pow(1 - t, 1.5) * (1 + 1.5 * t);       // flat on top, steepening down the flanks
        v += h * 0.05 * ridge * Math.sin(Math.PI * t);
        v += 4 * Noise.fbm(i.seed + 1, x / 90.0, z / 90.0, 3) * t * (1 - t) * 4;   // lava flows
        if (i.age == 0 && r < i.radius * 0.05) v -= 10 * (1 - sq(r / (i.radius * 0.05)));    // the pit crater
        return v;
    }

    private static double smoothMax(double a, double b) {
        double k = BLEND, hh = Math.max(k - Math.abs(a - b), 0) / k;
        return Math.max(a, b) + hh * hh * k * 0.25;
    }

    private static double sq(double v) { return v * v; }
}
