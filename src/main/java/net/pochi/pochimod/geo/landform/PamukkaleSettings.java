package net.pochi.pochimod.geo.landform;

/**
 * Size of travertine terraces in one world.
 *
 * @param lengthMin least length of the terraced slope, from the spring downhill
 * @param lengthMax greatest length
 * @param widthMax  greatest half width of the fan
 * @param step      mean height of one terrace
 * @param laneMin   least width of a lane of pools down the slope (walls included)
 * @param laneMax   greatest width of a lane
 * @param poolMin   least length of a pool along the slope (its dam included)
 * @param poolMax   greatest length of a pool
 */
public record PamukkaleSettings(double lengthMin, double lengthMax, double widthMax, double step,
                                double laneMin, double laneMax, double poolMin, double poolMax) {
    public static PamukkaleSettings defaults() { return new PamukkaleSettings(200, 340, 110, 4, 8, 16, 6, 11); }
}
