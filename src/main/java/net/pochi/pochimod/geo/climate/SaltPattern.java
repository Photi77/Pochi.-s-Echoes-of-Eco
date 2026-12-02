package net.pochi.pochimod.geo.climate;

import net.pochi.pochimod.geo.Noise;

/**
 * The honeycomb on a salt crust: real polygons are 1 to 2 m across, with ridges where the crust grows
 * fastest (Lasser et al. 2023). In blocks that would be noise, so the cells here are about CELL blocks
 * across: the nearest of a jittered grid of centres, with a ridge where two cells meet.
 */
public final class SaltPattern {
    private static final double CELL = 6;

    private SaltPattern() {}

    /** Whether block (x, z) lies on a ridge between two cells. */
    public static boolean ridge(long seed, int x, int z) {
        double px = (x + 0.5) / CELL, pz = (z + 0.5) / CELL;
        int cx = (int) Math.floor(px), cz = (int) Math.floor(pz);
        double d1 = Double.MAX_VALUE, d2 = Double.MAX_VALUE;
        for (int dz = -1; dz <= 1; dz++)
            for (int dx = -1; dx <= 1; dx++) {
                int gx = cx + dx, gz = cz + dz;
                // rows shifted by half a cell: the centres lie near a hexagonal lattice
                double ox = gx + 0.5 + ((gz & 1) == 0 ? 0.25 : -0.25) + 0.35 * (Noise.hash01(seed, gx, gz) - 0.5);
                double oz = gz + 0.5 + 0.35 * (Noise.hash01(seed + 1, gx, gz) - 0.5);
                double d = (px - ox) * (px - ox) + (pz - oz) * (pz - oz);
                if (d < d1) { d2 = d1; d1 = d; } else if (d < d2) d2 = d;
            }
        return Math.sqrt(d2) - Math.sqrt(d1) < 0.9 / CELL;
    }
}
