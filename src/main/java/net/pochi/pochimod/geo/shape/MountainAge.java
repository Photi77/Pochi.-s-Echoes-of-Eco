package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * The age of a mountain range (see docs/landforms/mountain_age.md). A range still being pushed up is high and
 * sharp (the Himalaya, the Alps); one whose plates stopped pressing long ago has been worn low and round (the
 * Appalachians, the Urals). Each convergent boundary (a pair of plates) gets an age from its own hash, so the
 * ranges of one world differ: about a quarter young, half middle-aged and unchanged, a quarter old.
 *
 * GeoMap's mountain term is height * uplift^1.25 * (0.28 + 0.72 * ridge). Here it is taken again with the
 * height scaled (young up to 1.25, old down to 0.6) and the crests reshaped (young: ridge^1.6, narrower crests and
 * deeper valleys between them; old: 0.3 + 0.4 ridge, worn low and round). Young ranges are raised less where the
 * ground is already near the top of the world, so that they do not end in flat lids, and the difference added, under the
 * same soft ceiling as GeoMap's so that young peaks do not hit the top of the world. Before rivers (stage A).
 */
public final class MountainAge implements ShapeModule {
    public static final String ID = "mountain_age";
    static final double YOUNG_HEIGHT = 0.25, OLD_HEIGHT = 0.45;

    private final double sea, base, relief, height;
    private final long seed;

    public MountainAge(HeightSource source) {
        GeoSettings g = source.settings();
        this.sea = g.seaLevel();
        this.base = g.landBase();
        this.relief = g.landRelief();
        this.height = g.mountainHeight();
        this.seed = Noise.hash(g.seed(), 131, 17);
    }

    /** -1 youngest .. 0 middle .. +1 oldest, for the belt whose frame has this angle. */
    public double age(double beltAngle) {
        double t = 2 * Noise.hash01(seed, Double.doubleToLongBits(beltAngle), 0) - 1;
        return Math.signum(t) * Noise.smoothstep(0.5, 1, Math.abs(t));
    }

    /** The age here, both belts counted where two meet. */
    public double age(GeoSample s) {
        double a = age(s.beltAngle());
        if (s.beltMix() > 0) a += s.beltMix() * (age(s.beltAngle2()) - a);
        return a;
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        double u = s.uplift();
        if (u <= 0 || s.y() <= sea) return s.y();
        double a = age(s);
        if (a == 0) return s.y();
        double r = s.ridge();
        double scale, crest;
        if (a < 0) {
            // raised less where the ground is already near the top: no flat lids under the soft ceiling
            double room = 1 - Noise.smoothstep(0.55, 0.85, (s.y() - base) / relief);
            scale = 1 - YOUNG_HEIGHT * a * room;
            crest = r + -a * (Math.pow(r, 1.6) - r);
        } else {
            scale = 1 - OLD_HEIGHT * a;
            crest = r + a * (0.3 + 0.4 * r - r);      // crests worn down: half the relief between them, lower
        }
        double before = height * Math.pow(u, 1.25) * (0.28 + 0.72 * r);
        double after = height * Math.pow(u, 1.25) * scale * (0.28 + 0.72 * crest);
        double w = Noise.smoothstep(sea, sea + 30, s.y());    // the coast stays where it is
        double e = raw((s.y() - base) / relief) + w * (after - before);
        return Math.max(base + ceiling(e) * relief, Math.min(s.y(), sea + 1));
    }

    /** GeoMap's soft ceiling. */
    static double ceiling(double e) {
        return e > 0.85 ? 0.85 + 0.15 * Math.tanh((e - 0.85) / 0.15) : e;
    }

    /** Its inverse (for heights at most the top). */
    static double raw(double e) {
        if (e <= 0.85) return e;
        double t = Math.min(0.995, (e - 0.85) / 0.15);
        return 0.85 + 0.15 * 0.5 * Math.log((1 + t) / (1 - t));
    }
}
