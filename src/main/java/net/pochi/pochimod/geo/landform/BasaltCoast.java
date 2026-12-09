package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.TerrainColumn;

import java.util.concurrent.ConcurrentHashMap;

/**
 * The Giant's Causeway: a basalt coast near volcanoes
 * (see docs/landforms/basalt_coast.md).
 *
 * Along the shore a wide platform of hexagonal basalt columns steps down towards the sea, each column
 * a little higher or lower than its neighbours. Behind it stands a cliff of the same columns, the edge
 * of a lava sheet that lies on the coastal land.
 *
 * Only dry land is changed, so there are no sea stacks. How far the sea is comes from a coarse map of
 * the site (one sample every GRID blocks of the ground before rivers), made once per site.
 */
public final class BasaltCoast implements LandformModule {
    public static final String ID = "basalt_coast";
    private static final double SEA = 65;
    private static final double CLEARANCE = 8;                       // flat ground kept beside rivers and lakes
    private static final int GRID = 8;                               // spacing of the sea-distance map
    private static final double CAUSEWAY = 45;                       // the column platform reaches this far from the sea
    private static final double BEACH = 6;                           // nothing this close to the sea (the map is coarse)
    private static final int MAX_CACHED = 256;

    private HeightSource ground;
    private final ConcurrentHashMap<Long, float[]> seaMaps = new ConcurrentHashMap<>();

    private final BasaltCoastSettings set;

    public BasaltCoast(BasaltCoastSettings settings) { this.set = settings; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 7; }

