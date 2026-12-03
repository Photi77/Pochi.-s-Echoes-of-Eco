package net.pochi.pochimod.geo.cave;

import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.shape.Stratovolcano;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A limestone cave under a volcano with one chamber of giant gypsum crystals, after the Cave of the
 * Crystals at Naica (see docs/landforms/rainbow_crystal.md).
 *
 * Naica is a limestone mountain over a body of magma. Water dissolved passages and chambers in the
 * limestone; in one cavity some 300 m down, water heated from below and cooling just under 58 C grew
 * selenite crystals up to 11 m long from the walls and floor. Here about half of the stratovolcanoes
 * have such a cave deep under the ground they stand on:
 *
 *   chambers  - a few rooms, flattened ellipsoids with wavy walls; the deepest holds the crystals
 *   passages  - winding tubes between them, wider than high with a flattish floor, in a loop with one
 *               link across it, so that the cave has no dead ends but the side rooms
 *   dripstone - stalactites hang from the ceilings of passages and rooms, stalagmites stand under them,
 *               and where the two meet they make a column. Not in the crystal room
 *   lining    - the rock next to the cave is limestone
 *
 * Everything is a pure function of the volcano, so any block can be asked for in any order.
 */
public final class CrystalCave {
    public static final int AIR = 1, CRYSTAL = 2, LINING = 3, DRIP = 4, TIP_DOWN = 5, TIP_UP = 6;
    private static final int GRID = 4;                     // dripstone candidates, one per square of this size

    private final double chance;
    private final ConcurrentHashMap<Long, Cave> caves = new ConcurrentHashMap<>();

    /** @param chance share of the stratovolcanoes with a crystal cave */
    public CrystalCave(double chance) { this.chance = chance; }

    /** A crystal beam: from (ax, ay, az) to (bx, by, bz), this thick. */
    public record Beam(double ax, double ay, double az, double bx, double by, double bz, double radius) {}

    /** A room: centre of its floor-to-ceiling middle, half sizes, turned by angle. */
    public record Room(double x, double y, double z, double rx, double ry, double rz, double angle, boolean crystals) {}

    /** A passage: points along its centre line, and its half width there. */
    public record Passage(double[] xs, double[] ys, double[] zs, double[] radii) {}

    /** A stalactite (down) or stalagmite (up): tip, base, base radius. */
    public record Drip(double x, double z, double baseY, double tipY, double radius) {}

    /** One straight piece of a passage: start, direction, squared length, half widths at both ends. */
    private record Seg(double ax, double ay, double az, double ex, double ey, double ez, double len2, double r0, double r1) {}

    public record Cave(long seed, List<Room> rooms, List<Passage> passages, List<Beam> beams, Map<Long, List<Drip>> drips,
                       Map<Long, Seg[]> segs, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        public boolean contains(int x, int y, int z) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }

