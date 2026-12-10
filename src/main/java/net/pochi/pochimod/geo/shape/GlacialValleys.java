package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.GlacialField;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;

/**
 * The landforms of mountain glaciers (see docs/landforms/glacial.md): where the ice of the last ice age lay on high
 * mountains (GlacialField), glaciers gathered in bowls under the peaks and flowed down the valleys.
 *
 *   cirques - steep-walled bowls cut into the mountain under a peak, their floor a little lower than their lip, so
 *             a small lake (a tarn) often lies in them
 *   horns   - a peak with cirques cut into it from three or four sides is left as a sharp pyramid between them,
 *             with knife-edge ridges (aretes) between the cirques
 *   troughs - below each cirque the glacier widened its valley into a U: a broad flat floor between steep walls,
 *             running down the mountain; a smaller trough meets a larger one high on its wall (a hanging valley)
 *
 * Before rivers (stage A), as the fjords: the shapes are cut into the ground and the rivers then follow them. One
 * peak at most in a square of CELL: a point of the square climbs to the highest ground near it, and the site counts
 * only when that peak lies in the square itself (so neighbouring squares never take the same peak).
 */
public final class GlacialValleys implements ShapeModule {
    public static final String ID = "glacial_valleys";
    private static final int CELL = 2500;
    private static final double ICE = 0.55;         // the past ice at the peak at least this strong
    private static final double HIGH = 130;         // the peak at least this far above the sea
    private static final double DROP = 50;          // a side of the peak falls at least this much in 300 blocks
    private static final double STEP = 40;          // the troughs are traced in steps of this many blocks
    private static final double LENGTH = 3000;      // the longest trough
    private static final double LIP = 8;            // the cirque floor lies this much below the lip of its trough
    private static final double U = 12;             // the floor curves up this much to the foot of the walls
    private static final double WALL = 2.0;         // trough walls rise this much per block
    private static final double HEADWALL = 3.0;     // cirque walls rise this much per block
    private static final double JOIN = 5;           // how softly shapes that meet are joined
    private static final double MARGIN = 200;       // the ground may stand this much above the peak found (other shapes): room in the box

    /** A cirque: centre, radius and floor. */
    private record Cirque(double x, double z, double r, double floor) {}

    /** One traced point of a trough: where, its floor and half width. */
    private record Node(double x, double z, double floor, double w) {}

    /** A site: the peak, its cirques and troughs, and a box round them. */
    public record Site(double x, double z, double top, List<Cirque> cirques, List<Node[]> troughs,
                       double minX, double minZ, double maxX, double maxZ) {}

    private record Cell(long cx, long cz) {}

    private static final Site NONE = new Site(0, 0, 0, List.of(), List.of(), 0, 0, 0, 0);

    private final HeightSource base;
    private final GlacialField ice;
    private final BiPredicate<Double, Double> blocked;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Site> sites = new ConcurrentHashMap<>();

