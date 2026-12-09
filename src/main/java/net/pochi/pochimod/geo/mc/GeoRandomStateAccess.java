package net.pochi.pochimod.geo.mc;

import net.pochi.pochimod.geo.world.GeoWorld;

/** Implemented on RandomState by RandomStateMixin. Null when the noise settings do not use geo_field. */
public interface GeoRandomStateAccess {
    GeoWorld pochimod$geo();
}
