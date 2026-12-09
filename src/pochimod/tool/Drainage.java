package pochimod.tool;

import java.util.PriorityQueue;

/**
 * Diagnostic only: "if rain fell on this heightmap, where would water go?"
 *
 * Priority-flood (Barnes et al. 2014) from the ocean and the map border fills every
 * closed depression and gives each cell a receiver, so all water reaches an outlet.
 * Flow accumulation then counts the upstream area of each cell.
 *
 * Big accumulation lines show where real rivers would form; large filled areas show
 * basins with no outlet (lakes) — a mountain model that makes many of these is not
 * shaped like real eroded terrain. Step 2 will build actual rivers; this is the check.
 */
public final class Drainage {
    public final int w, h;
    public final double[] filled;   // height after depression filling
    public final int[] receiver;    // index of downstream cell, -1 for outlets
    public final double[] area;     // upstream area in cells (including itself)

    public Drainage(double[] height, int w, int h, double seaLevel) {
        this.w = w;
        this.h = h;
        int n = w * h;
        filled = new double[n];
        receiver = new int[n];
        area = new double[n];
        boolean[] done = new boolean[n];
        int[] order = new int[n];
        int ord = 0;

        PriorityQueue<long[]> pq = new PriorityQueue<>((p, q) -> Double.compare(Double.longBitsToDouble(p[0]), Double.longBitsToDouble(q[0])));
        for (int i = 0; i < n; i++) {
            int x = i % w, y = i / w;
            boolean border = x == 0 || y == 0 || x == w - 1 || y == h - 1;
            if (border || height[i] <= seaLevel) {
                filled[i] = height[i];
                receiver[i] = -1;
                done[i] = true;
                pq.add(new long[]{Double.doubleToLongBits(height[i]), i});
            }
        }
        final double eps = 1e-3;
        while (!pq.isEmpty()) {
            int c = (int) pq.poll()[1];
            order[ord++] = c;
            int cx = c % w, cy = c / w;
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) continue;
                    int x = cx + dx, y = cy + dy;
                    if (x < 0 || y < 0 || x >= w || y >= h) continue;
                    int k = y * w + x;
                    if (done[k]) continue;
                    done[k] = true;
                    filled[k] = Math.max(height[k], filled[c] + eps);
                    receiver[k] = c;
                    pq.add(new long[]{Double.doubleToLongBits(filled[k]), k});
                }
            }
        }
        // accumulate from the highest (last processed) to the lowest
        for (int i = 0; i < n; i++) area[i] = 1;
        for (int i = ord - 1; i >= 0; i--) {
            int c = order[i];
            int r = receiver[c];
            if (r >= 0) area[r] += area[c];
        }
    }
}
