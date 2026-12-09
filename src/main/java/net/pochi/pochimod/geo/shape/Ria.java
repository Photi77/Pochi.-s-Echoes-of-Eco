package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ria coasts (see docs/landforms/ria.md): river valleys in hills that the sea has risen into, after the Rias
 * Baixas of Galicia and the Sanriku coast. An inlet reaches far inland from the coast, narrowing and branching
 * like the valleys it drowned; the ridges between the branches stay as long headlands; at the head of each
 * branch the floor comes up out of the sea and goes on as a dry valley, where the rivers come down.
 *
 * Before rivers (stage A): the inlets are cut into the ground as a tree of valleys, their floors below the sea
 * toward the mouth, so that the river step takes those parts for sea and routes the rivers into their heads.
 * One site at most in a square of CELL, on a continental coast with hills behind it.
 */
public final class Ria implements ShapeModule {
    public static final String ID = "ria";
    private static final int CELL = 6000;
    private static final double TRUNK = 2400;        // length of the main inlet (+-30 %)
    private static final double MOUTH = 110;         // half width of the water at the mouth
    private static final double DEPTH = 14;          // depth below the sea at the mouth
    private static final double HEAD = 10;           // the floor at the heads, above the sea
    private static final double SLOPE = 0.7;         // the hillsides rise this much per block from the water's edge
    private static final double STEP = 40;           // the inlets are traced in steps of this many blocks
    private static final double JOIN = 6;            // how softly valleys that meet are joined

    /** One traced point of an inlet: where, how far up it is (0 the mouth, 1 a head), and the half width there. */
    private record Node(double x, double z, double s, double w) {}

    /** A site: the inlets as polylines of nodes, and a box round them. */
    public record Site(double x, double z, List<Node[]> branches, double minX, double minZ, double maxX, double maxZ) {}

    private record Cell(long cx, long cz) {}

    private static final Site NONE = new Site(0, 0, List.of(), 0, 0, 0, 0);

    private final HeightSource base;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Site> sites = new ConcurrentHashMap<>();

    public Ria(HeightSource base, double chance) {
        this.base = base;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 101, 17);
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

