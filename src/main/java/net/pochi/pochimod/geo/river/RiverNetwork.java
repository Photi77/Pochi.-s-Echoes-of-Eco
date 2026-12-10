package net.pochi.pochimod.geo.river;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * Global river network on a coarse routing grid ("cells", cellSize blocks apart).
 *
 * Routing: a search from the sea (and the window border) that always continues from the lowest cell
 * reached so far; every cell drains to the cell it was reached from. On slopes this is the way
 * downhill, and in a basin it follows the basin's own low ground and leaves over its lowest rim.
 * (Filling basins and routing over the flat fill gives straight rivers that ignore the ground.)
 *
 * Why tiles with a margin: that search is not local. Each tile (tileCells^2 cells) searches a larger
 * window (tile + marginCells on every side) and keeps only its core. Basins smaller than the margin
 * resolve exactly, so neighbouring tiles agree and rivers continue across tile edges.
 *
 * Everything else is computed on demand across tiles and memoized:
 *   upstream walk:   area, bed (breached ground), width (0 = dry)
 *   downstream walk: water
 * Both depend only on the global flow graph, never on which tile or chunk asked first,
 * which is the property Minecraft chunk generation needs.
 *
 * Thread safety: tiles are shared safely; the two walks are synchronized because they
 * memoize into shared arrays. In the mod, build a RiverField per region once and read that.
 *
 * Where rivers run: a river begins at a spring, high enough above the sea (springHeight) and with
 * enough catchment (riverStartKm2), and then continues to the sea. On low ground it takes a much
 * larger catchment (lowlandStartKm2). It starts minWidth wide and widens downstream.
 *
 * bed(c): highest level at which water leaves c without flooding the channels upstream
 *   = min(ground - 1, bed of the channels flowing in), but not below ground - breach
 * water(c), applied from the sea upstream:
 *   - never below the receiver's level               -> rivers never flow uphill
 *   - target: receiver + gradient(area) * length     -> concave long profile
 *   - within incision(c) below bed(c)                -> no endless gorges through a plateau
 *   - not above bed(c), unless the receiver is       -> rivers sit in the land, not on it
 * A lake is where the water ends up above the ground: a basin behind a rim too high to breach.
 */
public final class RiverNetwork {
    static final int[] DX = {1, 1, 0, -1, -1, -1, 0, 1};
    static final int[] DZ = {0, 1, 1, 1, 0, -1, -1, -1};
    static final double[] DL = {1, Math.sqrt(2), 1, Math.sqrt(2), 1, Math.sqrt(2), 1, Math.sqrt(2)};

    private static final double LAKE_DEPTH = 2;    // shallower hollows are not lakes
    private static final int SHALLOWS = 3;         // how many cells from such a depth the shallows reach

    private final HeightSource geo;
    private final RiverSettings rs;
    private final boolean softValleyRims;
    private final int C, T, M, N;
    private final double sea;
    private final long jitterSeed, sWarpX, sWarpZ;
    private final ConcurrentHashMap<Long, Tile> tiles = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, float[]> ground = new ConcurrentHashMap<>();   // tile -> sampled heights

    public RiverNetwork(HeightSource geo, RiverSettings rs) {
        this(geo, rs, false);
    }

    /** @param softValleyRims valleys meet the ground at the edge of their reach instead of ending in a cliff (RiverField, docs/BUGS.md L-01) */
    public RiverNetwork(HeightSource geo, RiverSettings rs, boolean softValleyRims) {
        this.softValleyRims = softValleyRims;
        this.geo = geo;
        this.rs = rs;
        this.C = rs.cellSize();
        this.T = rs.tileCells();
        this.M = rs.marginCells();
        this.N = T + 2 * M;
        this.sea = geo.settings().seaLevel();
        this.jitterSeed = Noise.hash(geo.settings().seed(), 40, 1);
        this.sWarpX = Noise.hash(geo.settings().seed(), 50, 1);
        this.sWarpZ = Noise.hash(geo.settings().seed(), 51, 1);
    }

    public RiverSettings settings() { return rs; }

    /** Valleys fade into the ground at the edge of their reach (new worlds, landforms key soft_valley_rims). */
    public boolean softValleyRims() { return softValleyRims; }
    public HeightSource geo() { return geo; }
    public int tilesLoaded() { return tiles.size(); }

