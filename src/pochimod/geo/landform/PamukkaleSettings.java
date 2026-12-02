package pochimod.geo.landform;

/**
 * Size of travertine terraces in one world.
 *
 * @param lengthMin least length of the terraced slope, from the spring downhill
 * @param lengthMax greatest length
 * @param widthMax  greatest half width of the fan
 * @param step      mean height of one terrace
 * @param tread     mean length of one terrace along the slope
 */
public record PamukkaleSettings(double lengthMin, double lengthMax, double widthMax, double step, double tread) {
    public static PamukkaleSettings defaults() { return new PamukkaleSettings(200, 340, 110, 4, 10); }
}
