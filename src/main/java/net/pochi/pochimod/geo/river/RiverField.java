package net.pochi.pochimod.geo.river;

import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;

/**
 * Rivers, valleys and lakes of one rectangular area, prepared for fast per-column queries.
 *
 * Built once per area (in the mod: per region, cached), then column() is read-only and
 * thread-safe. Every drainage cell with enough catchment contributes a segment from its node to
 * its receiver's node; segments are binned so a column only tests the few that can reach it.
 *
 * Two kinds of segment:
 *
 *  RIVER (network width > 0) - has water. Cross-section, d = distance from the centre line:
 *
 *        wall (slope by steepness)          wall
 *             \                              /
 *              \____ floodplain (W+1) ______/
 *                   \__ channel (W-depth) _/        W = water surface at that point
 *
 *     - channel: parabolic bed, half-width = width/2, depth = width / widthDepthRatio.
 *       Gentle rivers meander inside their floodplain (wavelength ~14x width, as in nature).
 *     - floodplain: one block above the water; wide for big gentle rivers, none in gorges
 *     - walls: gentle (0.15) for lowland rivers, ~45 deg for steep mountain streams -> V valleys
 *
 *  VALLEY (catchment >= valleyStartKm2, no river) - dry. A V-shaped valley whose floor
 *     follows the same drainage graph and climbs steeply into the mountains, with sides at the
 *     hillslope angle. This is the erosion step: the ridged mountain surface is cut by a branching
 *     network of valleys, leaving spurs and ridges between them instead of parallel stripes.
 *
 * The carved ground is a smooth min(original ground, all valleys). Ground is only ever raised to hold
 * water in, so that no column of water stands open to the side:
 *   - LEVEE: beside a channel the ground is at least one block above the river.
 *   - SHORE: a lake covers the low ground within a warped margin around its routing cells. Beyond that
 *     margin the ground is raised to a shore above the lake level that falls away outward.
 *     Rivers are lifted along the same profile, so a lake's outlet leaves at lake level and
 *     descends the outer side of the shore as rapids.
 *   - SALT FLAT: a lake in a dry climate (SaltRule, judged where its water leaves) holds no water. Its
 *     low ground is filled flat at the lake's level (top block where the water's top block would be),
 *     and its shore meets the flat at that height
 *     instead of rising above it.
 */
public final class RiverField {
    private record Seg(boolean river, double px, double pz, double qx, double qz, double wp, double wq,
                       double width, double widthQ, double gradient, double halfFloodplain, double wallSlope,
                       double reach, double meanderAmp, double meanderLen, double cut, boolean mouth) {}

    /** One routing cell under a lake: centre, water level, and whether the lake dries to a salt flat. */
    private record LakeCell(double x, double z, double level, boolean salt) {}

    /** Whether a lake whose water leaves at (x, z) dries to a salt flat. */
    public interface SaltRule { boolean dry(double x, double z); }

    private static final double RIM_FADE = 0.45; // soft rims: a valley starts to fade into the ground at this share of its reach
    private static final int LAKE_CELLS = 5;       // how many cells away a lake still matters
    /** How fast a river coming into a salt flat may rise away from it, per block. */
    private static final double SALT_INFLOW = 0.05;
    private static final double SHORE = 1.5;       // shore height above the lake
    private static final double SHORE_SLOPE = 0.9; // outer slope of the shore

    private final RiverNetwork net;
    private final SaltRule saltRule;              // null: no salt flats
    private final RiverSettings rs;
    private final double sea;
    private final int C;
    private final int cx0, cz0, cw, ch;       // cell window covering the area
    private final List<Seg> segs = new ArrayList<>();
    private final int[][] bins;               // per cell: indices into segs
    private final LakeCell[][] lakes;         // per cell: lake cells close enough to matter
    private final long sPlain, sWall, sMeanderX, sMeanderZ, sShore;
    private int riverSegs;

    public RiverField(RiverNetwork net, double minX, double minZ, double maxX, double maxZ) {
        this(net, minX, minZ, maxX, maxZ, null);
    }

