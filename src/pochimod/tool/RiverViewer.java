package pochimod.tool;

import pochimod.geo.GeoMap;
import pochimod.geo.GeoSettings;
import pochimod.geo.river.RiverField;
import pochimod.geo.river.RiverNetwork;
import pochimod.geo.river.RiverSettings;
import pochimod.geo.river.TerrainColumn;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Step 2 viewer: rivers first, terrain carved around them.
 *
 * Usage (same options as Viewer, plus --no-tiles):
 *   java -cp build pochimod.tool.RiverViewer --seed 12345 --scale 8 --out out2/s12345
 *
 * Outputs:
 *   terrain.png       carved terrain + rivers, lakes and sea
 *   rivers.png        river network coloured by gradient, width to scale, lakes; dashed = tile edges
 *   longprofile.png   longitudinal profile of the largest river in view (mouth -> source)
 *   drainage.png      rain-flow check on the carved terrain (compare with step 1)
 *   stats.txt         numbers, including closed basins before / after carving
 */
public final class RiverViewer {

    public static void main(String[] args) throws IOException {
        long seed = 12345;
        int size = 1024;
        double scale = 8, cx = 0, cz = 0;
        String out = "out2";
        boolean tilesOverlay = true;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--seed" -> seed = Long.parseLong(args[++i]);
                case "--size" -> size = Integer.parseInt(args[++i]);
                case "--scale" -> scale = Double.parseDouble(args[++i]);
                case "--cx" -> cx = Double.parseDouble(args[++i]);
                case "--cz" -> cz = Double.parseDouble(args[++i]);
                case "--out" -> out = args[++i];
                case "--no-tiles" -> tilesOverlay = false;
                default -> { System.err.println("unknown option " + args[i]); System.exit(1); }
            }
        }
        new File(out).mkdirs();
        GeoSettings gs = GeoSettings.defaults(seed);
        RiverSettings rs = RiverSettings.defaults();
        GeoMap geo = new GeoMap(gs);
        RiverNetwork net = new RiverNetwork(geo, rs);

        final int W = size, H = size;
        final double sc = scale, x0 = cx - W * sc / 2.0, z0 = cz - H * sc / 2.0;

        long t0 = System.nanoTime();
        RiverField field = new RiverField(net, x0, z0, x0 + W * sc, z0 + H * sc);
        double tNet = (System.nanoTime() - t0) / 1e6;

        long t1 = System.nanoTime();
        TerrainColumn[] col = new TerrainColumn[W * H];
        IntStream.range(0, H).parallel().forEach(j -> {
            for (int i = 0; i < W; i++) {
                double x = x0 + (i + 0.5) * sc, z = z0 + (j + 0.5) * sc;
                col[j * W + i] = field.column(x, z, geo.sample(x, z).y());
            }
        });
        double tCols = (System.nanoTime() - t1) / 1e6;
        System.out.printf(Locale.ROOT, "river network: %.0f ms (%d tiles, %d river + %d valley segments) | columns: %.0f ms (%.2f us/column)%n",
                tNet, net.tilesLoaded(), field.riverSegmentCount(), field.segmentCount() - field.riverSegmentCount(),
                tCols, tCols * 1000 / (W * H));

        double[] base = new double[W * H], ter = new double[W * H];
        for (int k = 0; k < W * H; k++) { base[k] = col[k].baseY(); ter[k] = col[k].terrainY(); }
        double[] shade = Viewer.hillshade(ter, W, H, sc, 2.0);
        String caption = String.format(Locale.ROOT, "seed %d  |  %.0f x %.0f blocks  |  %.1f blocks/px  |  centre (%.0f, %.0f)",
                seed, W * sc, H * sc, sc, cx, cz);

        writeTerrain(out, col, shade, W, H, gs, sc, caption);
        writeRivers(out, net, rs, col, shade, W, H, sc, x0, z0, tilesOverlay, caption);
        Drainage before = new Drainage(base, W, H, gs.seaLevel());
        Drainage after = new Drainage(ter, W, H, gs.seaLevel());
        writeDrainage(out, col, shade, after, W, H, sc, gs, caption);
        Trace main = traceMainRiver(net, rs, x0, z0, x0 + W * sc, z0 + H * sc);
        writeLongProfile(out, main, rs, gs, caption);
        double[] slopeBase = Viewer.slope(base, W, H, sc), slopeTer = Viewer.slope(ter, W, H, sc);
        writeSlope(out, slopeTer, col, W, H, sc, caption);
        writeOblique(out, col, shade, W, H, sc, gs, caption);
        writeStats(out, col, before, after, main, W, H, sc, gs, rs, tNet, tCols, net.tilesLoaded(), slopeBase, slopeTer);
        System.out.println("wrote " + new File(out).getAbsolutePath());
    }

    // ------------------------------------------------------------------ images

    static void writeTerrain(String out, TerrainColumn[] col, double[] shade, int W, int H,
                             GeoSettings gs, double sc, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            TerrainColumn c = col[k];
            int rgb;
            switch (c.kind()) {
                case RIVER -> rgb = Viewer.rgb(40, 110, 200);
                case LAKE -> rgb = Viewer.rgb(70, 150, 215);
                case OCEAN -> rgb = Viewer.shadeRgb(Viewer.terrainColour(c.terrainY(), gs), 0.92 + 0.12 * shade[k]);
                default -> rgb = Viewer.shadeRgb(Viewer.terrainColour(c.terrainY(), gs), 0.45 + 0.75 * shade[k]);
            }
            img.setRGB(k % W, k / W, rgb);
        }
        Viewer.decorate(img, sc, caption, "terrain after carving: rivers (dark blue), lakes (light blue)");
        ImageIO.write(img, "png", new File(out, "terrain.png"));
    }

    static void writeRivers(String out, RiverNetwork net, RiverSettings rs, TerrainColumn[] col, double[] shade,
                            int W, int H, double sc, double x0, double z0, boolean tiles, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            TerrainColumn c = col[k];
            int rgb;
            if (c.kind() == TerrainColumn.Kind.OCEAN) rgb = Viewer.rgb(55, 80, 120);
            else if (c.kind() == TerrainColumn.Kind.LAKE) rgb = Viewer.rgb(110, 205, 235);
            else { int v = (int) (95 + 140 * shade[k]); rgb = Viewer.rgb(v, v, v); }
            img.setRGB(k % W, k / W, rgb);
        }
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int gx0 = net.cellX(x0), gz0 = net.cellZ(z0), gx1 = net.cellX(x0 + W * sc), gz1 = net.cellZ(z0 + H * sc);
        for (int gz = gz0; gz <= gz1; gz++) for (int gx = gx0; gx <= gx1; gx++) {
            if (!net.isRiver(gx, gz)) continue;
            int r = net.receiverDir(gx, gz);
            if (r < 0) continue;
            int rx = gx + RiverNetwork.dx(r), rz = gz + RiverNetwork.dz(r);
            double a = net.area(gx, gz);
            double len = Math.hypot(net.nodeX(gx, gz) - net.nodeX(rx, rz), net.nodeZ(gx, gz) - net.nodeZ(rx, rz));
            double wq = net.isOcean(rx, rz) ? net.geo().settings().seaLevel() : net.water(rx, rz);
            double grad = (net.water(gx, gz) - wq) / len;
            g.setColor(gradientColour(grad, rs, !Double.isNaN(net.lakeLevel(gx, gz))));
            float wpx = (float) Math.max(1.2, rs.width(a) / sc);
            g.setStroke(new BasicStroke(wpx, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double((net.nodeX(gx, gz) - x0) / sc, (net.nodeZ(gx, gz) - z0) / sc,
                    (net.nodeX(rx, rz) - x0) / sc, (net.nodeZ(rx, rz) - z0) / sc));
        }
        if (tiles) {
            double tb = (double) rs.cellSize() * rs.tileCells();
            g.setColor(new Color(220, 60, 60, 160));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{6f, 6f}, 0f));
            for (double x = Math.ceil(x0 / tb) * tb; x < x0 + W * sc; x += tb) g.draw(new Line2D.Double((x - x0) / sc, 0, (x - x0) / sc, H));
            for (double z = Math.ceil(z0 / tb) * tb; z < z0 + H * sc; z += tb) g.draw(new Line2D.Double(0, (z - z0) / sc, W, (z - z0) / sc));
        }
        // legend
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        String[] lab = {"> 1/30", "1/30-1/100", "1/100-1/250", "1/250-1/500", "< 1/500", "flat (lake)"};
        double[] gv = {0.05, 0.02, 0.006, 0.003, 0.001, 0};
        int lx = W - 150, ly = 52;
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(lx - 8, ly - 14, 150, 6 * 18 + 10);
        for (int i = 0; i < lab.length; i++) {
            g.setColor(gradientColour(gv[i], rs, i == 5));
            g.fillRect(lx, ly + i * 18 - 9, 22, 8);
            g.setColor(Color.WHITE);
            g.drawString(lab[i], lx + 30, ly + i * 18);
        }
        g.dispose();
        Viewer.decorate(img, sc, caption, "rivers: colour = water-surface gradient, line width = river width (to scale, min 1px)"
                + (tiles ? "  |  dashed red = tile edges" : ""));
        ImageIO.write(img, "png", new File(out, "rivers.png"));
    }

    static Color gradientColour(double grad, RiverSettings rs, boolean lake) {
        if (lake || grad <= 1e-4) return new Color(120, 230, 255);
        if (grad > 1.0 / 30) return new Color(220, 40, 40);
        if (grad > 1.0 / 100) return new Color(245, 140, 40);
        if (grad > 1.0 / 250) return new Color(240, 220, 60);
        if (grad > 1.0 / 500) return new Color(60, 170, 230);
        return new Color(30, 80, 210);
    }

    static void writeDrainage(String out, TerrainColumn[] col, double[] shade, Drainage dr, int W, int H,
                              double sc, GeoSettings gs, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            TerrainColumn c = col[k];
            int rgb;
            if (c.kind() == TerrainColumn.Kind.OCEAN) rgb = Viewer.rgb(70, 110, 160);
            else if (c.kind() == TerrainColumn.Kind.LAKE || c.kind() == TerrainColumn.Kind.RIVER) rgb = Viewer.rgb(40, 110, 200);
            else if (dr.filled[k] - c.terrainY() > 1.5) rgb = Viewer.rgb(255, 120, 200);   // dry closed basin
            else { int v = (int) (90 + 150 * shade[k]); rgb = Viewer.rgb(v, v, v - 8); }
            img.setRGB(k % W, k / W, rgb);
        }
        Viewer.decorate(img, sc, caption, "drainage check: pink = dry closed basin left after carving (fewer is better), blue = water");
        ImageIO.write(img, "png", new File(out, "drainage.png"));
    }

    static void writeSlope(String out, double[] sl, TerrainColumn[] col, int W, int H, double sc, String caption) throws IOException {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < W * H; k++) {
            double d = sl[k];
            int c;
            TerrainColumn.Kind kd = col[k].kind();
            if (kd == TerrainColumn.Kind.OCEAN) c = Viewer.rgb(60, 90, 130);
            else if (kd != TerrainColumn.Kind.LAND) c = Viewer.rgb(70, 150, 215);
            else if (d < 5) c = Viewer.rgb(235, 240, 220);
            else if (d < 15) c = Viewer.rgb(150, 200, 120);
            else if (d < 30) c = Viewer.rgb(235, 210, 90);
            else if (d < 45) c = Viewer.rgb(235, 140, 60);
            else c = Viewer.rgb(190, 40, 40);
            img.setRGB(k % W, k / W, c);
        }
        Viewer.decorate(img, sc, caption, "slope after erosion: <5 / 5-15 / 15-30 / 30-45 / >45 deg");
        ImageIO.write(img, "png", new File(out, "slope.png"));
    }

    /** Bird's-eye view from the south, true vertical scale x1.5, painter's algorithm per column. */
    static void writeOblique(String out, TerrainColumn[] col, double[] shade, int W, int H, double sc,
                             GeoSettings gs, String caption) throws IOException {
        double tilt = 0.5, vex = 1.5;
        double maxRise = (gs.maxY() - gs.seaLevel()) * vex / sc;
        int OH = (int) (H * tilt + maxRise + 60);
        BufferedImage img = new BufferedImage(W, OH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0, 0, new Color(150, 185, 225), 0, OH, new Color(225, 235, 245)));
        g.fillRect(0, 0, W, OH);
        g.dispose();
        double base = 50 + maxRise;
        for (int i = 0; i < W; i++) {
            int horizon = OH;
            boolean front = true;
            for (int j = H - 1; j >= 0; j--) {
                int k = j * W + i;
                TerrainColumn c = col[k];
                double top = Double.isNaN(c.waterY()) ? c.terrainY() : Math.max(c.terrainY(), c.waterY());
                int y = (int) Math.round(base + j * tilt - (top - gs.seaLevel()) * vex / sc);
                if (y >= horizon) continue;
                int rgb;
                switch (c.kind()) {
                    case RIVER -> rgb = Viewer.rgb(45, 115, 205);
                    case LAKE -> rgb = Viewer.rgb(80, 155, 215);
                    case OCEAN -> rgb = Viewer.shadeRgb(Viewer.terrainColour(c.terrainY(), gs), 0.95);
                    default -> rgb = Viewer.shadeRgb(Viewer.terrainColour(c.terrainY(), gs), 0.4 + 0.8 * shade[k]);
                }
                // slight haze with distance
                double haze = 0.35 * (1.0 - (double) j / H);
                rgb = Viewer.mix(rgb, Viewer.rgb(200, 215, 235), haze);
                for (int yy = Math.max(0, y); yy < Math.min(horizon, OH); yy++)
                    img.setRGB(i, yy, front && yy > y + 1 ? Viewer.rgb(95, 85, 75) : rgb);   // front cut face
                front = false;
                horizon = Math.max(0, y);
            }
        }
        Viewer.decorate(img, sc, caption, "bird's-eye view from the south (vertical x1.5)");
        ImageIO.write(img, "png", new File(out, "oblique.png"));
    }

    // ------------------------------------------------------------------ long profile

    record Trace(List<double[]> pts) {}   // {distance from mouth, water Y, bed Y, ground Y, target water Y, width}

    static Trace traceMainRiver(RiverNetwork net, RiverSettings rs, double minX, double minZ, double maxX, double maxZ) {
        int bx = 0, bz = 0;
        boolean found = false;
        double best = 0;
        for (int gz = net.cellZ(minZ); gz <= net.cellZ(maxZ); gz++)
            for (int gx = net.cellX(minX); gx <= net.cellX(maxX); gx++) {
                if (!net.isRiver(gx, gz)) continue;
                int r = net.receiverDir(gx, gz);
                if (r < 0 || !net.isOcean(gx + RiverNetwork.dx(r), gz + RiverNetwork.dz(r))) continue;
                double a = net.area(gx, gz);
                if (a > best) { best = a; bx = gx; bz = gz; found = true; }
            }
        List<double[]> pts = new ArrayList<>();
        if (!found) return new Trace(pts);
        double sea = net.geo().settings().seaLevel();
        double dist = 0, target = sea;
        int gx = bx, gz = bz;
        double px = net.nodeX(gx, gz), pz = net.nodeZ(gx, gz);
        while (true) {
            double a = net.area(gx, gz);
            double seg = pts.isEmpty() ? 0 : Math.hypot(net.nodeX(gx, gz) - px, net.nodeZ(gx, gz) - pz);
            dist += seg;
            target += rs.gradient(a) * seg;
            double w = net.water(gx, gz);
            double width = rs.width(a);
            pts.add(new double[]{dist, w, w - rs.depth(width), net.base(gx, gz), target, width});
            px = net.nodeX(gx, gz);
            pz = net.nodeZ(gx, gz);
            int ux = 0, uz = 0;
            double ua = 0;
            for (int d = 0; d < 8; d++) {
                int nx = gx + RiverNetwork.dx(d), nz = gz + RiverNetwork.dz(d);
                int r = net.receiverDir(nx, nz);
                if (r < 0 || nx + RiverNetwork.dx(r) != gx || nz + RiverNetwork.dz(r) != gz) continue;
                double na = net.area(nx, nz);
                if (na > ua) { ua = na; ux = nx; uz = nz; }
            }
            if (ua < rs.startCells() || pts.size() > 5000) break;
            gx = ux;
            gz = uz;
        }
        return new Trace(pts);
    }

    static void writeLongProfile(String out, Trace tr, RiverSettings rs, GeoSettings gs, String caption) throws IOException {
        int PW = 1200, PH = 520, L = 60, R = 20, T = 50, B = 50;
        BufferedImage img = new BufferedImage(PW, PH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(248, 248, 244));
        g.fillRect(0, 0, PW, PH);
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.drawString("long profile of the largest river in view (mouth at left -> source at right)  |  " + caption, 10, 20);
        if (tr.pts().size() < 2) {
            g.drawString("no river reaching the sea in this view", 10, 60);
            g.dispose();
            ImageIO.write(img, "png", new File(out, "longprofile.png"));
            return;
        }
        List<double[]> p = tr.pts();
        double maxD = p.get(p.size() - 1)[0];
        double minY = gs.seaLevel() - 8, maxY = gs.seaLevel() + 8;
        for (double[] q : p) { maxY = Math.max(maxY, Math.max(q[3], q[4])); minY = Math.min(minY, q[2]); }
        maxY += 10;
        final double fMinY = minY, fMaxY = maxY, fMaxD = maxD;
        java.util.function.DoubleUnaryOperator X = d -> L + (PW - L - R) * d / fMaxD;
        java.util.function.DoubleUnaryOperator Y = y -> T + (PH - T - B) * (1 - (y - fMinY) / (fMaxY - fMinY));

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        int step = (maxY - minY) > 300 ? 64 : (maxY - minY) > 120 ? 32 : 16;
        for (int yy = (int) (Math.ceil(minY / step) * step); yy <= maxY; yy += step) {
            int py = (int) Y.applyAsDouble(yy);
            g.setColor(new Color(225, 225, 220));
            g.drawLine(L, py, PW - R, py);
            g.setColor(Color.GRAY);
            g.drawString("Y " + yy, 8, py + 4);
        }
        double dStep = maxD > 6000 ? 1000 : maxD > 2500 ? 500 : 250;
        for (double d = 0; d <= maxD; d += dStep) {
            int px = (int) X.applyAsDouble(d);
            g.setColor(new Color(225, 225, 220));
            g.drawLine(px, T, px, PH - B);
            g.setColor(Color.GRAY);
            g.drawString(String.format(Locale.ROOT, "%.0f", d), px - 10, PH - B + 16);
        }
        g.drawString("distance from the mouth (blocks)", PW / 2 - 90, PH - 12);

        Path2D ground = new Path2D.Double(), water = new Path2D.Double(), bed = new Path2D.Double(), target = new Path2D.Double();
        for (int i = 0; i < p.size(); i++) {
            double[] q = p.get(i);
            double px = X.applyAsDouble(q[0]);
            double wStep = Math.floor(q[1]);       // what Minecraft will place: 1-block steps
            if (i == 0) {
                ground.moveTo(px, Y.applyAsDouble(q[3]));
                water.moveTo(px, Y.applyAsDouble(wStep));
                bed.moveTo(px, Y.applyAsDouble(q[2]));
                target.moveTo(px, Y.applyAsDouble(q[4]));
            } else {
                double prevStep = Math.floor(p.get(i - 1)[1]);
                ground.lineTo(px, Y.applyAsDouble(q[3]));
                water.lineTo(px, Y.applyAsDouble(prevStep));
                water.lineTo(px, Y.applyAsDouble(wStep));
                bed.lineTo(px, Y.applyAsDouble(q[2]));
                target.lineTo(px, Y.applyAsDouble(q[4]));
            }
        }
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(150, 120, 90));
        g.draw(ground);
        g.setColor(new Color(110, 80, 50));
        g.draw(bed);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{5f, 4f}, 0f));
        g.setColor(new Color(120, 120, 120));
        g.draw(target);
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(30, 100, 220));
        g.draw(water);

        // local gradient labels every ~1/6 of the length
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        int n = 6;
        for (int s = 0; s < n; s++) {
            double d0 = maxD * s / n, d1 = maxD * (s + 1) / n;
            double w0 = interp(p, d0), w1 = interp(p, d1);
            double grad = (w1 - w0) / (d1 - d0);
            String lbl = grad <= 1e-5 ? "flat" : String.format(Locale.ROOT, "1/%.0f", 1 / grad);
            int px = (int) X.applyAsDouble((d0 + d1) / 2);
            int py = (int) Y.applyAsDouble((w0 + w1) / 2) - 14;
            g.setColor(new Color(20, 60, 160));
            g.drawString(lbl, px - 14, py);
        }
        // legend
        int lx = L + 10, ly = T + 8;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        Object[][] items = {{new Color(30, 100, 220), "water surface (as placed: 1-block steps)"},
                {new Color(110, 80, 50), "river bed"},
                {new Color(150, 120, 90), "original ground (step 1)"},
                {new Color(120, 120, 120), "target gradient only (dashed)"}};
        for (int i = 0; i < items.length; i++) {
            g.setColor((Color) items[i][0]);
            g.fillRect(lx, ly + i * 16, 18, 4);
            g.setColor(Color.DARK_GRAY);
            g.drawString((String) items[i][1], lx + 24, ly + i * 16 + 6);
        }
        g.dispose();
        ImageIO.write(img, "png", new File(out, "longprofile.png"));
    }

    static double interp(List<double[]> p, double d) {
        for (int i = 1; i < p.size(); i++) {
            if (p.get(i)[0] >= d) {
                double[] a = p.get(i - 1), b = p.get(i);
                double t = (d - a[0]) / Math.max(1e-9, b[0] - a[0]);
                return a[1] + t * (b[1] - a[1]);
            }
        }
        return p.get(p.size() - 1)[1];
    }

    // ------------------------------------------------------------------ stats

    static void writeStats(String out, TerrainColumn[] col, Drainage before, Drainage after, Trace main,
                           int W, int H, double sc, GeoSettings gs, RiverSettings rs,
                           double tNet, double tCols, int tiles, double[] slopeBase, double[] slopeTer) throws IOException {
        int n = W * H, land = 0, river = 0, lake = 0, leak = 0, closedBefore = 0, closedAfter = 0;
        int[] sb = new int[3], st = new int[3];   // >30, >45, >60 deg
        double[] lenByClass = new double[6];
        for (int k = 0; k < n; k++) {
            TerrainColumn c = col[k];
            if (c.kind() == TerrainColumn.Kind.OCEAN) continue;
            land++;
            if (c.kind() == TerrainColumn.Kind.RIVER) {
                river++;
                double g = c.gradient();
                int cls = g <= 1e-4 ? 5 : g > 1.0 / 30 ? 0 : g > 1.0 / 100 ? 1 : g > 1.0 / 250 ? 2 : g > 1.0 / 500 ? 3 : 4;
                lenByClass[cls] += 1;
            }
            if (c.kind() == TerrainColumn.Kind.LAKE) lake++;
            if (c.leak()) leak++;
            if (c.kind() == TerrainColumn.Kind.LAND) {
                for (int q = 0; q < 3; q++) {
                    double lim = 30 + 15 * q;
                    if (slopeBase[k] > lim) sb[q]++;
                    if (slopeTer[k] > lim) st[q]++;
                }
                if (before.filled[k] - c.baseY() > 1.5) closedBefore++;
                if (after.filled[k] - c.terrainY() > 1.5) closedAfter++;
            }
        }
        try (PrintWriter pw = new PrintWriter(new File(out, "stats.txt"), "UTF-8")) {
            pw.printf(Locale.ROOT, "seed %d, %d x %d px, %.1f blocks/px%n", gs.seed(), W, H, sc);
            pw.printf(Locale.ROOT, "timing: river network %.0f ms (%d tiles), columns %.0f ms (%.2f us/column)%n",
                    tNet, tiles, tCols, tCols * 1000 / n);
            pw.printf(Locale.ROOT, "land (incl. rivers & lakes)   %5.1f %% of map%n", 100.0 * land / n);
            pw.printf(Locale.ROOT, "river surface                 %5.2f %% of land%n", 100.0 * river / Math.max(1, land));
            pw.printf(Locale.ROOT, "lake surface                  %5.2f %% of land%n", 100.0 * lake / Math.max(1, land));
            pw.printf(Locale.ROOT, "dry closed basins  step1 -> step2   %5.1f %% -> %5.1f %% of land%n",
                    100.0 * closedBefore / Math.max(1, land), 100.0 * closedAfter / Math.max(1, land));
            pw.printf(Locale.ROOT, "leaks (dry bank below the river level)  %d px%n", leak);
            pw.printf(Locale.ROOT, "dry land slope  >30 / >45 / >60 deg   before %4.1f / %4.1f / %4.1f %%  ->  after %4.1f / %4.1f / %4.1f %%%n",
                    100.0 * sb[0] / Math.max(1, land), 100.0 * sb[1] / Math.max(1, land), 100.0 * sb[2] / Math.max(1, land),
                    100.0 * st[0] / Math.max(1, land), 100.0 * st[1] / Math.max(1, land), 100.0 * st[2] / Math.max(1, land));
            pw.println("river surface by gradient (share of river pixels):");
            String[] lab = {"> 1/30 (rapids/falls)", "1/30-1/100", "1/100-1/250", "1/250-1/500", "< 1/500", "flat (lake)"};
            for (int i = 0; i < 6; i++) pw.printf(Locale.ROOT, "   %-22s %5.1f %%%n", lab[i], 100.0 * lenByClass[i] / Math.max(1, river));
            if (main.pts().size() > 1) {
                double[] last = main.pts().get(main.pts().size() - 1);
                pw.printf(Locale.ROOT, "largest river in view: %.0f blocks long, source water Y %.0f, mean gradient 1/%.0f, mouth width %.0f%n",
                        last[0], last[1], last[0] / Math.max(1e-6, last[1] - gs.seaLevel()), main.pts().get(0)[5]);
            }
        }
        System.out.print(new String(java.nio.file.Files.readAllBytes(new File(out, "stats.txt").toPath()), "UTF-8"));
    }
}
