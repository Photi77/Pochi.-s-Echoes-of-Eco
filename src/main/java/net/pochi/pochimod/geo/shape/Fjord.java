package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.GlacialField;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fjords (see docs/landforms/glacial.md): troughs that the glaciers of the ice age cut into a mountainous coast and
 * the sea filled when the ice melted, after the fjords of Norway, Patagonia and British Columbia. A long, nearly
 * straight inlet of even width runs far into the mountains, deep in the middle and shallow at the mouth (the sill,
 * where the glacier ended), between walls that rise steeply from the water. Side fjords join it; some side valleys
 * were cut less deep and hang above it. Past the head the trough goes on as a dry U-shaped valley climbing into the
 * mountains.
 *
 * Before rivers (stage A), as the ria coasts: the troughs are cut into the ground, their floors below the sea for
 * the river step to take as sea. One site at most in a square of CELL, on a coast where the past ice was strong
 * (GlacialField) with mountains behind it.
 */
public final class Fjord implements ShapeModule {
    public static final String ID = "fjord";
    private static final int CELL = 4000;
    private static final double ICE = 0.6;          // the past ice at least this strong a little inland
    private static final double TRUNK = 3200;       // length of the main fjord (+-30 %)
    private static final double WIDTH = 85;         // half width of the water at the mouth
    private static final double SILL = 8;           // depth below the sea at the mouth
    private static final double DEEP = 34;          // depth below the sea in the basin behind the sill
    private static final double HEAD = 40;          // the floor at the end of the dry trough, above the sea
    private static final double WATER = 0.78;       // share of the trunk that is under the sea
    private static final double SHORE = 3;          // the floor's curve reaches this far above the sea at the edge
    private static final double WALL = 3.5;         // the walls rise this much per block beyond the edge
    private static final double STEP = 40;          // the troughs are traced in steps of this many blocks
    private static final double JOIN = 4;           // how softly troughs that meet are joined
    private static final double TURN = 0.05;        // each step turns at most this much toward the higher side
    private static final double LOW = 45;           // ground lower than this above the sea is out of the mountains
    private static final int LOW_STEPS = 15;        // ... and the trough ends after this many steps of it
    private static final double MIN_TRUNK = 1400, MIN_SIDE = 500;   // but not shorter than these
    private static final double COAST_CLEAR = 900;  // past this far in, reaching low ground by the sea ends a trough

    /** One traced point of a trough: where, the floor there, and the half width there. */
    private record Node(double x, double z, double floor, double w) {}

    /** A site: the troughs as polylines of nodes, and a box round them. */
    public record Site(double x, double z, List<Node[]> branches, double minX, double minZ, double maxX, double maxZ) {}

    private record Cell(long cx, long cz) {}

    private static final Site NONE = new Site(0, 0, List.of(), 0, 0, 0, 0);

    private final HeightSource base;
    private final GlacialField ice;
    private final java.util.function.BiPredicate<Double, Double> blocked;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Site> sites = new ConcurrentHashMap<>();