    private Site find(long cx, long cz) {
        if (Noise.hash01(salt, cx, cz) >= chance) return NONE;
        // the point of the square nearest the coast: walk from a random point toward the sea or the land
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
            GeoSample g = base.sample(x + 900 * Math.cos(a), z + 900 * Math.sin(a));
            if (g.y() > sea) { ux += Math.cos(a); uz += Math.sin(a); land++; }
        }
        if (land < 5 || land > 12) return NONE;                        // a coast, not a cape or a bay
        double u = Math.hypot(ux, uz);
        ux /= u;
        uz /= u;
        // a continental coast with hills behind it
        GeoSample at = base.sample(x + ux * 800, z + uz * 800);
        if (!at.continental() || at.y() < sea + 25 || at.y() > sea + 200 || at.uplift() > 0.4) return NONE;
        long seed = Noise.hash(salt + 3, cx, cz);
        double len = TRUNK * (0.7 + 0.6 * Noise.hash01(seed, 1, 0));
        // start a little out at sea, so that the mouth opens to it
        List<Node[]> branches = new ArrayList<>();
        trace(branches, seed, x - ux * 250, z - uz * 250, Math.atan2(uz, ux), len + 250, 0, 1, MOUTH, 0);
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (Node[] b : branches)
            for (Node n : b) {
                double r = n.w + 2 * (DEPTH + HEAD + 60) / SLOPE;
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
     * Traces an inlet from (x, z) at angle a, over len blocks: s goes from s0 to s1 along it, the half width from
     * w0 toward the head. Branches leave it on alternating sides; theirs again, to depth 2.
     */
    private void trace(List<Node[]> out, long seed, double x, double z, double a, double len, double s0, double s1,
                       double w0, int depth) {
        int n = Math.max(2, (int) Math.ceil(len / STEP));
        Node[] nodes = new Node[n + 1];
        long h = Noise.hash(seed, 7, out.size());
        double a0 = a;
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            double s = s0 + (s1 - s0) * t;
            double w = (w0 * Math.pow(1 - t, 0.8) + 10) * (0.85 + 0.3 * (0.5 + 0.5 * Noise.fbm(h + 1, t * 4, 0.5, 2)));
            nodes[i] = new Node(x, z, s, w);
            // wander, as a valley does: the heading swings smoothly round the way it set out
            a = a0 + 0.9 * Noise.fbm(h, t * len / 900.0, 0.5, 3);
            x += Math.cos(a) * STEP;
            z += Math.sin(a) * STEP;
        }
        out.add(nodes);
        if (depth >= 2) return;
        int count = depth == 0 ? 3 + (int) (Noise.hash01(h, 2, 0) * 3) : 2;
        for (int b = 0; b < count; b++) {
            double t = 0.2 + 0.6 * (b + Noise.hash01(h, 3, b)) / count;
            Node from = nodes[(int) (t * n)];
            Node next = nodes[Math.min(n, (int) (t * n) + 1)];
            double dir = Math.atan2(next.z - from.z, next.x - from.x);
            double side = (b % 2 == 0 ? 1 : -1) * (Noise.hash01(h, 4, b) < 0.5 ? 1 : -1);
            double ba = dir + side * (0.7 + 0.5 * Noise.hash01(h, 5, b));
            double bl = len * (1 - t) * (0.5 + 0.4 * Noise.hash01(h, 6, b));
            trace(out, Noise.hash(h, 8, b), from.x, from.z, ba, bl, from.s, Math.min(1, from.s + (1 - from.s) * 1.1), from.w * 0.55, depth + 1);
        }
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        double y = s.y();
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Site c = site(i, j);
                if (c == null || x < c.minX || x > c.maxX || z < c.minZ || z > c.maxZ) continue;
                y = Math.min(y, cut(c, x, z, s.y()));
            }
        return y;
    }

    /**
     * The ground of one site at (x, z): the valleys of the inlets cut into the ground y, joined smoothly where they
     * meet (no sharp wedges), with a ragged shore.
     */
    private double cut(Site c, double x, double z, double y) {
        long seed = Noise.hash(salt, (long) c.x, (long) c.z);
        double rag = 16 * Noise.fbm(seed, x / 70.0, z / 70.0, 3) + 30 * Noise.fbm(seed + 1, x / 260.0, z / 260.0, 2);
        double m = y, sum = 0;
        double[] gs = new double[64];
        int k = 0;
        for (Node[] b : c.branches)
            for (int i = 0; i + 1 < b.length; i++) {
                Node p = b[i], q = b[i + 1];
                double ex = q.x - p.x, ez = q.z - p.z, len2 = ex * ex + ez * ez;
                double t = Math.max(0, Math.min(1, ((x - p.x) * ex + (z - p.z) * ez) / len2));
                double d = Math.hypot(x - p.x - t * ex, z - p.z - t * ez);
                double w = p.w + (q.w - p.w) * t;
                d = Math.max(0, d + rag * Math.min(1, w / 60));
                double reach = w + (y - (sea - DEPTH)) / SLOPE;
                if (d >= reach) continue;
                double s = p.s + (q.s - p.s) * t;
                // the floor: below the sea toward the mouth, out of it toward the heads
                double floor = sea - DEPTH + (DEPTH + HEAD) * s;
                double g = floor + Math.max(0, d - w) * SLOPE;
                if (k == gs.length) gs = java.util.Arrays.copyOf(gs, 2 * k);
                gs[k++] = g;
                m = Math.min(m, g);
            }
        if (k == 0) return y;
        // smooth minimum over the valleys and the ground itself
        for (int i = 0; i < k; i++) sum += Math.exp(-(gs[i] - m) / JOIN);
        sum += Math.exp(-(y - m) / JOIN);
        return Math.min(y, m - JOIN * Math.log(sum));
    }
}
