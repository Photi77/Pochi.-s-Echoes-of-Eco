package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.RiverNetwork;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * River deltas (see docs/landforms/sediment.md), after the Nile and the Ebro: where a large river comes out onto
 * a shallow sea, the mud it carries builds a fan of low, flat land out into the sea, crossed by the branches the
 * river splits into (distributaries) on their way to the sea.
 *
 * After rivers (GeoWorld): sea columns in the fan become land one or two blocks above the sea, sloping down under
 * the water at the front of the fan; the branches are channels of water at sea level through the land. A delta
 * starts at the mouth of a river (a land routing cell flowing into the sea) at least MIN_WIDTH wide, where the sea
 * in front is shallow.
 */
public final class Delta {
    public static final String ID = "delta";
    private static final double MIN_WIDTH = 12;     // the river at least this wide at its mouth
    private static final double SHELF = 14;         // the sea in front no deeper than this
    private static final double SIZE = 13;          // the fan reaches this many river widths out (200 .. MAX)
    private static final double MAX = 800;
    private static final double SPREAD = 1.45;      // half the angle of the fan (radians): out to the coast on either side
    private static final double LAND = 0.88;        // inside this share of the fan's radius it is land
    private static final int TILE = 512;            // deltas are looked up by squares of this size
    private static final int MAX_TILES = 4096;

    /** A branch: its points {x, z} and its width. */
    private record Branch(double[][] p, double width) {}

    /** A delta: the apex (the river mouth), the way out to sea, the radius, its branches and a box. */
    public record Site(double x, double z, double angle, double radius, List<Branch> branches, double[] lobes,
                       double minX, double minZ, double maxX, double maxZ, long seed) {}

    private final RiverNetwork net;
    private final double chance, sea;
    private final int C;
    private final long salt;
    private final ConcurrentHashMap<Long, List<Site>> tiles = new ConcurrentHashMap<>();

    public Delta(RiverNetwork net, double chance) {
        this.net = net;
        this.chance = chance;
        this.sea = net.geo().settings().seaLevel();
        this.C = net.settings().cellSize();
        this.salt = Noise.hash(net.geo().settings().seed(), 131, 37);
    }

    /**
     * The delta's ground at (x, z) where it has one: {ground, water, width} with water NaN on land and the sea level
     * in a branch (width: the branch's); null outside every delta. seabed is the ground there before (the floor of the sea).
     */
    public double[] at(double x, double z, double seabed) {
        double ground = Double.POSITIVE_INFINITY, water = Double.NaN, wide = 0;
        boolean any = false;
        for (Site s : tile(Math.floorDiv((long) Math.floor(x), TILE), Math.floorDiv((long) Math.floor(z), TILE))) {
            if (x < s.minX || x > s.maxX || z < s.minZ || z > s.maxZ) continue;
            double dx = x - s.x, dz = z - s.z, d = Math.hypot(dx, dz);
            double th = Math.atan2(dz, dx) - s.angle;
            th = Math.atan2(Math.sin(th), Math.cos(th));
            double r = reach(s, th);
            if (r <= 0 || d >= r * 1.25) continue;
            double q = d / r;
            // the fan: land rising a little toward the apex, then the front sloping under the water to the floor
            double g = q < LAND ? sea + 1 + 1.5 * (1 - q / LAND) * 0.6
                    : sea + 1 - (sea + 1 - seabed) * Noise.smoothstep(LAND, 1.25, q) - 2 * Noise.smoothstep(LAND, LAND + 0.08, q);
            g = Math.max(g, seabed);
            // the branches: water at the sea level, the bed a little below
            for (Branch b : s.branches) {
                if (q >= LAND + 0.04) break;                     // the branches end at the front of the land
                double bd = distance(b.p, x, z), half = b.width / 2;
                if (bd < half + 2) {
                    double bed = sea - 1.5 - b.width / 12 * (1 - (bd / (half + 2)) * (bd / (half + 2)));
                    if (bd < half) { water = sea; wide = Math.max(wide, b.width); g = Math.min(g, bed); }
                    else g = Math.min(g, sea + 0.5);
                }
            }
            if (!any || g > ground) ground = g;   // where fans overlap, the higher ground
            any = true;
        }
        return any ? new double[]{ground, water, wide} : null;
    }

    /** Whether (x, z) is on the land of a delta (for the biomes: no beach there). */
    public boolean onLand(double x, double z) {
        for (Site s : tile(Math.floorDiv((long) Math.floor(x), TILE), Math.floorDiv((long) Math.floor(z), TILE))) {
            if (x < s.minX || x > s.maxX || z < s.minZ || z > s.maxZ) continue;
            double th = Math.atan2(z - s.z, x - s.x) - s.angle;
            th = Math.atan2(Math.sin(th), Math.cos(th));
            double r = reach(s, th);
            if (r > 0 && Math.hypot(x - s.x, z - s.z) < r * LAND) return true;
        }
        return false;
    }

