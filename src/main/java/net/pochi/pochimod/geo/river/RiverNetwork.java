package net.pochi.pochimod.geo.river;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * Global river network on a coarse routing grid ("cells", cellSize blocks apart).
 *
 * Why tiles with a margin: flow directions need depressions filled (a pit has no downhill
 * neighbour), and filling is not local. Each tile (tileCells^2 cells) fills a larger window
 * (tile + marginCells on every side) and keeps only its core. Depressions smaller than the margin
 * resolve exactly, so neighbouring tiles agree and rivers continue across tile edges.
 *
 * Catchment area and water level are then computed on demand across tiles and memoized:
 *   area(c)  = 1 + sum of area(donors)              (walks upstream)
 *   water(c) = water(receiver) + gradient * length  (walks downstream to the sea)
 * Both depend only on the global flow graph, never on which tile or chunk asked first,
 * which is the property Minecraft chunk generation needs.
 *
 * Thread safety: tiles are shared safely; area() and water() are synchronized because they
 * memoize into shared arrays. In the mod, build a RiverField per region once and read that.
 *
 * Water level rules (water = river surface Y), applied from the sea upstream:
 *   - always >= the receiver's level                 -> rivers never flow uphill
 *   - target: receiver + gradient(area) * length     -> concave long profile
 *   - >= ground - incision(area)                     -> where the ground rises faster than the river
 *                                                       can cut, the surface steps up (rapids, falls)
 *   - <= ground - 1, unless the receiver is higher   -> rivers sit in the land, not on it
 * A lake is simply where the water ends up above the ground: a basin whose rim is higher than
 * the outflow river can cut. Shallow basins are drained by the river, deep ones keep a lake.
 */
public final class RiverNetwork {
    static final int[] DX = {1, 1, 0, -1, -1, -1, 0, 1};
    static final int[] DZ = {0, 1, 1, 1, 0, -1, -1, -1};
    static final double[] DL = {1, Math.sqrt(2), 1, Math.sqrt(2), 1, Math.sqrt(2), 1, Math.sqrt(2)};

    private final GeoMap geo;
    private final RiverSettings rs;
    private final int C, T, M, N;
    private final double sea;
    private final long jitterSeed;
    private final ConcurrentHashMap<Long, Tile> tiles = new ConcurrentHashMap<>();

    public RiverNetwork(GeoMap geo, RiverSettings rs) {
        this.geo = geo;
        this.rs = rs;
        this.C = rs.cellSize();
        this.T = rs.tileCells();
        this.M = rs.marginCells();
        this.N = T + 2 * M;
        this.sea = geo.settings().seaLevel();
        this.jitterSeed = Noise.hash(geo.settings().seed(), 40, 1);
    }

    public RiverSettings settings() { return rs; }
    public GeoMap geo() { return geo; }
    public int tilesLoaded() { return tiles.size(); }

    // ------------------------------------------------------------------ tiles

    private static final class Tile {
        final float[] base, filled;
        final byte[] recv;           // direction 0..7, -1 = outlet (ocean) or sink
        final boolean[] ocean;
        final double[] area;         // 0 = unknown, -1 = in progress
        final double[] water;        // NaN = unknown

        Tile(int n) {
            base = new float[n];
            filled = new float[n];
            recv = new byte[n];
            ocean = new boolean[n];
            area = new double[n];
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

    private Tile computeTile(int tx, int tz) {
        int gx0 = tx * T - M, gz0 = tz * T - M;
        float[] base = new float[N * N];
        IntStream.range(0, N).parallel().forEach(j -> {
            for (int i = 0; i < N; i++) {
                base[j * N + i] = (float) geo.sample((gx0 + i + 0.5) * C, (gz0 + j + 0.5) * C).y();
            }
        });

        // priority-flood from the sea and the window border
        float[] filled = new float[N * N];
        boolean[] done = new boolean[N * N];
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Float.compare(Float.intBitsToFloat((int) a[0]), Float.intBitsToFloat((int) b[0])));
        for (int k = 0; k < N * N; k++) {
            int i = k % N, j = k / N;
            if (i == 0 || j == 0 || i == N - 1 || j == N - 1 || base[k] <= sea) {
                filled[k] = base[k];
                done[k] = true;
                pq.add(new long[]{Float.floatToIntBits(filled[k]), k});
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
                filled[k] = Math.max(base[k], filled[c] + 0.001f);
                pq.add(new long[]{Float.floatToIntBits(filled[k]), k});
            }
        }

        // keep the core; steepest descent on the filled surface
        Tile t = new Tile(T * T);
        for (int j = 0; j < T; j++) {
            for (int i = 0; i < T; i++) {
                int k = (j + M) * N + (i + M);
                int o = j * T + i;
                t.base[o] = base[k];
                t.filled[o] = filled[k];
                t.ocean[o] = base[k] <= sea;
                byte best = -1;
                if (!t.ocean[o]) {
                    double bestSlope = 0;
                    for (int d = 0; d < 8; d++) {
                        int kk = (j + M + DZ[d]) * N + (i + M + DX[d]);
                        double s = (filled[k] - filled[kk]) / DL[d];
                        if (s > bestSlope) { bestSlope = s; best = (byte) d; }
                    }
                }
                t.recv[o] = best;
            }
        }
        return t;
    }

