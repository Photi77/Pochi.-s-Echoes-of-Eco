package pochimod.tool;

import pochimod.geo.HeightSource;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Hotspot;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Atolls on the old sunken islands of hotspot chains (docs/landforms/hotspot.md).
 *
 * Usage: java -cp out/classes pochimod.tool.AtollViewer <seed> <pick> <out>
 * Lists the atolls within about 50000 blocks, then for the pick-th nearest writes atoll.png (from above,
 * 2 blocks a pixel): coral reef pink, lagoon turquoise by depth, motu sand, sea blue by depth.
 */
public final class AtollViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        int pick = Integer.parseInt(a[1]);
        String out = a[2];
        new File(out).mkdirs();
        GeoConfig cfg = GeoConfig.defaults();
        HeightSource h = GeoWorld.of(seed, cfg).network().geo();
        Hotspot hs = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Hotspot k) hs = k;
        List<Hotspot.Island> atolls = new ArrayList<>();
        for (long cz = -4; cz <= 3; cz++) for (long cx = -4; cx <= 3; cx++) for (Hotspot.Island i : hs.chain(cx, cz)) if (i.reef() > 0) atolls.add(i);
        atolls.sort((p, q) -> Double.compare(Math.hypot(p.x(), p.z()), Math.hypot(q.x(), q.z())));
        System.out.printf("seed %d: %d atolls%n", seed, atolls.size());
        for (Hotspot.Island i : atolls) System.out.printf(Locale.ROOT, "  at %.0f, %.0f: age %d, top Y %.0f, reef %d (1 fringing, 2 barrier, 3 atoll)%n", i.x(), i.z(), i.age(), i.top(), i.reef());
        if (atolls.isEmpty()) return;
        Hotspot.Island i = atolls.get(pick);
        final Hotspot hsf = hs;
        int sc = 4, n = (int) (i.radius() * 2.4 / sc);
        double x0 = i.x() - n * sc / 2.0, z0 = i.z() - n * sc / 2.0, sea = cfg.geo().seaLevel();
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        int[] count = new int[4];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int k = 0; k < n; k++) {
                double x = x0 + k * sc, z = z0 + j * sc, y = h.sample(x, z).y();
                int kind = hsf.atollKind(x, z, y), rgb;
                synchronized (count) { count[kind]++; }
                if (kind == Hotspot.MOTU || y > sea) rgb = Viewer.rgb(225, 210, 160);
                else if (kind == Hotspot.REEF) { double d = Math.min(1, (sea - y) / 10); rgb = Viewer.rgb((int) (235 - 60 * d), (int) (120 + 20 * d), (int) (150 + 40 * d)); }
                else if (kind == Hotspot.LAGOON) { double d = Math.min(1, (sea - y) / 14); rgb = Viewer.rgb((int) (110 - 70 * d), (int) (220 - 60 * d), (int) (210 - 30 * d)); }
                else { double d = Math.min(1, (sea - y) / 80); rgb = Viewer.rgb((int) (60 - 40 * d), (int) (120 - 70 * d), (int) (190 - 60 * d)); }
                img.setRGB(k, j, rgb);
            }
        });
        ImageIO.write(img, "png", new File(out, "atoll.png"));
        double cell = sc * sc;
        System.out.printf(Locale.ROOT, "picked %d: reef %.0f, lagoon %.0f, motu %.0f square blocks%n", pick, count[1] * cell, count[2] * cell, count[3] * cell);
    }
}
