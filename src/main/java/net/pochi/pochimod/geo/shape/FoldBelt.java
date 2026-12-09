package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * Fold mountains (see docs/landforms/fold.md), after the Valley and Ridge of the Appalachians and the Zagros:
 * where plates press together, the layers of rock buckle into long parallel folds; the hard layers stand as long
 * even ridges, the soft ones between are worn into valleys, and where a fold dies out along its length the ridge
 * ends in a rounded nose.
 *
 * In the mountain belts (GeoMap's uplift), the ridged noise of the crests is replaced in part by such a fold
 * pattern across the belt (GeoSample's beltSide), its wavelength changing slowly along the belt. Before rivers
 * (stage A), so that the rivers follow the valleys between the folds and break through the ridges in gaps.
 */
public final class FoldBelt implements ShapeModule {
    public static final String ID = "fold_mountains";
    private static final double WAVE = 480;           // distance between fold crests (+-20 %)
    private static final double SHARE = 0.7;         // how much of the crests is the fold pattern, the rest the old noise

    private final double sea, relief, height;
    private final long seed;

    public FoldBelt(HeightSource base) {
        GeoSettings g = base.settings();
        this.sea = g.seaLevel();
        this.relief = g.landRelief();
        this.height = g.mountainHeight();
        this.seed = Noise.hash(g.seed(), 109, 31);
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        double u = s.uplift();
        if (u < 0.08 || s.y() < sea + 5) return s.y();
        double w = Noise.smoothstep(0.08, 0.3, u);
        double fold = fold(x, z, s.beltSide(), s.beltAngle());
        // where two belts meet, both count, so that nothing jumps where the stronger one changes
        if (s.beltMix() > 0) fold += s.beltMix() * (fold(x, z, s.beltSide2(), s.beltAngle2()) - fold);
        double crest = SHARE * fold + (1 - SHARE) * s.ridge();
        double de = height * Math.pow(u, 1.25) * 0.72 * (crest - s.ridge()) * w;
        return s.y() + de * relief;
    }

    /** The fold pattern of one belt: side the distance across it, angle the way across. */
    private double fold(double x, double z, double side, double angle) {
        double ca = Math.cos(angle), sa = Math.sin(angle);
        double along = -x * sa + z * ca;
        double across = side + 40 * Noise.fbm(seed, along / 800.0, 0.5, 2);
        double wave = WAVE * (0.8 + 0.4 * (0.5 + 0.5 * Noise.fbm(seed + 1, along / 3000.0, 0.5, 2)));
        double phase = across / wave;
        double fold = Math.pow(0.5 + 0.5 * Math.cos(2 * Math.PI * phase), 2.2);   // narrow ridges, broad valleys
        // the folds die out along their length and the next ones take over: ridges end in noses
        return fold * Noise.smoothstep(-0.35, 0.25, Noise.fbm(seed + 2, along / 1600.0, phase * 0.3, 2));
    }
}
