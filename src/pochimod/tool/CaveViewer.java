package pochimod.tool;

import pochimod.geo.Noise;
import pochimod.geo.cave.CrystalCave;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.shape.Stratovolcano;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Crystal caves under volcanoes (docs/landforms/rainbow_crystal.md).
 *
 * Usage: java -cp out/classes pochimod.tool.CaveViewer <seed> <pick> <out>
 * Counts the volcanoes and caves within 30000 blocks, then for the pick-th nearest cave writes plan.png
 * (seen from above: open space dark, crystal white, dripstone brown), passage.png (inside a passage),
 * crystals.png (inside the crystal room), and prints its size and what it is made of.
 */
public final class CaveViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        int pick = Integer.parseInt(a[1]);
        String out = a[2];
        new File(out).mkdirs();
        GeoWorld w = GeoWorld.of(seed, GeoConfig.defaults());
        CrystalCave caves = new CrystalCave(0.5);
        Set<Long> seen = new HashSet<>();
        List<CrystalCave.Cave> found = new ArrayList<>();
        int volcanoes = 0;
        for (int z = -30000; z <= 30000; z += 400)
            for (int x = -30000; x <= 30000; x += 400) {
                Stratovolcano.Cone v = w.volcano(x, z);
                if (v == null || !seen.add(v.seed())) continue;
                volcanoes++;
                CrystalCave.Cave c = caves.cave(v);
                if (c != null) found.add(c);
            }
        found.sort((p, q) -> Double.compare(Math.hypot(p.crystalRoom().x(), p.crystalRoom().z()), Math.hypot(q.crystalRoom().x(), q.crystalRoom().z())));
        System.out.printf("seed %d: %d volcanoes, %d crystal caves within 30000 blocks%n", seed, volcanoes, found.size());
        CrystalCave.Cave c = found.get(pick);
        int nx = c.maxX() - c.minX() + 1, nz = c.maxZ() - c.minZ() + 1;
        long[] count = new long[7];
        int[] top = new int[nx * nz];
        long t0 = System.nanoTime();
        for (int z = 0; z < nz; z++)
            for (int x = 0; x < nx; x++)
                for (int y = c.maxY(); y >= c.minY(); y--) {
                    int k = CrystalCave.at(c, c.minX() + x, y, c.minZ() + z);
                    count[k]++;
                    if (top[z * nx + x] == 0 && k != 0 && k != CrystalCave.LINING) top[z * nx + x] = k;
                }
        double secs = (System.nanoTime() - t0) / 1e9;
        long blocks = (long) nx * nz * (c.maxY() - c.minY() + 1);
        System.out.printf("cave by the crystal room at %.0f, %.0f, Y %.0f: %d x %d x %d blocks, %d rooms, %d passages%n",
                c.crystalRoom().x(), c.crystalRoom().z(), c.crystalRoom().y(), nx, c.maxY() - c.minY() + 1, nz, c.rooms().size(), c.passages().size());
        System.out.printf("air %d, crystal %d, dripstone %d (tips %d), limestone lining %d; %d crystals; %.0f ns per block%n",
                count[CrystalCave.AIR], count[CrystalCave.CRYSTAL], count[CrystalCave.DRIP] + count[CrystalCave.TIP_DOWN] + count[CrystalCave.TIP_UP],
                count[CrystalCave.TIP_DOWN] + count[CrystalCave.TIP_UP], count[CrystalCave.LINING], c.beams().size(), secs * 1e9 / blocks);

        BufferedImage plan = new BufferedImage(nx * 3, nz * 3, BufferedImage.TYPE_INT_RGB);
        for (int z = 0; z < nz; z++)
            for (int x = 0; x < nx; x++) {
                int k = top[z * nx + x];
                int col = k == CrystalCave.CRYSTAL ? 0xece6d6 : k == CrystalCave.AIR ? 0x24242c : k >= CrystalCave.DRIP ? 0x9a7a5a : 0x6a6660;
                for (int q = 0; q < 9; q++) plan.setRGB(x * 3 + q % 3, z * 3 + q / 3, col);
            }
        ImageIO.write(plan, "png", new File(out, "plan.png"));

        // inside a passage: the most open point along the first one, looking along it
        CrystalCave.Passage p = c.passages().get(0);
        int best = -1, bi = 2;
        for (int i = 2; i < p.xs().length - 2; i++) {
            int r = clearance(c, p.xs()[i], p.ys()[i], p.zs()[i]);
            if (r > best) { best = r; bi = i; }
        }
        double dx = p.xs()[bi + 2] - p.xs()[bi], dz = p.zs()[bi + 2] - p.zs()[bi];
        render(c, p.xs()[bi], p.ys()[bi], p.zs()[bi], dx, -0.05 * Math.hypot(dx, dz), dz, new File(out, "passage.png"));
        // inside the crystal room: from near one end, looking across it
        CrystalCave.Room r = c.crystalRoom();
        double ex = r.x() - Math.cos(r.angle()) * r.rx() * 0.6, ez = r.z() - Math.sin(r.angle()) * r.rx() * 0.6;
        double ey = r.y() + 1;
        for (int k = 0; k < 40 && clearance(c, ex, ey, ez) < 2; k++) { ex += Math.cos(r.angle()); ez += Math.sin(r.angle()); }
        render(c, ex, ey, ez, Math.cos(r.angle()), -0.1, Math.sin(r.angle()), new File(out, "crystals.png"));
    }

    private static int clearance(CrystalCave.Cave c, double x, double y, double z) {
        for (int r = 1; r <= 6; r++)
            for (int q = 0; q < 27; q++)
                if (CrystalCave.at(c, (int) Math.floor(x + (q % 3 - 1) * r), (int) Math.floor(y + (q / 3 % 3 - 1) * r),
                        (int) Math.floor(z + (q / 9 - 1) * r)) != CrystalCave.AIR) return r - 1;
        return 6;
    }

    /** Steps through the voxels from the eye; limestone grey, dripstone brown, crystal milky white, shaded by face and distance. */
    private static void render(CrystalCave.Cave c, double ex, double ey, double ez, double fx, double fy, double fz, File f) throws Exception {
        int W = 1200, H = 800;
        double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
        fx /= fl; fy /= fl; fz /= fl;
        double rx = -fz, rz = fx, rl = Math.hypot(rx, rz);
        rx /= rl; rz /= rl;
        double ux = -fy * rz, uy = fz * rx - fx * rz, uz = fy * rx;
        double fov = Math.tan(Math.toRadians(75) / 2);
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int py = 0; py < H; py++)
            for (int px = 0; px < W; px++) {
                double sx = (2.0 * px / W - 1) * fov * W / H, sy = (1 - 2.0 * py / H) * fov;
                double dx = fx + sx * rx + sy * ux, dy = fy + sy * uy, dz = fz + sx * rz + sy * uz;
                double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
                dx /= dl; dy /= dl; dz /= dl;
                int x = (int) Math.floor(ex), y = (int) Math.floor(ey), z = (int) Math.floor(ez);
                int stx = dx > 0 ? 1 : -1, sty = dy > 0 ? 1 : -1, stz = dz > 0 ? 1 : -1;
                double tdx = Math.abs(1 / dx), tdy = Math.abs(1 / dy), tdz = Math.abs(1 / dz);
                double tx = (dx > 0 ? x + 1 - ex : ex - x) * tdx, ty = (dy > 0 ? y + 1 - ey : ey - y) * tdy, tz = (dz > 0 ? z + 1 - ez : ez - z) * tdz;
                int face = 0, col = 0x101014;
                double dist = 0;
                for (int s = 0; s < 400; s++) {
                    if (tx < ty && tx < tz) { x += stx; dist = tx; tx += tdx; face = 0; }
                    else if (ty < tz) { y += sty; dist = ty; ty += tdy; face = 1; }
                    else { z += stz; dist = tz; tz += tdz; face = 2; }
                    int k = CrystalCave.at(c, x, y, z);
                    if (k == CrystalCave.AIR) continue;
                    double shade = (face == 1 ? (sty < 0 ? 1.0 : 0.6) : face == 0 ? 0.82 : 0.7) * Math.max(0.2, 1 - dist / 60);
                    int base;
                    if (k == CrystalCave.CRYSTAL) base = 0xece6d6;
                    else if (k >= CrystalCave.DRIP) base = k == CrystalCave.DRIP ? 0x8c6c50 : 0xa08060;
                    else { int g = 150 + (int) (24 * Noise.hash01(5, x * 31L + z, y)); base = (g << 16) | ((g - 4) << 8) | (g - 14); }
                    col = (int) (((base >> 16) & 255) * shade) << 16 | (int) (((base >> 8) & 255) * shade) << 8 | (int) ((base & 255) * shade);
                    break;
                }
                img.setRGB(px, py, col);
            }
        ImageIO.write(img, "png", f);
    }
}
