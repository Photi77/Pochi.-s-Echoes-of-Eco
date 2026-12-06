package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.river.TerrainColumn;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Places the sites of all landform modules and answers which one shapes a column.
 *
 * Each module has at most one candidate per grid square. A candidate stands only if no overlapping
 * candidate outranks it, whether or not that one stands itself. This needs the neighbourhood only, so
 * the result never depends on the order in which places are asked for.
 */
public final class LandformLayer {
    private static final int MAX_CACHED = 1 << 16;

    /** A module that is switched on in this world. */
    private record Entry(LandformModule module, double chance, long salt) {}

    private record Cell(int entry, long cx, long cz) {}

    private record Candidate(Cell cell, Site site, int priority) {
        boolean outranks(Candidate o) {
            if (priority != o.priority) return priority > o.priority;
            if (site.seed() != o.site.seed()) return site.seed() > o.site.seed();
            if (cell.entry != o.cell.entry) return cell.entry < o.cell.entry;
            return cell.cx != o.cell.cx ? cell.cx < o.cell.cx : cell.cz < o.cell.cz;
        }
    }

    private final HeightSource ground;
    private final List<Entry> entries = new ArrayList<>();
    private final ConcurrentHashMap<Cell, Optional<Candidate>> candidates = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Cell, Optional<Candidate>> standing = new ConcurrentHashMap<>();

    public LandformLayer(HeightSource ground, List<LandformModule> modules, GeoConfig config) {
        this(ground, modules, config, null);
    }

    public LandformLayer(HeightSource ground, List<LandformModule> modules, GeoConfig config,
                         net.pochi.pochimod.geo.climate.ClimateField climate) {
        this.ground = ground;
        for (LandformModule m : modules) {
            Frequency f = config.landforms().getOrDefault(m.id(), Frequency.NONE);
            if (f == Frequency.NONE) continue;
            if (m.maxRadius() > m.spacing()) throw new IllegalArgumentException(m.id() + ": maxRadius > spacing");
            m.bind(ground);
            if (climate != null) m.bindClimate(climate);
            entries.add(new Entry(m, f.chance, Noise.hash(ground.settings().seed(), m.id().hashCode(), 90)));
        }
    }

    /** The landform at a column, or null. Water is never touched, and ground is never lowered. */
    public LandformColumn column(double x, double z, TerrainColumn t) {
        if (entries.isEmpty() || t.kind() != TerrainColumn.Kind.LAND || t.salt()) return null;
        for (int e = 0; e < entries.size(); e++) {
            LandformModule m = entries.get(e).module;
            long cx = square(m, x), cz = square(m, z);
            for (long dz = -1; dz <= 1; dz++) for (long dx = -1; dx <= 1; dx++) {
                Candidate c = standing(new Cell(e, cx + dx, cz + dz));
                // standing sites never overlap, so at most one contains the column
                if (c != null && c.site.distance(x, z) < c.site.radius()) return clamp(m.column(c.site, x, z, t), t);
            }
        }
        return null;
    }

    /** Id of the module whose site contains (x, z), or null. Unlike column(), this includes water. */
    public String siteAt(double x, double z) {
        for (int e = 0; e < entries.size(); e++) {
            LandformModule m = entries.get(e).module;
            long cx = square(m, x), cz = square(m, z);
            for (long dz = -1; dz <= 1; dz++) for (long dx = -1; dx <= 1; dx++) {
                Candidate c = standing(new Cell(e, cx + dx, cz + dz));
                if (c != null && c.site.distance(x, z) < c.site.radius()) return m.id();
            }
        }
        return null;
    }