    /**
     * @param blocked where no trough may go (volcanoes): the troughs end before it, and no fjord opens next to it
     */
    public Fjord(HeightSource base, GlacialField ice, double chance, java.util.function.BiPredicate<Double, Double> blocked) {
        this.base = base;
        this.ice = ice;
        this.blocked = blocked;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 113, 29);
    }

    /** The site of this square, or null. */
    public Site site(long cx, long cz) {
        Site s = sites.computeIfAbsent(new Cell(cx, cz), k -> find(cx, cz));
        return s == NONE ? null : s;
    }

    /** Sites whose mouth lies in the area. */
    public List<Site> sites(double minX, double minZ, double maxX, double maxZ) {
        List<Site> out = new ArrayList<>();
        for (long cz = Math.floorDiv((long) minZ, CELL); cz <= Math.floorDiv((long) maxZ, CELL); cz++)
            for (long cx = Math.floorDiv((long) minX, CELL); cx <= Math.floorDiv((long) maxX, CELL); cx++) {
                Site s = site(cx, cz);
                if (s != null && s.x >= minX && s.x <= maxX && s.z >= minZ && s.z <= maxZ) out.add(s);
            }
        return out;
    }

    /** Whether a fjord's box comes within r of (x, z). */
    public boolean near(double x, double z, double r) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        int k = 2 + (int) Math.ceil(r / CELL);
        for (long j = cz - k; j <= cz + k; j++)
            for (long i = cx - k; i <= cx + k; i++) {
                Site c = site(i, j);
                if (c != null && x > c.minX - r && x < c.maxX + r && z > c.minZ - r && z < c.maxZ + r) return true;
            }
        return false;
    }

    /** The troughs of a site, the main one first: each a list of {x, z, floor, half width}. For the tools. */
    public static List<double[][]> troughs(Site s) {
        List<double[][]> out = new ArrayList<>();
        for (Node[] b : s.branches) {
            double[][] p = new double[b.length][];
            for (int i = 0; i < b.length; i++) p[i] = new double[]{b[i].x, b[i].z, b[i].floor, b[i].w};
            out.add(p);
        }
        return out;
    }

    private Site find(long cx, long cz) {
        if (Noise.hash01(salt, cx, cz) >= chance) return NONE;
        double x = (cx + 0.3 + 0.4 * Noise.hash01(salt + 1, cx, cz)) * CELL;
        double z = (cz + 0.3 + 0.4 * Noise.hash01(salt + 2, cx, cz)) * CELL;
        double[] coast = coast(x, z);
        if (coast == null) return NONE;
        x = coast[0];
        z = coast[1];
        // the way inland: toward the land round the point
        double ux = 0, uz = 0;
        int land = 0;
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8;
            if (base.sample(x + 900 * Math.cos(a), z + 900 * Math.sin(a)).y() > sea) { ux += Math.cos(a); uz += Math.sin(a); land++; }
        }
        if (land < 5 || land > 12) return NONE;                        // a coast, not a cape or a bay
        double u = Math.hypot(ux, uz);
        ux /= u;
        uz /= u;
        // strong ice once, and mountains behind the coast
        if (ice.point(x + ux * 600, z + uz * 600) < ICE) return NONE;
        // into the mountains: of the ways within 35 degrees of inland, the one with the highest ground
        double a0 = Math.atan2(uz, ux), a = a0, best = -1e9, high = -1e9;
        for (int k = -2; k <= 2; k++) {
            double ak = a0 + 0.3 * k, sum = 0, top = -1e9;
            for (int i = 2; i <= 10; i++) {
                double y = base.sample(x + Math.cos(ak) * 200 * i, z + Math.sin(ak) * 200 * i).y();
                sum += y;
                top = Math.max(top, y);
            }
            if (sum > best) { best = sum; a = ak; high = top; }
        }
        GeoSample at = base.sample(x + Math.cos(a) * 800, z + Math.sin(a) * 800);
        if (!at.continental() || at.y() < sea + 15 || high < sea + 70) return NONE;
        long seed = Noise.hash(salt + 3, cx, cz);
        double len = TRUNK * (0.7 + 0.6 * Noise.hash01(seed, 1, 0));
        // start out at sea, so that the mouth opens to it
        List<Node[]> branches = new ArrayList<>();
        double out = 300;
        trace(branches, seed, x - Math.cos(a) * out, z - Math.sin(a) * out, a, len + out, true, WIDTH, 0);
        if (branches.isEmpty()) return NONE;
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (Node[] b : branches)
            for (Node n : b) {
                double r = n.w + 400 / WALL;
                minX = Math.min(minX, n.x - r); maxX = Math.max(maxX, n.x + r);
                minZ = Math.min(minZ, n.z - r); maxZ = Math.max(maxZ, n.z + r);
            }
        return new Site(x, z, branches, minX, minZ, maxX, maxZ);
    }

    /** A point within 1500 blocks where the land meets the sea, or null. */
    private double[] coast(double x, double z) {
        boolean wet = base.sample(x, z).y() <= sea;
        for (int r = 100; r <= 1500; r += 100)
            for (int k = 0; k < 16; k++) {
                double a = k * Math.PI / 8;
                double px = x + r * Math.cos(a), pz = z + r * Math.sin(a);
                if ((base.sample(px, pz).y() <= sea) != wet) return new double[]{px, pz};
            }
        return null;
    }

    /**
     * The floor along the main fjord at t (0 the mouth out at sea, 1 the end of the dry trough): the sill at the
     * mouth, the deep basin behind it, rising toward the head of the water and then above the sea.
     */
    private double trunkFloor(double t) {
        if (t < 0.12) return sea - SILL - 2 * (t / 0.12);   // the sill
        if (t < WATER) {
            double into = Noise.smoothstep(0.12, 0.3, t), out = Noise.smoothstep(0.55, WATER, t);
            return sea - SILL - 2 - (DEEP - SILL - 2) * into + (DEEP - 4) * out;
        }
        return sea - 4 + (HEAD + 4) * Noise.smoothstep(WATER, 1, t);
    }

    /**
     * Traces a trough from (x, z) at angle a over len blocks, its half width from w0. The main one has the sill and
     * basin (trunkFloor); side troughs start at their parent's floor there and either follow it below the sea or,
     * as hanging valleys, step up and climb. Side troughs leave the main one on alternating sides.
     */
    private void trace(List<Node[]> out, long seed, double x, double z, double a, double len, boolean main, double w0,
                       double floor0) {
        long h = Noise.hash(seed, 7, out.size());
        // the path: the ice came down from the mountains, so the trough keeps to them. It turns slowly toward the
        // higher side, wanders a little, and ends where the ground has stayed low for a while (out of the mountains)
        List<double[]> path = new ArrayList<>();
        int max = (int) Math.ceil(len / STEP), low = 0;
        double drift = 0, least = main ? MIN_TRUNK : MIN_SIDE;
        double[][] parent = main ? null : toArray(out.get(0));
        for (int i = 0; i <= max; i++) {
            double here = base.sample(x, z).y();
            // not onto a volcano, not back out to the sea, and a side trough not back to the main one
            if (blocked.test(x, z) || (i * STEP > COAST_CLEAR && here <= sea + 5)
                    || (parent != null && i * STEP > 400 && near(parent, x, z, 180))) break;
            path.add(new double[]{x, z});
            low = here > sea && here < sea + LOW ? low + 1 : 0;
            if (low >= LOW_STEPS && i * STEP >= least) break;
            double ahead = a + drift, l = mass(x, z, ahead - 0.3), c = mass(x, z, ahead), r = mass(x, z, ahead + 0.3);
            double turn = main ? TURN : TURN / 2, most = main ? 1 : 0.5;   // side troughs keep away from the main one
            if (l > c && l >= r) drift -= turn;
            else if (r > c) drift += turn;
            drift = Math.max(-most, Math.min(most, drift));
            double heading = ahead + 0.45 * Noise.fbm(h, i * STEP / 1300.0, 0.5, 2);
            x += Math.cos(heading) * STEP;
            z += Math.sin(heading) * STEP;
        }
        // leave out the low tail
        int n = path.size() - 1 - (low >= LOW_STEPS ? low : 0);
        if (n * STEP < (main ? MIN_TRUNK : MIN_SIDE / 2)) return;   // a stub: a main one this short makes no site
        Node[] nodes = new Node[n + 1];
        boolean hanging = !main && Noise.hash01(h, 9, 0) < 0.5;
        double lip = 20 + 15 * Noise.hash01(h, 9, 1);
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            double w = w0 * (1 - 0.45 * t) * (0.9 + 0.2 * (0.5 + 0.5 * Noise.fbm(h + 1, t * 3, 0.5, 2)));
            double floor;
            if (main) floor = trunkFloor(t);
            else if (hanging) floor = sea + lip + (HEAD + 15) * t;    // cut less deep: a step above the main fjord
            else floor = floor0 + (sea - 4 - floor0) * Noise.smoothstep(0, 0.6, t) + (HEAD + 4) * Noise.smoothstep(0.6, 1, t);
            nodes[i] = new Node(path.get(i)[0], path.get(i)[1], floor, w);
        }
        out.add(nodes);
        if (!main) return;
        len = n * STEP;
        int count = 1 + (int) (Noise.hash01(h, 2, 0) * 3);
        for (int b = 0; b < count; b++) {
            double t = 0.3 + 0.45 * (b + Noise.hash01(h, 3, b)) / count;
            int i = (int) (t * n);
            Node from = nodes[i], next = nodes[Math.min(n, i + 1)];
            double dir = Math.atan2(next.z - from.z, next.x - from.x);
            double side = (b % 2 == 0 ? 1 : -1) * (Noise.hash01(h, 4, 0) < 0.5 ? 1 : -1);
            double ba = dir + side * (0.9 + 0.5 * Noise.hash01(h, 5, b));
            double bl = len * (0.3 + 0.3 * Noise.hash01(h, 6, b));
            trace(out, Noise.hash(h, 8, b), from.x, from.z, ba, bl, false, from.w * 0.6, from.floor);
        }
    }

    private static double[][] toArray(Node[] b) {
        double[][] p = new double[b.length][];
        for (int i = 0; i < b.length; i++) p[i] = new double[]{b[i].x, b[i].z, b[i].w};
        return p;
    }

    /** Whether (x, z) is within r of the water's edge of a trough given as {x, z, half width} points. */
    private static boolean near(double[][] p, double x, double z, double r) {
        for (double[] q : p) {
            double d = r + q[2];
            if ((x - q[0]) * (x - q[0]) + (z - q[1]) * (z - q[1]) < d * d) return true;
        }
        return false;
    }

    /**
     * How deep in the mountains the way ahead of (x, z) at angle a runs: the lower of the mean ground on its two
     * sides, 300 .. 900 blocks ahead and 250 to either side. Following it keeps a trough between mountains on both
     * sides rather than along the foot of a range.
     */
    private double mass(double x, double z, double a) {
        double c = Math.cos(a), s = Math.sin(a), left = 0, right = 0;
        for (int d = 300; d <= 900; d += 300) {
            left += base.sample(x + c * d + s * 250, z + s * d - c * 250).y();
            right += base.sample(x + c * d - s * 250, z + s * d + c * 250).y();
        }
        return Math.min(left, right) / 3;
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        double y = s.y();
        for (long j = cz - 2; j <= cz + 2; j++)
            for (long i = cx - 2; i <= cx + 2; i++) {
                Site c = site(i, j);
                if (c == null || x < c.minX || x > c.maxX || z < c.minZ || z > c.maxZ) continue;
                y = Math.min(y, cut(c, x, z, s.y()));
            }
        return y;
    }

    /** The ground of one site at (x, z): the troughs cut into the ground y, joined smoothly where they meet. */
    private double cut(Site c, double x, double z, double y) {
        long seed = Noise.hash(salt, (long) c.x, (long) c.z);
        double rag = 6 * Noise.fbm(seed, x / 50.0, z / 50.0, 3) + 10 * Noise.fbm(seed + 1, x / 220.0, z / 220.0, 2);
        double m = y;
        double[] gs = new double[64];
        int k = 0;
        for (Node[] b : c.branches)
            for (int i = 0; i + 1 < b.length; i++) {
                Node p = b[i], q = b[i + 1];
                double ex = q.x - p.x, ez = q.z - p.z, len2 = ex * ex + ez * ez;
                double t = Math.max(0, Math.min(1, ((x - p.x) * ex + (z - p.z) * ez) / len2));
                double d = Math.hypot(x - p.x - t * ex, z - p.z - t * ez);
                double w = p.w + (q.w - p.w) * t;
                double floor = p.floor + (q.floor - p.floor) * t;
                double rim = Math.max(floor, sea) + SHORE;
                if (d >= w + Math.max(0, y - rim) / WALL + rag + 2 * JOIN) continue;
                d = Math.max(0, d + rag);
                // the U: a flat floor curving up to the edge of the water, then the steep wall
                double g = d <= w ? floor + (rim - floor) * Math.pow(d / w, 2.5) : rim + (d - w) * WALL;
                if (k == gs.length) gs = java.util.Arrays.copyOf(gs, 2 * k);
                gs[k++] = g;
                m = Math.min(m, g);
            }
        if (k == 0) return y;
        double sum = 0;
        for (int i = 0; i < k; i++) sum += Math.exp(-(gs[i] - m) / JOIN);
        sum += Math.exp(-(y - m) / JOIN);
        return Math.min(y, m - JOIN * Math.log(sum));
    }
}
