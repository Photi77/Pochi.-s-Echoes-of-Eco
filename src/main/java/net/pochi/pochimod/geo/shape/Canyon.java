package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.ClimateField;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A canyon after the Grand Canyon (docs/landforms/canyon.md). A dry plateau is raised (the Colorado Plateau),
 * and a river crossing it has cut a canyon as deep as the plateau is high. Its walls are a stair of hard and
 * soft layers: the hard ones (Kaibab, Coconino, Redwall) stand as cliffs, the soft ones between weather back
 * into slopes, and the broad Tonto Platform lies above the narrow inner gorge at the bottom. Side canyons
 * come in from both sides, their floors rising toward their heads.
 *
 * One site in a square of CELL at most, on a continent away from mountains and rifts, where the climate
 * is dry. The canyon runs downhill across the plateau (the general slope of the ground), and its floor falls
 * evenly from the upper end to the lower one, so that the river runs through it. Before rivers (stage A), so
 * that they follow the canyon.
 */
public final class Canyon implements ShapeModule {
    public static final String ID = "canyon";
    private static final int CELL = 14000;
    private static final double ALONG = 1.4;                 // the plateau is this much longer along the canyon
    private static final double EDGE = 350;                  // width of the escarpment round the plateau
    private static final double MEANDER = 350, MEANDER_SCALE = 900;
    private static final double SIDE_STEP = 650;              // one side canyon per this much of the main one
    // the wall, from the axis (0) to the rim (1) across, and from the floor (0) to the plateau (1) up
    private static final double[] WR = {0, 35, 50, 250, 262, 330, 342, 380, 450, 462, 520, 530, 600};
    private static final double[] WH = {0, 0, .15, .22, .40, .48, .52, .58, .68, .84, .92, 1, 1};

    /** One site: centre, the way down the canyon (unit), half sizes, and the floor at its two ends. */
    public record Site(double x, double z, double ux, double uz, double radius, double floorIn, double floorOut, long seed) {}

    private record Cell(long cx, long cz) {}

    private static final Site NONE = new Site(0, 0, 0, 0, 0, 0, 0, 0);

    private final HeightSource base;
    private final CanyonSettings set;
    private final ClimateField climate;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Site> sites = new ConcurrentHashMap<>();