    /** Ids of the modules switched on in this world. */
    public List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (Entry e : entries) ids.add(e.module.id());
        return ids;
    }

    /** The module with this id, if it is switched on in this world; else null. */
    public LandformModule module(String id) {
        for (Entry e : entries) if (e.module.id().equals(id)) return e.module;
        return null;
    }

    /** The site of module id that contains (x, z), or null. */
    public Site siteOf(String id, double x, double z) {
        for (int e = 0; e < entries.size(); e++) {
            LandformModule m = entries.get(e).module;
            if (!m.id().equals(id)) continue;
            long cx = square(m, x), cz = square(m, z);
            for (long dz = -1; dz <= 1; dz++) for (long dx = -1; dx <= 1; dx++) {
                Candidate c = standing(new Cell(e, cx + dx, cz + dz));
                if (c != null && c.site.distance(x, z) < c.site.radius()) return c.site;
            }
        }
        return null;
    }

    /** Sites of one module whose centre lies in the area. */
    public List<Site> sites(String id, double minX, double minZ, double maxX, double maxZ) {
        List<Site> found = new ArrayList<>();
        for (int e = 0; e < entries.size(); e++) {
            LandformModule m = entries.get(e).module;
            if (!m.id().equals(id)) continue;
            for (long cz = square(m, minZ); cz <= square(m, maxZ); cz++)
                for (long cx = square(m, minX); cx <= square(m, maxX); cx++) {
                    Candidate c = standing(new Cell(e, cx, cz));
                    if (c != null && c.site.x() >= minX && c.site.x() < maxX && c.site.z() >= minZ && c.site.z() < maxZ)
                        found.add(c.site);
                }
        }
        return found;
    }

    private static LandformColumn clamp(LandformColumn c, TerrainColumn t) {
        if (c == null) return null;
        double exact = Math.max(c.exact(), t.terrainY());
        return new LandformColumn(Math.max(c.envelope(), exact), exact, c.module(), c.water());
    }

    private static long square(LandformModule m, double v) { return (long) Math.floor(v / m.spacing()); }

    private Candidate standing(Cell k) {
        Optional<Candidate> known = standing.get(k);
        if (known == null) {
            Candidate c = candidate(k);
            known = Optional.ofNullable(c != null && stands(c) ? c : null);
            trim(standing);
            standing.put(k, known);
        }
        return known.orElse(null);
    }

    private boolean stands(Candidate c) {
        for (int e = 0; e < entries.size(); e++) {
            LandformModule m = entries.get(e).module;
            double reach = c.site.radius() + m.maxRadius();
            for (long cz = square(m, c.site.z() - reach); cz <= square(m, c.site.z() + reach); cz++)
                for (long cx = square(m, c.site.x() - reach); cx <= square(m, c.site.x() + reach); cx++) {
                    Candidate o = candidate(new Cell(e, cx, cz));
                    if (o != null && !o.equals(c) && o.site.overlaps(c.site) && o.outranks(c)) return false;
                }
        }
        return true;
    }

    private Candidate candidate(Cell k) {
        Optional<Candidate> known = candidates.get(k);
        if (known == null) {
            known = Optional.ofNullable(findCandidate(k));
            trim(candidates);
            candidates.put(k, known);
        }
        return known.orElse(null);
    }

    private Candidate findCandidate(Cell k) {
        Entry e = entries.get(k.entry);
        if (Noise.hash01(e.salt, k.cx, k.cz) >= e.chance) return null;
        double x = (k.cx + Noise.hash01(e.salt + 1, k.cx, k.cz)) * e.module.spacing();
        double z = (k.cz + Noise.hash01(e.salt + 2, k.cx, k.cz)) * e.module.spacing();
        long seed = Noise.hash(e.salt + 3, k.cx, k.cz);
        Site s = e.module.site(ground, x, z, seed);
        if (s == null) return null;
        if (s.radius() > e.module.maxRadius()) throw new IllegalStateException(e.module.id() + ": radius > maxRadius");
        return new Candidate(k, s, e.module.priority());
    }

    /** Everything cached is a pure function, so dropping it only costs time. */
    private static void trim(ConcurrentHashMap<?, ?> m) { if (m.size() > MAX_CACHED) m.clear(); }
}
