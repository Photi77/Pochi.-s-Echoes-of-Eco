package pochimod.tool;

import pochimod.geo.Noise;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.LandformColumn;
import pochimod.geo.landform.Site;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.Stratovolcano;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Viewer for stage C landforms: looks for the sites of one module and draws one of them block by block.
 *
 * Usage: java -cp out/classes pochimod.tool.LandformViewer --seed 777 --out out/wulingyuan
 *        [--id wulingyuan] [--site 0] [--range 24000]
 *
 * Outputs:
 *   map.png       all sites of the module in the searched range
 *   top.png       the site from above (1 block = 1 px)
 *   oblique.png   the site from the air
 *   near1..2.png  views from eye height in the gaps
 *   above.png     from just above the tops, towards the middle
 *   stats.txt     frequency, sizes, cost
 *
 * With --id stratovolcano (stage A): map, top, oblique, foot.png (from the foot towards the summit),
 * profile.png (four cross sections) and stats.txt.
 */
public final class LandformViewer {
    private static final int SKY = Viewer.rgb(176, 203, 232);

    private final GeoWorld w;
    private final int x0, z0, n;
    private final int[] h;              // top block of each column (water surface in water)
    private final byte[] kind;          // 0 land, 1 water, 2 rock of the landform, 3 its flat tops
    private final double[] ground;
    private final int[] capY;           // mesas: lowest Y of the cap rock
    private final byte[] alpine;        // AlpineGround: 0 soil, 1 rock, 2 snow
    private boolean volcano;            // colours of a volcano instead of sandstone