    /** Deltas whose apex lies in the area. */
    public List<Site> sites(double minX, double minZ, double maxX, double maxZ) {
        List<Site> out = new ArrayList<>();
        for (int gz = net.cellZ(minZ); gz <= net.cellZ(maxZ); gz++)
            for (int gx = net.cellX(minX); gx <= net.cellX(maxX); gx++) {
                Site s = site(gx, gz);
                if (s != null && s.x >= minX && s.x <= maxX && s.z >= minZ && s.z <= maxZ) out.add(s);
            }
        return out;
    }

    /** The branches of a site, the main one first: each {x, z} points, with the width last as {width, 0}. */
    public static List<double[][]> branches(Site s) {
        List<double[][]> out = new ArrayList<>();
        for (Branch b : s.branches) {
            double[][] p = java.util.Arrays.copyOf(b.p, b.p.length + 1);
            p[b.p.length] = new double[]{b.width, 0};
            out.add(p);
        }
        return out;
    }

    /**
     * The radius of the fan at angle th from its axis (0 outside it): wide enough at the sides to meet the coast,
     * pushed out in lobes where the branches end (the mud is dropped at their mouths), and ragged.
     */
    private static double reach(Site s, double th) {
        double u = th / SPREAD;
        // near the apex the land reaches round to the coast behind it, so that no gap is left there
        double near = Math.abs(th) < 2.4 ? s.radius * 0.3 : 0;
        if (Math.abs(u) >= 1) return near;
        double lobe = 0;
        for (double a : s.lobes) {
            double d = Math.atan2(Math.sin(th - a), Math.cos(th - a)) / 0.22;
            lobe = Math.max(lobe, Math.exp(-d * d));
        }
        double base = Math.pow(1 - u * u, 0.35) * (0.62 + 0.38 * lobe);
        return Math.max(near, s.radius * base * (0.85 + 0.3 * (0.5 + 0.5 * Noise.fbm(s.seed, th * 6, 0.5, 3))));
    }

