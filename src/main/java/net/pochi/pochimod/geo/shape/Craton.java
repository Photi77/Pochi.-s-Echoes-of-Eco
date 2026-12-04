package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * Old stable continental interiors (cratons and shields, see docs/landforms/craton.md). Far from every
 * plate edge nothing has raised the land for a very long time: it has been worn down to a low, flat
 * surface (the Canadian Shield: 300 to 600 m high, the bedrock relief only 50 to 60 m).
 *
 * GeoMap gives how much the rolling hills and the rise inland add to the ground (GeoSample.hills,
 * lowland). Where a continental plate is far from all its edges and nothing has uplifted it, both are
 * moved a share of the way to one even level, fading in from about two
 * thirds of that distance: a low, flat plateau. Land stays land.
 */
public final class Craton implements ShapeModule {
    public static final String ID = "craton";

    private final CratonSettings set;
    private final double reach, relief, sea, level;
    private final long seed;

    public Craton(HeightSource base, CratonSettings settings) {
        GeoSettings g = base.settings();
        this.set = settings;
        this.reach = Math.max(g.beltWidth() * 3.0, g.shelfWidth() * 1.2);   // where GeoMap stops measuring the distance to an edge
        this.relief = g.landRelief();
        this.sea = g.seaLevel();
        this.seed = g.seed() * 31 + 0x5CA1AB1EL;
        // the even level the hills and rise are worn to: a share of what they come to at most
        this.level = settings.level() * (g.lowlandRise() + g.hillAmount());
    }

    /**
     * 0 near plate edges and on mountains, 1 in the middle of a continental plate. The distance to the edges
     * is moved by a slow noise (a share `wobble` of the reach), so that the outline wanders instead of
     * following the straight plate edges.
     */
    public double craton(double x, double z, GeoSample s) {
        if (!s.continental()) return 0;
        double t = s.edgeDist() / reach + set.wobble() * Noise.fbm(seed, x / reach, z / reach, 4);
        return Noise.smoothstep(0.6, 0.98, t) * (1 - Noise.smoothstep(0.02, 0.12, s.uplift()));
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        if (s.lowland() <= 0) return s.y();
        double k = craton(x, z, s);
        if (k <= 0) return s.y();
        double y = s.y() + set.flatten() * k * (level - s.hills() - s.lowland()) * relief;
        return s.y() > sea + 1 ? Math.max(y, sea + 1) : y;
    }
}