    // ------------------------------------------------------------------ cell queries

    public boolean isOcean(int gx, int gz) { return tileOf(gx, gz).ocean[localIndex(gx, gz)]; }
    public double base(int gx, int gz) { return tileOf(gx, gz).base[localIndex(gx, gz)]; }
    public double filled(int gx, int gz) { return tileOf(gx, gz).filled[localIndex(gx, gz)]; }
    public int receiverDir(int gx, int gz) { return tileOf(gx, gz).recv[localIndex(gx, gz)]; }

    /** Lake surface Y if the water level here stands above the ground, else NaN. */
    public double lakeLevel(int gx, int gz) {
        if (isOcean(gx, gz)) return Double.NaN;
        double w = water(gx, gz);
        return w - base(gx, gz) > 0.3 ? w : Double.NaN;
    }

    /** Jittered node position of a cell, so rivers do not follow the grid. */
    public double nodeX(int gx, int gz) { return (gx + 0.5 + 0.6 * (Noise.hash01(jitterSeed, gx, gz) - 0.5)) * C; }
    public double nodeZ(int gx, int gz) { return (gz + 0.5 + 0.6 * (Noise.hash01(jitterSeed + 1, gx, gz) - 0.5)) * C; }

    private boolean flowsInto(int nx, int nz, int gx, int gz) {
        int r = receiverDir(nx, nz);
        return r >= 0 && nx + DX[r] == gx && nz + DZ[r] == gz;
    }

    /** Upstream area in cells (including the cell itself). */
    public synchronized double area(int gx, int gz) {
        Tile t0 = tileOf(gx, gz);
        int o0 = localIndex(gx, gz);
        if (t0.area[o0] > 0) return t0.area[o0];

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
                double sum = 1;
                for (int d = 0; d < 8; d++) {
                    int nx = top[0] + DX[d], nz = top[1] + DZ[d];
                    if (!flowsInto(nx, nz, top[0], top[1])) continue;
                    double a = tileOf(nx, nz).area[localIndex(nx, nz)];
                    if (a > 0) sum += a;
                }
                t.area[o] = sum;
            }
        }
        return t0.area[o0];
    }

    public boolean isRiver(int gx, int gz) {
        return !isOcean(gx, gz) && area(gx, gz) >= rs.startCells();
    }

    /** River water-surface Y at the cell's node (defined for any land cell, meaningful for rivers). */
    public synchronized double water(int gx, int gz) {
        Tile t0 = tileOf(gx, gz);
        int o0 = localIndex(gx, gz);
        if (!Double.isNaN(t0.water[o0])) return t0.water[o0];

        List<int[]> chain = new ArrayList<>();
        int cx = gx, cz = gz;
        double downstream;
        while (true) {
            Tile t = tileOf(cx, cz);
            int o = localIndex(cx, cz);
            if (!Double.isNaN(t.water[o])) { downstream = t.water[o]; break; }
            if (t.ocean[o]) { t.water[o] = sea; downstream = sea; break; }
            int r = t.recv[o];
            if (r < 0 || chain.size() > 200_000) { t.water[o] = t.filled[o]; downstream = t.filled[o]; break; }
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
            double w = downstream + rs.gradient(a) * len;                      // the target gradient
            w = Math.max(w, t.base[o] - rs.incision(a));                       // too steep -> rapids
            w = Math.min(w, Math.max(downstream, t.base[o] - 1.0));            // sit in the land
            // (if downstream is above this cell's ground, w = downstream: the cell is under a lake)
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
