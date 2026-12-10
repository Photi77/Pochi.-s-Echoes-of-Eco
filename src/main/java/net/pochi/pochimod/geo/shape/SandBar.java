package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spits and barrier islands (see docs/landforms/sediment.md): sand carried along the shore by the waves is laid
 * down in the shallow sea as long, low, narrow strips.
 *
 *   spit           - grows from the coast along the shore and out across the water, its tip curling back toward
 *                    the land (Amanohashidate, Notsuke, Spurn Head)
 *   barrier island - lies off the coast and along it, with gaps where the tide goes in and out, and a lagoon
 *                    behind it (the Outer Banks, the Frisian islands)
 *
 * After rivers (GeoWorld): sea columns on a bar become land a little above the sea, a low ridge of sand sloping
 * under the water at its sides. One bar at most in a square of CELL, near a coast with a shallow sea in front.
 */
public final class SandBar {
    public static final String ID = "sand_bar";
    private static final int CELL = 2500;
    private static final double STEP = 15;          // bars are traced in steps of this many blocks
    private static final double SHALLOW = 14;       // the sea no deeper than this where a bar lies
    private static final double SIDE = 1.6;         // the sides of a bar slope under the water over this much of its half width
    private static final int TILE = 512;
    private static final int MAX_TILES = 4096;
    private static final double MAX_LEN = 3200;

    /** A bar: its points {x, z, half width, gap 0/1}, its kind, and a box. */
    public record Site(double x, double z, boolean barrier, double[][] p, double minX, double minZ, double maxX, double maxZ) {}

    private static final Site NONE = new Site(0, 0, false, new double[0][], 0, 0, 0, 0);

    private final HeightSource base;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Long, Site> cells = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, List<Site>> tiles = new ConcurrentHashMap<>();

