package net.pochi.pochimod.geo;

/**
 * Prototype terrain model: column (x, z) -> surface height.
 *
 * Pipeline per column:
 *   1. Domain-warp the coordinates so plate edges are organic, not straight Voronoi lines.
 *   2. Find the tectonic plate (jittered Voronoi cell) and its neighbours.
 *   3. Crust: continental plates are land, oceanic plates are sea; blend across a shelf.
 *   4. Boundaries: plate velocities give convergence. Convergent -> mountain belts
 *      (continent-continent: wide & tall, ocean-continent: coastal range on the land side,
 *      ocean-ocean: island arcs). Divergent -> rift valleys on land, raised ridges at sea.
 *   5. Mountain shape: ridged noise sampled in the boundary's own frame, stretched along it,
 *      so ranges run parallel to the plate edge like real fold belts.
 *   6. Map normalized elevation to Minecraft Y.
 *
 * It is a pure function of (settings, x, z): no caches, no state, thread-safe.
 * Step 2 (rivers) will add a region cache on top of this.
 */
public final class GeoMap implements HeightSource {
    private final GeoSettings s;
    private final long sWarpX, sWarpZ, sCoast, sHills, sSite, sCont, sVel, sRidge, sBeltVar, sCluster;

    public GeoMap(GeoSettings settings) {
        this.s = settings;
        long seed = settings.seed();
        sWarpX = Noise.hash(seed, 1, 0);
        sWarpZ = Noise.hash(seed, 2, 0);
        sCoast = Noise.hash(seed, 3, 0);
        sHills = Noise.hash(seed, 4, 0);
        sSite = Noise.hash(seed, 5, 0);
        sCont = Noise.hash(seed, 6, 0);
        sVel = Noise.hash(seed, 7, 0);
        sRidge = Noise.hash(seed, 8, 0);
        sBeltVar = Noise.hash(seed, 9, 0);
        sCluster = Noise.hash(seed, 10, 0);
    }

    @Override
    public GeoSettings settings() { return s; }

    // ------------------------------------------------------------------ plates

    private record Site(long cx, long cz, double x, double z, long id, boolean continental, double vx, double vz) {}

    private Site site(long cx, long cz) {
        double ps = s.plateSize();
        double x = (cx + 0.1 + 0.8 * Noise.hash01(sSite, cx, cz)) * ps;
        double z = (cz + 0.1 + 0.8 * Noise.hash01(sSite + 1, cx, cz)) * ps;
        long id = Noise.hash(sSite + 2, cx, cz);
        // Continental plates cluster into supercontinent-like groups via a very low-frequency field.
        double cluster = 0.5 + Noise.fbm(sCluster, x / (ps * 4.5), z / (ps * 4.5), 3);
        double pick = 0.55 * Noise.hash01(sCont, cx, cz) + 0.45 * (1.0 - cluster);
        boolean continental = pick < s.continentalFraction() + 0.04;
        double ang = Noise.hash01(sVel, cx, cz) * Math.PI * 2;
        double speed = 0.35 + 0.65 * Noise.hash01(sVel + 1, cx, cz);
        return new Site(cx, cz, x, z, id, continental, Math.cos(ang) * speed, Math.sin(ang) * speed);
    }

    // ------------------------------------------------------------------ sampling

