package net.pochi.pochimod.geo.world;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.config.GeoConfig;

/**
 * A small shaded map of the plates and mountains of a world for the creation screen: only the first step
 * (GeoMap), without rivers or landforms, so that it takes well under a second.
 */
public final class GeoPreview {
    private GeoPreview() {}

    /**
     * @param size  pixels on a side
     * @param scale blocks per pixel; the map is centred on (0, 0)
     * @return ARGB pixels, row by row; null if interrupted (the settings changed meanwhile)
     */
    public static int[] render(long seed, GeoConfig config, int size, double scale) {
        GeoSettings gs = config.geo().withSeed(seed);
        GeoMap map = new GeoMap(gs);
        double[] y = new double[(size + 1) * (size + 1)];
        for (int j = 0; j <= size; j++) {
            if (Thread.currentThread().isInterrupted()) return null;
            for (int i = 0; i <= size; i++)
                y[j * (size + 1) + i] = map.sample((i - size / 2.0) * scale, (j - size / 2.0) * scale).y();
        }
        int sea = gs.seaLevel();
        int[] out = new int[size * size];
        for (int j = 0; j < size; j++)
            for (int i = 0; i < size; i++) {
                double h = y[j * (size + 1) + i];
                double dx = y[j * (size + 1) + i + 1] - h, dz = y[(j + 1) * (size + 1) + i] - h;
                double shade = Math.max(0.55, Math.min(1.25, 1 - (dx + dz) / scale * 6));
                out[j * size + i] = colour(h, sea, shade);
            }
        return out;
    }

    private static int colour(double y, int sea, double shade) {
        double r, g, b;
        if (y < sea) {
            double d = Math.min(1, (sea - y) / 80);                       // shallow shelf .. deep ocean
            r = 70 - 50 * d; g = 140 - 90 * d; b = 200 - 70 * d;
            shade = 1;
        } else {
            double h = y - sea;
            if (h < 4) { r = 220; g = 205; b = 150; }                     // beach
            else if (h < 60) { double t = h / 60; r = 90 + 60 * t; g = 150 - 10 * t; b = 70 - 10 * t; }
            else if (h < 160) { double t = (h - 60) / 100; r = 150 - 30 * t; g = 140 - 40 * t; b = 60 + 30 * t; }
            else if (h < 260) { double t = (h - 160) / 100; r = 120 + 60 * t; g = 100 + 80 * t; b = 90 + 90 * t; }
            else { r = 240; g = 240; b = 245; }                           // snow
        }
        int ri = clamp(r * shade), gi = clamp(g * shade), bi = clamp(b * shade);
        return 0xFF000000 | ri << 16 | gi << 8 | bi;
    }

    private static int clamp(double v) { return (int) Math.max(0, Math.min(255, v)); }
}