    @Override public int spacing() { return 1600; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax()); }

    @Override public void bind(HeightSource ground) { this.ground = ground; }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        if (c.y() < sea - 20 || c.y() > sea + 25) return null;
        // near volcanoes, or in a province of flood basalt (a stand-in until there is a geology field)
        long sRock = Noise.hash(ground.settings().seed(), 98, 1);
        if (c.arc() < 0.02 && Noise.fbm(sRock, x / 6000.0, z / 6000.0, 2) < 0.12) return null;
        double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        int land = 0;
        double hi = c.y();
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8, d = (i % 2 == 0 ? 0.5 : 0.9) * r;
            double y = ground.sample(x + d * Math.cos(a), z + d * Math.sin(a)).y();
            if (y > sea + 2) land++;
            hi = Math.max(hi, y);
        }
        if (land < 5 || land > 12 || hi > sea + 90) return null;     // a coast: both land and sea, not a mountain front
        return new Site(x, z, r, seed, sea);
    }

    // ------------------------------------------------------------------ shape

    /** Distance (blocks) from the sea, from a map of the site: chamfer distance over a grid of the ground before rivers. */
    private double seaDistance(Site s, double x, double z) {
        int n = (int) Math.ceil(2 * s.radius() / GRID) + 3;
        double x0 = s.x() - s.radius() - GRID, z0 = s.z() - s.radius() - GRID;
        float[] map = seaMaps.get(s.seed());
        if (map == null) {
            map = new float[n * n];
            for (int j = 0; j < n; j++) for (int i = 0; i < n; i++)
                map[j * n + i] = ground.sample(x0 + i * GRID, z0 + j * GRID).y() < SEA ? 0 : 1e9f;
            float d1 = GRID, d2 = (float) (GRID * Math.sqrt(2));
            for (int pass = 0; pass < 2; pass++) {
                for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
                    int k = j * n + i;
                    float v = map[k];
                    if (i > 0) v = Math.min(v, map[k - 1] + d1);
                    if (j > 0) v = Math.min(v, map[k - n] + d1);
                    if (i > 0 && j > 0) v = Math.min(v, map[k - n - 1] + d2);
                    if (i < n - 1 && j > 0) v = Math.min(v, map[k - n + 1] + d2);
                    map[k] = v;
                }
                for (int j = n - 1; j >= 0; j--) for (int i = n - 1; i >= 0; i--) {
                    int k = j * n + i;
                    float v = map[k];
                    if (i < n - 1) v = Math.min(v, map[k + 1] + d1);
                    if (j < n - 1) v = Math.min(v, map[k + n] + d1);
                    if (i < n - 1 && j < n - 1) v = Math.min(v, map[k + n + 1] + d2);
                    if (i > 0 && j < n - 1) v = Math.min(v, map[k + n - 1] + d2);
                    map[k] = v;
                }
            }
            if (seaMaps.size() > MAX_CACHED) seaMaps.clear();
            seaMaps.put(s.seed(), map);
        }
        double fx = (x - x0) / GRID, fz = (z - z0) / GRID;
        int i = Math.max(0, Math.min(n - 2, (int) Math.floor(fx))), j = Math.max(0, Math.min(n - 2, (int) Math.floor(fz)));
        double u = Math.max(0, Math.min(1, fx - i)), v = Math.max(0, Math.min(1, fz - j));
        return (map[j * n + i] * (1 - u) + map[j * n + i + 1] * u) * (1 - v) + (map[(j + 1) * n + i] * (1 - u) + map[(j + 1) * n + i + 1] * u) * v;
    }

    /** Height of the cliff top above the sea at this point of the site. */
    private double cliff(Site s, double x, double z) {
        double h = set.cliffMin() + (set.cliffMax() - set.cliffMin()) * Noise.hash01(s.seed(), 2, 0);
        double along = 0.75 + 0.35 * Noise.fbm(s.seed() + 3, x / 220.0, z / 220.0, 2);
        return h * along * (1 - Noise.smoothstep(0.7, 0.95, s.distance(x, z) / s.radius()));
    }

    /** Axial coordinates of the hexagonal column at (x, z). */
    private static long[] hex(double x, double z, double size) {
        double q = (Math.sqrt(3) / 3 * x - z / 3) / size, r = (2.0 / 3 * z) / size;
        double cx = q, cz = r, cy = -q - r;
        long rx = Math.round(cx), ry = Math.round(cy), rz = Math.round(cz);
        double dx = Math.abs(rx - cx), dy = Math.abs(ry - cy), dz = Math.abs(rz - cz);
        if (dx > dy && dx > dz) rx = -ry - rz;
        else if (dy <= dz) rz = -rx - ry;
        return new long[]{rx, rz};
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        if (t.bank() < CLEARANCE) return null;
        double near = Noise.smoothstep(CLEARANCE, CLEARANCE + 22, t.bank());
        double h = cliff(s, x, z) * near;
        double top = SEA + h;
        // where there is no rock, the envelope still stands above the cliff top: the next column may be a column
        LandformColumn none = new LandformColumn(Math.max(ground + 14, top + 8), ground, ID);
        if (ground < SEA + 0.5 || h < 2) return none;
        if (ground >= top - 1) return new LandformColumn(Math.max(ground, top) + 8, ground, ID);   // higher land: the sheet ends against it
        // the sheet lies along the coast: a band some 60 to 130 blocks wide, thinning out inland
        double sea = seaDistance(s, x, z);
        double width = 60 + 70 * (0.5 + 0.5 * Noise.fbm(s.seed() + 5, x / 300.0, z / 300.0, 2));
        double inland = 1 - Noise.smoothstep(width, width + 50, sea);
        if (inland <= 0) return null;
        // the beach: no rock, but the envelope must stand up beside the first columns
        if (sea < BEACH) return none;
        long[] cell = hex(x, z, set.column());
        double pick = Noise.hash01(s.seed() + 4, cell[0], cell[1]);
        double exact;
        if (sea > CAUSEWAY) {
            exact = SEA + h * inland + Math.floor(3 * pick) - 1;      // the cliff and the sheet: tops a block or two apart
        } else {
            // the causeway: columns stepping up from the shore towards the cliff, neighbours 1 to 5 blocks apart
            double ramp = (sea - BEACH) / (CAUSEWAY - BEACH);
            double k = Math.min(1, h / 12);                           // the steps fade with the cliff at the edge of the site
            exact = Math.max(SEA + 1 + Math.floor(ramp * 0.3 * h + 5 * pick * k), ground + Math.floor((1 + 2 * pick) * k));
        }
        if (exact <= ground + 0.5) return none;
        return new LandformColumn(Math.max(exact, top) + 8, exact, ID);
    }
}