    /** @param blocked where nothing may be cut (volcanoes, canyons): no site there, and troughs end before it */
    public GlacialValleys(HeightSource base, GlacialField ice, double chance, BiPredicate<Double, Double> blocked) {
        this.base = base;
        this.ice = ice;
        this.chance = chance;
        this.blocked = blocked;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 127, 31);
    }

    /** The site of this square, or null. */
    public Site site(long cx, long cz) {
        Site s = sites.computeIfAbsent(new Cell(cx, cz), k -> find(cx, cz));
        return s == NONE ? null : s;
    }

    /** Sites whose peak lies in the area. */
    public List<Site> sites(double minX, double minZ, double maxX, double maxZ) {
        List<Site> out = new ArrayList<>();
        for (long cz = Math.floorDiv((long) minZ, CELL); cz <= Math.floorDiv((long) maxZ, CELL); cz++)
            for (long cx = Math.floorDiv((long) minX, CELL); cx <= Math.floorDiv((long) maxX, CELL); cx++) {
                Site s = site(cx, cz);
                if (s != null && s.x >= minX && s.x <= maxX && s.z >= minZ && s.z <= maxZ) out.add(s);
            }
        return out;
    }

    /** Whether a site's box comes within r of (x, z). */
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

    /** The troughs of a site: each a list of {x, z, floor, half width}. For the tools. */
    public static List<double[][]> troughs(Site s) {
        List<double[][]> out = new ArrayList<>();
        for (Node[] b : s.troughs) {
            double[][] p = new double[b.length][];
            for (int i = 0; i < b.length; i++) p[i] = new double[]{b[i].x, b[i].z, b[i].floor, b[i].w};
            out.add(p);
        }
        return out;
    }

    private double y(double x, double z) { return base.sample(x, z).y(); }

    private Site find(long cx, long cz) {
        if (Noise.hash01(salt, cx, cz) >= chance) return NONE;
        double x = (cx + Noise.hash01(salt + 1, cx, cz)) * CELL, z = (cz + Noise.hash01(salt + 2, cx, cz)) * CELL;
        if (y(x, z) < sea + HIGH / 2) return NONE;
        // climb to the peak
        double top = y(x, z);
        for (int it = 0; it < 40; it++) {
            double bx = x, bz = z, by = top;
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4, px = x + 80 * Math.cos(a), pz = z + 80 * Math.sin(a), py = y(px, pz);
                if (py > by) { bx = px; bz = pz; by = py; }
            }
            if (by == top) break;
            x = bx; z = bz; top = by;
        }
        if (Math.floorDiv((long) Math.floor(x), CELL) != cx || Math.floorDiv((long) Math.floor(z), CELL) != cz) return NONE;
        if (top < sea + HIGH || ice.point(x, z) < ICE || blocked.test(x, z)) return NONE;
        long seed = Noise.hash(salt + 3, cx, cz);
        // the sides of the peak that fall away steeply enough, up to four of them, at least 80 degrees apart
        double turn = 2 * Math.PI * Noise.hash01(seed, 1, 0);
        double[] drop = new double[12];
        for (int k = 0; k < 12; k++) {
            double a = turn + k * Math.PI / 6;
            drop[k] = top - y(x + 300 * Math.cos(a), z + 300 * Math.sin(a));
        }
        List<Integer> sides = new ArrayList<>();
        int want = 2 + (int) (Noise.hash01(seed, 2, 0) * 3);
        while (sides.size() < want) {
            int best = -1;
            for (int k = 0; k < 12; k++) {
                if (drop[k] < DROP) continue;
                boolean apart = true;
                for (int s : sides) apart &= Math.min(Math.abs(k - s), 12 - Math.abs(k - s)) >= 3;
                if (apart && (best < 0 || drop[k] > drop[best])) best = k;
            }
            if (best < 0) break;
            sides.add(best);
        }
        if (sides.size() < 2) return NONE;
        List<Cirque> cirques = new ArrayList<>();
        List<Node[]> troughs = new ArrayList<>();
        for (int s : sides) {
            double a = turn + s * Math.PI / 6;
            long h = Noise.hash(seed, 5, s);
            double r = 60 + 45 * Noise.hash01(h, 1, 0);
            double ccx = x + (r + 45) * Math.cos(a), ccz = z + (r + 45) * Math.sin(a);
            double floor = Math.min(y(ccx, ccz) - 18 - 18 * Noise.hash01(h, 2, 0), top - 70);
            if (floor < sea + 20) continue;
            cirques.add(new Cirque(ccx, ccz, r, floor));
            Node[] t = trough(h, ccx, ccz, a, floor, r);
            if (t != null) troughs.add(t);
        }
        if (cirques.size() < 2) return NONE;
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (Cirque c : cirques) {
            double rr = c.r + (top + MARGIN - c.floor) / HEADWALL + 2 * JOIN;
            minX = Math.min(minX, c.x - rr); maxX = Math.max(maxX, c.x + rr);
            minZ = Math.min(minZ, c.z - rr); maxZ = Math.max(maxZ, c.z + rr);
        }
        for (Node[] b : troughs)
            for (Node n : b) {
                double rr = n.w + (top + MARGIN - n.floor) / WALL + 2 * JOIN;
                minX = Math.min(minX, n.x - rr); maxX = Math.max(maxX, n.x + rr);
                minZ = Math.min(minZ, n.z - rr); maxZ = Math.max(maxZ, n.z + rr);
            }
        return new Site(x, z, top, cirques, troughs, minX, minZ, maxX, maxZ);
    }

    /**
     * A trough from the cirque at (x, z), setting out at angle a: it follows the lowest way down the mountain,
     * turning slowly, until the ground is low, the ice was weak or something is in the way. Its floor starts LIP
     * above the cirque floor (the lip that holds the tarn) and runs below the lowest ground so far by the depth of
     * the cut, which fades out over the last quarter, so the trough opens onto the valley below.
     */
    private Node[] trough(long h, double x, double z, double a, double cirqueFloor, double r) {
        List<double[]> path = new ArrayList<>();
        double heading = a;
        x += Math.cos(a) * r * 0.6;
        z += Math.sin(a) * r * 0.6;
        int max = (int) (LENGTH * (0.6 + 0.4 * Noise.hash01(h, 3, 0)) / STEP);
        for (int i = 0; i <= max; i++) {
            double here = y(x, z);
            if (i > 3 && (here < sea + 30 || ice.strength(x, z) < 0.35 || blocked.test(x, z))) break;
            path.add(new double[]{x, z, here});
            double best = Double.MAX_VALUE, pick = heading;
            for (double d : new double[]{-0.35, 0, 0.35}) {
                double ha = heading + d, v = y(x + 200 * Math.cos(ha), z + 200 * Math.sin(ha));
                if (v < best) { best = v; pick = ha; }
            }
            heading += Math.max(-0.08, Math.min(0.08, pick - heading));
            x += Math.cos(heading) * STEP;
            z += Math.sin(heading) * STEP;
        }
        int n = path.size() - 1;
        if (n < 8) return null;
        double cut = 18 + 14 * Noise.hash01(h, 4, 0), wide = 0.8 + 0.4 * Noise.hash01(h, 5, 0);
        Node[] nodes = new Node[n + 1];
        double low = Double.MAX_VALUE, floor = cirqueFloor + LIP;
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            low = Math.min(low, path.get(i)[2]);
            // going down, the floor never rises (steps, not humps); over the last part it comes up to the ground,
            // and what is left lower behind it holds a long lake now and then
            double f = low - cut * (1 - Noise.smoothstep(0.6, 1, t));
            floor = t < 0.6 ? Math.min(floor, f) : Math.min(cirqueFloor + LIP, f);
            nodes[i] = new Node(path.get(i)[0], path.get(i)[1], floor, (45 + 45 * t) * wide);
        }
        return nodes;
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

    /** The ground of one site at (x, z): its cirques and troughs cut into the ground y, joined smoothly. */
    private double cut(Site c, double x, double z, double y) {
        long seed = Noise.hash(salt, (long) c.x, (long) c.z);
        double rag = 5 * Noise.fbm(seed, x / 40.0, z / 40.0, 3);
        double m = y;
        double[] gs = new double[64];
        int k = 0;
        for (Cirque q : c.cirques) {
            double d = Math.max(0, Math.hypot(x - q.x, z - q.z) + rag);
            if (d >= q.r + Math.max(0, y - q.floor) / HEADWALL + 2 * JOIN) continue;
            // a bowl: a nearly flat floor curving up to the steep headwall
            double g = d <= q.r ? q.floor + 6 * (d / q.r) * (d / q.r) : q.floor + 6 + (d - q.r) * HEADWALL;
            if (k == gs.length) gs = java.util.Arrays.copyOf(gs, 2 * k);
            gs[k++] = g;
            m = Math.min(m, g);
        }
        for (Node[] b : c.troughs)
            for (int i = 0; i + 1 < b.length; i++) {
                Node p = b[i], q = b[i + 1];
                double ex = q.x - p.x, ez = q.z - p.z, len2 = ex * ex + ez * ez;
                double t = Math.max(0, Math.min(1, ((x - p.x) * ex + (z - p.z) * ez) / len2));
                double d = Math.hypot(x - p.x - t * ex, z - p.z - t * ez);
                double w = p.w + (q.w - p.w) * t, floor = p.floor + (q.floor - p.floor) * t;
                if (d >= w + Math.max(0, y - floor - U) / WALL + Math.abs(rag) + 2 * JOIN) continue;
                d = Math.max(0, d + rag);
                // the U: a broad floor curving up to the foot of the walls, then the steep walls
                double g = d <= w ? floor + U * Math.pow(d / w, 2.5) : floor + U + (d - w) * WALL;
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
