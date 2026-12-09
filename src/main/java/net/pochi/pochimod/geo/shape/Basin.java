package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Intermontane basins (see docs/landforms/basin.md), after the Kathmandu Valley, the Fergana Valley and the
 * basins of the Andes: inside a mountain belt, a broad low area surrounded by ranges, its floor filled flat with
 * the sediment washed down from them. The rivers leave it through a gorge, or a lake fills it.
 *
 * One site at most in a square of CELL, in a mountain belt (uplift between 0.3 and 0.85) on a continent. Inside
 * an ellipse the ground is brought down to a flat floor, the lower 20 % of the ground there, rising to the
 * mountains round the rim. Before rivers (stage A).
 */
public final class Basin implements ShapeModule {
    public static final String ID = "intermontane_basin";
    private static final int CELL = 9000;
    private static final double RIM = 0.35;           // the outer share of the radius over which the floor meets the mountains

    /** One basin: centre, half axes, the angle of the long one, its floor, and a seed. */
    public record Site(double x, double z, double a, double b, double angle, double floor, long seed) {}

    private record Cell(long cx, long cz) {}

    private static final Site NONE = new Site(0, 0, 0, 0, 0, 0, 0);

    private final HeightSource base;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Site> sites = new ConcurrentHashMap<>();

    public Basin(HeightSource base, double chance) {
        this.base = base;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 107, 29);
    }

    public Site site(long cx, long cz) {
        Site s = sites.computeIfAbsent(new Cell(cx, cz), k -> find(cx, cz));
        return s == NONE ? null : s;
    }

    /** Sites whose centre lies in the area. */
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
        long seed = Noise.hash(salt + 3, cx, cz);
        // the point of the square most inside a belt, of a few tried
        double bx = 0, bz = 0, bu = -1;
        for (int t = 0; t < 6; t++) {
            double x = (cx + 0.3 + 0.4 * Noise.hash01(seed, 10 + t, 0)) * CELL, z = (cz + 0.3 + 0.4 * Noise.hash01(seed, 20 + t, 0)) * CELL;
            GeoSample g = base.sample(x, z);
            if (!g.continental() || g.y() < sea + 40 || g.uplift() < 0.3 || g.uplift() > 0.85) continue;
            if (g.uplift() > bu) { bu = g.uplift(); bx = x; bz = z; }
        }
        if (bu < 0) return NONE;
        double a = 700 + 700 * Noise.hash01(seed, 1, 0), b = a * (0.5 + 0.25 * Noise.hash01(seed, 2, 0));
        double angle = Math.PI * Noise.hash01(seed, 3, 0);
        // the floor: the lower fifth of the ground inside
        List<Double> ys = new ArrayList<>();
        for (int i = -4; i <= 4; i++)
            for (int j = -4; j <= 4; j++) {
                double u = i / 4.0, v = j / 4.0;
                if (u * u + v * v > 1) continue;
                double px = a * 0.8 * u, pz = b * 0.8 * v;
                ys.add(base.sample(bx + px * Math.cos(angle) - pz * Math.sin(angle), bz + px * Math.sin(angle) + pz * Math.cos(angle)).y());
            }
        ys.sort(null);
        double floor = ys.get(ys.size() / 5);
        if (floor < sea + 20) return NONE;
        return new Site(bx, bz, a, b, angle, floor, seed);
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        double y = s.y();
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Site b = site(i, j);
                if (b == null || Math.abs(x - b.x) > b.a * 1.3 || Math.abs(z - b.z) > b.a * 1.3) continue;
                double dx = x - b.x, dz = z - b.z;
                double u = (dx * Math.cos(b.angle) + dz * Math.sin(b.angle)) / b.a, v = (-dx * Math.sin(b.angle) + dz * Math.cos(b.angle)) / b.b;
                double th = Math.atan2(v, u);
                double q = Math.hypot(u, v) * (1 + 0.15 * Noise.fbm(b.seed, 1.5 * Math.cos(th), 1.5 * Math.sin(th), 3));
                if (q >= 1) continue;
                // flat inside, rising to the mountains round the rim; the floor slopes a little toward the middle
                double floor = b.floor + 4 * q * q + 1.5 * Noise.fbm(b.seed + 1, x / 200.0, z / 200.0, 2);
                double keep = Noise.smoothstep(1 - RIM, 1, q);
                y = Math.min(y, floor + (y - floor) * keep);
            }
        return y;
    }
}
