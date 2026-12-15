package net.pochi.pochimod.geo.climate;

import net.pochi.pochimod.geo.Noise;

/**
 * What the ground is at the surface, from how warm it is at its height and how steep it is
 * (docs/landforms/alpine.md): soil as before, bare rock, or snow.
 *
 *   above the snow line  snow; rock where it is too steep for snow to lie
 *   above the tree line  alpine meadow (soil); rock where it is steep
 *   below                soil; rock only on cliffs
 *
 * The warmth is the climate field's at that height (ClimateField.seaWarmth - height above the sea / 300), so the
 * lines lie low in the cold belts and high in the warm ones. Slopes are in blocks per block as the world has them.
 */
public final class AlpineGround {
    private AlpineGround() {}

    public enum Ground { SOIL, ROCK, SNOW }

    /** Snow lies where the warmth at the height of the ground is below this. */
    public static final double SNOW_LINE = -1.0;
    /** The tree line: where the warmth is below this, no trees grow (alpine meadow and rock). */
    public static final double TREE_LINE = -0.8;
    /** Snow slides off slopes steeper than this. */
    public static final double SNOW_SLOPE = 1.7;
    /** Above the tree line, soil is thin: rock from this slope on. */
    public static final double ALPINE_SLOPE = 0.9;
    /** Below it, only cliffs are bare. */
    public static final double CLIFF_SLOPE = 1.6;

    /** The ground for a warmth at the height of the ground (with its fringe noise added) and a slope. */
    public static Ground of(double warmth, double slope) {
        if (warmth < SNOW_LINE) return slope > SNOW_SLOPE ? Ground.ROCK : Ground.SNOW;
        if (warmth < TREE_LINE) return slope > ALPINE_SLOPE ? Ground.ROCK : Ground.SOIL;
        return slope > CLIFF_SLOPE ? Ground.ROCK : Ground.SOIL;
    }

    /** Whether this warmth lies above the tree line, where no trees grow. */
    public static boolean aboveTreeLine(double warmth) { return warmth < TREE_LINE; }
    /** Rock beds on bare mountain faces: 0 stone, 1 andesite, 2 tuff, 3 deepslate. */
    public static final int STONE = 0, ANDESITE = 1, TUFF = 2, DEEPSLATE = 3;
    /** Beds are made of units this thick; neighbouring units of the same rock join into thicker beds. */
    static final int BED = 3;

    /**
     * The bed at block (x, y, z) on a bare face (docs/landforms/strata.md). The beds lie almost level, gently
     * warped over about 1500 blocks (up to about 5 degrees), so that the same band runs along a whole face and
     * across the valley to the next one, and each unit's rock comes from its own hash: about 45 % stone,
     * 30 % andesite, 15 % tuff, 10 % deepslate.
     */
    public static int bed(long seed, int x, int y, int z) {
        double warp = 60 * Noise.fbm(seed ^ 0x53545241L, x / 1500.0, z / 1500.0, 2);
        long unit = (long) Math.floor((y + warp) / BED);
        double h = Noise.hash01(seed ^ 0x424544L, unit, 0);
        return h < 0.45 ? STONE : h < 0.75 ? ANDESITE : h < 0.9 ? TUFF : DEEPSLATE;
    }
}
