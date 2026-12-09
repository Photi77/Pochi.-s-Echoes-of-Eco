package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.HorstGraben;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Horsts and grabens (docs/landforms/horst_graben.md).
 *
 * Usage: java -cp out/classes pochimod.tool.HorstGrabenViewer <seed> <out> [x z]
 * Finds the strongest rift on land near the origin (or takes x z) and writes rift.png and plain.png: the same
 * 3000 blocks square, 2 blocks a pixel, shaded, rivers and lakes in blue, with and without the fault blocks,
 * and section.txt, the ground across the rift. Prints how much of the land is in a rift, and the share of
 * lakes in the square with and without.
 */
public final class HorstGrabenViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        GeoWorld w = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        int sea = 65;
        double bx = 0, bz = 0, best = -1, angle = 0;
        long land = 0, near = 0;
        for (int z = -20000; z <= 20000; z += 128)
            for (int x = -20000; x <= 20000; x += 128) {
                GeoSample s = w.network().geo().sample(x, z);
                if (s.y() < sea + 5) continue;
                land++;
                if (s.riftLand() > 0.2) near++;
                double score = s.riftLand() * Math.exp(-sq(s.riftSide() / 100)) - Math.hypot(x, z) / 200000.0;
                if (a.length < 4 && s.y() < sea + 70 && score > best && inland(w, x, z, sea)) { best = score; bx = x; bz = z; angle = s.riftAngle(); }
            }
        if (a.length >= 4) {
            bx = Double.parseDouble(a[2]);
            bz = Double.parseDouble(a[3]);
            angle = w.network().geo().sample(bx, bz).riftAngle();
        }
        System.out.printf(Locale.ROOT, "seed %d: land in a rift (> 0.2) %.1f%% of land in 40000 x 40000; centre %.0f, %.0f (%.2f)%n",
                seed, 100.0 * near / Math.max(1, land), bx, bz, best);
        double[] lw = draw(w, bx, bz, new File(out, "rift.png"));
        double[] lp = draw(plain, bx, bz, new File(out, "plain.png"));
        System.out.printf(Locale.ROOT, "lakes / land in the square: with %.2f%%, without %.2f%%; highest ground %.0f / %.0f%n",
                100 * lw[0], 100 * lp[0], lw[1], lp[1]);
        StringBuilder sec = new StringBuilder("across\twith\twithout\n");
        for (int d = -800; d <= 800; d += 8) {
            double x = bx + d * Math.cos(angle), z = bz + d * Math.sin(angle);
            sec.append(d).append('\t').append(Math.round(w.column((int) x, (int) z).terrain().terrainY()))
                    .append('\t').append(Math.round(plain.column((int) x, (int) z).terrain().terrainY()))
                    .append('\t').append(Math.round(w.network().geo().sample(x, z).y()))
                    .append('\t').append(Math.round(plain.network().geo().sample(x, z).y()))
                    .append('\t').append(String.format(Locale.ROOT, "%.2f", w.network().geo().sample(x, z).rift()))
                    .append('\t').append(Math.round(w.network().geo().sample(x, z).riftSide())).append('\n');
        }
        java.nio.file.Files.writeString(new File(out, "section.txt").toPath(), sec);
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(HorstGraben.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    /** {share of lakes among the land and lake columns, highest ground}. */
    private static double[] draw(GeoWorld w, double cx, double cz, File f) throws Exception {
        int sc = 2, n = 1500;
        double x0 = cx - n, z0 = cz - n;
        double[] y = new double[n * n];
        byte[] kind = new byte[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                GeoColumn c = w.column((int) (x0 + i * sc), (int) (z0 + j * sc));
                y[j * n + i] = c.terrain().terrainY();
                kind[j * n + i] = (byte) c.terrain().kind().ordinal();
            }
        });
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        long lakes = 0, dry = 0;
        double top = 0;
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i;
                if (kind[k] == TerrainColumn.Kind.LAKE.ordinal()) lakes++;
                if (kind[k] == TerrainColumn.Kind.LAND.ordinal()) { dry++; top = Math.max(top, y[k]); }
                if (kind[k] != TerrainColumn.Kind.LAND.ordinal()) { img.setRGB(i, j, kind[k] == TerrainColumn.Kind.OCEAN.ordinal() ? 0x2a5a9a : 0x3f86e0); continue; }
                double shade = i > 0 && j > 0 ? Math.max(0.5, Math.min(1.4, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 1.5))) : 1;
                double t = Math.min(1, (y[k] - 65) / 250);
                img.setRGB(i, j, Viewer.rgb((int) ((90 + 90 * t) * shade), (int) ((140 - 30 * t) * shade), (int) ((70 + 40 * t) * shade)));
            }
        ImageIO.write(img, "png", f);
        return new double[]{lakes / (double) Math.max(1, lakes + dry), top};
    }

    /** Land for 500 blocks every way. */
    private static boolean inland(GeoWorld w, double x, double z, int sea) {
        for (int k = 0; k < 8; k++)
            if (w.network().geo().sample(x + 500 * Math.cos(k * Math.PI / 4), z + 500 * Math.sin(k * Math.PI / 4)).y() < sea + 5) return false;
        return true;
    }

    private static double sq(double v) { return v * v; }
}