    public SandBar(HeightSource base, double chance) {
        this.base = base;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 139, 43);
    }

    /** The ground of a bar at (x, z), seabed the floor of the sea there: higher than seabed on a bar, else NaN. */
    public double at(double x, double z, double seabed) {
        double best = Double.NaN;
        for (Site s : tile(Math.floorDiv((long) Math.floor(x), TILE), Math.floorDiv((long) Math.floor(z), TILE))) {
            if (x < s.minX || x > s.maxX || z < s.minZ || z > s.maxZ) continue;
            double[][] p = s.p;
            for (int i = 0; i + 1 < p.length; i++) {
                if (p[i][3] > 0 || p[i + 1][3] > 0) continue;              // a gap
                double ex = p[i + 1][0] - p[i][0], ez = p[i + 1][1] - p[i][1], len2 = ex * ex + ez * ez;
                double t = len2 > 0 ? Math.max(0, Math.min(1, ((x - p[i][0]) * ex + (z - p[i][1]) * ez) / len2)) : 0;
                double d = Math.hypot(x - p[i][0] - t * ex, z - p[i][1] - t * ez);
                double half = p[i][2] + (p[i + 1][2] - p[i][2]) * t;
                if (d >= half * SIDE) continue;
                double q = d / half;
                // a low ridge of sand, dunes up to 3 above the sea along its middle; the sides under the water
                double top = sea + 1 + 2 * Math.max(0, 1 - q * q) * (0.6 + 0.4 * Noise.fbm(salt, x / 40.0, z / 40.0, 2));
                double g = q < 1 ? top : sea + 0.5 - (sea + 0.5 - seabed) * Noise.smoothstep(1, SIDE, q);
                g = Math.max(g, seabed);
                if (g > seabed && (Double.isNaN(best) || g > best)) best = g;
            }
        }
        return best;
    }

    /** Bars whose start lies in the area. */
    public List<Site> sites(double minX, double minZ, double maxX, double maxZ) {
        List<Site> out = new ArrayList<>();
        for (long cz = Math.floorDiv((long) minZ, CELL); cz <= Math.floorDiv((long) maxZ, CELL); cz++)
            for (long cx = Math.floorDiv((long) minX, CELL); cx <= Math.floorDiv((long) maxX, CELL); cx++) {
                Site s = site(cx, cz);
                if (s != null && s.x >= minX && s.x <= maxX && s.z >= minZ && s.z <= maxZ) out.add(s);
            }
        return out;
    }

    private List<Site> tile(long tx, long tz) {
        long key = (tx << 32) ^ (tz & 0xffffffffL);
        List<Site> t = tiles.get(key);
        if (t != null) return t;
        List<Site> out = new ArrayList<>();
        long r = (long) Math.ceil((MAX_LEN + CELL) / CELL);
        long cx0 = Math.floorDiv(tx * TILE, CELL), cz0 = Math.floorDiv(tz * TILE, CELL);
        for (long cz = cz0 - r; cz <= cz0 + r; cz++)
            for (long cx = cx0 - r; cx <= cx0 + r; cx++) {
                Site s = site(cx, cz);
                if (s != null && s.maxX >= tx * TILE && s.minX <= (tx + 1) * TILE && s.maxZ >= tz * TILE && s.minZ <= (tz + 1) * TILE) out.add(s);
            }
        if (tiles.size() > MAX_TILES) tiles.clear();
        tiles.put(key, out);
        return out;
    }

    private Site site(long cx, long cz) {
        long key = (cx << 32) ^ (cz & 0xffffffffL);
        Site s = cells.get(key);
        if (s == null) {
            s = find(cx, cz);
            cells.put(key, s);
        }
        return s == NONE ? null : s;
    }

    private double y(double x, double z) { return base.sample(x, z).y(); }

    private Site find(long cx, long cz) {
        long seed = Noise.hash(salt, cx, cz);
        if (Noise.hash01(seed, 1, 0) >= chance) return NONE;
        double x = (cx + 0.2 + 0.6 * Noise.hash01(seed, 2, 0)) * CELL, z = (cz + 0.2 + 0.6 * Noise.hash01(seed, 3, 0)) * CELL;
        double[] c = coast(x, z);
        if (c == null) return NONE;
        x = c[0];
        z = c[1];
        // inland: toward the land round the point; a fairly straight coast
        double nx = 0, nz = 0;
        int land = 0;
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8;
            if (y(x + 300 * Math.cos(a), z + 300 * Math.sin(a)) > sea) { nx += Math.cos(a); nz += Math.sin(a); land++; }
        }
        if (land < 4 || land > 12) return NONE;
        double n = Math.hypot(nx, nz);
        nx /= n;
        nz /= n;
        // a shallow sea in front, and a low coast (no bars under cliffs)
        if (y(x - nx * 120, z - nz * 120) < sea - SHALLOW || y(x + nx * 150, z + nz * 150) > sea + 40) return NONE;
        boolean barrier = Noise.hash01(seed, 4, 0) < 0.45;
        double along = Math.atan2(nz, nx) + (Noise.hash01(seed, 5, 0) < 0.5 ? Math.PI / 2 : -Math.PI / 2);
        double inland = Math.atan2(nz, nx);
        List<double[]> p;
        if (barrier) {
            double off = 90 + 130 * Noise.hash01(seed, 6, 0);
            double sx = x - nx * off, sz = z - nz * off;
            if (y(sx, sz) > sea - 2 || y(sx, sz) < sea - SHALLOW) return NONE;
            double len = 1000 + 2000 * Noise.hash01(seed, 7, 0), half = 12 + 12 * Noise.hash01(seed, 8, 0);
            List<double[]> a = trace(seed + 1, sx, sz, along, len / 2, half, false, inland);
            List<double[]> b = trace(seed + 2, sx, sz, along + Math.PI, len / 2, half, false, inland);
            java.util.Collections.reverse(b);
            p = new ArrayList<>(b);
            if (!a.isEmpty()) p.addAll(a.subList(1, a.size()));
            // gaps where the tide goes through
            double s = 0;
            for (int i = 0; i < p.size(); i++) {
                if (i > 0) s += Math.hypot(p.get(i)[0] - p.get(i - 1)[0], p.get(i)[1] - p.get(i - 1)[1]);
                if (Noise.fbm(seed + 3, s / 380.0, 0.5, 1) > 0.3 && i > 3 && i < p.size() - 4) p.get(i)[3] = 1;
            }
        } else {
            double len = 400 + 900 * Noise.hash01(seed, 7, 0), half = 7 + 7 * Noise.hash01(seed, 8, 0);
            // start a little on the land, so that the spit is joined to it
            p = trace(seed + 1, x + nx * 20, z + nz * 20, along, len, half, true, inland);
        }
        if (p.size() < 20) return NONE;
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (double[] q : p) {
            double r = q[2] * SIDE + 2;
            minX = Math.min(minX, q[0] - r); maxX = Math.max(maxX, q[0] + r);
            minZ = Math.min(minZ, q[1] - r); maxZ = Math.max(maxZ, q[1] + r);
        }
        return new Site(x, z, barrier, p.toArray(new double[0][]), minX, minZ, maxX, maxZ);
    }

    /**
     * Traces a bar from (x, z) heading a, over len blocks: it keeps to water a few blocks deep, turning away from
     * the land where the water gets too shallow and toward it where too deep; it ends in deep water or on the land.
     * A spit's last part curls back toward the land (inland is the way to the land at the start) and narrows.
     */
    private List<double[]> trace(long seed, double x, double z, double a, double len, double half, boolean spit, double inland) {
        List<double[]> p = new ArrayList<>();
        int n = (int) (len / STEP), dry = 0;
        double want = 3 + 3 * Noise.hash01(seed, 1, 0);
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            double depth = sea - y(x, z);
            if (depth > SHALLOW + 4) break;                                     // out into deep water
            dry = depth < 0 ? dry + 1 : 0;
            if (i > 6 && dry > 4) break;                                        // run onto the land
            double w = half * (spit ? 1 - 0.6 * Noise.smoothstep(0.8, 1, t) : 0.6 + 0.4 * Math.sin(Math.PI * Math.min(1, t * 1.15)))
                    * (0.85 + 0.3 * (0.5 + 0.5 * Noise.fbm(seed, i * STEP / 150.0, 0.5, 2)));
            p.add(new double[]{x, z, w, 0});
            // the side of the heading the land is on
            double side = Math.sin(inland - a) >= 0 ? 1 : -1;
            double turn = 0;
            if (depth < want - 1.5) turn -= side * 0.06;     // too shallow: away from the land
            else if (depth > want + 2) turn += side * 0.06;   // too deep: toward it
            if (spit && t > 0.82) turn += side * 0.09;        // the hook
            a += turn + 0.02 * Noise.fbm(seed + 1, i * STEP / 300.0, 0.5, 1);
            x += Math.cos(a) * STEP;
            z += Math.sin(a) * STEP;
        }
        return p;
    }

    /** A point within 1200 blocks where the land meets the sea, or null. */
    private double[] coast(double x, double z) {
        boolean wet = y(x, z) <= sea;
        for (int r = 50; r <= 1200; r += 50)
            for (int k = 0; k < 24; k++) {
                double a = k * Math.PI / 12, px = x + r * Math.cos(a), pz = z + r * Math.sin(a);
                if ((y(px, pz) <= sea) != wet) return new double[]{px, pz};
            }
        return null;
    }
}
