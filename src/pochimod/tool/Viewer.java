package pochimod.tool;

import pochimod.geo.GeoMap;
import pochimod.geo.GeoSample;
import pochimod.geo.GeoSettings;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Renders a GeoMap to PNG files for fast iteration outside Minecraft.
 *
 * Usage:
 *   java -cp out pochimod.tool.Viewer [--seed N] [--size PX] [--scale BLOCKS_PER_PX]
 *                                     [--cx X] [--cz Z] [--out DIR] [--river-km2 A]
 *
 * Outputs (in --out):
 *   height.png    hypsometric colours + hillshade
 *   plates.png    plates, crust type, boundary type (red = convergent, blue = divergent)
 *   slope.png     slope in degrees (what a player has to climb)
 *   drainage.png  where rain would flow; blue lines = would-be rivers, cyan = closed basins
 *   profile.png   cross-section through the centre row (W -> E)
 *   stats.txt     numbers to compare between parameter changes
 */
public final class Viewer {

    public static void main(String[] args) throws IOException {
        long seed = 12345;
        int size = 1024;
        double scale = 8;
        double cx = 0, cz = 0;
        double riverKm2 = 0.5;
        String out = "out";
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--seed" -> seed = Long.parseLong(args[++i]);
                case "--size" -> size = Integer.parseInt(args[++i]);
                case "--scale" -> scale = Double.parseDouble(args[++i]);
                case "--cx" -> cx = Double.parseDouble(args[++i]);
                case "--cz" -> cz = Double.parseDouble(args[++i]);
                case "--out" -> out = args[++i];
                case "--river-km2" -> riverKm2 = Double.parseDouble(args[++i]);
                default -> { System.err.println("unknown option " + args[i]); System.exit(1); }
            }
        }
        new File(out).mkdirs();
        GeoSettings settings = GeoSettings.defaults(seed);
        GeoMap map = new GeoMap(settings);

        long t0 = System.nanoTime();
        final int W = size, H = size;
        final double sc = scale, x0 = cx - W * scale / 2.0, z0 = cz - H * scale / 2.0;
        GeoSample[] g = new GeoSample[W * H];
        double[] y = new double[W * H];
        IntStream.range(0, H).parallel().forEach(j -> {
            for (int i = 0; i < W; i++) {
                GeoSample sm = map.sample(x0 + (i + 0.5) * sc, z0 + (j + 0.5) * sc);
                g[j * W + i] = sm;
                y[j * W + i] = sm.y();
            }
        });
        double ms = (System.nanoTime() - t0) / 1e6;
        System.out.printf(Locale.ROOT, "sampled %dx%d (%.0f x %.0f blocks) in %.0f ms (%.2f us/column)%n",
                W, H, W * sc, H * sc, ms, ms * 1000 / (W * H));

        double[] slopeDeg = slope(y, W, H, sc);
        double[] shade = hillshade(y, W, H, sc, 2.0);
        Drainage dr = new Drainage(y, W, H, settings.seaLevel());

        String caption = String.format(Locale.ROOT, "seed %d  |  %.0f x %.0f blocks  |  %.1f blocks/px  |  centre (%.0f, %.0f)",
                seed, W * sc, H * sc, sc, cx, cz);

        writeHeight(out, g, y, shade, W, H, settings, sc, caption);
        writePlates(out, g, W, H, sc, caption);
        writeSlope(out, slopeDeg, g, W, H, sc, caption);
        writeDrainage(out, g, y, shade, dr, W, H, sc, riverKm2, settings, caption);
        writeProfile(out, y, W, H, sc, settings, caption);
        writeStats(out, g, y, slopeDeg, dr, W, H, sc, settings, ms);
        System.out.println("wrote " + new File(out).getAbsolutePath());
    }

    // ------------------------------------------------------------------ terrain derivatives

    static double[] slope(double[] y, int W, int H, double sc) {
        double[] s = new double[W * H];
        for (int j = 0; j < H; j++) for (int i = 0; i < W; i++) {
            double dx = (y[idx(i + 1, j, W, H)] - y[idx(i - 1, j, W, H)]) / (2 * sc);
            double dz = (y[idx(i, j + 1, W, H)] - y[idx(i, j - 1, W, H)]) / (2 * sc);
            s[j * W + i] = Math.toDegrees(Math.atan(Math.sqrt(dx * dx + dz * dz)));
        }
        return s;
    }

    /** Lambertian hillshade, light from the north-west, values 0..1. */
    static double[] hillshade(double[] y, int W, int H, double sc, double exaggeration) {
        double[] s = new double[W * H];
        double lx = -0.5, ly = -0.5, lz = 0.707;
        double ln = Math.sqrt(lx * lx + ly * ly + lz * lz);
        lx /= ln; ly /= ln; lz /= ln;
        for (int j = 0; j < H; j++) for (int i = 0; i < W; i++) {
            double dx = exaggeration * (y[idx(i + 1, j, W, H)] - y[idx(i - 1, j, W, H)]) / (2 * sc);
            double dz = exaggeration * (y[idx(i, j + 1, W, H)] - y[idx(i, j - 1, W, H)]) / (2 * sc);
            double nx = -dx, nz = -dz, ny = 1;
            double nl = Math.sqrt(nx * nx + nz * nz + ny * ny);
            double d = (nx * lx + nz * ly + ny * lz) / nl;
            s[j * W + i] = Math.max(0, d);
        }
        return s;
    }

    static int idx(int i, int j, int W, int H) {
        i = Math.max(0, Math.min(W - 1, i));
        j = Math.max(0, Math.min(H - 1, j));
        return j * W + i;
    }

    // ------------------------------------------------------------------ colours

    static final double[][] LAND = {   // fraction of land relief -> rgb
            {0.00, 95, 150, 85},
            {0.05, 125, 168, 92},
            {0.13, 180, 182, 118},
            {0.25, 168, 140, 98},
            {0.42, 135, 118, 104},
            {0.62, 160, 156, 156},
            {0.78, 236, 238, 244},
            {1.00, 255, 255, 255}};
    static final double[][] SEA = {    // fraction of ocean depth -> rgb
            {0.00, 128, 188, 214},
            {0.08, 80, 150, 205},
            {0.45, 40, 92, 168},
            {1.00, 18, 42, 100}};

    static int ramp(double[][] r, double t) {
        t = Math.max(0, Math.min(1, t));
        for (int k = 1; k < r.length; k++) {
            if (t <= r[k][0]) {
                double u = (t - r[k - 1][0]) / (r[k][0] - r[k - 1][0]);
                int R = (int) (r[k - 1][1] + u * (r[k][1] - r[k - 1][1]));
                int G = (int) (r[k - 1][2] + u * (r[k][2] - r[k - 1][2]));
                int B = (int) (r[k - 1][3] + u * (r[k][3] - r[k - 1][3]));
                return (R << 16) | (G << 8) | B;
            }
        }
        double[] l = r[r.length - 1];
        return ((int) l[1] << 16) | ((int) l[2] << 8) | (int) l[3];
    }

    static int shadeRgb(int rgb, double k) {
        int r = (int) Math.min(255, ((rgb >> 16) & 255) * k);
        int gg = (int) Math.min(255, ((rgb >> 8) & 255) * k);
        int b = (int) Math.min(255, (rgb & 255) * k);
        return (r << 16) | (gg << 8) | b;
    }

    static int terrainColour(double yy, GeoSettings s) {
        if (yy > s.seaLevel()) return ramp(LAND, (yy - s.seaLevel()) / s.landRelief());
        return ramp(SEA, (s.seaLevel() - yy) / s.oceanDepth());
    }

    // ------------------------------------------------------------------ images

    static void writeHeight(String out, GeoSample[] g, double[] y, double[] shade, int W, int H,
                            GeoSettings s, double sc, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            int c = terrainColour(y[k], s);
            double sh = y[k] > s.seaLevel() ? 0.45 + 0.75 * shade[k] : 0.92 + 0.12 * shade[k];
            img.setRGB(k % W, k / W, shadeRgb(c, sh));
        }
        decorate(img, sc, caption, "height + hillshade (x2)");
        ImageIO.write(img, "png", new File(out, "height.png"));
    }

    static void writePlates(String out, GeoSample[] g, int W, int H, double sc, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            GeoSample sm = g[k];
            long h = sm.plateId();
            int base = sm.continental()
                    ? rgb(190 + (int) (h & 31), 170 + (int) ((h >> 5) & 31), 120 + (int) ((h >> 10) & 31))
                    : rgb(110 + (int) (h & 31), 150 + (int) ((h >> 5) & 31), 200 + (int) ((h >> 10) & 31));
            int c = base;
            if (sm.uplift() > 0.05) c = mix(c, rgb(200, 40, 40), Math.min(1, sm.uplift()) * 0.85);
            if (sm.rift() > 0.05) c = mix(c, rgb(40, 80, 220), Math.min(1, sm.rift()) * 0.7);
            if (sm.edgeDist() < sc * 1.2) c = rgb(30, 30, 30);
            img.setRGB(k % W, k / W, c);
        }
        // coastline
        for (int j = 1; j < H; j++) for (int i = 1; i < W; i++) {
            boolean a = g[j * W + i].isLand(), b = g[j * W + i - 1].isLand(), d = g[(j - 1) * W + i].isLand();
            if (a != b || a != d) img.setRGB(i, j, rgb(255, 255, 255));
        }
        decorate(img, sc, caption, "plates: tan = continental, blue = oceanic | red = uplift, blue = rift | white = coast");
        ImageIO.write(img, "png", new File(out, "plates.png"));
    }

    static void writeSlope(String out, double[] sl, GeoSample[] g, int W, int H, double sc, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            double d = sl[k];
            int c;
            if (!g[k].isLand()) c = rgb(60, 90, 130);
            else if (d < 5) c = rgb(235, 240, 220);
            else if (d < 15) c = rgb(150, 200, 120);
            else if (d < 30) c = rgb(235, 210, 90);
            else if (d < 45) c = rgb(235, 140, 60);
            else c = rgb(190, 40, 40);
            img.setRGB(k % W, k / W, c);
        }
        decorate(img, sc, caption, "slope: <5 / 5-15 / 15-30 / 30-45 / >45 deg  (45 deg = 1 block up per block)");
        ImageIO.write(img, "png", new File(out, "slope.png"));
    }

    static void writeDrainage(String out, GeoSample[] g, double[] y, double[] shade, Drainage dr, int W, int H,
                              double sc, double riverKm2, GeoSettings s, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            int c;
            if (y[k] <= s.seaLevel()) c = rgb(70, 110, 160);
            else if (dr.filled[k] - y[k] > 1.5) c = rgb(120, 210, 230);   // closed basin -> lake
            else {
                int v = (int) (90 + 150 * shade[k]);
                c = rgb(v, v, v - 8);
            }
            img.setRGB(k % W, k / W, c);
        }
        Graphics2D gr = img.createGraphics();
        gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gr.setColor(new Color(25, 85, 210));
        double cellKm2 = sc * sc / 1e6;
        for (int k = 0; k < W * H; k++) {
            int r = dr.receiver[k];
            if (r < 0) continue;
            double km2 = dr.area[k] * cellKm2;
            if (km2 < riverKm2) continue;
            float wdt = (float) (0.7 + 1.1 * Math.log10(km2 / riverKm2 + 1) * 1.6);
            gr.setStroke(new BasicStroke(wdt, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            gr.draw(new Line2D.Double(k % W + 0.5, k / W + 0.5, r % W + 0.5, r / W + 0.5));
        }
        gr.dispose();
        decorate(img, sc, caption, String.format(Locale.ROOT,
                "drainage: blue = catchment >= %.1f km2 (1 block = 1 m)  |  cyan = closed basin (would be a lake)", riverKm2));
        ImageIO.write(img, "png", new File(out, "drainage.png"));
    }

    static void writeProfile(String out, double[] y, int W, int H, double sc, GeoSettings s, String caption) throws IOException {
        int PH = 420, top = 40, bottom = 30;
        BufferedImage img = new BufferedImage(W, PH, BufferedImage.TYPE_INT_RGB);
        Graphics2D gr = img.createGraphics();
        gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gr.setColor(new Color(248, 248, 244));
        gr.fillRect(0, 0, W, PH);
        double yMin = s.oceanFloorY() - 10, yMax = s.maxY() + 10;
        int plotH = PH - top - bottom;
        java.util.function.DoubleUnaryOperator py = v -> top + plotH * (1 - (v - yMin) / (yMax - yMin));
        // grid every 64 blocks
        gr.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        for (int gy = (int) (Math.ceil(yMin / 64) * 64); gy <= yMax; gy += 64) {
            int yy = (int) py.applyAsDouble(gy);
            gr.setColor(new Color(220, 220, 215));
            gr.drawLine(0, yy, W, yy);
            gr.setColor(new Color(120, 120, 120));
            gr.drawString("Y " + gy, 4, yy - 2);
        }
        int row = H / 2;
        int seaY = (int) py.applyAsDouble(s.seaLevel());
        for (int i = 0; i < W; i++) {
            double v = y[row * W + i];
            int yy = (int) py.applyAsDouble(v);
            gr.setColor(v > s.seaLevel() ? new Color(terrainColour(v, s)) : new Color(60, 70, 80));
            gr.drawLine(i, yy, i, PH - bottom);
            if (v < s.seaLevel()) {
                gr.setColor(new Color(90, 150, 210));
                gr.drawLine(i, seaY, i, yy);
            }
        }
        gr.setColor(new Color(40, 90, 180));
        gr.drawLine(0, seaY, W, seaY);
        double exag = (plotH / (yMax - yMin)) / (1.0 / sc);
        gr.setColor(Color.BLACK);
        gr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        gr.drawString(String.format(Locale.ROOT, "cross-section W->E through centre row  |  vertical exaggeration x%.1f  |  %s",
                exag, caption), 8, 18);
        gr.dispose();
        ImageIO.write(img, "png", new File(out, "profile.png"));
    }

    static void writeStats(String out, GeoSample[] g, double[] y, double[] sl, Drainage dr, int W, int H,
                           double sc, GeoSettings s, double ms) throws IOException {
        int n = W * H, land = 0, steep30 = 0, steep45 = 0, lake = 0, mtn = 0;
        double[] landY = new double[n];
        for (int k = 0; k < n; k++) {
            if (g[k].isLand()) {
                landY[land++] = y[k];
                if (sl[k] > 30) steep30++;
                if (sl[k] > 45) steep45++;
                if (dr.filled[k] - y[k] > 1.5) lake++;
                if (y[k] > s.seaLevel() + 0.3 * s.landRelief()) mtn++;
            }
        }
        double[] ly = Arrays.copyOf(landY, land);
        Arrays.sort(ly);
        double maxArea = 0;
        for (int k = 0; k < n; k++) if (dr.receiver[k] < 0) maxArea = Math.max(maxArea, dr.area[k]);
        try (PrintWriter pw = new PrintWriter(new File(out, "stats.txt"), "UTF-8")) {
            pw.printf(Locale.ROOT, "seed %d, %d x %d px, %.1f blocks/px, sampling %.0f ms (%.2f us/column)%n",
                    s.seed(), W, H, sc, ms, ms * 1000 / n);
            pw.printf(Locale.ROOT, "land                 %5.1f %%%n", 100.0 * land / n);
            if (land > 0) {
                pw.printf(Locale.ROOT, "land Y  p10/p50/p90  %.0f / %.0f / %.0f   max %.0f%n",
                        pct(ly, 0.1), pct(ly, 0.5), pct(ly, 0.9), ly[land - 1]);
                pw.printf(Locale.ROOT, "mountain (>30%% relief) %5.1f %% of land%n", 100.0 * mtn / land);
                pw.printf(Locale.ROOT, "slope >30 deg        %5.1f %% of land%n", 100.0 * steep30 / land);
                pw.printf(Locale.ROOT, "slope >45 deg        %5.1f %% of land%n", 100.0 * steep45 / land);
                pw.printf(Locale.ROOT, "closed basins        %5.1f %% of land (lower = more realistic drainage)%n", 100.0 * lake / land);
            }
            pw.printf(Locale.ROOT, "largest catchment    %.0f km2%n", maxArea * sc * sc / 1e6);
        }
        System.out.println(new String(java.nio.file.Files.readAllBytes(new File(out, "stats.txt").toPath()), "UTF-8"));
    }

    static double pct(double[] a, double p) { return a[(int) Math.min(a.length - 1, p * a.length)]; }

    // ------------------------------------------------------------------ helpers

    static void decorate(BufferedImage img, double sc, String caption, String title) {
        Graphics2D gr = img.createGraphics();
        gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        gr.setColor(new Color(0, 0, 0, 150));
        gr.fillRect(0, 0, img.getWidth(), 40);
        gr.setColor(Color.WHITE);
        gr.drawString(title, 8, 16);
        gr.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        gr.drawString(caption, 8, 33);
        // scale bar: 1000 blocks
        double px = 1000 / sc;
        int bx = 12, by = img.getHeight() - 16;
        gr.setColor(new Color(0, 0, 0, 160));
        gr.fillRect(bx - 4, by - 18, (int) px + 70, 26);
        gr.setColor(Color.WHITE);
        gr.fillRect(bx, by, (int) px, 4);
        gr.drawString("1000 blocks", bx + (int) px + 6, by + 5);
        gr.dispose();
    }

    static int rgb(int r, int g, int b) {
        return (Math.max(0, Math.min(255, r)) << 16) | (Math.max(0, Math.min(255, g)) << 8) | Math.max(0, Math.min(255, b));
    }

    static int mix(int a, int b, double t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bb = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return rgb(r, g, bb);
    }
}