        public Room crystalRoom() { return rooms.get(0); }
    }

    /** The cave under this volcano, or null if it has none. */
    public Cave cave(Stratovolcano.Cone v) {
        if (v == null || v.island()) return null;
        if (caves.containsKey(v.seed())) return caves.get(v.seed());
        Cave c = make(v);
        if (caves.size() > 256) caves.clear();
        if (c != null) caves.put(v.seed(), c);
        return c;
    }

    // ------------------------------------------------------------------ layout

    private Cave make(Stratovolcano.Cone v) {
        long seed = Noise.hash(v.seed(), 71, 5);
        if (Noise.hash01(seed, 0, 0) >= chance) return null;
        double y0 = Math.max(-40, v.level() - 40 - 50 * Noise.hash01(seed, 1, 0));
        // rooms around the volcano's axis; the first, deepest, is the crystal room
        List<Room> rooms = new ArrayList<>();
        int n = 4 + (int) (3 * Noise.hash01(seed, 2, 0));
        double a0 = 2 * Math.PI * Noise.hash01(seed, 3, 0);
        for (int i = 0; i < n; i++) {
            double a = a0 + 2 * Math.PI * (i + 0.3 * Noise.hash01(seed, 4, i)) / n;
            double d = i == 0 ? 25 : 55 + 50 * Noise.hash01(seed, 5, i);
            double x = v.x() + d * Math.cos(a), z = v.z() + d * Math.sin(a);
            if (i == 0) rooms.add(new Room(x, y0 - 6, z, 15 + 5 * Noise.hash01(seed, 6, i), 7 + 2 * Noise.hash01(seed, 7, i),
                    10 + 4 * Noise.hash01(seed, 8, i), Math.PI * Noise.hash01(seed, 9, i), true));
            else rooms.add(new Room(x, y0 + 10 * (Noise.hash01(seed, 10, i) - 0.5), z, 10 + 8 * Noise.hash01(seed, 6, i),
                    5 + 4 * Noise.hash01(seed, 7, i), 8 + 6 * Noise.hash01(seed, 8, i), Math.PI * Noise.hash01(seed, 9, i), false));
        }
        // passages: a loop through the side rooms, the crystal room hung off it, and one link across
        List<Passage> passages = new ArrayList<>();
        for (int i = 1; i < n; i++) passages.add(passage(seed, i, rooms.get(i), rooms.get(i == n - 1 ? 1 : i + 1)));
        passages.add(passage(seed, 50, rooms.get(0), rooms.get(1 + (int) (Noise.hash01(seed, 11, 0) * (n - 1)))));
        if (n >= 5) passages.add(passage(seed, 51, rooms.get(1), rooms.get(1 + (n - 1) / 2 + 1)));

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (Room r : rooms) {
            double h = Math.max(r.rx, r.rz) + 3;
            minX = Math.min(minX, (int) Math.floor(r.x - h)); maxX = Math.max(maxX, (int) Math.ceil(r.x + h));
            minZ = Math.min(minZ, (int) Math.floor(r.z - h)); maxZ = Math.max(maxZ, (int) Math.ceil(r.z + h));
            minY = Math.min(minY, (int) Math.floor(r.y - r.ry - 3)); maxY = Math.max(maxY, (int) Math.ceil(r.y + r.ry + 3));
        }
        for (Passage p : passages)
            for (int k = 0; k < p.xs.length; k++) {
                double h = p.radii[k] * 1.6 + 3;
                minX = Math.min(minX, (int) Math.floor(p.xs[k] - h)); maxX = Math.max(maxX, (int) Math.ceil(p.xs[k] + h));
                minZ = Math.min(minZ, (int) Math.floor(p.zs[k] - h)); maxZ = Math.max(maxZ, (int) Math.ceil(p.zs[k] + h));
                minY = Math.min(minY, (int) Math.floor(p.ys[k] - h)); maxY = Math.max(maxY, (int) Math.ceil(p.ys[k] + h));
            }
        Map<Long, Seg[]> segs = bin(passages);
        Cave shell = new Cave(seed, List.copyOf(rooms), List.copyOf(passages), List.of(), Map.of(), segs, minX, maxX, minY, maxY, minZ, maxZ);
        List<Beam> beams = beams(seed, rooms.get(0));
        Map<Long, List<Drip>> drips = drips(shell);
        return new Cave(seed, shell.rooms, shell.passages, List.copyOf(beams), drips, segs, minX, maxX, minY, maxY, minZ, maxZ);
    }

    private static final int BIN = 8;

    /** Every passage piece, filed under each BIN square it can reach (lining included). */
    private static Map<Long, Seg[]> bin(List<Passage> passages) {
        Map<Long, List<Seg>> tmp = new HashMap<>();
        for (Passage p : passages)
            for (int i = 0; i + 1 < p.xs.length; i++) {
                double ax = p.xs[i], ay = p.ys[i], az = p.zs[i], ex = p.xs[i + 1] - ax, ey = p.ys[i + 1] - ay, ez = p.zs[i + 1] - az;
                Seg sg = new Seg(ax, ay, az, ex, ey, ez, ex * ex + ey * ey + ez * ez, p.radii[i], p.radii[i + 1]);
                double reach = Math.max(p.radii[i], p.radii[i + 1]) * 1.3 + 3;
                for (int bz = Math.floorDiv((int) Math.floor(Math.min(az, az + ez) - reach), BIN); bz <= Math.floorDiv((int) Math.ceil(Math.max(az, az + ez) + reach), BIN); bz++)
                    for (int bx = Math.floorDiv((int) Math.floor(Math.min(ax, ax + ex) - reach), BIN); bx <= Math.floorDiv((int) Math.ceil(Math.max(ax, ax + ex) + reach), BIN); bx++)
                        tmp.computeIfAbsent(((long) bx << 32) ^ (bz & 0xffffffffL), k -> new ArrayList<>()).add(sg);
            }
        Map<Long, Seg[]> out = new HashMap<>();
        tmp.forEach((k, v) -> out.put(k, v.toArray(new Seg[0])));
        return out;
    }

    /** A winding tube from one room to another, 2.5 to 4.5 wide on each side, rising and falling a little. */
    private static Passage passage(long seed, int k, Room a, Room b) {
        double len = Math.hypot(b.x - a.x, b.z - a.z);
        int m = Math.max(2, (int) (len / 3));
        double[] xs = new double[m + 1], ys = new double[m + 1], zs = new double[m + 1], rs = new double[m + 1];
        double nx = -(b.z - a.z) / Math.max(1, len), nz = (b.x - a.x) / Math.max(1, len);
        double sway = len * (0.12 + 0.12 * Noise.hash01(seed, 20, k)) * (Noise.hash01(seed, 21, k) < 0.5 ? -1 : 1);
        for (int i = 0; i <= m; i++) {
            double t = (double) i / m;
            double w = Math.sin(Math.PI * t) * sway + 6 * Math.sin(Math.PI * t) * Noise.fbm(seed + 22 + k, t * 3, 0.5, 2);
            xs[i] = a.x + (b.x - a.x) * t + nx * w;
            zs[i] = a.z + (b.z - a.z) * t + nz * w;
            ys[i] = a.y + (b.y - a.y) * t + 3 * Math.sin(Math.PI * t) * Noise.fbm(seed + 23 + k, t * 2, 0.5, 2) - (a.ry * (1 - t) + b.ry * t) * 0.4;
            rs[i] = 2 + 3 * Math.pow(0.5 + 0.5 * Noise.fbm(seed + 24 + k, t * 5, 0.5, 2), 1.5);          // narrows and wide stretches
        }
        return new Passage(xs, ys, zs, rs);
    }

    /** Crystals grow from the floor and walls of the crystal room and cross it, leaning every way. */
    private static List<Beam> beams(long seed, Room r) {
        List<Beam> beams = new ArrayList<>();
        int n = 22 + (int) (14 * Noise.hash01(seed, 30, 0));
        double c = Math.cos(r.angle), s = Math.sin(r.angle);
        for (int i = 0; i < n; i++) {
            // a start on the floor or low on the wall, a little inside the rock
            double u = Noise.hash01(seed, 31, i) * 2 - 1, w = Noise.hash01(seed, 32, i) * 2 - 1;
            double k = Math.hypot(u, w);
            if (k > 1) { u /= k; w /= k; }
            boolean floor = Noise.hash01(seed, 33, i) < 0.55;
            double edge = floor ? 0.75 : 1.0;
            double lx = u * r.rx * edge, lz = w * r.rz * edge;
            double px = r.x + lx * c - lz * s, pz = r.z + lx * s + lz * c;
            double py = r.y - r.ry * (floor ? 0.95 : 0.4 * Noise.hash01(seed, 34, i));
            // towards a point across the room, up off the floor
            double tu = -u * (0.3 + 0.7 * Noise.hash01(seed, 35, i)), tw = -w * (0.3 + 0.7 * Noise.hash01(seed, 36, i));
            double qx = r.x + tu * r.rx * c - tw * r.rz * s, qz = r.z + tu * r.rx * s + tw * r.rz * c;
            double qy = r.y + r.ry * (Noise.hash01(seed, 37, i) * 1.2 - 0.5);
            double hx = qx - px, hy = qy - py, hz = qz - pz, hl = Math.sqrt(hx * hx + hy * hy + hz * hz);
            double len = Math.min(hl, 6 + 10 * Math.pow(Noise.hash01(seed, 38, i), 1.3));
            double rad = Noise.hash01(seed, 39, i) < 0.25 ? 1.4 : Noise.hash01(seed, 40, i) < 0.5 ? 0.9 : 0.6;
            beams.add(new Beam(px - hx / hl * 1.5, py - hy / hl * 1.5, pz - hz / hl * 1.5,
                    px + hx / hl * len, py + hy / hl * len, pz + hz / hl * len, rad));
        }
        return beams;
    }

    /** Stalactites and stalagmites on a jittered grid, where the cave has a ceiling and a floor above each other. */
    private static Map<Long, List<Drip>> drips(Cave c) {
        Map<Long, List<Drip>> out = new HashMap<>();
        for (int gz = Math.floorDiv(c.minZ, GRID); gz <= Math.floorDiv(c.maxZ, GRID); gz++)
            for (int gx = Math.floorDiv(c.minX, GRID); gx <= Math.floorDiv(c.maxX, GRID); gx++) {
                long h = Noise.hash(c.seed + 40, gx, gz);
                if (Noise.hash01(h, 0, 0) > 0.45) continue;
                int x = gx * GRID + (int) (GRID * Noise.hash01(h, 1, 0)), z = gz * GRID + (int) (GRID * Noise.hash01(h, 2, 0));
                // the first air span from the top: its ceiling and floor
                int ceil = Integer.MIN_VALUE, floor = Integer.MIN_VALUE;
                for (int y = c.maxY; y >= c.minY; y--) {
                    boolean air = room(c, x + 0.5, y + 0.5, z + 0.5) != null || passage(c, x + 0.5, y + 0.5, z + 0.5);
                    if (air && ceil == Integer.MIN_VALUE) ceil = y;
                    if (!air && ceil != Integer.MIN_VALUE) { floor = y + 1; break; }
                }
                if (ceil == Integer.MIN_VALUE || floor == Integer.MIN_VALUE) continue;
                Room r = room(c, x + 0.5, (ceil + floor) / 2.0 + 0.5, z + 0.5);
                if (r != null && r.crystals) continue;                          // no dripstone among the crystals
                int gap = ceil - floor + 1;
                if (gap < 3) continue;
                double down = Math.min(gap * 0.5, 1 + 4 * Math.pow(Noise.hash01(h, 3, 0), 2));
                double up = Math.min(gap * 0.3, Noise.hash01(h, 4, 0) < 0.5 ? 1 + 2 * Noise.hash01(h, 5, 0) : 0);
                if (gap <= 4 && Noise.hash01(h, 7, 0) < 0.5) { down = gap * 0.55; up = gap - down + 1; }    // a low ceiling: a column
                double rad = 0.6 + 1.2 * Math.pow(Noise.hash01(h, 6, 0), 2);
                List<Drip> list = out.computeIfAbsent(((long) gx << 32) ^ (gz & 0xffffffffL), k -> new ArrayList<>());
                list.add(new Drip(x + 0.5, z + 0.5, ceil + 1, ceil + 1 - down, rad));
                if (up > 0) list.add(new Drip(x + 0.5, z + 0.5, floor, floor + up, rad * 1.3));
            }
        return out;
    }

    // ------------------------------------------------------------------ blocks

    /** Whether block (x, y, z) is inside a room or passage (before crystals and dripstone fill some of it). */
    public static boolean open(Cave c, int x, int y, int z) {
        if (!c.contains(x, y, z)) return false;
        double px = x + 0.5, py = y + 0.5, pz = z + 0.5;
        return room(c, px, py, pz) != null || passage(c, px, py, pz);
    }

    /** For an open block: CRYSTAL, DRIP, TIP_DOWN, TIP_UP or AIR. */
    public static int fill(Cave c, int x, int y, int z) {
        double px = x + 0.5, py = y + 0.5, pz = z + 0.5;
        for (Beam b : c.beams) if (beam(b, px, py, pz)) return CRYSTAL;
        int d = drip(c, px, py, pz);
        return d != 0 ? d : AIR;
    }

    /**
     * What is at block (x, y, z): AIR, CRYSTAL, LINING (limestone next to the cave), DRIP, TIP_DOWN, TIP_UP, or 0 (rock).
     * One block at a time, for tools; the game works out the lining for a whole chunk at once.
     */
    public static int at(Cave c, int x, int y, int z) {
        if (!c.contains(x, y, z)) return 0;
        double px = x + 0.5, py = y + 0.5, pz = z + 0.5;
        if (open(c, x, y, z)) return fill(c, x, y, z);
        // limestone around the cave, a block or two thick (nothing to do far from any passage or room)
        if (!c.segs.containsKey(((long) Math.floorDiv(x, BIN) << 32) ^ (Math.floorDiv(z, BIN) & 0xffffffffL)) && !nearRoom(c, px, py, pz)) return 0;
        for (int k = 0; k < 6; k++) {
            int dx = k == 0 ? 1 : k == 1 ? -1 : 0, dy = k == 2 ? 1 : k == 3 ? -1 : 0, dz = k == 4 ? 1 : k == 5 ? -1 : 0;
            double qx = px + 2 * dx, qy = py + 2 * dy, qz = pz + 2 * dz;
            if (room(c, qx, qy, qz) != null || passage(c, qx, qy, qz)) return LINING;
        }
        return 0;
    }

    private static int drip(Cave c, double x, double y, double z) {
        int gx = Math.floorDiv((int) Math.floor(x), GRID), gz = Math.floorDiv((int) Math.floor(z), GRID);
        for (int dz = -1; dz <= 1; dz++)
            for (int dx = -1; dx <= 1; dx++) {
                List<Drip> list = c.drips.get(((long) (gx + dx) << 32) ^ ((gz + dz) & 0xffffffffL));
                if (list == null) continue;
                for (Drip d : list) {
                    boolean downward = d.tipY < d.baseY;
                    double lo = Math.min(d.tipY, d.baseY), hi = Math.max(d.tipY, d.baseY);
                    if (y < lo || y > hi) continue;
                    double t = Math.abs(y - d.baseY) / Math.max(0.5, hi - lo);      // 0 at the base, 1 at the tip
                    double rad = d.radius * (1 - t) + 0.3 * t;
                    double dist = Math.hypot(x - d.x, z - d.z);
                    if (dist > Math.max(rad, 0.5)) continue;
                    if (rad > 0.75) return DRIP;
                    return downward ? TIP_DOWN : TIP_UP;
                }
            }
        return 0;
    }

    private static boolean nearRoom(Cave c, double x, double y, double z) {
        for (Room r : c.rooms) {
            double h = Math.max(r.rx, r.rz) * 1.3 + 3;
            if (Math.abs(x - r.x) < h && Math.abs(z - r.z) < h && Math.abs(y - r.y) < r.ry * 1.3 + 3) return true;
        }
        return false;
    }

    private static Room room(Cave c, double x, double y, double z) {
        for (Room r : c.rooms) {
            double dx = x - r.x, dz = z - r.z, cs = Math.cos(r.angle), sn = Math.sin(r.angle);
            double u = dx * cs + dz * sn, w = -dx * sn + dz * cs, v = y - r.y;
            if (v < 0) v *= 1.5;                                                       // a flatter floor
            double q = (u * u) / (r.rx * r.rx) + (w * w) / (r.rz * r.rz) + (v * v) / (r.ry * r.ry);
            if (q > 1.6) continue;                                                     // far outside even with the wobble
            double wobble = 1 + 0.15 * Noise.fbm(c.seed + 3, x / 8.0, z / 8.0, 2) + 0.08 * Noise.fbm(c.seed + 4, y / 4.0, (x - z) / 6.0, 2);
            if (q < wobble * wobble) return r;
        }
        return null;
    }

    private static boolean passage(Cave c, double x, double y, double z) {
        Seg[] list = c.segs.get(((long) Math.floorDiv((int) Math.floor(x), BIN) << 32) ^ (Math.floorDiv((int) Math.floor(z), BIN) & 0xffffffffL));
        if (list == null) return false;
        for (Seg s : list) {
            double t = Math.max(0, Math.min(1, ((x - s.ax) * s.ex + (y - s.ay) * s.ey + (z - s.az) * s.ez) / s.len2));
            double dx = x - (s.ax + t * s.ex), dy = y - (s.ay + t * s.ey), dz = z - (s.az + t * s.ez);
            double r = s.r0 * (1 - t) + s.r1 * t;
            // wider than high, with a flatter floor
            double vy = dy < 0 ? dy * 1.4 : dy;
            if ((dx * dx + dz * dz) / (r * r * 1.6) + (vy * vy) / (r * r * 0.7) < 1) return true;
        }
        return false;
    }

    private static boolean beam(Beam b, double x, double y, double z) {
        double ex = b.bx - b.ax, ey = b.by - b.ay, ez = b.bz - b.az;
        double len2 = ex * ex + ey * ey + ez * ez;
        double t = Math.max(0, Math.min(1, ((x - b.ax) * ex + (y - b.ay) * ey + (z - b.az) * ez) / len2));
        double dx = x - (b.ax + t * ex), dy = y - (b.ay + t * ey), dz = z - (b.az + t * ez);
        // a blade: the end narrows to a point
        double r = b.radius * (t > 0.85 ? (1 - t) / 0.15 * 0.7 + 0.3 : 1);
        return dx * dx + dy * dy + dz * dz < r * r;
    }
}
