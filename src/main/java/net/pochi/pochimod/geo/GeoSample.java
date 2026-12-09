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
 * @param vx         velocity of the plate this column belongs to (x); not part of y
 * @param vz         ... and z
 * @param trench     0..1 ocean trench: a narrow strip on the sinking plate along a subduction zone; not part of y
 * @param fault      0..1 nearness to a transform fault (plates sliding past each other), over a wide band; not part of y
 * @param faultSide  signed distance to that fault (blocks); its sign says on which plate the column is
 * @param faultAngle direction (radians) in which the plate on the + side moves along the fault
 * @param age        0..1 age of the ocean floor: 0 at a spreading ridge of its plate, 1 far from every one; 1 on continents; not part of y
 * @param hills      the part of the normalized elevation that the rolling hills of land add (it is part of y)
 * @param lowland    the part that the rise of the land inland from the coast adds (it is part of y)
 * @param riftLand   0..~1 like rift, but only from boundaries where two continents part (continental rifts); not part of y
 * @param riftSide   signed distance (blocks) to the axis of the strongest of those near here; its sign is the
 *                   same all along that boundary; not part of y
 * @param riftAngle  direction (radians) across that boundary, toward the + side; not part of y
 * @param riftSide2  the same for the second strongest (where two meet)
 * @param riftAngle2 ... and its direction
 * @param beltSide   signed distance (blocks) to the strongest convergent boundary near here (mountain belt), its sign
 *                   the same all along it; not part of y
 * @param beltAngle  direction (radians) across that boundary, toward the + side; not part of y
 * @param beltSide2  the same for the second strongest convergent boundary (where two meet)
 * @param beltAngle2 ... and its direction
 * @param beltMix    0..0.5, how much the second counts (as riftMix)
 * @param riftMix    0..0.5, how much the second counts: 0.5 where the two are as strong, so that nothing
 *                   jumps where the strongest changes; not part of y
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
        double arc,
        double vx,
        double vz,
        double trench,
        double fault,
        double faultSide,
        double faultAngle,
        double age,
        double hills,
        double lowland,
        double riftLand,
        double riftSide,
        double riftAngle,
        double riftSide2,
        double riftAngle2,
        double riftMix,
        double beltSide,
        double beltAngle,
        double beltSide2,
        double beltAngle2,
        double beltMix
) {
    /** Above sea level. (Island arcs can be land on oceanic crust.) */
    public boolean isLand() { return elevation > 0; }
}
