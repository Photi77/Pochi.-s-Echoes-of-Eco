package net.pochi.pochimod.geo.world;

import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * What the water pass does in one column, decided without Minecraft classes.
 *
 * The noise step builds the ground from a density that is sampled every 4 blocks and interpolated,
 * so a narrow channel can come out slightly filled in and its bank slightly too low, and caves can
 * open into the bed. The water pass therefore works per block:
 *   - fill:  fillFrom..fillTo becomes water (river, lake: whatever the noise put there; sea: only air)
 *   - clear: solid leftovers directly above a river or lake become air (up to clearTo)
 *   - seal:  open blocks in sealFrom..sealTo become solid: the bed under the water, and on dry
 *            columns the bank beside it. No water is left open to the side or to a cave below.
 *   - flow:  the top water block is marked for a fluid update where the surface steps down to a
 *            neighbour, so the 1-block steps of a sloping river become small cascades.
 *
 * @param kind     LAND for a bank, else the kind of water
 * @param fillFrom first water Y (inclusive)
 * @param fillTo   last water Y (inclusive) = floor(waterY); below fillFrom on banks
 * @param clearTo  last Y that may be cleared to air (inclusive)
 * @param sealFrom first Y that must be solid (inclusive)
 * @param sealTo   last Y that must be solid (inclusive)
 * @param flow     schedule a fluid update at (x, fillTo, z)
 */
public record WaterPlan(TerrainColumn.Kind kind, int fillFrom, int fillTo, int clearTo,
                        int sealFrom, int sealTo, boolean flow) {

    private static final int[][] N4 = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int BED = 3;             // thickness of the sealed bed

    public boolean hasWater() { return kind != TerrainColumn.Kind.LAND; }

    /** Plan for block column (x, z), or null if there is nothing to do. */
    public static WaterPlan of(GeoWorld w, int x, int z) {
        TerrainColumn t = w.column(x, z).terrain();
        return t.kind() == TerrainColumn.Kind.LAND ? bank(w, t, x, z) : water(w, t, x, z);
    }

    private static WaterPlan water(GeoWorld w, TerrainColumn t, int x, int z) {
        int top = top(t), bed = bed(t);
        if (top <= bed) return bank(w, t, x, z);
        if (t.kind() == TerrainColumn.Kind.OCEAN)
            return new WaterPlan(t.kind(), bed + 1, top, top, 0, -1, false);
        boolean river = t.kind() == TerrainColumn.Kind.RIVER;
        boolean flow = false;
        for (int[] d : N4) {
            if (top(w.column(x + d[0], z + d[1]).terrain()) < top) { flow = river; break; }
        }
        return new WaterPlan(t.kind(), bed + 1, top, top + (river ? 6 : 3), bed - BED + 1, bed, flow);
    }

    /** Dry column: must be solid beside the water of its neighbours. */
    private static WaterPlan bank(GeoWorld w, TerrainColumn t, int x, int z) {
        int from = Integer.MAX_VALUE, to = Integer.MIN_VALUE;
        for (int[] d : N4) {
            TerrainColumn n = w.column(x + d[0], z + d[1]).terrain();
            if (n.kind() == TerrainColumn.Kind.LAND || top(n) <= bed(n)) continue;
            from = Math.min(from, bed(n) + 1);
            to = Math.max(to, top(n));
        }
        return to < from ? null : new WaterPlan(TerrainColumn.Kind.LAND, 0, -1, -1, from, to, false);
    }

    /** Top water block, or top ground block where dry. */
    private static int top(TerrainColumn t) {
        return t.kind() == TerrainColumn.Kind.LAND ? bed(t) : (int) Math.floor(t.waterY());
    }

    private static int bed(TerrainColumn t) { return (int) Math.floor(t.terrainY()); }
}
