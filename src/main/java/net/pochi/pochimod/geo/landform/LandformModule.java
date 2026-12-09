package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * A small-scale landform (pillars, mesas, ...) added on dry land after rivers are carved.
 * Implementations must be pure functions of their arguments.
 */
public interface LandformModule {
    /** Key in the world's settings; never change it once worlds use it. */
    String id();

    /** Of two overlapping sites the one with the higher priority stays. */
    int priority();

    /** Sites are searched once per square of this size. */
    int spacing();

    /** Largest radius any site may have; at most spacing. */
    int maxRadius();

    /**
     * Site at (x, z), or null if none may stand here; its radius is at most maxRadius. Uses the ground before rivers only:
     * asking for rivers here would compute drainage tiles far away from the player.
     */
    Site site(HeightSource ground, double x, double z, long seed);

    /** Height at a dry column inside the site, or null to leave it alone. */
    LandformColumn column(Site site, double x, double z, TerrainColumn t);

    /** Called once with the ground that sites are chosen from, for modules that look around a site. */
    default void bind(HeightSource ground) {}

    /**
     * Called once with the world's climate, when it has one, before any site is asked for. A module that
     * needs a climate has no sites without it.
     */
    default void bindClimate(net.pochi.pochimod.geo.climate.ClimateField climate) {}
}