    @Override
    public GeoSample sample(double x, double z) {
        // 1. domain warp
        double ws = s.warpStrength();
        double wx = x + ws * Noise.fbm(sWarpX, x / 2600.0, z / 2600.0, 4);
        double wz = z + ws * Noise.fbm(sWarpZ, x / 2600.0, z / 2600.0, 4);

        // 2. plate sites in a 5x5 cell neighbourhood, nearest first
        double ps = s.plateSize();
        long ccx = (long) Math.floor(wx / ps), ccz = (long) Math.floor(wz / ps);
        Site[] sites = new Site[25];
        double[] dist = new double[25];
        int n = 0;
        for (long dz = -2; dz <= 2; dz++) {
            for (long dx = -2; dx <= 2; dx++) {
                Site st = site(ccx + dx, ccz + dz);
                sites[n] = st;
                dist[n] = Math.sqrt(sq(wx - st.x) + sq(wz - st.z));
                n++;
            }
        }
        sortByDistance(sites, dist, n);
        Site a = sites[0];

        // 3-5. every plate boundary near this point, independent of which cell we are in.
        // For a pair (i, j) the boundary is their bisector, but only where i and j are actually
        // the two nearest plates. We project the point onto the bisector and check that, which
        // makes each belt fade out at its real ends (triple junctions) instead of stopping
        // abruptly where the point happens to switch to another cell.
        double crust = a.continental ? 1.0 : 0.0;
        double minEdge = Double.MAX_VALUE;
        double upliftKeep = 1.0;   // soft union: 1 - prod(1 - v)
        double riftKeep = 1.0;
        double riftLandKeep = 1.0;                         // continental rifts only, same soft union
        double riftMax = 0, riftSide = 0, riftAngle = 0;   // the strongest continental rift near here
        double rift2 = 0, riftSide2 = 0, riftAngle2 = 0;    // and the second strongest
        double beltMax = 0, beltSide = 0, beltAngle = 0;   // the strongest convergent boundary near here
        double belt2 = 0, beltSide2 = 0, beltAngle2 = 0;    // and the second strongest
        double arcKeep = 1.0;      // volcanic arcs, same soft union
        double trenchKeep = 1.0;   // ocean trenches, same soft union
        double fault = 0, faultSide = 0, faultAngle = 0;   // the strongest transform fault near here
        double ridgeWeighted = 0, ridgeWeight = 0;
        double bw = s.beltWidth();
        double reach = Math.max(bw * 3.0, s.shelfWidth() * 1.2);
        int m = Math.min(n, 7);

        for (int i = 0; i < m; i++) {
            for (int j = i + 1; j < m; j++) {
                Site pi = sites[i], pj = sites[j];
                double ex = pj.x - pi.x, ez = pj.z - pi.z;
                double len = Math.sqrt(ex * ex + ez * ez);
                double nx = ex / len, nz = ez / len;                    // normal from i to j
                double mx = (pi.x + pj.x) * 0.5, mz = (pi.z + pj.z) * 0.5;
                double sd = (wx - mx) * nx + (wz - mz) * nz;            // signed: + on j's side
                double ad = Math.abs(sd);
                if (ad > reach) continue;

                // is the foot point on the bisector really on the i|j edge?
                double qx = wx - sd * nx, qz = wz - sd * nz;
                double di = Math.sqrt(sq(qx - pi.x) + sq(qz - pi.z));
                double margin = Double.MAX_VALUE;
                for (int k = 0; k < n; k++) {
                    if (k == i || k == j) continue;
                    Site pk = sites[k];
                    margin = Math.min(margin, Math.sqrt(sq(qx - pk.x) + sq(qz - pk.z)) - di);
                }
                double mask = Noise.smoothstep(-0.06 * ps, 0.06 * ps, margin)
                        * (1.0 - Noise.smoothstep(reach * 0.8, reach, ad));   // no hard cut at the reach limit
                if (mask <= 0) continue;
                if (mask > 0.5) minEdge = Math.min(minEdge, ad);

                // which side of this edge are we on, and what lies across it
                Site self = sd < 0 ? pi : pj, other = sd < 0 ? pj : pi;

                // crust transition across a continental/oceanic edge (0.5 exactly on the edge)
                if (pi.continental != pj.continental) {
                    double infl = 0.5 * (1.0 - Noise.smoothstep(0, s.shelfWidth(), ad)) * mask;
                    crust = self.continental ? Math.min(crust, 1.0 - infl) : Math.max(crust, infl);
                }

                // convergence: relative velocity along the normal (same value from both sides)
                double conv = (pi.vx - pj.vx) * nx + (pi.vz - pj.vz) * nz;
                // transform: the plates slide past each other along the edge, hardly closing or opening
                double slide = (pi.vx - pj.vx) * -nz + (pi.vz - pj.vz) * nx;
                double tf = Noise.smoothstep(0.35, 0.8, Math.abs(slide)) * (1 - Noise.smoothstep(0.15, 0.4, Math.abs(conv)))
                        * mask * Math.exp(-sq(ad / (bw * 0.6)));
                if (tf > fault) {
                    fault = tf;
                    faultSide = sd;
                    // the plate on the + side (j) moves along the edge relative to the other: +tangent if slide < 0
                    double tx = -nz, tz = nx, sgn = slide < 0 ? 1 : -1;
                    faultAngle = Math.atan2(tz * sgn, tx * sgn);
                }

                // belt variation along the boundary: passes, wider and narrower stretches
                double var = Noise.fbm(sBeltVar, wx / 1700.0, wz / 1700.0, 3);
                double strengthVar = 0.45 + 0.75 * Noise.smoothstep(-0.35, 0.35, var);
                double widthVar = 0.75 + 0.5 * (0.5 + 0.5 * Noise.fbm(sBeltVar + 1, wx / 2300.0, wz / 2300.0, 2));

                if (conv > 0) {
                    double c01 = Math.min(1.2, conv);
                    double width, offset, strength, t;
                    if (pi.continental && pj.continental) {        // collision: Himalaya / Alps
                        width = bw * 1.25; offset = 0; strength = 1.0; t = ad;
                    } else if (pi.continental != pj.continental) { // subduction: Andes, range sits inland
                        width = bw * 0.8; offset = bw * 0.55; strength = 0.85;
                        t = self.continental ? ad : -ad;           // signed: + toward the continent
                    } else {                                       // ocean-ocean: island arc
                        width = bw * 0.55; offset = 0; strength = 0.5; t = ad;
                    }
                    width *= widthVar;
                    double prof = Math.exp(-sq((t - offset) / width));
                    double v = Math.min(1.0, c01 * strength * strengthVar * prof * mask);
                    upliftKeep *= (1.0 - v);
                    if (v > belt2) {
                        boolean lo = pi.id < pj.id;
                        double side = lo ? sd : -sd, angle = lo ? Math.atan2(nz, nx) : Math.atan2(-nz, -nx);
                        if (v > beltMax) {
                            belt2 = beltMax; beltSide2 = beltSide; beltAngle2 = beltAngle;
                            beltMax = v; beltSide = side; beltAngle = angle;
                        } else {
                            belt2 = v; beltSide2 = side; beltAngle2 = angle;
                        }
                    }

                    // volcanic arc: on the plate that is not subducted, a strip parallel to the boundary
                    if (pi.continental != pj.continental) {
                        arcKeep *= 1.0 - Math.min(1.0, c01 * strengthVar * mask * Math.exp(-sq((t - bw * 0.9) / (bw * 0.35))));
                        // the trench: on the oceanic plate as it bends down, just off the edge (t < 0 there)
                        trenchKeep *= 1.0 - Math.min(1.0, 1.4 * c01 * strengthVar * mask * Math.exp(-sq((-t - bw * 0.12) / (bw * 0.085))));
                    } else if (!pi.continental) {
                        double over = (pi.id < pj.id) == (sd < 0) ? ad : -ad;   // + on the lower id's side
                        arcKeep *= 1.0 - Math.min(1.0, c01 * strengthVar * mask * Math.exp(-sq((over - bw * 0.3) / (bw * 0.25))));
                        // the other plate sinks under the arc: its trench on that side
                        trenchKeep *= 1.0 - Math.min(1.0, 1.4 * c01 * strengthVar * mask * Math.exp(-sq((-over - bw * 0.1) / (bw * 0.07))));
                    }

                    // ridges in the boundary's own frame, stretched along it
                    double fnx = pi.id < pj.id ? nx : -nx, fnz = pi.id < pj.id ? nz : -nz;
                    double along = wx * -fnz + wz * fnx;
                    double across = wx * fnx + wz * fnz;
                    // bend the crests: without this they run as perfectly parallel stripes
                    double rs = s.ridgeScale();
                    double bendA = rs * 0.9 * Noise.fbm(sRidge + 101, along / (rs * 2.5), across / (rs * 2.5), 3);
                    double bendC = rs * 0.6 * Noise.fbm(sRidge + 102, along / (rs * 1.7), across / (rs * 1.7), 3);
                    double r = Noise.ridged(sRidge, (along + bendA) / (rs * 2.0), (across + bendC) / rs, 6);
                    ridgeWeighted += v * r;
                    ridgeWeight += v;
                } else {
                    double v = Math.min(1.0, -conv * Math.exp(-sq(ad / (bw * 0.55))) * mask);
                    riftKeep *= (1.0 - v);
                    if (pi.continental && pj.continental) riftLandKeep *= (1.0 - v);
                    if (pi.continental && pj.continental && v > rift2) {
                        // in the boundary's own frame (by plate id), so that the side is the same all along it
                        boolean lo = pi.id < pj.id;
                        double side = lo ? sd : -sd, angle = lo ? Math.atan2(nz, nx) : Math.atan2(-nz, -nx);
                        if (v > riftMax) {
                            rift2 = riftMax; riftSide2 = riftSide; riftAngle2 = riftAngle;
                            riftMax = v; riftSide = side; riftAngle = angle;
                        } else {
                            rift2 = v; riftSide2 = side; riftAngle2 = angle;
                        }
                    }
                }
            }
        }
        if (minEdge == Double.MAX_VALUE) minEdge = reach;

        // age of the ocean floor: how far this plate has carried it from its own spreading ridges. Across an
        // edge that is not a ridge the floors of the two plates differ in age, so near edges the ages of the
        // oceanic plates around are averaged, each weighed by how near its cell is (1 inside, 0 from
        // AGE_BLEND plate sizes away): the same on both sides of every edge, also where three plates meet.
        // Toward a continental plate, whose sea floor keeps its depth, the age goes to "old" at the edge.
        double age = 1.0;
        if (!a.continental) {
            double wb = ps * AGE_BLEND, sum = 0, wsum = 0, toLand = 1;
            for (int j = 0; j < m; j++) {
                Site p = sites[j];
                double dc = cellDist(p, wx, wz, sites, n);
                if (dc >= wb) continue;
                double w = 1 - Noise.smoothstep(0, wb, dc);
                if (p.continental) { toLand = Math.min(toLand, 1 - w); continue; }
                sum += w * age(p, wx, wz, sites, n, m, ps);
                wsum += w;
            }
            age = 1 - (1 - sum / wsum) * toLand;
        }

        double uplift = 1.0 - upliftKeep;
        double rift = 1.0 - riftKeep;
        double arc = 1.0 - arcKeep;
        double trench = 1.0 - trenchKeep;
        double ridge = ridgeWeight > 1e-6 ? ridgeWeighted / ridgeWeight : 0.0;

        // coastline: crust plus noise, > 0 is continental surface
        double c = crust - 0.5
                + s.coastNoise() * (0.7 * Noise.fbm(sCoast, wx / 1300.0, wz / 1300.0, 6)
                                   + 0.5 * Noise.fbm(sCoast + 1, x / 3400.0, z / 3400.0, 3));

        // mountain relief: a raised core (plateau / foothills) plus ridged crests
        double mountain = s.mountainHeight() * Math.pow(uplift, 1.25) * (0.28 + 0.72 * ridge);

        double e, hillPart = 0, lowPart = 0;
        if (c > 0) {
            double inland = Noise.smoothstep(0, 0.9, c);
            double hills = 0.5 + 0.5 * Noise.fbm(sHills, x / 520.0, z / 520.0, 5);
            hillPart = s.hillAmount() * inland * hills;
            lowPart = s.lowlandRise() * inland;
            e = 0.004 + lowPart + hillPart
                    + mountain - 0.07 * rift * inland;
        } else {
            double d = -c;
            e = -0.004 - 0.05 * Noise.smoothstep(0, 0.06, d) - 0.9 * Noise.smoothstep(0.08, 0.45, d)
                    + mountain + 0.18 * rift;          // ocean: arcs/ridges rise from the floor
        }

        // soft ceiling so peaks approach maxY without clipping into a flat lid
        if (e > 0.85) e = 0.85 + 0.15 * Math.tanh((e - 0.85) / 0.15);
        if (e < -1) e = -1;

        double y = e >= 0 ? s.landBase() + e * s.landRelief() : s.landBase() + e * s.oceanDepth();
        return new GeoSample(y, e, c, a.id, a.continental, minEdge, uplift, rift, ridge, arc, a.vx, a.vz, trench, fault, faultSide, faultAngle, age, hillPart, lowPart, 1.0 - riftLandKeep, riftSide, riftAngle,
                riftSide2, riftAngle2, 0.5 * (1 - Noise.smoothstep(0, 0.15, riftMax - rift2)), beltSide, beltAngle,
                beltSide2, beltAngle2, 0.5 * (1 - Noise.smoothstep(0, 0.15, beltMax - belt2)));
    }