    public Canyon(HeightSource base, CanyonSettings settings, ClimateField climate, double chance) {
        this.base = base;
        this.set = settings;
        this.climate = climate;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 99, 13);
    }

    /** Whether a canyon's plateau comes within margin blocks of (x, z). */
    public boolean near(double x, double z, double margin) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Site c = site(i, j);
                if (c != null && Math.hypot(x - c.x, z - c.z) < ALONG * c.radius * 1.15 + margin) return true;
            }
        return false;
    }

    /** The site of this square, or null. */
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
        double x = (cx + 0.4 + 0.2 * Noise.hash01(salt + 1, cx, cz)) * CELL;
        double z = (cz + 0.4 + 0.2 * Noise.hash01(salt + 2, cx, cz)) * CELL;
        GeoSample at = base.sample(x, z);
        double r = set.radius() * (0.85 + 0.3 * Noise.hash01(salt + 3, cx, cz));
        if (!at.continental() || at.uplift() > 0.15 || at.riftLand() > 0.1 || at.y() < sea + 10 || at.y() > sea + 160) return NONE;
        if (climate.aridity(x, z) < set.aridity()) return NONE;
        // most of the plateau on land (toward the sea it ends in cliffs)
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            if (base.sample(x + 0.7 * ALONG * r * Math.cos(a), z + 0.7 * ALONG * r * Math.sin(a)).y() < sea + 5) return NONE;
        }
        // the canyon runs downhill: the general slope over the plateau, or any way if it is level
        double gx = base.sample(x + r, z).y() - base.sample(x - r, z).y();
        double gz = base.sample(x, z + r).y() - base.sample(x, z - r).y();
        double g = Math.hypot(gx, gz), ux, uz;
        if (g > 4) { ux = -gx / g; uz = -gz / g; }
        else {
            double a = 2 * Math.PI * Noise.hash01(salt + 4, cx, cz);
            ux = Math.cos(a); uz = Math.sin(a);
        }
        double len = ALONG * r;
        double in = base.sample(x - ux * len, z - uz * len).y(), out = base.sample(x + ux * len, z + uz * len).y();
        // the floor falls evenly; never above the ground at either end
        double fin = Math.max(in, out), fout = Math.min(in, out);
        if (in < out) { ux = -ux; uz = -uz; }
        return new Site(x, z, ux, uz, r, fin, Math.max(sea + 2, fout - 2), Noise.hash(salt + 5, cx, cz));
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        // with the default sizes sites never overlap: their centres are at least 0.8 CELL apart, and they reach
        // less than 0.4 CELL (with larger settings the nearest site found first wins)
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Site c = site(i, j);
                if (c != null && Math.hypot(x - c.x, z - c.z) < ALONG * c.radius * 1.15) return shape(c, x, z, s.y());
            }
        return s.y();
    }

    /** The ground of one site at (x, z), from the ground y before it. */
    private double shape(Site c, double x, double z, double y) {
        double dx = x - c.x, dz = z - c.z;
        double a = dx * c.ux + dz * c.uz, b = -dx * c.uz + dz * c.ux;    // along and across the canyon
        double m = plateau(c, x, z, a, b) * Noise.smoothstep(sea + 1, sea + 8, y);   // not out of the sea: cliffs there
        if (m <= 0) return y;
        double top = y + set.height() * m;
        // the canyon floor: falling evenly from the upper end to the lower, never above the ground
        double len = ALONG * c.radius;
        double t = Math.max(0, Math.min(1, (a + len) / (2 * len)));
        double floor = Math.min(y, c.floorIn + (c.floorOut - c.floorIn) * t);
        double bottom = top + (floor - top) * m;
        return bottom + (top - bottom) * cut(c, x, z, a, b);
    }

    /** 1 on the plateau, 0 off it; the escarpment round it is a stair of cliffs like the canyon walls. */
    private double plateau(Site c, double x, double z, double a, double b) {
        double q = Math.hypot(a / (ALONG * c.radius), b / c.radius);
        double wob = 0.07 * Noise.fbm(c.seed, x / 900.0, z / 900.0, 3);
        return wall(Math.max(0, (1 - q - wob) * c.radius / EDGE));
    }

    /**
     * How high the ground stands between the canyon floor (0) and the plateau (1): the main canyon, meandering,
     * and the side canyons, whose floors rise toward their heads. The same whatever the ground before.
     */
    private double cut(Site c, double x, double z, double a, double b) {
        double across = b - MEANDER * Noise.fbm(c.seed + 1, a / MEANDER_SCALE, 0.5, 2);
        double wv = 0.8 + 0.4 * (0.5 + 0.5 * Noise.fbm(c.seed + 2, a / 1500.0, 0.5, 2));
        double alcove = 1 + 0.22 * Noise.fbm(c.seed + 3, x / 220.0, z / 220.0, 3);   // amphitheatres and buttes
        double g = wall(Math.abs(across) * alcove / (set.width() * wv));
        long k0 = (long) Math.floor(a / SIDE_STEP);
        for (long k = k0 - 1; k <= k0 + 2; k++) {
            long h = Noise.hash(c.seed + 4, k, 0);
            double sa = (k + 0.5 * Noise.hash01(h, 1, 0)) * SIDE_STEP;     // where it joins, along
            double side = Noise.hash01(h, 2, 0) < 0.5 ? -1 : 1;
            double sl = set.width() * (1.0 + 1.2 * Noise.hash01(h, 3, 0));   // its length beyond the main rim
            double ang = side * (1.1 + 0.5 * Noise.hash01(h, 4, 0));        // its angle from the main canyon
            double ox = MEANDER * Noise.fbm(c.seed + 1, sa / MEANDER_SCALE, 0.5, 2);   // the main axis there
            double ca = Math.cos(ang), sb = Math.sin(ang);
            double pa = a - sa, pb = b - ox;
            double along = pa * ca + pb * sb, off = -pa * sb + pb * ca;
            double reach = set.width() + sl;
            if (along < 0 || along > reach + set.width()) continue;
            double tt = Math.min(1, along / reach);
            // it winds, more toward its head
            off -= (40 + 160 * tt) * Noise.fbm(h + 5, along / 320.0, 0.5, 2);
            double sw = set.width() * (0.45 - 0.25 * tt);
            double f = 0.35 * tt * tt;
            g = Math.min(g, f + (1 - f) * wall(Math.abs(off) * alcove / sw));
        }
        return Math.min(1, g);
    }

    /**
     * Whether (x, z) lies in a canyon (below the plateau by more than a few blocks of its height), for the walls'
     * biome: the shape alone, without the ground.
     */
    public boolean inCanyon(double x, double z) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Site c = site(i, j);
                if (c == null || Math.hypot(x - c.x, z - c.z) >= ALONG * c.radius * 1.15) continue;
                double dx = x - c.x, dz = z - c.z;
                double a = dx * c.ux + dz * c.uz, b = -dx * c.uz + dz * c.ux;
                double m = plateau(c, x, z, a, b);
                return m > 0.3 && m * set.height() * (1 - cut(c, x, z, a, b)) > 4;
            }
        return false;
    }

    /** The wall from the axis (r = 0) to the rim (r = 1) and beyond, as a share of the canyon's depth. */
    static double wall(double r) {
        double w = r * WR[WR.length - 1];
        if (w >= WR[WR.length - 1]) return 1;
        for (int i = 1; i < WR.length; i++)
            if (w <= WR[i]) return WH[i - 1] + (WH[i] - WH[i - 1]) * (w - WR[i - 1]) / (WR[i] - WR[i - 1]);
        return 1;
    }
}
