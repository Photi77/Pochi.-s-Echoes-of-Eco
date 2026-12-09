package net.pochi.pochimod.geo.shape;

/**
 * Canyons cut through raised plateaus in one world (docs/landforms/canyon.md).
 *
 * @param radius  half width of the plateau across the canyon (blocks); along it, 1.4 times this
 * @param height  how far the plateau is raised, which is also how deep the canyon is
 * @param width   half width of the canyon from rim to rim
 * @param aridity at least this dry (climate field) at the centre
 */
public record CanyonSettings(double radius, double height, double width, double aridity) {
    public static CanyonSettings defaults() { return new CanyonSettings(2800, 150, 600, 0.55); }
}
