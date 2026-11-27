package pochimod.geo.river;

import pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;

/**
 * Rivers and lakes of one rectangular area, prepared for fast per-column queries.
 *
 * Built once per area (in the mod: per region, cached), then column() is read-only and
 * thread-safe. Each river cell contributes a segment from its node to its receiver's node;
 * segments are binned so a column only tests the few that can reach it.
 *
 * Valley cross-section around a segment (d = distance from the centre line):
 *
 *        wall (slope by steepness)          wall
 *             \                              /
 *              \____ floodplain (W+1) ______/
 *                   \__ channel (W-depth) _/        W = water surface at that point
 *
 *   - channel: parabolic bed, half-width = width/2, depth = width / widthDepthRatio
 *   - floodplain: one block above the water; wide for big gentle rivers, almost none upstream
 *   - walls: gentle (0.15) for lowland rivers, ~45 deg for steep mountain streams -> V valleys
 * The carved ground is min(original ground, valley), so valleys only ever cut down.
 */
public final class RiverField {
    private record Seg(double px, double pz, double qx, double qz, double wp, double wq,
                       double width, double gradient, double depth, double halfFloodplain, double wallSlope) {}

    private final RiverNetwork net;
    private final RiverSettings rs;
    private final double sea;
    private final int C;
    private final int cx0, cz0, cw, ch;       // cell window covering the area
    private final List<Seg> segs = new ArrayList<>();
    private final int[][] bins;               // per cell: indices into segs
    private final double[] lake;              // per cell: lake level or NaN
    private final double[] cellWater;         // per cell: water level of the routing node
    private final double[] cellBase;          // per cell: routing ground height
    private final long sWarpX, sWarpZ, sPlain, sWall;

    public RiverField(RiverNetwork net, double minX, double minZ, double maxX, double maxZ) {
        this.net = net;
        this.rs = net.settings();
        this.sea = net.geo().settings().seaLevel();
        this.C = rs.cellSize();
        cx0 = net.cellX(minX) - 1;
        cz0 = net.cellZ(minZ) - 1;
        cw = net.cellX(maxX) + 2 - cx0;
        ch = net.cellZ(maxZ) + 2 - cz0;

        lake = new double[cw * ch];
        cellWater = new double[cw * ch];
        cellBase = new double[cw * ch];
        long seed = net.geo().settings().seed();
        sWarpX = Noise.hash(seed, 50, 1);
        sWarpZ = Noise.hash(seed, 51, 1);
        sPlain = Noise.hash(seed, 52, 1);
        sWall = Noise.hash(seed, 53, 1);
        for (int j = 0; j < ch; j++) for (int i = 0; i < cw; i++) {
            boolean ocean = net.isOcean(cx0 + i, cz0 + j);
            lake[j * cw + i] = ocean ? Double.NaN : net.lakeLevel(cx0 + i, cz0 + j);
            cellWater[j * cw + i] = ocean ? sea : net.water(cx0 + i, cz0 + j);
            cellBase[j * cw + i] = net.base(cx0 + i, cz0 + j);
        }

        // collect river segments that can reach the window
        int reachCells = (int) Math.ceil(rs.valleyReach() / C) + 2;
        @SuppressWarnings("unchecked")
        List<Integer>[] tmp = new List[cw * ch];
        for (int gz = cz0 - reachCells; gz < cz0 + ch + reachCells; gz++) {
            for (int gx = cx0 - reachCells; gx < cx0 + cw + reachCells; gx++) {
                if (!net.isRiver(gx, gz)) continue;
                int r = net.receiverDir(gx, gz);
                if (r < 0) continue;
                int rx = gx + RiverNetwork.dx(r), rz = gz + RiverNetwork.dz(r);
                double a = net.area(gx, gz);
                double width = rs.width(a);
                double g = rs.gradient(a);
                double gN = rs.steepness(g);
                double wp = net.water(gx, gz);
                double wq = net.isOcean(rx, rz) ? sea : net.water(rx, rz);
                // how deep is the river cut into the original ground here?
                double cut = Math.max(0, net.base(gx, gz) - wp);
                double fp = (2 + 0.5 * width + 110 * (1 - gN) * (1 - gN) * Math.min(1, width / 20))
                        * Math.max(0.1, 1 - cut / 80.0);                        // deep gorge -> no floodplain
                double wallRoom = rs.valleyReach() * 0.7 - 0.5 * width - fp;
                double wall = Math.min(1.3, Math.max(0.15 + 0.85 * gN, cut / Math.max(20, wallRoom)));
                Seg s = new Seg(net.nodeX(gx, gz), net.nodeZ(gx, gz), net.nodeX(rx, rz), net.nodeZ(rx, rz),
                        wp, wq, width, g, rs.depth(width), fp, wall);
                int idx = segs.size();
                segs.add(s);
                double reach = rs.valleyReach();
                int bx0 = net.cellX(Math.min(s.px, s.qx) - reach) - cx0, bx1 = net.cellX(Math.max(s.px, s.qx) + reach) - cx0;
                int bz0 = net.cellZ(Math.min(s.pz, s.qz) - reach) - cz0, bz1 = net.cellZ(Math.max(s.pz, s.qz) + reach) - cz0;
                for (int bz = Math.max(0, bz0); bz <= Math.min(ch - 1, bz1); bz++)
                    for (int bx = Math.max(0, bx0); bx <= Math.min(cw - 1, bx1); bx++) {
                        int b = bz * cw + bx;
                        if (tmp[b] == null) tmp[b] = new ArrayList<>(4);
                        tmp[b].add(idx);
                    }
            }
        }
        bins = new int[cw * ch][];
        for (int b = 0; b < bins.length; b++) {
            if (tmp[b] == null) { bins[b] = new int[0]; continue; }
            bins[b] = tmp[b].stream().mapToInt(Integer::intValue).toArray();
        }
    }

