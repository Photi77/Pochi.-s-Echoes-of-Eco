package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.RiverNetwork;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Alluvial fans (see docs/landforms/sediment.md), after the fans of Death Valley and the Kofu basin: where a stream
 * comes out of steep mountains onto a plain, it slows down and drops the gravel it carries, building a low cone
 * spreading out from the mouth of the valley.
 *
 * After rivers (GeoWorld): dry ground round the mouth is raised to the cone. Beside a river the cone fades out,
 * so that the river keeps its channel, cut down into the fan (as fan-head trenches are). A fan starts at a routing
 * cell where the valley floor above is steep and the one below gentle.
 */
public final class AlluvialFan {
    public static final String ID = "alluvial_fan";
    private static final double STEEP = 0.035;      // the floor above the apex falls at least this much per block
    private static final double GENTLE = 0.02;      // ... and the one below at most this much
    private static final double SPREAD = 1.25;      // half the angle of the fan (radians)
    private static final double MAX = 300;          // the largest radius (with its jitter): fans reach no further than this from the apex
    private static final int TILE = 256;
    private static final int MAX_TILES = 4096;

    /** A fan: the apex, its ground, the way down, the radius and height of the cone, and a box. */
    public record Site(double x, double z, double y, double angle, double radius, double height,
                       double minX, double minZ, double maxX, double maxZ, long seed) {}

