package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.ClimateField;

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
    /** Atolls on the old sunken islands of the chains, in warm water (landforms entry). */
    public static final String ATOLL = "atoll";
    private static final int CELL = 14000;
    private static final double BLEND = 6;

    /**
     * One island or seamount: centre, radius at the floor, the floor, its top, age in the chain, rift zones;
     * its coral reef in warm water (reef: 0 none, FRINGING, BARRIER or ATOLL), the radius of an atoll's ring,
     * and where its shore lies (a share of the radius, 0 if under the sea).
     */
    public record Island(double x, double z, double radius, double floor, double top, int age, double[] rifts, long seed,
                         int reef, double ring, double shoreT) {}

    /** Darwin's order, as an island grows old and sinks: a reef along its shore, then round it, then alone. */
    public static final int FRINGING = 1, BARRIER = 2, ATOLL_REEF = 3;

    /** What the atoll makes of a place (atollKind). */
    public static final int NONE = 0, REEF = 1, LAGOON = 2, MOTU = 3;
    /** Sea warmth an atoll needs (ClimateField.seaWarmth, about -0.8 .. 0.8). */
    private static final double WARM = 0.1;
    /** Half width of the reef flat; depth of the lagoon. */
    private static final double REEF_HALF = 28, LAGOON_DEPTH = 12;

    private record Cell(long cx, long cz) {}

    private final HeightSource base;
    private final HotspotSettings set;
    private final double chance;
    private final long salt;
    private final double sea;
    private final double windward;
    private final boolean atolls;
    private final long worldSeed;
    private final ConcurrentHashMap<Cell, List<Island>> chains = new ConcurrentHashMap<>();

    /** @param chance share of the squares with a plume, before the conditions (an ocean plate, far from its edges) */
    public Hotspot(HeightSource base, HotspotSettings settings, double chance) { this(base, settings, chance, false); }

    /** @param atolls whether old islands sunk to about the sea in warm water become atolls */
    public Hotspot(HeightSource base, HotspotSettings settings, double chance, boolean atolls) {
        this.atolls = atolls;
        this.worldSeed = base.settings().seed();
        this.base = base;
        this.set = settings;
        this.chance = chance;
        this.salt = Noise.hash(base.settings().seed(), 81, 7);
        this.sea = base.settings().seaLevel();
        this.windward = 2 * Math.PI * Noise.hash01(salt + 9, 0, 0);     // where the trade winds come from, one for the world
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
            long is = Noise.hash(seed, 20, k);
            // Darwin: in warm water a young island has a reef along its shore; as it sinks the reef keeps
            // growing up to the sea, away from the shrinking island (a barrier reef round a lagoon); once the
            // island is gone a ring of reef round a lagoon is left (an atoll)
            int reef = 0;
            double ring = 0;
            if (atolls && top > sea - 60 && ClimateField.seaWarmth(worldSeed, ix, iz) > WARM) {
                if (k >= 3 && top < sea + 12) { reef = ATOLL_REEF; ring = r * (0.36 + 0.12 * Noise.hash01(is, 40, 0)); }
                else if (k >= 2 || top < sea + 12) reef = BARRIER;
                else reef = FRINGING;
            }
            out.add(new Island(ix, iz, r, s.y(), top, k, rifts, is, reef, ring, shoreT(s.y(), top)));
        }
        return List.copyOf(out);
    }

    /** Whether old islands in warm water have coral reefs in this world. */
    public boolean reefs() { return atolls; }

    /** Islands and seamounts whose centre lies in the area (for /geo locate). */
    public List<Island> islands(double minX, double minZ, double maxX, double maxZ) {
        double reach = set.spacing() * set.islands() * 1.2;          // a chain runs this far from its plume
        List<Island> found = new ArrayList<>();
        for (long cz = (long) Math.floor((minZ - reach) / CELL); cz <= (long) Math.floor((maxZ + reach) / CELL); cz++)
            for (long cx = (long) Math.floor((minX - reach) / CELL); cx <= (long) Math.floor((maxX + reach) / CELL); cx++)
                for (Island i : chain(cx, cz))
                    if (i.x >= minX && i.x < maxX && i.z >= minZ && i.z < maxZ) found.add(i);
        return found;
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
        List<Island> near = islandsNear(x, z);
        for (Island i : near) {
            double v = shield(i, x, z);
            if (v <= y - BLEND) continue;
            y = smoothMax(y, v);
            hit = true;
        }
        // reefs: the highest of them, but inside the lagoon of one no other reef rises (neighbouring reefs
        // grow together, with the reef round the outside)
        double reef = Double.NEGATIVE_INFINITY, cap = Double.POSITIVE_INFINITY;
        for (Island i : near) {
            if (i.reef == 0) continue;
            double v = atoll(i, x, z, sea);
            reef = Math.max(reef, v);
            if (inLagoon(i, x, z)) cap = Math.min(cap, v);
        }
        reef = Math.min(reef, cap);
        if (reef > y) { y = reef; hit = true; }
        if (!hit) return s.y();
        // the valleys of the old islands, cut into the islands together, so that a valley running into the
        // foot of the next island goes on to the sea; but where the next island stands well above this one
        // its lava has buried them
        if (set.valleys() > 0 && y > sea + 1) {
            double merged = y;
            for (Island i : near) {
                if (i.age == 0 || i.top <= sea + 8) continue;
                double own = shield(i, x, z);
                double buried = Noise.smoothstep(4, 20, merged - own);
                if (buried < 1) y = Math.min(y, merged + (valleys(i, x, z, merged, sea, set.valleys(), windward) - merged) * (1 - buried));
            }
        }
        return y;
    }

    /** How far along the radius (0..1) the smooth dome of a shield from floor to top meets the sea. */
    private double shoreT(double floor, double top) {
        if (top <= sea) return 0;
        double lo = 0, hi = 1, h = top - floor;
        for (int n = 0; n < 30; n++) {
            double t = (lo + hi) / 2;
            if (floor + h * Math.pow(1 - t, 1.5) * (1 + 1.5 * t) > sea) lo = t; else hi = t;
        }
        return lo;
    }

    /** Rift zones, 0..1: 1 along one, at angle th. */
    private static double ridge(Island i, double th) {
        double ridge = 0;
        for (double a : i.rifts) {
            double d = Math.atan2(Math.sin(th - a), Math.cos(th - a));
            ridge = Math.max(ridge, Math.exp(-sq(d / 0.22)));
        }
        return ridge;
    }

    /** The radius of the shield's foot at angle th: lobed, and further out along the rift zones. */
    private static double radAt(Island i, double th) {
        double lobe = 1 + 0.16 * Noise.fbm(i.seed, 1.8 * Math.cos(th), 1.3 * Math.sin(th), 3);
        return i.radius * lobe * (1 + 0.1 * ridge(i, th));
    }

    /** A shield volcano: broad and gently domed, a ridge along each rift zone, a pit crater on the youngest. */
    private static double shield(Island i, double x, double z) {
        double dx = x - i.x, dz = z - i.z, r = Math.hypot(dx, dz);
        double th = Math.atan2(dz, dx);
        double ridge = ridge(i, th);
        double rad = radAt(i, th);                                          // the rift zones reach further out
        double t = r / rad;
        if (t >= 1) return Double.NEGATIVE_INFINITY;
        double h = i.top - i.floor;
        double v = i.floor + h * Math.pow(1 - t, 1.5) * (1 + 1.5 * t);       // flat on top, steepening down the flanks
        v += h * 0.05 * ridge * Math.sin(Math.PI * t);
        v += 4 * Noise.fbm(i.seed + 1, x / 90.0, z / 90.0, 3) * t * (1 - t) * 4;   // lava flows
        if (i.age == 0 && r < i.radius * 0.05) v -= 10 * (1 - sq(r / (i.radius * 0.05)));    // the pit crater
        return v;
    }

    /**
     * Erosion of an old shield (Kauai): radial valleys with flat floors and steep walls whose heads are wide
     * rounded amphitheatres high on the island; between them sharp ridges. They deepen with the island's
     * age (fully from the second older island on) and are deeper on the windward side, where the rain falls.
     * The floor of a valley goes down towards the sea but not below it.
     */
    private static double valleys(Island i, double x, double z, double v, double sea, double share, double windward) {
        double dx = x - i.x, dz = z - i.z, r = Math.hypot(dx, dz), th = Math.atan2(dz, dx);
        double rad = i.radius * (1 + 0.16 * Noise.fbm(i.seed, 1.8 * Math.cos(th), 1.3 * Math.sin(th), 3));
        if (r >= rad) return v;
        double above = i.top - sea;
        double rain = 0.55 + 0.45 * Math.cos(th - windward);
        double depth = share * above * Math.min(1, i.age / 2.0) * rain;
        double t = r / rad;
        // the shore of the island: where the dome meets the sea, roughly
        double shore = Math.min(0.95, 1 - Math.pow(Math.max(0, (sea - i.floor) / (i.top - i.floor)), 0.6));
        double bend = 50 * Noise.fbm(i.seed + 5, x / 300.0, z / 300.0, 3) + 15 * Noise.fbm(i.seed + 6, x / 80.0, z / 80.0, 2);
        double a = th + bend / Math.max(r, 1);
        int count = 9 + (int) (5 * Noise.hash01(i.seed, 30, 0));
        double step = 2 * Math.PI / count, pos = a / step, y = v;
        // the floor of every valley: the smooth dome (no lava flows or rift ridges) less the depth, never
        // below the sea, so that it only goes down towards the sea and holds no lakes
        double h = i.top - i.floor;
        long i0 = (long) Math.floor(pos);
        for (long k = i0 - 1; k <= i0 + 1; k++) {
            long j = Math.floorMod(k, count);
            double centre = (k + 0.2 + 0.6 * Noise.hash01(i.seed + 31, j, 0)) * step;
            double head = (0.12 + 0.2 * Noise.hash01(i.seed + 31, j, 1)) * shore;      // the amphitheatre at its top
            double u = (t - head) / (shore - head);                                      // 0 at the head, 1 at the shore (and on into the sea)
            // width across: wide at the head and at the mouth, flat floor, steep walls
            double half = rad * (0.035 + 0.03 * Noise.hash01(i.seed + 31, j, 2)) * (1.6 - 0.7 * Noise.smoothstep(0, 0.35, u) + 0.4 * Math.min(u, 1.5));
            double across = Math.abs(a - centre) * r;
            double wall = 1 - Noise.smoothstep(0.6, 1.0, across / half);
            // above the head a rounded end, an amphitheatre about as wide as the valley
            double radial = u < 0 ? Math.max(0, 1 - 2 * sq((t - head) * rad / half)) : 1;
            double w = wall * radial;
            if (w <= 0) continue;
            double tt = Math.min(1, t);
            double dome = i.floor + h * Math.pow(1 - tt, 1.5) * (1 + 1.5 * tt);
            double floor = Math.max(sea + 1, dome - depth * (0.6 + 0.4 * Noise.hash01(i.seed + 31, j, 3)));
            y = Math.min(y, v + (Math.min(v, floor) - v) * w);
        }
        return y;
    }

    /**
     * The reef's outline at angle th: an atoll's ring is lobed, not a circle; a fringing reef lies just off
     * the shore, a barrier reef further out with a lagoon between.
     */
    private static double ringAt(Island i, double th) {
        double wob = Noise.fbm(i.seed + 42, 5 * Math.cos(th), 5 * Math.sin(th), 2);
        if (i.reef == ATOLL_REEF)
            return i.ring * (1 + 0.14 * Noise.fbm(i.seed + 41, 1.6 * Math.cos(th), 1.6 * Math.sin(th), 3) + 0.05 * wob);
        double shore = i.shoreT * radAt(i, th);
        return i.reef == FRINGING ? shore + 30 + 10 * wob : shore * 1.15 + 110 + 30 * wob;
    }

    /**
     * A reef: a reef flat just under the sea, as a ring; outside a steep reef front down to the volcano.
     * A barrier reef or an atoll also has low sand islets (motu) on parts of it, one or two passes through
     * it, deeper, and inside a flat lagoon with a few coral knolls. Where the island stands higher, it is
     * the island (the caller takes the higher of the two).
     */
    private static double atoll(Island i, double x, double z, double sea) {
        double dx = x - i.x, dz = z - i.z, r = Math.hypot(dx, dz), th = Math.atan2(dz, dx);
        double d = r - ringAt(i, th);
        double half = half(i, x, z);
        if (d > half) return sea - 1 - 1.2 * (d - half) - 0.004 * sq(d - half);          // the reef front
        double y;
        if (d >= -half) {
            y = sea - 1;
            // motu: sand islets on about a third of the ring
            double m = Noise.fbm(i.seed + 44, x / 160.0, z / 160.0, 3);
            double core = 1 - Math.abs(d) / (half * 0.85);
            if (i.reef != FRINGING && m > 0.12 && core > 0) y = sea - 1 + Math.min(1, (m - 0.12) * 5) * Math.min(1, core * 2) * (4 + 1.5 * m);
        } else {
            // the lagoon: down from the reef to a flat floor, with knolls
            double in = -d - half;
            y = sea - LAGOON_DEPTH + (LAGOON_DEPTH - 1) * Math.exp(-in / 22);
            double kn = Noise.fbm(i.seed + 45, x / 70.0, z / 70.0, 2);
            if (kn > 0.35) y = Math.max(y, sea - LAGOON_DEPTH + (LAGOON_DEPTH - 2) * Math.min(1, (kn - 0.35) * 5));
        }
        // passes: one or two gaps in the reef, a few blocks deep, where the lagoon meets the sea
        int passes = i.reef == FRINGING ? 0 : 1 + (int) (2 * Noise.hash01(i.seed, 46, 0));
        for (int p = 0; p < passes; p++) {
            double a = 2 * Math.PI * Noise.hash01(i.seed, 47, p);
            double gap = Math.abs(Math.IEEEremainder(th - a, 2 * Math.PI)) * r;
            if (gap < 18 && d > -half - 30) y = Math.min(y, sea - 5 + 4 * sq(gap / 18));
        }
        return y;
    }

    /** Half the width of the reef flat at (x, z). */
    private static double half(Island i, double x, double z) {
        return REEF_HALF * (0.8 + 0.4 * (0.5 + 0.5 * Noise.fbm(i.seed + 43, x / 120.0, z / 120.0, 2)));
    }

    /** Whether (x, z) lies inside the reef flat of a barrier reef or an atoll, in its lagoon. */
    private static boolean inLagoon(Island i, double x, double z) {
        if (i.reef == FRINGING) return false;
        double d = Math.hypot(x - i.x, z - i.z) - ringAt(i, Math.atan2(z - i.z, x - i.x));
        return d < -half(i, x, z);
    }

    /**
     * What the reefs make of (x, z), for the blocks: reef (coral), lagoon (sand), motu (sand), or none.
     * ground is the height of the ground there: where an island stands above its reef, it is the island.
     */
    public int atollKind(double x, double z, double ground) {
        if (!atolls) return NONE;
        List<Island> near = islandsNear(x, z);
        for (Island i : near) {
            if (i.reef == 0) continue;
            // inside a lagoon and under the sea, the lagoon (also over the drowned foot of the island)
            if (ground < sea - 0.5 && inLagoon(i, x, z)) return LAGOON;
        }
        for (Island i : near) {
            if (i.reef == 0) continue;
            double r = Math.hypot(x - i.x, z - i.z), th = Math.atan2(z - i.z, x - i.x);
            double d = r - ringAt(i, th);
            if (d > REEF_HALF * 3) continue;
            double y = atoll(i, x, z, sea);
            if (y < ground - 0.5) continue;
            if (Math.max(y, ground) > sea) return MOTU;          // above the sea: sand (motu, or the beach of a fringing reef)
            if (d > -REEF_HALF * 1.2 && d < REEF_HALF * 2.5 && y > sea - 9) return REEF;
        }
        return NONE;
    }

    /**
     * Whether (x, z) lies in the pit crater at the top of the youngest island of a chain (with margin blocks
     * round it). The river step makes a lake of the closed pit; new worlds fill it with lava (Kilauea).
     */
    public boolean inPit(double x, double z, double margin) {
        for (Island i : islandsNear(x, z)) {
            if (i.age != 0 || i.top <= sea) continue;
            if (Math.hypot(x - i.x, z - i.z) < i.radius * 0.05 + margin) return true;
        }
        return false;
    }

    /**
     * How far (x, z) lies outside the outer edge of the nearest coral reef's flat (negative inside it, in its
     * lagoon or on its island), for the warm sea round reefs; POSITIVE_INFINITY if no reef is within upTo.
     */
    public double reefDistance(double x, double z, double upTo) {
        if (!atolls) return Double.POSITIVE_INFINITY;
        double reach = set.spacing() * set.islands() * 1.2 + set.radiusMax() * 1.5 + upTo;
        double best = Double.POSITIVE_INFINITY;
        for (long cz = (long) Math.floor((z - reach) / CELL); cz <= (long) Math.floor((z + reach) / CELL); cz++)
            for (long cx = (long) Math.floor((x - reach) / CELL); cx <= (long) Math.floor((x + reach) / CELL); cx++)
                for (Island i : chain(cx, cz)) {
                    if (i.reef == 0) continue;
                    // the reef lies within the radius and a barrier reef's offshore reach
                    double out = i.radius * 1.5 + 200 + REEF_HALF * 1.2 + upTo;
                    if (Math.abs(x - i.x) > out || Math.abs(z - i.z) > out) continue;
                    double d = Math.hypot(x - i.x, z - i.z) - ringAt(i, Math.atan2(z - i.z, x - i.x)) - half(i, x, z);
                    best = Math.min(best, d);
                }
        return best <= upTo ? best : Double.POSITIVE_INFINITY;
    }

    private static double smoothMax(double a, double b) {
        double k = BLEND, hh = Math.max(k - Math.abs(a - b), 0) / k;
        return Math.max(a, b) + hh * hh * k * 0.25;
    }

    private static double sq(double v) { return v * v; }
}