    public int segmentCount() { return segs.size(); }

    /** Carve one column. baseY is the step-1 ground height at (x, z). */
    public TerrainColumn column(double x, double z, double baseY) {
        int bx = net.cellX(x) - cx0, bz = net.cellZ(z) - cz0;
        int b = bz * cw + bx;
        double reach = rs.valleyReach();

        // natural irregularity: wiggle the centre line (meander-like bends, no straight grid edges),
        // and vary floodplain width and wall steepness along the river
        double qx = x + 24 * Noise.fbm(sWarpX, x / 190.0, z / 190.0, 3);
        double qz = z + 24 * Noise.fbm(sWarpZ, x / 190.0, z / 190.0, 3);
        double plainVar = 0.3 + 1.4 * (0.5 + 0.5 * Noise.fbm(sPlain, x / 300.0, z / 300.0, 3));
        double wallVar = 0.65 + 0.7 * (0.5 + 0.5 * Noise.fbm(sWall, x / 140.0, z / 140.0, 3));

        double valley = Double.POSITIVE_INFINITY, valleyFloor = Double.POSITIVE_INFINITY;
        double chanWater = Double.NaN, chanBed = Double.POSITIVE_INFINITY, chanWidth = 0, chanGrad = 0;
        double bankWater = Double.POSITIVE_INFINITY;   // water level of channels whose bank is here

        for (int si : bins[b]) {
            Seg s = segs.get(si);
            double ex = s.qx - s.px, ez = s.qz - s.pz;
            double len2 = ex * ex + ez * ez;
            double t = len2 > 0 ? ((qx - s.px) * ex + (qz - s.pz) * ez) / len2 : 0;
            t = Math.max(0, Math.min(1, t));
            double d = Math.hypot(qx - (s.px + t * ex), qz - (s.pz + t * ez));
            if (d > reach) continue;
            double w = s.wp + t * (s.wq - s.wp);
            double half = s.width * 0.5;
            double v;
            if (d < half) {
                double bed = w - s.depth * (1 - (d / half) * (d / half));
                v = bed;
                if (s.width > chanWidth || bed < chanBed) {
                    chanBed = Math.min(chanBed, bed);
                    if (s.width >= chanWidth) {
                        chanWidth = s.width;
                        chanWater = w;
                        chanGrad = len2 > 0 ? (s.wp - s.wq) / Math.sqrt(len2) : 0;
                    }
                }
            } else {
                double fp = s.halfFloodplain * plainVar;
                if (d < half + 3) bankWater = Math.min(bankWater, w);
                if (d < half + fp) {
                    v = w + 1;
                } else {
                    double e = d - half - fp;
                    // walls steepen gently away from the floor (concave foot, like a real valley side)
                    v = w + 1 + e * s.wallSlope * wallVar * (0.55 + 0.45 * Math.min(1, e / 40.0));
                }
            }
            v += 600 * smooth(reach * 0.78, reach, d);   // fade out at the edge of the search area
            if (v < valley) { valley = v; valleyFloor = w + 1; }
        }

        // blend the valley rim into the surrounding ground instead of a sharp edge;
        // the blend radius grows with height above the floor, so the floodplain stays flat
        double k = valley < Double.POSITIVE_INFINITY ? Math.max(0, Math.min(16, 0.6 * (valley - valleyFloor))) : 0;
        double terrain = smin(baseY, valley, k);
        if (!Double.isNaN(chanWater)) {
            terrain = Math.min(terrain, chanBed);
            return new TerrainColumn(baseY, terrain, Math.max(chanWater, terrain),
                    TerrainColumn.Kind.RIVER, chanWidth, chanGrad, false);
        }

        // lakes: the depression's spill level, from this cell or a lake next to it at the same level
        // lakes: the shoreline follows the fine terrain, not the 32-block routing cells.
        // A nearby lake's level applies if this cell belongs to the same water body (its own water
        // level reaches the lake) or is shore ground above it - but never an outlet below it.
        double L = lake[b];
        if (Double.isNaN(L)) {
            for (int dz = -3; dz <= 3; dz++)
                for (int dx = -3; dx <= 3; dx++) {
                    int nbx = bx + dx, nbz = bz + dz;
                    if (nbx < 0 || nbz < 0 || nbx >= cw || nbz >= ch) continue;
                    double ln = lake[nbz * cw + nbx];
                    if (Double.isNaN(ln) || (!Double.isNaN(L) && ln <= L)) continue;
                    if (cellWater[b] >= ln - 0.5 || cellBase[b] >= ln - 3) L = ln;
                }
        }
        if (!Double.isNaN(L) && terrain < L) {
            return new TerrainColumn(baseY, terrain, L, TerrainColumn.Kind.LAKE, 0, 0, false);
        }
        if (terrain <= sea) {
            return new TerrainColumn(baseY, terrain, sea, TerrainColumn.Kind.OCEAN, 0, 0, false);
        }
        boolean leak = bankWater < Double.POSITIVE_INFINITY && terrain < bankWater - 0.5;
        return new TerrainColumn(baseY, terrain, Double.NaN, TerrainColumn.Kind.LAND, 0, 0, leak);
    }

    /** Polynomial smooth minimum; k = blend width (0 = hard min). Never above min(a, b). */
    private static double smin(double a, double b, double k) {
        if (k <= 0) return Math.min(a, b);
        double h = Math.max(k - Math.abs(a - b), 0) / k;
        return Math.min(a, b) - h * h * k * 0.25;
    }

    private static double smooth(double e0, double e1, double x) {
        double t = Math.max(0, Math.min(1, (x - e0) / (e1 - e0)));
        return t * t * (3 - 2 * t);
    }
}