    private static double distance(double[][] p, double x, double z) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i + 1 < p.length; i++) {
            double ex = p[i + 1][0] - p[i][0], ez = p[i + 1][1] - p[i][1], len2 = ex * ex + ez * ez;
            double t = len2 > 0 ? Math.max(0, Math.min(1, ((x - p[i][0]) * ex + (z - p[i][1]) * ez) / len2)) : 0;
            best = Math.min(best, Math.hypot(x - p[i][0] - t * ex, z - p[i][1] - t * ez));
        }
        return best;
    }

    /** The deltas whose box reaches into the square (tx, tz). */
    private List<Site> tile(long tx, long tz) {
        long key = (tx << 32) ^ (tz & 0xffffffffL);
        List<Site> t = tiles.get(key);
        if (t != null) return t;
        t = find(tx, tz);
        if (tiles.size() > MAX_TILES) tiles.clear();
        tiles.put(key, t);
        return t;
    }

    private List<Site> find(long tx, long tz) {
        List<Site> out = new ArrayList<>();
        double x0 = tx * TILE - MAX * 1.3, z0 = tz * TILE - MAX * 1.3, x1 = (tx + 1) * TILE + MAX * 1.3, z1 = (tz + 1) * TILE + MAX * 1.3;
        for (int gz = net.cellZ(z0); gz <= net.cellZ(z1); gz++)
            for (int gx = net.cellX(x0); gx <= net.cellX(x1); gx++) {
                Site s = site(gx, gz);
                if (s != null && s.maxX >= tx * TILE && s.minX <= (tx + 1) * TILE && s.maxZ >= tz * TILE && s.minZ <= (tz + 1) * TILE) out.add(s);
            }
        return out;
    }

    private final ConcurrentHashMap<Long, Site> mouths = new ConcurrentHashMap<>();
    private static final Site NONE = new Site(0, 0, 0, 0, List.of(), new double[0], 0, 0, 0, 0, 0);

    /** The delta at the mouth of routing cell (gx, gz), or null. */
    private Site site(int gx, int gz) {
        if (net.isOcean(gx, gz)) return null;
        long key = ((long) gx << 32) ^ (gz & 0xffffffffL);
        Site s = mouths.get(key);
        if (s == null) {
            s = make(gx, gz);
            if (mouths.size() > 1 << 18) mouths.clear();
            mouths.put(key, s);
        }
        return s == NONE ? null : s;
    }

    private Site make(int gx, int gz) {
        int r = net.receiverDir(gx, gz);
        if (r < 0) return NONE;
        int rx = gx + RiverNetwork.dx(r), rz = gz + RiverNetwork.dz(r);
        if (!net.isOcean(rx, rz)) return NONE;
        double width = net.width(gx, gz);
        if (width < MIN_WIDTH) return NONE;
        long seed = Noise.hash(salt, gx, gz);
        if (Noise.hash01(seed, 1, 0) >= chance) return NONE;
        double[] p = net.channelPoint(gx, gz);
        double ax = p[0], az = p[1];
        // out to sea: away from the land round the mouth
        double ux = 0, uz = 0;
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8, cx = Math.cos(a), cz = Math.sin(a);
            if (net.isOcean(net.cellX(ax + 160 * cx), net.cellZ(az + 160 * cz))) { ux += cx; uz += cz; }
        }
        if (Math.hypot(ux, uz) < 1e-6) return NONE;
        double angle = Math.atan2(uz, ux);
        double radius = Math.max(200, Math.min(MAX, SIZE * width)) * (0.8 + 0.4 * Noise.hash01(seed, 2, 0));
        // a shallow sea in front
        for (double f : new double[]{0.4, 0.8}) {
            double sx = ax + Math.cos(angle) * radius * f, sz = az + Math.sin(angle) * radius * f;
            if (net.geo().sample(sx, sz).y() < sea - SHELF) return NONE;
        }
        // the branches: the river runs out from the apex and splits in two, and its arms split again
        List<Branch> branches = new ArrayList<>();
        split(branches, seed, ax, az, angle, 0, radius * 1.05, Math.max(6, width * 0.8), 0, angle);
        double[] lobes = new double[branches.size()];
        int nl = 0;
        for (Branch b : branches) {
            double[] e = b.p[b.p.length - 1];
            if (Math.hypot(e[0] - ax, e[1] - az) > radius * 0.6) {
                double th = Math.atan2(e[1] - az, e[0] - ax) - angle;
                lobes[nl++] = Math.atan2(Math.sin(th), Math.cos(th));
            }
        }
        lobes = java.util.Arrays.copyOf(lobes, nl);
        double minX = ax - radius * 1.3, maxX = ax + radius * 1.3, minZ = az - radius * 1.3, maxZ = az + radius * 1.3;
        return new Site(ax, az, angle, radius, branches, lobes, minX, minZ, maxX, maxZ, seed);
    }

    /**
     * A branch from (x, z) heading a, from d0 to len blocks from the apex: it wanders a little, and part of the way
     * splits into two narrower arms turning apart (to depth 2), the arms kept inside the fan.
     */
    private void split(List<Branch> out, long seed, double x, double z, double a, double d0, double len, double width,
                       int depth, double axis) {
        List<double[]> p = new ArrayList<>();
        double step = 16, d = d0, a0 = a, ax = out.isEmpty() ? x : out.get(0).p[0][0], az = out.isEmpty() ? z : out.get(0).p[0][1];
        double stop = depth >= 2 ? len : d0 + (len - d0) * (0.3 + 0.25 * Noise.hash01(seed, 1, depth));
        while (true) {
            p.add(new double[]{x, z});
            if (d >= stop) break;
            a = a0 + 0.5 * Noise.fbm(seed, d / 140.0, 0.5, 2);
            x += Math.cos(a) * step;
            z += Math.sin(a) * step;
            d = Math.hypot(x - ax, z - az);
            if (Math.abs(Math.atan2(Math.sin(Math.atan2(z - az, x - ax) - axis), Math.cos(Math.atan2(z - az, x - ax) - axis))) > SPREAD * 0.8) break;
        }
        out.add(new Branch(p.toArray(new double[0][]), width));
        if (depth >= 2 || d >= len) return;
        double turn = 0.3 + 0.25 * Noise.hash01(seed, 2, depth);
        double main = 0.65 + 0.15 * Noise.hash01(seed, 3, depth);     // the larger arm keeps more of the water
        boolean left = Noise.hash01(seed, 4, depth) < 0.5;
        split(out, Noise.hash(seed, 5, 1), x, z, a + (left ? -turn : turn) * 0.6, d, len, Math.max(4, width * main), depth + 1, axis);
        split(out, Noise.hash(seed, 5, 2), x, z, a + (left ? turn : -turn), d, len * (0.85 + 0.1 * Noise.hash01(seed, 6, depth)),
                Math.max(4, width * (1 - main) * 1.3), depth + 1, axis);
    }
}