    public RiverField(RiverNetwork net, double minX, double minZ, double maxX, double maxZ, SaltRule salt) {
        this.net = net;
        this.saltRule = salt;
        this.rs = net.settings();
        this.sea = net.geo().settings().seaLevel();
        this.C = rs.cellSize();
        cx0 = net.cellX(minX) - 1;
        cz0 = net.cellZ(minZ) - 1;
        cw = net.cellX(maxX) + 2 - cx0;
        ch = net.cellZ(maxZ) + 2 - cz0;
        long seed = net.geo().settings().seed();
        sPlain = Noise.hash(seed, 52, 1);
        sWall = Noise.hash(seed, 53, 1);
        sMeanderX = Noise.hash(seed, 54, 1);
        sMeanderZ = Noise.hash(seed, 55, 1);
        sShore = Noise.hash(seed, 56, 1);

        lakes = lakeCells();

        int reachCells = (int) Math.ceil(rs.valleyReach() / C) + 2;
        @SuppressWarnings("unchecked")
        List<Integer>[] tmp = new List[cw * ch];
        double valleyReachDry = rs.valleyIncision() / rs.hillslope() * 1.6 + 16;
        for (int gz = cz0 - reachCells; gz < cz0 + ch + reachCells; gz++) {
            for (int gx = cx0 - reachCells; gx < cx0 + cw + reachCells; gx++) {
                if (net.isOcean(gx, gz)) continue;
                double a = net.area(gx, gz);
                if (a < rs.valleyStartCells()) continue;
                int r = net.receiverDir(gx, gz);
                if (r < 0) continue;
                int rx = gx + RiverNetwork.dx(r), rz = gz + RiverNetwork.dz(r);
                double width = net.width(gx, gz);
                boolean river = width > 0;
                double g = rs.gradient(a);
                double wp = net.water(gx, gz);
                double wq = net.isOcean(rx, rz) ? sea : net.water(rx, rz);
                double[] p = net.channelPoint(gx, gz), q = net.channelPoint(rx, rz);
                Seg s;
                if (river) {
                    // the main stem widens evenly along the segment; a tributary keeps its own width
                    double widthQ = net.isMainStem(gx, gz, rx, rz) ? net.width(rx, rz) : width;
                    double gN = rs.steepness(g);
                    double cut = Math.max(0, net.base(gx, gz) - wp);               // depth of the cut here
                    double fp = (2 + 0.5 * width + 110 * (1 - gN) * (1 - gN) * Math.min(1, width / 20))
                            * Math.max(0.1, 1 - cut / 80.0);                          // gorge -> no floodplain
                    double wallRoom = rs.valleyReach() * 0.7 - 0.5 * width - fp;
                    double wall = Math.min(1.3, Math.max(0.15 + 0.85 * gN, cut / Math.max(20, wallRoom)));
                    // amplitude is kept small relative to the wavelength (14 x width): a larger displacement
                    // folds the warped space and flattens the channel cross-section (found in step 4 tests)
                    double amp = Math.min(0.8 * fp, rs.meander() * 1.4 * width * (1 - gN) * (1 - gN));
                    s = new Seg(true, p[0], p[1], q[0], q[1],
                            wp, wq, width, widthQ, g, fp, wall, rs.valleyReach(), amp, Math.max(60, 14 * width), cut, net.isOcean(rx, rz));
                    riverSegs++;
                } else {
                    double cut = Math.max(0, net.base(gx, gz) - wp);
                    s = new Seg(false, p[0], p[1], q[0], q[1],
                            wp, wq, 0, 0, g, 0, rs.hillslope(), Math.min(rs.valleyReach(), valleyReachDry), 0, 1, cut, false);
                }
                int idx = segs.size();
                segs.add(s);
                double reach = s.reach;
                int bx0 = net.cellX(Math.min(s.px, s.qx) - reach) - cx0, bx1 = net.cellX(Math.max(s.px, s.qx) + reach) - cx0;
                int bz0 = net.cellZ(Math.min(s.pz, s.qz) - reach) - cz0, bz1 = net.cellZ(Math.max(s.pz, s.qz) + reach) - cz0;
                for (int bz = Math.max(0, bz0); bz <= Math.min(ch - 1, bz1); bz++)
                    for (int bx = Math.max(0, bx0); bx <= Math.min(cw - 1, bx1); bx++) {
                        int b = bz * cw + bx;
                        if (tmp[b] == null) tmp[b] = new ArrayList<>(8);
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

    private LakeCell[][] lakeCells() {
        int L = LAKE_CELLS, w = cw + 2 * L, h = ch + 2 * L;
        LakeCell[] all = new LakeCell[w * h];
        java.util.Map<Long, Boolean> dryOutlets = new java.util.HashMap<>();
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            int gx = cx0 - L + i, gz = cz0 - L + j;
            double level = net.isOcean(gx, gz) ? Double.NaN : net.lakeLevel(gx, gz);
            if (Double.isNaN(level)) continue;
            boolean salt = false;
            if (saltRule != null) {
                int[] o = net.lakeOutlet(gx, gz);
                salt = dryOutlets.computeIfAbsent(((long) o[0] << 32) ^ (o[1] & 0xffffffffL),
                        k -> saltRule.dry((o[0] + 0.5) * C, (o[1] + 0.5) * C));
            }
            all[j * w + i] = new LakeCell((gx + 0.5) * C, (gz + 0.5) * C, level, salt);
        }
        LakeCell[][] near = new LakeCell[cw * ch][];
        List<LakeCell> list = new ArrayList<>();
        for (int j = 0; j < ch; j++) for (int i = 0; i < cw; i++) {
            list.clear();
            for (int dz = 0; dz <= 2 * L; dz++)
                for (int dx = 0; dx <= 2 * L; dx++) {
                    LakeCell k = all[(j + dz) * w + i + dx];
                    if (k != null) list.add(k);
                }
            near[j * cw + i] = list.toArray(new LakeCell[0]);
        }
        return near;
    }

    public int segmentCount() { return segs.size(); }
    public int riverSegmentCount() { return riverSegs; }

    /** Carve one column. baseY is the step-1 ground height at (x, z). */
    public TerrainColumn column(double x, double z, double baseY) {
        int bx = net.cellX(x) - cx0, bz = net.cellZ(z) - cz0;
        int b = bz * cw + bx;

        // natural irregularity: wiggle the centre lines (no straight grid edges),
        // and vary floodplain width and wall steepness along the valley
        double qx = x + net.warpX(x, z);
        double qz = z + net.warpZ(x, z);
        double plainVar = 0.3 + 1.4 * (0.5 + 0.5 * Noise.fbm(sPlain, x / 300.0, z / 300.0, 3));
        double wallVar = 0.65 + 0.7 * (0.5 + 0.5 * Noise.fbm(sWall, x / 140.0, z / 140.0, 3));

        // lake here (NaN = none), and the shores of lakes nearby
        double bank = TerrainColumn.MAX_BANK;
        double lake = Double.NaN, shore = Double.NEGATIVE_INFINITY;
        double saltCap = Double.POSITIVE_INFINITY;     // a river coming into a salt flat comes down to it
        boolean salt = false;
        if (lakes[b].length > 0) {
            double margin = 14 + 12 * Noise.fbm(sShore, x / 60.0, z / 60.0, 2);
            double lx = qx + 30 * Noise.fbm(sShore + 1, x / 110.0, z / 110.0, 2);
            double lz = qz + 30 * Noise.fbm(sShore + 2, x / 110.0, z / 110.0, 2);
            for (LakeCell k : lakes[b]) {
                double dk = cellDistance(k, lx, lz);
                bank = Math.min(bank, Math.max(0, dk - margin));
                if (dk < margin && !(lake >= k.level)) { lake = k.level; salt = k.salt; }
            }
            for (LakeCell k : lakes[b]) {
                if (lake >= k.level) continue;
                double d = cellDistance(k, lx, lz);
                // a salt flat holds no water: its shore only meets the flat, a lake's stands above its water
                shore = Math.max(shore, k.salt ? Math.floor(k.level) + 0.5 - SHORE - SHORE_SLOPE * Math.max(0, d - margin)
                        : k.level - SHORE_SLOPE * Math.max(0, d - margin - 8));
                if (k.salt) saltCap = Math.min(saltCap, Math.floor(k.level) + 0.5 + SALT_INFLOW * Math.max(0, d - margin));
            }
            if (lake > shore) shore = lake;       // the profile that holds water in and lifts rivers
            if (salt) saltCap = Math.min(saltCap, Math.floor(lake) + 0.5);
        }

        double valley = Double.POSITIVE_INFINITY, valleyFloor = Double.POSITIVE_INFINITY;
        // soft valley rims (L-01): each valley is blended into the ground and faded out to it on its own, and the
        // lowest is taken. The lowest of continuous surfaces is continuous: no cliff where a valley's reach ends,
        // no step where the lowest valley changes
        boolean softRims = net.softValleyRims();
        double soft = Double.POSITIVE_INFINITY;
        double chanWater = Double.NaN, chanBed = Double.POSITIVE_INFINITY, chanWidth = 0, chanGrad = 0;
        double levee = Double.NEGATIVE_INFINITY;       // ground needed to hold the rivers nearby

        for (int si : bins[b]) {
            Seg s = segs.get(si);
            double ex = s.qx - s.px, ez = s.qz - s.pz;
            double len2 = ex * ex + ez * ez;
            double t = len2 > 0 ? ((qx - s.px) * ex + (qz - s.pz) * ez) / len2 : 0;
            t = Math.max(0, Math.min(1, t));
            double d = Math.hypot(qx - (s.px + t * ex), qz - (s.pz + t * ez));
            if (d > s.reach) continue;
            double w = Math.max(s.wp + t * (s.wq - s.wp), shore);
            if (s.mouth) w = Math.min(w, Math.max(sea, baseY));   // come down with the coast
            double v;

            if (!s.river) {
                // dry valley: V-shape with a rounded floor. Where the valley is shallow (plains) the
                // floor is wide, so it reads as a gentle swale instead of a ditch.
                double r0 = 6 + 50 * Math.max(0, 1 - s.cut / 12.0);
                v = w + s.wallSlope * wallVar * (Math.sqrt(d * d + r0 * r0) - r0);
            } else {
                double width = s.width + t * (s.widthQ - s.width), half = width * 0.5;
                // the channel meanders inside the floodplain; walls follow the unmeandered valley
                double dc = d;
                if (s.meanderAmp > 0.5) {
                    double mx = qx + s.meanderAmp * 1.6 * Noise.fbm(sMeanderX, x / s.meanderLen, z / s.meanderLen, 1);
                    double mz = qz + s.meanderAmp * 1.6 * Noise.fbm(sMeanderZ, x / s.meanderLen, z / s.meanderLen, 1);
                    double tm = len2 > 0 ? Math.max(0, Math.min(1, ((mx - s.px) * ex + (mz - s.pz) * ez) / len2)) : 0;
                    dc = Math.hypot(mx - (s.px + tm * ex), mz - (s.pz + tm * ez));
                }
                bank = Math.min(bank, Math.max(0, dc - half));
                double fp = s.halfFloodplain * plainVar;
                if (d < half + fp || dc < half) {
                    v = w + 1;
                } else {
                    double e = d - half - fp;
                    // walls steepen gently away from the floor (concave foot, like a real valley side)
                    v = w + 1 + e * s.wallSlope * wallVar * (0.55 + 0.45 * Math.min(1, e / 40.0));
                }
                if (dc < half) {
                    double bed = w - rs.depth(width) * (1 - (dc / half) * (dc / half));
                    v = bed;
                    chanBed = Math.min(chanBed, bed);
                    if (width >= chanWidth) {
                        chanWidth = width;
                        chanWater = w;
                        chanGrad = len2 > 0 ? (s.wp - s.wq) / Math.sqrt(len2) : 0;
                    }
                } else if (!(lake >= w - 1)) {
                    double fall = len2 > 0 ? (s.wp - s.wq) / Math.sqrt(len2) : 0;      // narrow beside a waterfall
                    levee = Math.max(levee, w + 1 - Math.max(0.6, 1.5 * fall) * Math.max(0, dc - half - 4));
                }
            }
            if (softRims) {
                double floor = s.river ? w + 1 : w;
                double g = smin(baseY, v, Math.max(0, Math.min(16, 0.6 * (v - floor))));
                soft = Math.min(soft, g + (baseY - g) * smooth(s.reach * RIM_FADE, s.reach, d));
            }
            v += 600 * smooth(s.reach * 0.78, s.reach, d);   // fade out at the edge of the search area
            if (v < valley) { valley = v; valleyFloor = s.river ? w + 1 : w; }
        }

        // blend the valley rim into the surrounding ground instead of a sharp edge;
        // the blend radius grows with height above the floor, so floors stay flat
        double k = valley < Double.POSITIVE_INFINITY ? Math.max(0, Math.min(16, 0.6 * (valley - valleyFloor))) : 0;
        double terrain = softRims ? Math.min(baseY, soft) : smin(baseY, valley, k);
        if (Double.isNaN(lake)) {
            if (shore > Double.NEGATIVE_INFINITY) terrain = Math.max(terrain, shore + SHORE);
        } else if (shore > lake + 0.1) {
            terrain = Math.max(terrain, shore + SHORE);       // shore of a higher lake
        }
        if (baseY > sea) terrain = Math.max(terrain, levee);      // no banks out in the sea

        if (!Double.isNaN(chanWater)) {
            if (baseY <= sea) chanWater = Math.max(sea, shore);   // a river does not stand above the sea
            terrain = Math.min(terrain, chanBed);
            boolean river = !(lake >= chanWater - 0.5);           // the river, not the lake it runs into
            // beside a salt flat the water stands no higher than the flat, so that none runs out onto it
            if (chanWater > saltCap) chanWater = saltCap;
            if (river)
                return new TerrainColumn(baseY, terrain, Math.max(chanWater, terrain),
                        TerrainColumn.Kind.RIVER, chanWidth, chanGrad, 0);
        }
        if (terrain < lake && salt) return new TerrainColumn(baseY, Math.floor(lake) + 0.5, Double.NaN, TerrainColumn.Kind.LAND, 0, 0, 0, true);
        if (terrain < lake) return new TerrainColumn(baseY, terrain, lake, TerrainColumn.Kind.LAKE, 0, 0, 0);
        if (terrain <= sea) return new TerrainColumn(baseY, terrain, sea, TerrainColumn.Kind.OCEAN, 0, 0, 0);
        return new TerrainColumn(baseY, terrain, Double.NaN, TerrainColumn.Kind.LAND, 0, 0, bank);
    }

    /** Distance from a point to a lake cell's square. */
    private double cellDistance(LakeCell k, double x, double z) {
        double dx = Math.max(0, Math.abs(x - k.x) - C * 0.5), dz = Math.max(0, Math.abs(z - k.z) - C * 0.5);
        return Math.sqrt(dx * dx + dz * dz);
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
