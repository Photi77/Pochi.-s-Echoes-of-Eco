package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;

import java.util.List;

/** The ground with every shape module applied, in list order. */
public final class ShapedTerrain implements HeightSource {
    private final HeightSource base;
    private final List<ShapeModule> modules;

    private ShapedTerrain(HeightSource base, List<ShapeModule> modules) {
        this.base = base;
        this.modules = List.copyOf(modules);
    }

    /** The base itself when there is nothing to apply. */
    public static HeightSource of(HeightSource base, List<ShapeModule> modules) {
        return modules.isEmpty() ? base : new ShapedTerrain(base, modules);
    }

    @Override
    public GeoSettings settings() { return base.settings(); }

    @Override
    public GeoSample sample(double x, double z) {
        GeoSample s = base.sample(x, z);
        for (ShapeModule m : modules) {
            double y = Math.min(m.height(x, z, s), settings().maxY());
            if (y != s.y()) s = withY(s, y);
        }
        return s;
    }

    private GeoSample withY(GeoSample s, double y) {
        GeoSettings g = settings();
        double h = y - g.landBase();
        double e = h >= 0 ? h / g.landRelief() : h / g.oceanDepth();
        return new GeoSample(y, e, s.crust(), s.plateId(), s.continental(), s.edgeDist(), s.uplift(), s.rift(), s.ridge(), s.arc(), s.vx(), s.vz(), s.trench(),
                s.fault(), s.faultSide(), s.faultAngle(), s.age(), s.hills(), s.lowland(), s.riftLand(), s.riftSide(), s.riftAngle(),
                s.riftSide2(), s.riftAngle2(), s.riftMix(), s.beltSide(), s.beltAngle(),
                s.beltSide2(), s.beltAngle2(), s.beltMix());
    }
}
