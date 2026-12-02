package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.shape.ShapeModule;

import java.util.List;

/** Every landform that exists. */
public final class Landforms {
    private Landforms() {}

    /** Before rivers (stage A). */
    public static final List<ShapeModule> SHAPES = List.of();

    /** After rivers (stage C), shaped by the world's settings. Each is off unless the settings list it. */
    public static List<LandformModule> modules(GeoConfig config) {
        return List.of(new Wulingyuan(config.wulingyuan()));
    }
}
