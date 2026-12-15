package pochimod.tool;

import pochimod.geo.tree.HuangshanPine;
import pochimod.geo.tree.HuangshanPine.Part;
import pochimod.geo.tree.HuangshanPine.Pos;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/**
 * Trees seen from the side (top row of each pair) and from above (bottom row), for the L-16 shapes.
 * Usage: seed count out.png. Prints the farthest leaf from a log (leaves farther than 6 decay in the game).
 */
public final class TreeViewer {
    static final int S = 8, CELL = 26;

    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        int n = Integer.parseInt(a[1]);
        int cols = Math.min(n, 6), rows = (n + cols - 1) / cols;
        BufferedImage img = new BufferedImage(cols * CELL * S, rows * CELL * S * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(200, 222, 240));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        int worst = 0, logs = 0, leaves = 0;
        for (int i = 0; i < n; i++) {
            Map<Pos, Part> t = HuangshanPine.grow(seed * 31 + i);
            worst = Math.max(worst, farthestLeaf(t));
            for (Part p : t.values()) if (p == Part.LEAVES) leaves++; else logs++;
            int ox = (i % cols) * CELL * S, oy = (i / cols) * CELL * S * 2;
            g.setColor(new Color(120, 170, 90));
            g.fillRect(ox, oy + CELL * S - 2 * S, CELL * S, 2 * S);        // the ground
            g.setColor(new Color(235, 235, 225));
            g.fillRect(ox, oy + CELL * S, CELL * S, CELL * S);             // the top view's ground
            side(g, t, ox, oy);
            top(g, t, ox, oy + CELL * S);
            g.setColor(Color.GRAY);
            g.drawRect(ox, oy, CELL * S - 1, CELL * S * 2 - 1);
        }
        ImageIO.write(img, "png", new File(a[2]));
        System.out.printf("%d trees, logs %.1f, leaves %.1f per tree, farthest leaf from a log %d%n",
                n, logs / (double) n, leaves / (double) n, worst);
    }

    /** Looking along +z: x across, y up; nearer blocks (larger z) drawn last and lighter. */
    static void side(Graphics2D g, Map<Pos, Part> t, int ox, int oy) {
        t.entrySet().stream().sorted((p, q) -> Integer.compare(p.getKey().z(), q.getKey().z())).forEach(e -> {
            Pos p = e.getKey();
            int px = ox + (CELL / 2 + p.x()) * S, py = oy + (CELL - 3 - p.y()) * S;
            g.setColor(shade(e.getValue(), p.z()));
            g.fillRect(px, py, S, S);
        });
    }

    /** From above: the highest block of each column. */
    static void top(Graphics2D g, Map<Pos, Part> t, int ox, int oy) {
        t.entrySet().stream().sorted((p, q) -> Integer.compare(p.getKey().y(), q.getKey().y())).forEach(e -> {
            Pos p = e.getKey();
            int px = ox + (CELL / 2 + p.x()) * S, py = oy + (CELL / 2 + p.z()) * S;
            g.setColor(shade(e.getValue(), p.y() - 6));
            g.fillRect(px, py, S, S);
        });
    }

    static Color shade(Part part, int depth) {
        double k = Math.max(0.6, Math.min(1.25, 1 + depth * 0.06));
        Color c = part == Part.LEAVES ? new Color(40, 95, 50) : new Color(95, 65, 40);
        return new Color(clamp(c.getRed() * k), clamp(c.getGreen() * k), clamp(c.getBlue() * k));
    }

    static int clamp(double v) { return (int) Math.max(0, Math.min(255, v)); }

    /** Steps through leaves from the nearest log, as the game counts a leaf's distance. */
    static int farthestLeaf(Map<Pos, Part> t) {
        Map<Pos, Integer> d = new HashMap<>();
        ArrayDeque<Pos> q = new ArrayDeque<>();
        t.forEach((p, part) -> { if (part != Part.LEAVES) { d.put(p, 0); q.add(p); } });
        int[][] nb = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        while (!q.isEmpty()) {
            Pos p = q.poll();
            for (int[] o : nb) {
                Pos n = new Pos(p.x() + o[0], p.y() + o[1], p.z() + o[2]);
                if (t.get(n) == Part.LEAVES && !d.containsKey(n)) { d.put(n, d.get(p) + 1); q.add(n); }
            }
        }
        int worst = 0;
        for (var e : t.entrySet()) if (e.getValue() == Part.LEAVES) worst = Math.max(worst, d.getOrDefault(e.getKey(), 99));
        return worst;
    }
}