    private static final Site NONE = new Site(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

    private final RiverNetwork net;
    private final double chance;
    private final int C;
    private final long salt;
    private final ConcurrentHashMap<Long, List<Site>> tiles = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Site> cells = new ConcurrentHashMap<>();

    public AlluvialFan(RiverNetwork net, double chance) {
        this.net = net;
        this.chance = chance;
        this.C = net.settings().cellSize();
        this.salt = Noise.hash(net.geo().settings().seed(), 137, 41);
    }

    /** The ground at (x, z) with the fans on it, ground before: the cone, melting into the ground at its edge. */
    public double raise(double x, double z, double ground) {
        double best = ground;
        for (Site s : tile(Math.floorDiv((long) Math.floor(x), TILE), Math.floorDiv((long) Math.floor(z), TILE))) {
            if (x < s.minX || x > s.maxX || z < s.minZ || z > s.maxZ) continue;
            double dx = x - s.x, dz = z - s.z, d = Math.hypot(dx, dz);
            double th = d < 1 ? 0 : Math.atan2(dz, dx) - s.angle;
            th = Math.atan2(Math.sin(th), Math.cos(th));
            double u = Math.abs(th) / SPREAD;
            if (u >= 1) continue;
            double r = s.radius * Math.pow(1 - u * u, 0.5) * (0.85 + 0.3 * (0.5 + 0.5 * Noise.fbm(s.seed, th * 4, 0.5, 2)));
            if (d >= r) continue;
            // a cone, a little concave, falling from the apex to the plain at its edge
            double y = s.y + s.height * Math.pow(1 - d / r, 1.4);
            double y2 = ground + Math.max(0, y - ground) * Noise.smoothstep(1, 0.6, d / r) * Noise.smoothstep(1, 0.6, u);
            best = Math.max(best, y2);
        }
        return best;
    }

    /** Fans whose apex lies in the area. */
    public List<Site> sites(double minX, double minZ, double maxX, double maxZ) {
        List<Site> out = new ArrayList<>();
        for (int gz = net.cellZ(minZ); gz <= net.cellZ(maxZ); gz++)
            for (int gx = net.cellX(minX); gx <= net.cellX(maxX); gx++) {
                Site s = site(gx, gz);
                if (s != null && s.x >= minX && s.x <= maxX && s.z >= minZ && s.z <= maxZ) out.add(s);
            }
        return out;
    }

    private List<Site> tile(long tx, long tz) {
        long key = (tx << 32) ^ (tz & 0xffffffffL);
        List<Site> t = tiles.get(key);
        if (t != null) return t;
        List<Site> out = new ArrayList<>();
        double x0 = tx * TILE - MAX * 1.1, z0 = tz * TILE - MAX * 1.1, x1 = (tx + 1) * TILE + MAX * 1.1, z1 = (tz + 1) * TILE + MAX * 1.1;
        for (int gz = net.cellZ(z0); gz <= net.cellZ(z1); gz++)
            for (int gx = net.cellX(x0); gx <= net.cellX(x1); gx++) {
                Site s = site(gx, gz);
                if (s != null && s.maxX >= tx * TILE && s.minX <= (tx + 1) * TILE && s.maxZ >= tz * TILE && s.minZ <= (tz + 1) * TILE) out.add(s);
            }
        if (tiles.size() > MAX_TILES) tiles.clear();
        tiles.put(key, out);
        return out;
    }

    private Site site(int gx, int gz) {
        long key = ((long) gx << 32) ^ (gz & 0xffffffffL);
        Site s = cells.get(key);
        if (s == null) {
            s = make(gx, gz);
            if (cells.size() > 1 << 19) cells.clear();
            cells.put(key, s);
        }
        return s == NONE ? null : s;
    }

    /** The cell n steps down from (gx, gz), or null where the way ends (the sea, a pit). */
    private int[] down(int gx, int gz, int n) {
        for (int i = 0; i < n; i++) {
            if (net.isOcean(gx, gz)) return null;
            int r = net.receiverDir(gx, gz);
            if (r < 0) return null;
            gx += RiverNetwork.dx(r);
            gz += RiverNetwork.dz(r);
        }
        return net.isOcean(gx, gz) ? null : new int[]{gx, gz};
    }

    /** {water here, water three cells up} where the valley floor breaks from steep above to gentle below, else null. */
    private double[] brk(int gx, int gz) {
        if (net.isOcean(gx, gz)) return null;
        double area = net.area(gx, gz);
        if (area < net.settings().valleyStartCells() * 4) return null;
        int[] below = down(gx, gz, 4);
        if (below == null) return null;
        // not in a lake, nor running into one (a lake's flat water is no gentle valley floor)
        for (int i = 0; i <= 4; i++) {
            int[] c = down(gx, gz, i);
            if (c == null || !Double.isNaN(net.lakeLevel(c[0], c[1]))) return null;
        }
        // the steepest of the cells flowing in from above (the main one), three steps up
        int ux = gx, uz = gz;
        for (int i = 0; i < 3; i++) {
            int bx = -1, bz = 0;
            double ba = -1;
            for (int d = 0; d < 8; d++) {
                int nx = ux + RiverNetwork.dx(d), nz = uz + RiverNetwork.dz(d);
                if (net.isOcean(nx, nz) || net.receiverDir(nx, nz) < 0) continue;
                if (nx + RiverNetwork.dx(net.receiverDir(nx, nz)) != ux || nz + RiverNetwork.dz(net.receiverDir(nx, nz)) != uz) continue;
                double a = net.area(nx, nz);
                if (a > ba) { ba = a; bx = nx; bz = nz; }
            }
            if (ba < 0) return null;
            ux = bx; uz = bz;
        }
        double here = net.water(gx, gz), up = net.water(ux, uz), low = net.water(below[0], below[1]);
        double lenUp = 3 * C * 1.2, lenDown = 4 * C * 1.2;
        if ((up - here) / lenUp < STEEP || (here - low) / lenDown > GENTLE) return null;
        return new double[]{here, up};
    }

    private Site make(int gx, int gz) {
        if (net.isOcean(gx, gz)) return NONE;
        long seed = Noise.hash(salt, gx, gz);
        if (Noise.hash01(seed, 1, 0) >= chance) return NONE;
        double[] f = brk(gx, gz);
        if (f == null) return NONE;
        // the lowest cell of the break: the one below must not be one itself
        int[] next = down(gx, gz, 1);
        if (next == null || brk(next[0], next[1]) != null) return NONE;
        double area = net.area(gx, gz), here = f[0], up = f[1];
        if (here < net.geo().settings().seaLevel() + 8) return NONE;     // not at the shore
        int[] below = down(gx, gz, 4);
        double[] p = net.channelPoint(gx, gz), q = net.channelPoint(below[0], below[1]);
        double angle = Math.atan2(q[1] - p[1], q[0] - p[0]);
        // out onto open ground: below the apex nothing on either side stands higher than the apex (no valley walls)
        for (double dist : new double[]{240, 360})
            for (double side : new double[]{-1, -0.6, 0.6, 1}) {
                double a = angle + side * 1.1;
                if (net.geo().sample(p[0] + Math.cos(a) * dist, p[1] + Math.sin(a) * dist).y() > here + 10) return NONE;
            }
        double radius = Math.min(MAX, 90 * Math.pow(area / net.settings().valleyStartCells(), 0.3) * (0.8 + 0.4 * Noise.hash01(seed, 2, 0)));
        // about 8 % slope from the apex, no higher than a little above the valley floor three cells up
        double height = Math.max(8, Math.min(radius * 0.08, up - here + 6));
        // the cone stands on the ground the valley comes out onto (before the rivers cut into it)
        double foot = Math.max(here, net.geo().sample(p[0], p[1]).y());
        return new Site(p[0], p[1], foot, angle, radius, height,
                p[0] - radius, p[1] - radius, p[0] + radius, p[1] + radius, seed);
    }
}