    // ------------------------------------------------------------------ tiles

    private static final class Tile {
        final float[] base;
        final byte[] recv;           // direction 0..7, -1 = outlet (ocean) or sink
        final boolean[] ocean;
        final double[] area;         // 0 = unknown, -1 = in progress
        final boolean[] resolved;    // the path from here is known to contain no loop
        final float[] bed, width;    // known together with area; width 0 = dry
        final byte[] mainDonor;      // direction to the largest donor, -1 = none
        final double[] water;        // NaN = unknown

        Tile(int n) {
            base = new float[n];
            recv = new byte[n];
            ocean = new boolean[n];
            area = new double[n];
            resolved = new boolean[n];
            bed = new float[n];
            width = new float[n];
            mainDonor = new byte[n];
            water = new double[n];
            java.util.Arrays.fill(water, Double.NaN);
        }
    }

    private Tile tileOf(int gx, int gz) {
        int tx = Math.floorDiv(gx, T), tz = Math.floorDiv(gz, T);
        long key = ((long) tx << 32) ^ (tz & 0xFFFFFFFFL);
        Tile t = tiles.get(key);
        if (t == null) {
            Tile computed = computeTile(tx, tz);
            Tile prev = tiles.putIfAbsent(key, computed);
            t = prev != null ? prev : computed;
        }
        return t;
    }

    private int localIndex(int gx, int gz) {
        return Math.floorMod(gz, T) * T + Math.floorMod(gx, T);
    }

    /**
     * Ground heights of the N x N cells from (gx0, gz0). Windows of neighbouring tiles overlap many
     * times over, so the heights are sampled once per tile and shared.
     */
    private float[] window(int gx0, int gz0) {
        int tx0 = Math.floorDiv(gx0, T), tz0 = Math.floorDiv(gz0, T);
        int w = Math.floorDiv(gx0 + N - 1, T) - tx0 + 1, h = Math.floorDiv(gz0 + N - 1, T) - tz0 + 1;
        float[][] parts = new float[w * h][];
        IntStream.range(0, w * h).parallel().forEach(k -> parts[k] = groundOf(tx0 + k % w, tz0 + k / w));
        float[] base = new float[N * N];
        for (int j = 0; j < N; j++) {
            int gz = gz0 + j, row = (Math.floorDiv(gz, T) - tz0) * w, lz = Math.floorMod(gz, T) * T;
            for (int i = 0; i < N; i++) {
                int gx = gx0 + i;
                base[j * N + i] = parts[row + Math.floorDiv(gx, T) - tx0][lz + Math.floorMod(gx, T)];
            }
        }
        return base;
    }

    private float[] groundOf(int tx, int tz) {
        long key = ((long) tx << 32) ^ (tz & 0xFFFFFFFFL);
        float[] known = ground.get(key);
        if (known != null) return known;
        float[] g = new float[T * T];
        for (int j = 0; j < T; j++) for (int i = 0; i < T; i++)
            g[j * T + i] = (float) geo.sample((tx * T + i + 0.5) * C, (tz * T + j + 0.5) * C).y();
        float[] prev = ground.putIfAbsent(key, g);
        return prev != null ? prev : g;
    }

    private Tile computeTile(int tx, int tz) {
        int gx0 = tx * T - M, gz0 = tz * T - M;
        float[] base = window(gx0, gz0);

        // search from the sea and the window border, lowest ground first
        byte[] recv = new byte[N * N];
        boolean[] done = new boolean[N * N];
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> {
            int byHeight = Float.compare(Float.intBitsToFloat((int) a[0]), Float.intBitsToFloat((int) b[0]));
            return byHeight != 0 ? byHeight : Long.compare(a[1], b[1]);
        });
        for (int k = 0; k < N * N; k++) {
            int i = k % N, j = k / N;
            if (i == 0 || j == 0 || i == N - 1 || j == N - 1 || base[k] <= sea) {
                recv[k] = -1;
                done[k] = true;
                pq.add(new long[]{Float.floatToIntBits(base[k]), k});
            }
        }
        while (!pq.isEmpty()) {
            int c = (int) pq.poll()[1];
            int ci = c % N, cj = c / N;
            for (int d = 0; d < 8; d++) {
                int i = ci + DX[d], j = cj + DZ[d];
                if (i < 0 || j < 0 || i >= N || j >= N) continue;
                int k = j * N + i;
                if (done[k]) continue;
                done[k] = true;
                recv[k] = (byte) ((d + 4) & 7);     // back to the cell it was reached from
                pq.add(new long[]{Float.floatToIntBits(base[k]), k});
            }
        }