    /** How far an age blends in from each side of an edge that is not a ridge, in plate sizes. */
    private static final double AGE_BLEND = 0.12;

    /** How far (wx, wz) lies outside the cell of plate p (0 inside); continuous, as the cells themselves. */
    private static double cellDist(Site p, double wx, double wz, Site[] sites, int n) {
        double dp = sq(wx - p.x) + sq(wz - p.z), d = 0;
        for (int k = 0; k < n; k++) {
            Site q = sites[k];
            if (q == p) continue;
            double len = Math.sqrt(sq(q.x - p.x) + sq(q.z - p.z));
            d = Math.max(d, (dp - sq(wx - q.x) - sq(wz - q.z)) / (2 * len));    // how far past the p|q bisector
        }
        return d;
    }

    /** The age plate p would give the ocean floor at (wx, wz): its distance to its own spreading ridges. */
    private static double age(Site p, double wx, double wz, Site[] sites, int n, int m, double ps) {
        double ridgeDist = Double.MAX_VALUE;
        for (int j = 0; j < m; j++) {
            Site pj = sites[j];
            if (pj == p) continue;
            double ex = pj.x - p.x, ez = pj.z - p.z, len = Math.sqrt(ex * ex + ez * ez);
            double nx = ex / len, nz = ez / len;
            double conv = (p.vx - pj.vx) * nx + (p.vz - pj.vz) * nz;
            if (conv > -0.1) continue;                          // only edges where the plates move apart
            double mx = (p.x + pj.x) * 0.5, mz = (p.z + pj.z) * 0.5;
            double sd = (mx - wx) * nx + (mz - wz) * nz;        // distance to the bisector, on p's side
            double qx = wx + sd * nx, qz = wz + sd * nz;        // foot point: is the p|j edge really there?
            double dp = Math.sqrt(sq(qx - p.x) + sq(qz - p.z)), margin = Double.MAX_VALUE;
            for (int k = 0; k < n; k++) {
                if (sites[k] == p || sites[k] == pj) continue;
                margin = Math.min(margin, Math.sqrt(sq(qx - sites[k].x) + sq(qz - sites[k].z)) - dp);
            }
            // past the end of the p|j edge the distance grows on with how far past (no jump at the end)
            ridgeDist = Math.min(ridgeDist, Math.hypot(Math.max(0, sd), Math.max(0, -margin)));
        }
        return ridgeDist == Double.MAX_VALUE ? 1.0 : Math.min(1.0, ridgeDist / (ps * 0.45));
    }

    private static double sq(double v) { return v * v; }

    private static void sortByDistance(Site[] st, double[] d, int n) {
        for (int i = 1; i < n; i++) {
            Site ks = st[i];
            double kd = d[i];
            int j = i - 1;
            while (j >= 0 && d[j] > kd) { st[j + 1] = st[j]; d[j + 1] = d[j]; j--; }
            st[j + 1] = ks;
            d[j + 1] = kd;
        }
    }
}
