package net.pochi.pochimod.geo;

/**
 * All tunable numbers in one place. Distances are in blocks, heights are Minecraft Y.
 * In the mod these would come from a config / datapack constant, like Tectonic's __constants.
 */
public record GeoSettings(
        long seed,
        int seaLevel,           // Y of the sea surface
        int maxY,               // highest possible terrain Y (top of the build height)
        int oceanFloorY,        // Y of the deepest ocean floor
        double plateSize,       // average tectonic plate diameter
        double continentalFraction, // share of plates that carry continental crust
        double shelfWidth,      // width of the continental/oceanic crust transition
        double coastNoise,      // how ragged the coastline is (0 = follows plates exactly)
        double warpStrength,    // domain-warp distance, makes plate edges organic
        double beltWidth,       // half-width of a mountain belt at a convergent boundary
        double ridgeScale,      // spacing of parallel ridges inside a belt
        double mountainHeight,  // relative height of mountains (1.0 = can reach maxY)
        double lowlandRise,     // how much inland plains rise above the coast (relative)
        double hillAmount       // small rolling hills on land (relative)
) {
    public static GeoSettings defaults(long seed) {
        return new GeoSettings(
                seed,
                63,
                639,
                -10,
                6400,
                0.42,
                650,
                0.75,
                1100,
                700,
                380,
                0.92,
                0.07,
                0.035
        );
    }

    public double landRelief() { return maxY - seaLevel; }
    public double oceanDepth() { return seaLevel - oceanFloorY; }
}