        // keep the core
        Tile t = new Tile(T * T);
        for (int j = 0; j < T; j++) {
            for (int i = 0; i < T; i++) {
                int k = (j + M) * N + (i + M);
                int o = j * T + i;
                t.base[o] = base[k];
                t.ocean[o] = base[k] <= sea;
                t.recv[o] = recv[k];
            }
        }
        return t;
    }

    // ------------------------------------------------------------------ cell queries

    public boolean isOcean(int gx, int gz) { return tileOf(gx, gz).ocean[localIndex(gx, gz)]; }
    public double base(int gx, int gz) { return tileOf(gx, gz).base[localIndex(gx, gz)]; }
    public int receiverDir(int gx, int gz) { return tileOf(gx, gz).recv[localIndex(gx, gz)]; }

    /**
     * Lake surface Y, else NaN. The water must stand well above the ground here or, for the shallows,
     * in a cell of the same lake nearby.
     */
    public double lakeLevel(int gx, int gz) {
        if (isOcean(gx, gz)) return Double.NaN;
        double w = water(gx, gz), depth = w - base(gx, gz);
        if (depth < -1) return Double.NaN;
        double level = Math.floor(w) + 0.5;
        for (int r = 0; r <= SHALLOWS && depth <= LAKE_DEPTH; r++)
            for (int dz = -r; dz <= r; dz++)
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r || isOcean(gx + dx, gz + dz)) continue;
                    double wn = water(gx + dx, gz + dz);
                    if (Math.floor(wn) + 0.5 == level) depth = Math.max(depth, wn - base(gx + dx, gz + dz));
                }
        return depth > LAKE_DEPTH ? level : Double.NaN;
    }

    /**
     * The last cell of a lake on the way out: walk downstream while the water stays at the lake's level.
     * Every cell of one lake drains over the same lowest rim, so this is the same for the whole lake.
     * Returned as {gx, gz}; the cell itself if it is not under a lake.
     */
    public int[] lakeOutlet(int gx, int gz) {
        double level = lakeLevel(gx, gz);
        if (Double.isNaN(level)) return new int[]{gx, gz};
        for (int k = 0; k < 4000; k++) {
            int d = receiverDir(gx, gz);
            if (d < 0) break;
            int nx = gx + DX[d], nz = gz + DZ[d];
            if (isOcean(nx, nz) || lakeLevel(nx, nz) != level) break;
            gx = nx; gz = nz;
        }
        return new int[]{gx, gz};
    }

    /** Jittered node position of a cell, so rivers do not follow the grid. */
    public double nodeX(int gx, int gz) { return (gx + 0.5 + 0.6 * (Noise.hash01(jitterSeed, gx, gz) - 0.5)) * C; }
    public double nodeZ(int gx, int gz) { return (gz + 0.5 + 0.6 * (Noise.hash01(jitterSeed + 1, gx, gz) - 0.5)) * C; }

    /**
     * Where a cell's channel passes: the node, for rivers averaged with the nodes up and down the
     * main stem, so that the eight routing directions do not show as kinks.
     */
    public synchronized double[] channelPoint(int gx, int gz) {
        double[] p = {6 * nodeX(gx, gz), 6 * nodeZ(gx, gz)};
        if (!isRiver(gx, gz)) return new double[]{p[0] / 6, p[1] / 6};
        int ux = gx, uz = gz, dx = gx, dz = gz;
        for (int step = 1; step <= 2; step++) {
            int weight = step == 1 ? 4 : 1;
            area(ux, uz);
            int up = tileOf(ux, uz).mainDonor[localIndex(ux, uz)];
            if (up >= 0 && isRiver(ux + DX[up], uz + DZ[up])) { ux += DX[up]; uz += DZ[up]; }
            int down = isOcean(dx, dz) ? -1 : receiverDir(dx, dz);
            if (down >= 0) { dx += DX[down]; dz += DZ[down]; }
            p[0] += weight * (nodeX(ux, uz) + nodeX(dx, dz));
            p[1] += weight * (nodeZ(ux, uz) + nodeZ(dx, dz));
        }
        return new double[]{p[0] / 16, p[1] / 16};
    }

    /** Offset that bends the straight channel segments: block (x, z) belongs to the network at (x, z) + warp. */
    public double warpX(double x, double z) { return 24 * Noise.fbm(sWarpX, x / 190.0, z / 190.0, 3); }
    public double warpZ(double x, double z) { return 24 * Noise.fbm(sWarpZ, x / 190.0, z / 190.0, 3); }

    /** Ground height where a cell's channel really passes. */
    private double channelGround(int gx, int gz) {
        double[] p = channelPoint(gx, gz);
        double x = p[0] - warpX(p[0], p[1]), z = p[1] - warpZ(p[0], p[1]);
        return geo.sample(p[0] - warpX(x, z), p[1] - warpZ(x, z)).y();
    }

    private boolean flowsInto(int nx, int nz, int gx, int gz) {
        int r = receiverDir(nx, nz);
        return r >= 0 && nx + DX[r] == gx && nz + DZ[r] == gz;
    }

    /**
     * Walks downstream and ends a drainage loop. Tiles can disagree where a basin is larger than their
     * margin, and water would then circle between two of them. The lowest cell of such a loop becomes a
     * sink, so the result does not depend on where the walk began. Every walk below calls this first;
     * the upstream tree of a cell contains a loop only if the cell is on it.
     */
    private void cutLoop(int gx, int gz) {
        if (!rs.cutLoops()) return;
        List<int[]> path = new ArrayList<>();
        Map<Long, Integer> seen = new HashMap<>();
        int x = gx, z = gz;
        while (true) {
            Tile t = tileOf(x, z);
            int o = localIndex(x, z);
            if (t.resolved[o] || t.ocean[o] || t.recv[o] < 0) break;
            Integer first = seen.put(((long) x << 32) ^ (z & 0xFFFFFFFFL), path.size());
            if (first != null) {
                int[] low = null;
                for (int[] c : path.subList(first, path.size()))
                    if (low == null || lower(c, low)) low = c;
                tileOf(low[0], low[1]).recv[localIndex(low[0], low[1])] = -1;
                break;
            }
            path.add(new int[]{x, z});
            int d = t.recv[o];
            x += DX[d];
            z += DZ[d];
        }
        for (int[] c : path) tileOf(c[0], c[1]).resolved[localIndex(c[0], c[1])] = true;
    }

    private boolean lower(int[] a, int[] b) {
        int byHeight = Double.compare(base(a[0], a[1]), base(b[0], b[1]));
        if (byHeight != 0) return byHeight < 0;
        return a[0] != b[0] ? a[0] < b[0] : a[1] < b[1];
    }

    /** Upstream area in cells (including the cell itself). */
    public synchronized double area(int gx, int gz) {
        Tile t0 = tileOf(gx, gz);
        int o0 = localIndex(gx, gz);
        if (t0.area[o0] > 0) return t0.area[o0];
        cutLoop(gx, gz);

        ArrayDeque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{gx, gz, 0});
        while (!stack.isEmpty()) {
            int[] top = stack.peek();
            Tile t = tileOf(top[0], top[1]);
            int o = localIndex(top[0], top[1]);
            if (top[2] == 0) {
                top[2] = 1;
                t.area[o] = -1;                       // in progress (guards against seam cycles)
                for (int d = 0; d < 8; d++) {
                    int nx = top[0] + DX[d], nz = top[1] + DZ[d];
                    if (!flowsInto(nx, nz, top[0], top[1])) continue;
                    Tile tn = tileOf(nx, nz);
                    if (tn.area[localIndex(nx, nz)] == 0) stack.push(new int[]{nx, nz, 0});
                }
            } else {
                stack.pop();
                double sum = 1, mainArea = 0;
                float bed = Float.MAX_VALUE, width = 0;
                byte main = -1;
                for (int d = 0; d < 8; d++) {
                    int nx = top[0] + DX[d], nz = top[1] + DZ[d];
                    if (!flowsInto(nx, nz, top[0], top[1])) continue;
                    Tile tn = tileOf(nx, nz);
                    int on = localIndex(nx, nz);
                    double a = tn.area[on];
                    if (a <= 0) continue;
                    sum += a;
                    if (a >= rs.valleyStartCells()) bed = Math.min(bed, tn.bed[on]);
                    width = Math.max(width, tn.width[on]);
                    if (a > mainArea) { mainArea = a; main = (byte) d; }
                }
                boolean spring = sum >= rs.startCells() && t.base[o] - sea >= rs.springHeight()
                        || sum >= rs.lowlandStartCells();
                if (width > 0) width = (float) Math.max(width, Math.min(rs.width(sum), width + rs.widthGrowth()));
                else if (spring) width = (float) rs.minWidth();
                t.width[o] = width;
                t.mainDonor[o] = main;
                t.area[o] = sum;
                double ground = t.base[o];
                if (width > 0 && !t.ocean[o]) ground = Math.min(ground, channelGround(top[0], top[1]));
                t.bed[o] = (float) Math.max(Math.min(bed, ground - 1), ground - rs.breach(ground - sea));
            }
        }
        return t0.area[o0];
    }

    /** River width, 0 where the channel is dry. */
    public synchronized double width(int gx, int gz) {
        area(gx, gz);
        return tileOf(gx, gz).width[localIndex(gx, gz)];
    }

    public boolean isRiver(int gx, int gz) { return !isOcean(gx, gz) && width(gx, gz) > 0; }

    /** Whether (nx, nz) is the main stem flowing into (gx, gz), not a tributary. */
    public synchronized boolean isMainStem(int nx, int nz, int gx, int gz) {
        area(gx, gz);
        int d = tileOf(gx, gz).mainDonor[localIndex(gx, gz)];
        return d >= 0 && gx + DX[d] == nx && gz + DZ[d] == nz;
    }

    /** River water-surface Y at the cell's node (defined for any land cell, meaningful for rivers). */
    public synchronized double water(int gx, int gz) {
        Tile t0 = tileOf(gx, gz);
        int o0 = localIndex(gx, gz);
        if (!Double.isNaN(t0.water[o0])) return t0.water[o0];
        cutLoop(gx, gz);

        List<int[]> chain = new ArrayList<>();
        int cx = gx, cz = gz;
        double downstream;
        while (true) {
            Tile t = tileOf(cx, cz);
            int o = localIndex(cx, cz);
            if (!Double.isNaN(t.water[o])) { downstream = t.water[o]; break; }
            if (t.ocean[o]) { t.water[o] = sea; downstream = sea; break; }
            int r = t.recv[o];
            if (r < 0 || chain.size() > 200_000) { t.water[o] = t.base[o]; downstream = t.base[o]; break; }
            chain.add(new int[]{cx, cz, r});
            cx += DX[r];
            cz += DZ[r];
        }
        for (int i = chain.size() - 1; i >= 0; i--) {
            int[] c = chain.get(i);
            Tile t = tileOf(c[0], c[1]);
            int o = localIndex(c[0], c[1]);
            double a = area(c[0], c[1]);
            double len = Math.hypot(nodeX(c[0], c[1]) - nodeX(c[0] + DX[c[2]], c[1] + DZ[c[2]]),
                                    nodeZ(c[0], c[1]) - nodeZ(c[0] + DX[c[2]], c[1] + DZ[c[2]]));
            double incision = t.width[o] > 0 ? rs.riverIncision(t.width[o]) : rs.valleyIncision();
            double w = downstream + rs.gradient(a) * len;                      // the target gradient
            w = Math.max(w, t.bed[o] - incision);                              // too steep -> rapids
            w = Math.max(downstream, Math.min(w, t.bed[o]));                   // sit in the land
            // (if downstream is above this cell's ground, the cell is under a lake)
            t.water[o] = w;
            downstream = w;
        }
        return t0.water[o0];
    }

    public int cellX(double x) { return (int) Math.floor(x / C); }
    public int cellZ(double z) { return (int) Math.floor(z / C); }
    public static int dx(int dir) { return DX[dir]; }
    public static int dz(int dir) { return DZ[dir]; }
}
