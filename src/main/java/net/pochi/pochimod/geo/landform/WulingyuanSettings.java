package net.pochi.pochimod.geo.landform;

/**
 * Numbers of the Wulingyuan landform that a world may set (geo.json, names "wulingyuan.*").
 *
 * @param riseMin      lowest plateau above the mean ground of its site
 * @param riseMax      highest plateau above the mean ground of its site
 * @param radiusMin    smallest site
 * @param radiusMax    largest site
 * @param jointSpacing mean distance between the main joints; the cross joints are 12 % closer
 */
public record WulingyuanSettings(double riseMin, double riseMax, double radiusMin, double radiusMax, double jointSpacing) {
    public static WulingyuanSettings defaults() { return new WulingyuanSettings(90, 150, 400, 600, 34); }
}