    private LandformViewer(GeoWorld w, int x0, int z0, int n) {
        this.w = w;
        this.x0 = x0;
        this.z0 = z0;
        this.n = n;
        h = new int[n * n];
        kind = new byte[n * n];
        ground = new double[n * n];
        capY = new int[n * n];
        alpine = new byte[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                GeoColumn c = w.column(x0 + i, z0 + j);
                TerrainColumn t = c.terrain();
                LandformColumn f = c.landform();
                int k = j * n + i;
                ground[k] = t.terrainY();
                alpine[k] = (byte) w.ground(x0 + i, z0 + j).ordinal();
                double top = f != null ? f.exact() : t.kind() == TerrainColumn.Kind.LAND ? t.terrainY() : t.waterY();
                boolean pool = f != null && !Double.isNaN(f.water());
                h[k] = (int) Math.floor(pool ? f.water() : top);
                if (t.kind() != TerrainColumn.Kind.LAND || pool) kind[k] = 1;
                else if (f != null && f.exact() > t.terrainY() + 1) kind[k] = 2;
                else if (t.salt()) kind[k] = 4;
                if (f != null && "rainbow_forest".equals(f.module())) {          // bare clay all over the site
                    var site = w.landforms().siteOf("rainbow_forest", x0 + i + 0.5, z0 + j + 0.5);
                    var rf = (pochimod.geo.landform.RainbowForest) w.landforms().module("rainbow_forest");
                    kind[k] = site != null && rf.log(site, x0 + i + 0.5, z0 + j + 0.5)[1] > 0 ? (byte) 6 : (byte) 5;
                }
                if (t.kind() == TerrainColumn.Kind.LAND && (f == null || "mesa".equals(f.module()))) {
                    var site = w.landforms().siteOf("mesa", x0 + i + 0.5, z0 + j + 0.5);
                    if (site != null && site.distance(x0 + i + 0.5, z0 + j + 0.5) < 0.9 * site.radius())
                        kind[k] = f != null && f.exact() > t.terrainY() + 1 ? (byte) 7 : (byte) 8;
                    if (site != null) capY[k] = (int) Math.floor(site.level() + ((pochimod.geo.landform.Mesa) w.landforms().module("mesa")).rise(site)) - 3;
                }
            }
        });
        byte[] copy = kind.clone();
        for (int j = 1; j < n - 1; j++) for (int i = 1; i < n - 1; i++) {
            int k = j * n + i;
            if (copy[k] != 2) continue;
            int flat = 0;
            for (int d : new int[]{-1, 1, -n, n}) if (Math.abs(h[k + d] - h[k]) <= 1) flat++;
            if (flat >= 3) kind[k] = 3;
        }
    }

    public static void main(String[] args) throws IOException {
        long seed = 19980907;
        int pick = 0, range = 24000;
        String out = "out/wulingyuan", id = "wulingyuan";
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--seed" -> seed = Long.parseLong(args[++i]);
                case "--id" -> id = args[++i];
                case "--site" -> pick = Integer.parseInt(args[++i]);
                case "--range" -> range = Integer.parseInt(args[++i]);
                case "--out" -> out = args[++i];
                default -> { System.err.println("unknown option " + args[i]); System.exit(1); }
            }
        }
        new File(out).mkdirs();
        if (id.equals(Stratovolcano.ID) || id.equals(Stratovolcano.CALDERA)) {
            VolcanoView.calderas = id.equals(Stratovolcano.CALDERA);
            VolcanoView.run(seed, pick, range, out);
            return;
        }
        Map<String, Frequency> on = id.equals("tower_karst") ? Map.of(id, Frequency.NORMAL, pochimod.geo.landform.TowerKarst.WET, Frequency.NORMAL)
                : Map.of(id, Frequency.NORMAL);
        GeoWorld w = new GeoWorld(seed, GeoConfig.of(Map.of(), on), List.of(),
                pochimod.geo.landform.Landforms.modules(GeoConfig.defaults()));
        try (PrintStream log = new PrintStream(new File(out, "stats.txt"), "UTF-8")) {
            List<Site> sites = new ArrayList<>(w.landforms().sites(id, -range, -range, range, range));
            sites.sort((a, b) -> Double.compare(Math.hypot(a.x(), a.z()), Math.hypot(b.x(), b.z())));
            say(log, "seed %d: %d sites in %d x %d blocks, one per %.0f x %.0f blocks", seed, sites.size(), 2 * range, 2 * range,
                    2 * range / Math.sqrt(Math.max(1, sites.size())), 2 * range / Math.sqrt(Math.max(1, sites.size())));
            map(w, sites, range, out);
            if (sites.isEmpty()) return;
            for (int i = 0; i < Math.min(8, sites.size()); i++)
                say(log, "  site %d: %.0f %.0f  radius %.0f  mean ground %.0f", i, sites.get(i).x(), sites.get(i).z(), sites.get(i).radius(), sites.get(i).level());
            Site s = sites.get(Math.min(pick, sites.size() - 1));
            int half = (int) s.radius() + 60;
            LandformViewer v = new LandformViewer(w, (int) s.x() - half, (int) s.z() - half, 2 * half);
            v.stats(log, s);
            v.top(out);
            double c = half, g = s.level();
            double far = s.radius() * 1.35;
            v.view(out, "oblique.png", 1400, 900, c - far * 0.55, g + s.radius() * 1.05, c + far * 1.0, c, g + 20, c, 48);
            try { v.near(out, s); } catch (RuntimeException e) { say(log, "no near views: %s", e); }   // made for pillars
            v.view(out, "above.png", 1400, 900, c + s.radius() * 0.80, g + 175, c + s.radius() * 0.35, c - s.radius() * 0.2, g + 45, c - s.radius() * 0.1, 65);
        }
    }

    private static void say(PrintStream log, String f, Object... a) {
        String line = String.format(Locale.ROOT, f, a);
        System.out.println(line);
        log.println(line);
    }

    // ------------------------------------------------------------------ numbers

    private void stats(PrintStream log, Site s) {
        double[] tall = new double[n * n];
        int rock = 0, inSite = 0, c = n / 2;
        for (int k = 0; k < n * n; k++) {
            if (Math.hypot(k % n - c, k / n - c) < s.radius()) inSite++;
            tall[k] = kind[k] >= 2 ? h[k] - ground[k] : 0;
            if (tall[k] > 25) rock++;
        }
        say(log, "rock standing more than 25 blocks: %.1f %% of the site", 100.0 * rock / inSite);
        // connected pieces of rock
        int[] label = new int[n * n], stack = new int[n * n];
        List<double[]> pieces = new ArrayList<>();          // area, tallest
        for (int k = 0; k < n * n; k++) {
            if (label[k] != 0 || tall[k] <= 25) continue;
            int sp = 0, area = 0;
            double max = 0;
            stack[sp++] = k;
            label[k] = pieces.size() + 1;
            while (sp > 0) {
                int q = stack[--sp];
                area++;
                max = Math.max(max, tall[q]);
                for (int d : new int[]{-1, 1, -n, n}) {
                    int p = q + d;
                    if (p < 0 || p >= n * n || label[p] != 0 || tall[p] <= 25) continue;
                    label[p] = pieces.size() + 1;
                    stack[sp++] = p;
                }
            }
            pieces.add(new double[]{area, max});
        }
        double[] height = pieces.stream().filter(p -> p[0] < 2500).mapToDouble(p -> p[1]).sorted().toArray();
        double[] width = pieces.stream().filter(p -> p[0] < 2500).mapToDouble(p -> 2 * Math.sqrt(p[0] / Math.PI)).sorted().toArray();
        int needles = 0;
        for (int j = 1; j < n - 1; j++) for (int i = 1; i < n - 1; i++) {
            int k = j * n + i;
            if (tall[k] > 25 && h[k] - Math.max(Math.max(h[k - 1], h[k + 1]), Math.max(h[k - n], h[k + n])) > 12) needles++;
        }
        say(log, "pieces: %d (pillars < 2500 blocks2: %d, walls and plateaus: %d, columns standing alone: %d)",
                pieces.size(), height.length, pieces.size() - height.length, needles);
        if (height.length > 0) {
            say(log, "pillar height 10/50/90/max %%: %.0f / %.0f / %.0f / %.0f", q(height, .1), q(height, .5), q(height, .9), q(height, 1));
            say(log, "pillar width  10/50/90/max %%: %.0f / %.0f / %.0f / %.0f", q(width, .1), q(width, .5), q(width, .9), q(width, 1));
        }
        say(log, "top of the rock: highest Y %d", Arrays.stream(h).max().orElse(0));

        // how much the envelope adds, and whether the interpolated envelope covers the rock
        long extra = 0;
        int cols = 0, uncovered = 0, spill = 0;
        double worst = 0;
        for (int j = 8; j < n - 8; j++) for (int i = 8; i < n - 8; i++) {
            GeoColumn g = w.column(x0 + i, z0 + j);
            double in = interpolated(x0 + i, z0 + j);
            LandformColumn f = g.landform();
            double exact = f != null ? f.exact() : g.terrain().terrainY();
            if (f != null) {
                cols++;
                extra += (long) Math.max(0, in - exact);
                if (f.exact() > g.terrain().terrainY() + 1 && in < exact - 1) { uncovered++; worst = Math.max(worst, exact - in); }
            } else if (in > exact + 2 && g.terrain().kind() != TerrainColumn.Kind.LAND && in > g.terrain().waterY() + 20) spill++;
        }
        say(log, "envelope: %d columns, %.1f blocks to remove per column; rock not covered %d columns (worst %.1f); water columns with spill %d",
                cols, extra / (double) Math.max(1, cols), uncovered, worst, spill);

        // cost, on fresh worlds so that caches are equal
        for (Frequency fr : new Frequency[]{Frequency.NONE, Frequency.NORMAL}) {
            GeoWorld t = new GeoWorld(w.seed(), GeoConfig.of(Map.of(), Map.of("wulingyuan", fr)), List.of(), pochimod.geo.landform.Landforms.modules(GeoConfig.defaults()));
            int a = (int) s.x() - 256, b = (int) s.z() - 256;
            for (int z = 0; z < 512; z += 16) for (int x = 0; x < 512; x += 16) t.column(a + x, b + z);
            for (int pass = 0; pass < 3; pass++) {
                long t0 = System.nanoTime();
                for (int z = 0; z < 512; z += 1) for (int x = 0; x < 512; x += 1) t.column(a + x, b + z);
                if (pass == 2) say(log, "cost with landform %s: %.2f ms per chunk", fr, (System.nanoTime() - t0) / 1e6 / 1024);
            }
        }
    }

    /** Height Minecraft would build from the envelope: columns on a 4 block grid, interpolated between. */
    private double interpolated(int x, int z) {
        int ax = Math.floorDiv(x, 4) * 4, az = Math.floorDiv(z, 4) * 4;
        double fx = (x - ax) / 4.0, fz = (z - az) / 4.0;
        double a = w.column(ax, az).terrainY(), b = w.column(ax + 4, az).terrainY();
        double c = w.column(ax, az + 4).terrainY(), d = w.column(ax + 4, az + 4).terrainY();
        return (a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz;
    }

    private static double q(double[] v, double p) { return v[(int) Math.min(v.length - 1, p * v.length)]; }

    // ------------------------------------------------------------------ maps

    static void map(GeoWorld w, List<Site> sites, int range, String out) throws IOException {
        int size = 1000;
        double sc = 2.0 * range / size;
        var gs = w.settings();
        var geo = w.network().geo();
        double[] y = new double[size * size];
        IntStream.range(0, size).parallel().forEach(j -> {
            for (int i = 0; i < size; i++) y[j * size + i] = geo.sample(-range + (i + .5) * sc, -range + (j + .5) * sc).y();
        });
        double[] shade = Viewer.hillshade(y, size, size, sc, 2.0);
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < size * size; k++)
            img.setRGB(k % size, k / size, Viewer.shadeRgb(Viewer.terrainColour(y[k], gs), 0.5 + 0.7 * shade[k]));
        var g = img.createGraphics();
        g.setColor(java.awt.Color.RED);
        for (Site s : sites) {
            int r = (int) Math.max(4, s.radius() / sc);
            g.fillOval((int) ((s.x() + range) / sc) - r, (int) ((s.z() + range) / sc) - r, 2 * r, 2 * r);
        }
        g.dispose();
        Viewer.decorate(img, sc, "seed " + w.seed(), "sites (red, to scale)");
        ImageIO.write(img, "png", new File(out, "map.png"));
    }

    LandformViewer(GeoWorld w, int x0, int z0, int n, boolean volcano) {
        this(w, x0, z0, n);
        this.volcano = volcano;
    }

    int top(int i, int j) { return h[j * n + i]; }

    boolean water(int i, int j) { return kind[j * n + i] == 1; }

    void top(String out) throws IOException {
        double[] y = new double[n * n];
        for (int k = 0; k < n * n; k++) y[k] = h[k];
        double[] shade = Viewer.hillshade(y, n, n, 1, 0.5);
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i;
            double sh = 0.35 + 0.8 * shade[k];
            for (int q = 1; q < 90 && i - q >= 0 && j - q >= 0; q++)          // cast shadow, light from the north-west
                if (h[k - q * (n + 1)] > h[k] + q * 1.4) { sh *= 0.55; break; }
            img.setRGB(i, j, Viewer.shadeRgb(colour(k, h[k], true), sh));
        }
        Viewer.decorate(img, 1, "seed " + w.seed(), "from above, 1 block = 1 px");
        ImageIO.write(img, "png", new File(out, "top.png"));
    }

    /** Banded clay of the Painted Desert: red, purple, blue-grey and white. */
    private static final int[] CHINLE = {Viewer.rgb(178, 84, 64), Viewer.rgb(150, 96, 120), Viewer.rgb(120, 130, 160),
            Viewer.rgb(226, 214, 200), Viewer.rgb(196, 120, 80), Viewer.rgb(110, 100, 140)};

    /** Petrified wood: reds, yellows and purples of the agate. */
    private static final int[] PETRIFIED = {Viewer.rgb(196, 60, 60), Viewer.rgb(220, 170, 60), Viewer.rgb(140, 70, 150), Viewer.rgb(90, 60, 50)};

    private static final int[] BEDS = {Viewer.rgb(206, 170, 124), Viewer.rgb(190, 150, 108), Viewer.rgb(214, 186, 146),
            Viewer.rgb(176, 136, 104), Viewer.rgb(198, 160, 120), Viewer.rgb(186, 168, 144)};

    private static final int[] ROCK_BEDS = {Viewer.rgb(125, 125, 122), Viewer.rgb(146, 146, 144), Viewer.rgb(110, 112, 100), Viewer.rgb(78, 78, 84)};

    /** Colour of block y in column k. */
    private int colour(int k, int y, boolean topFace) {
        if (kind[k] == 1) return y >= h[k] ? Viewer.rgb(58, 120, 190) : Viewer.rgb(120, 110, 90);
        if (kind[k] == 6) return y >= h[k] ? Viewer.rgb(150, 70, 110) : PETRIFIED[(int) (Noise.hash01(9, k, y) * PETRIFIED.length)];
        if (kind[k] == 5) return y <= Math.min(ground[k], h[k]) - 4 ? Viewer.rgb(128, 128, 128)
                : Viewer.shadeRgb(CHINLE[(int) (Noise.hash01(79, Math.floorDiv(y, 2), 0) * CHINLE.length)], 0.95 + 0.08 * Noise.hash01(6, k, y));
        if (kind[k] == 7 || kind[k] == 8) return mesaColour(k, y, topFace);
        if (kind[k] == 0 && alpine[k] == 2 && y >= h[k] - 1) return Viewer.rgb(240, 244, 248);
        if (kind[k] == 0 && alpine[k] >= 1)
            return Viewer.shadeRgb(ROCK_BEDS[pochimod.geo.climate.AlpineGround.bed(w.seed(), x0 + k % n, y, z0 + k / n)], 0.94 + 0.08 * Noise.hash01(6, k, y));
        if (kind[k] == 4) return pochimod.geo.climate.SaltPattern.ridge(w.seed(), x0 + k % n, z0 + k / n)
                ? Viewer.rgb(214, 210, 200) : Viewer.rgb(242, 240, 234);
        if (volcano) return volcanoColour(k, y, topFace);
        if (topFace && kind[k] != 2) {
            double p = Noise.hash01(5, k % n, k / n);
            return kind[k] == 3 ? (p < 0.6 ? Viewer.rgb(70, 112, 52) : Viewer.rgb(92, 132, 66))
                    : p < 0.5 ? Viewer.rgb(88, 130, 62) : Viewer.rgb(98, 142, 70);
        }
        if (y <= ground[k] - 3) return Viewer.rgb(128, 128, 128);
        if (kind[k] < 2) return Viewer.rgb(118, 92, 66);
        int bed = Math.floorDiv(y, 1);
        int i = (int) (Noise.hash01(77, Math.floorDiv(bed, 3) + (Noise.hash01(78, bed, 0) < 0.25 ? 1 : 0), 1) * BEDS.length);
        return Viewer.shadeRgb(BEDS[i], 0.94 + 0.1 * Noise.hash01(6, k, y));
    }

    /** Red sandstone in beds, a pale cap on the flat tops, red sand and scrub on the ground and skirts. */
    private static final int[] REDBEDS = {Viewer.rgb(184, 92, 56), Viewer.rgb(170, 80, 48), Viewer.rgb(196, 108, 64),
            Viewer.rgb(160, 74, 50), Viewer.rgb(204, 124, 76)};

    private int mesaColour(int k, int y, boolean topFace) {
        if (y <= ground[k] - 3) return Viewer.rgb(128, 128, 128);
        double p = Noise.hash01(5, k % n, k / n);
        boolean cap = kind[k] == 7 && y >= capY[k] && h[k] >= capY[k];
        if (topFace) return p < 0.08 ? Viewer.rgb(96, 110, 60) : cap ? Viewer.rgb(196, 160, 120) : Viewer.rgb(200, 118, 72);
        if (cap) return Viewer.rgb(186, 172, 150);                                                      // the cap
        int band = (int) (Noise.hash01(81, Math.floorDiv(y, 3), 0) * REDBEDS.length);
        return Viewer.shadeRgb(REDBEDS[band], 0.94 + 0.1 * Noise.hash01(6, k, y));
    }

    /** Grass low down, bare grey rock where steep or high, snow at the top. */
    private int volcanoColour(int k, int y, boolean topFace) {
        int i = k % n, j = k / n;
        double steep = 0;
        if (i > 0 && j > 0 && i < n - 1 && j < n - 1)
            steep = Math.max(Math.abs(h[k + 1] - h[k - 1]), Math.abs(h[k + n] - h[k - n])) / 2.0;
        double p = Noise.hash01(5, i, j);
        if (y > 455 + 25 * p && (topFace || y > h[k] - 2)) return Viewer.rgb(236, 238, 242);
        boolean bare = y > 360 + 40 * p || steep > 1.4 + p;
        if (topFace && !bare) return p < 0.5 ? Viewer.rgb(88, 130, 62) : Viewer.rgb(98, 142, 70);
        if (y > h[k] - 4 && !bare) return Viewer.rgb(118, 92, 66);
        int band = (int) (Noise.hash01(79, Math.floorDiv(y, 4), 0) * 3);
        int[] rock = {Viewer.rgb(122, 118, 114), Viewer.rgb(104, 98, 96), Viewer.rgb(136, 126, 116)};
        return Viewer.shadeRgb(rock[band], 0.94 + 0.1 * Noise.hash01(6, k, y));
    }

    // ------------------------------------------------------------------ perspective views

    /** Two standing places in the gaps: low ground with tall rock around it. */
    private void near(String out, Site s) throws IOException {
        int c = n / 2, made = 0;
        for (double ring : new double[]{0.45, 0.62}) {
            double best = -1;
            int bi = 0, bj = 0;
            for (int a = 0; a < 360; a += 2) {
                int i = (int) (c + ring * s.radius() * Math.cos(Math.toRadians(a))), j = (int) (c + ring * s.radius() * Math.sin(Math.toRadians(a)));
                int k = j * n + i;
                if (kind[k] != 0) continue;
                int room = 90, rock = 0;
                for (int b = 0; b < 360; b += 10) for (int q = 2; q < 130; q += 2) {
                    int p = (int) (j + q * Math.sin(Math.toRadians(b))) * n + (int) (i + q * Math.cos(Math.toRadians(b)));
                    if (h[p] > h[k] + 12) room = Math.min(room, q);
                    if (h[p] > h[k] + 45) { if (q > 24) rock++; break; }
                }
                double score = Math.min(room, 34) * 2 + rock;
                if (rock < 12) score -= 100;
                if (score > best) { best = score; bi = i; bj = j; }
            }
            // look where several tall things stand in the middle distance
            double dir = 0, most = -1;
            for (int b = 0; b < 360; b += 5) {
                double v = 0;
                for (int o = -35; o <= 35; o += 5) {
                    double bx = Math.cos(Math.toRadians(b + o)), bz = Math.sin(Math.toRadians(b + o));
                    for (int q = 2; q < 150; q += 2) {
                        if (h[(int) (bj + q * bz) * n + (int) (bi + q * bx)] <= h[bj * n + bi] + 40) continue;
                        v += q < 24 ? -1 : 1 + 0.5 * Math.sin(q * 0.3 + o);
                        break;
                    }
                }
                if (v > most) { most = v; dir = Math.toRadians(b); }
            }
            double eye = h[bj * n + bi] + 12;
            view(out, "near" + ++made + ".png", 1200, 800, bi + .5, eye, bj + .5,
                    bi + 60 * Math.cos(dir), eye + 20, bj + 60 * Math.sin(dir), 80);
        }
    }

    /** Ray casting through the block columns. Coordinates are relative to the picture's area. */
    void view(String out, String name, int W, int H, double ex, double ey, double ez,
                      double tx, double ty, double tz, double fov) throws IOException {
        double fx = tx - ex, fy = ty - ey, fz = tz - ez, fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
        double ax = fx / fl, ay = fy / fl, az = fz / fl;
        double rl = Math.hypot(ax, az), rx = -az / rl, rz = ax / rl;               // right
        double ux = -rz * ay, uy = rz * ax - rx * az, uz = rx * ay;               // up = right x forward
        double f = Math.tan(Math.toRadians(fov / 2));
        int max = Arrays.stream(h).max().orElse(0) + 1;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        IntStream.range(0, H).parallel().forEach(py -> {
            for (int px = 0; px < W; px++) {
                double sx = (2.0 * (px + .5) / W - 1) * f, sy = (1 - 2.0 * (py + .5) / H) * f * H / W;
                img.setRGB(px, py, cast(ex, ey, ez, ax + sx * rx + sy * ux, ay + sy * uy, az + sx * rz + sy * uz, max));
            }
        });
        ImageIO.write(img, "png", new File(out, name));
    }

    private int cast(double ex, double ey, double ez, double dx, double dy, double dz, int max) {
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= len;
        dy /= len;
        dz /= len;
        double t = 0;
        // enter the area
        for (int axis = 0; axis < 2; axis++) {
            double o = axis == 0 ? ex : ez, v = axis == 0 ? dx : dz;
            if (o < 0 && v > 0) t = Math.max(t, -o / v + 1e-6);
            if (o >= n && v < 0) t = Math.max(t, (n - o) / v + 1e-6);
        }
        int i = (int) Math.floor(ex + dx * t), j = (int) Math.floor(ez + dz * t);
        int face = 0;                                                              // 0 = east/west, 1 = north/south
        while (i >= 0 && j >= 0 && i < n && j < n) {
            double nx = dx == 0 ? 1e18 : ((dx > 0 ? i + 1 : i) - ex) / dx;
            double nz = dz == 0 ? 1e18 : ((dz > 0 ? j + 1 : j) - ez) / dz;
            double next = Math.min(nx, nz);
            int k = j * n + i;
            double top = h[k] + 1, yIn = ey + dy * t;
            if (yIn < top) {
                int y = (int) Math.floor(yIn);
                return lit(k, i, j, y, colour(k, y, false), face == 0 ? (dx > 0 ? 0.92 : 0.60) : (dz > 0 ? 0.80 : 0.68), t);
            }
            double yOut = ey + dy * next;
            if (yOut < top) {
                double at = (top - ey) / dy;
                return lit(k, i, j, h[k] + 1, colour(k, h[k], true), 1.0, at);
            }
            if (yIn > max && dy > 0) break;
            face = nx < nz ? 0 : 1;
            if (nx < nz) i += dx > 0 ? 1 : -1; else j += dz > 0 ? 1 : -1;
            t = next;
        }
        return SKY;
    }

    /** Face shading, a cast shadow from the north-west, and haze. */
    private int lit(int k, int i, int j, int y, int rgb, double shade, double dist) {
        for (int q = 2; q < 140 && i - q >= 0 && j - q >= 0; q++)
            if (h[k - q * (n + 1)] > y + q * 1.6) { shade *= 0.66; break; }
        return Viewer.mix(Viewer.shadeRgb(rgb, shade), SKY, 0.6 * (1 - Math.exp(-dist / 900)));
    }
}
