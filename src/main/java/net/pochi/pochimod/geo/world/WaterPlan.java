package net.pochi.pochimod.geo.world;

import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * Which blocks of a column become river / lake water, decided without Minecraft classes.
 *
 * The noise step builds the ground from a density that is sampled every 4 blocks and interpolated,
 * so a 5-block channel can come out slightly filled in. The water pass therefore works per block:
 *   - fill:  floor(terrainY)+1 .. floor(waterY) becomes water (whatever the noise put there)
 *   - clear: solid leftovers directly above the water inside the channel become air (up to clearTo)
 *   - flow:  the top water block is marked for a fluid update where the surface steps down to a
 *            neighbour, so the 1-block steps of a sloping river become small cascades.
 *
 * @param fillFrom first water Y (inclusive)
 * @param fillTo   last water Y (inclusive) = floor(waterY)
 * @param clearTo  last Y that may be cleared to air (inclusive)
 * @param flow     schedule a fluid update at (x, fillTo, z)
 */
public record WaterPlan(int fillFrom, int fillTo, int clearTo, boolean flow) {

    private static final int[][] N4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    /** Plan for block column (x, z), or null if it holds no river or lake water. */
    public static WaterPlan of(GeoWorld w, int x, int z) {
        TerrainColumn t = w.column(x, z).terrain();
        if (t.kind() != TerrainColumn.Kind.RIVER && t.kind() != TerrainColumn.Kind.LAKE) return null;
        int top = (int) Math.floor(t.waterY());
        int bed = (int) Math.floor(t.terrainY());
        if (top <= bed) return null;
        boolean river = t.kind() == TerrainColumn.Kind.RIVER;
        boolean flow = false;
        if (river) {
            for (int[] d : N4) {
                TerrainColumn n = w.column(x + d[0], z + d[1]).terrain();
                boolean wet = n.kind() == TerrainColumn.Kind.RIVER || n.kind() == TerrainColumn.Kind.LAKE
                        || n.kind() == TerrainColumn.Kind.OCEAN;
                int nTop = wet ? (int) Math.floor(n.waterY()) : (int) Math.floor(n.terrainY());
                if (nTop < top) { flow = true; break; }
            }
        }
        return new WaterPlan(bed + 1, top, top + (river ? 6 : 3), flow);
    }
}
