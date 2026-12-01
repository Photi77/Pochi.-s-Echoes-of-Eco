package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.shape.ShapeModule;

import java.util.List;

/** Every landform that exists. */
public final class Landforms {
    private Landforms() {}

    /** Before rivers (stage A). */
    public static final List<ShapeModule> SHAPES = List.of();

    /** After rivers (stage C). Each is off unless the world's GeoConfig lists it. */
    public static final List<LandformModule> MODULES = List.of();
}
