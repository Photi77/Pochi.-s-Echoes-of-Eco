package net.pochi.pochimod.geo;

/**
 * Everything GeoMap knows about one (x, z) column.
 *
 * @param y          terrain surface height (Minecraft Y, not rounded)
 * @param elevation  normalized elevation: 0 = coast, 1 = maxY, -1 = deepest ocean floor
 * @param crust      continental-ness after coastline noise; > 0 is land
 * @param plateId    id of the plate this column belongs to
 * @param continental whether that plate carries continental crust
 * @param edgeDist   distance (blocks) to the nearest plate boundary
 * @param uplift     0..~1 tectonic uplift from convergent boundaries
 * @param rift       0..~1 subsidence from divergent boundaries
 * @param ridge      0..~1 ridge-noise contribution of mountain belts
 * @param arc        0..1 volcanic arc: a strip inland of subduction zones and beside island arcs; not part of y
 */
public record GeoSample(
        double y,
        double elevation,
        double crust,
        long plateId,
        boolean continental,
        double edgeDist,
        double uplift,
        double rift,
        double ridge,
        double arc
) {
    /** Above sea level. (Island arcs can be land on oceanic crust.) */
    public boolean isLand() { return elevation > 0; }
}
