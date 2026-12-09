package net.pochi.pochimod.geo.landform;

/**
 * One place where a landform stands.
 *
 * @param radius nothing beyond this distance from the centre is changed
 * @param level  height that the landform builds on, chosen when the site was found
 * @param seed   random seed of this site; everything about its shape derives from it
 */
public record Site(double x, double z, double radius, long seed, double level) {
    boolean overlaps(Site o) { return distance(o.x, o.z) < radius + o.radius; }

    public double distance(double px, double pz) { return Math.hypot(px - x, pz - z); }
}
