package net.pochi.pochimod.geo.mc;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoColumn;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.world.biome.ModBiomes;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * /locate biome for the biomes of landforms (docs/BUGS.md L-11). The biome source does not know them: they are
 * written into the chunk from the landform sites (GeoLandformPlacer.biomes), so vanilla's search never finds
 * them. Here the sites are searched instead, as /geo locate does, and a column inside the biome is returned.
 * The terrain is not changed.
 */
public final class GeoBiomeLocate {
    private static final Map<ResourceKey<Biome>, String> BIOMES = Map.of(
            ModBiomes.WULINGYUAN, GeoLandformPlacer.WULINGYUAN,
            ModBiomes.TOWER_KARST, GeoLandformPlacer.TOWER_KARST,
            ModBiomes.TEPUI, GeoLandformPlacer.TEPUI,
            ModBiomes.CAPPADOCIA, GeoLandformPlacer.CAPPADOCIA,
            ModBiomes.BASALT_COAST, GeoLandformPlacer.BASALT_COAST,
            ModBiomes.PAMUKKALE, GeoLandformPlacer.PAMUKKALE,
            ModBiomes.SALT_FLAT, GeoLandformPlacer.SALT_FLAT,
            ModBiomes.RAINBOW_FOREST, GeoLandformPlacer.RAINBOW_FOREST);
    /** Landforms "landform_vegetation" (L-16): the biome on the raised rock (true), round it (false) or both (null). */
    private record Part(String id, @Nullable Boolean raised) {}
    private static final Map<ResourceKey<Biome>, Part> VEGETATION = Map.of(
            ModBiomes.WULINGYUAN_PEAK, new Part(GeoLandformPlacer.WULINGYUAN, true),
            ModBiomes.WULINGYUAN_VALLEY, new Part(GeoLandformPlacer.WULINGYUAN, false),
            ModBiomes.TOWER_KARST_PEAK, new Part(GeoLandformPlacer.TOWER_KARST, true),
            ModBiomes.TOWER_KARST_FOOT, new Part(GeoLandformPlacer.TOWER_KARST, false),
            ModBiomes.TEPUI_TOP, new Part(GeoLandformPlacer.TEPUI, true),
            ModBiomes.TEPUI_FOOT, new Part(GeoLandformPlacer.TEPUI, false),
            ModBiomes.CAPPADOCIA_ROCK, new Part(GeoLandformPlacer.CAPPADOCIA, true),
            ModBiomes.CAPPADOCIA_VALLEY, new Part(GeoLandformPlacer.CAPPADOCIA, false),
            ModBiomes.BASALT_COAST_GRASS, new Part(GeoLandformPlacer.BASALT_COAST, null));
    /** Half-widths of the squares searched, growing up to the command's radius. */
    private static final double[] STEPS = {1000, 2000, 4000};

    private GeoBiomeLocate() {}

    /** Whether every biome of the source that the predicate wants is a landform biome (vanilla cannot find those). */
    public static boolean onlyLandforms(BiomeSource source, Predicate<Holder<Biome>> want) {
        boolean any = false;
        for (Holder<Biome> b : source.possibleBiomes()) {
            if (!want.test(b)) continue;
            if (b.unwrapKey().map(k -> !BIOMES.containsKey(k) && !VEGETATION.containsKey(k)).orElse(true)) return false;
            any = true;
        }
        return any;
    }

    /**
     * The nearest column in a landform biome that the predicate wants, within radius blocks of from (a
     * square, as vanilla's search), or null when the predicate wants none of them or none is that near.
     */
    public static @Nullable Pair<BlockPos, Holder<Biome>> find(ServerLevel level, GeoWorld w, Predicate<Holder<Biome>> want,
                                                                BlockPos from, int radius) {
        var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        Pair<BlockPos, Holder<Biome>> best = null;
        double bestD = Double.MAX_VALUE;
        Map<ResourceKey<Biome>, Part> all = new java.util.HashMap<>();
        BIOMES.forEach((k, id) -> {
            // in worlds with plants of their own, these landforms no longer have their older biome
            if (!(w.landformVegetation() && VEGETATION.values().stream().anyMatch(p -> p.id().equals(id)))) all.put(k, new Part(id, null));
        });
        if (w.landformVegetation()) all.putAll(VEGETATION);
        for (var e : all.entrySet()) {
            var holder = registry.get(e.getKey());
            if (holder.isEmpty() || !want.test(holder.get())) continue;
            String id = e.getValue().id();
            Boolean raised = e.getValue().raised();
            if (id.equals(GeoLandformPlacer.SALT_FLAT) ? !w.hasSaltFlats() : !w.landforms().ids().contains(id)) continue;
            int[] at = nearest(w, id, raised, from.getX(), from.getZ(), Math.min(radius, bestD));
            if (at == null) continue;
            double d = Math.hypot(at[0] - from.getX(), at[1] - from.getZ());
            if (d < bestD) {
                bestD = d;
                int y = (int) Math.ceil(w.column(at[0], at[1]).surfaceY());
                best = Pair.of(new BlockPos(at[0], y, at[1]), holder.get());
            }
        }
        return best;
    }

    private static int @Nullable [] nearest(GeoWorld w, String id, @Nullable Boolean raised, int px, int pz, double radius) {
        for (int step = 0; step <= STEPS.length; step++) {
            double h = step < STEPS.length ? Math.min(STEPS[step], radius) : radius;
            List<double[]> found = GeoCommand.candidates(w, id, px - h, pz - h, px + h, pz + h);
            found.sort(Comparator.comparingDouble(c -> Math.hypot(c[0] - px, c[1] - pz)));
            for (double[] c : found) {
                if (Math.hypot(c[0] - px, c[1] - pz) > h + c[2]) break;   // farther ones may lie outside the square
                int[] in = inside(w, id, raised, c);
                if (in != null && Math.abs(in[0] - px) <= radius && Math.abs(in[1] - pz) <= radius) return in;
            }
            if (h >= radius) break;
        }
        return null;
    }

    /** A column of the site in its biome: the centre if it is, else the first of some rings round it. */
    private static int @Nullable [] inside(GeoWorld w, String id, @Nullable Boolean raised, double[] site) {
        for (double f : new double[]{0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.75})
            for (int k = 0; k < (f == 0 ? 1 : 24); k++) {
                double a = k * Math.PI / 12;
                int x = (int) Math.floor(site[0] + f * site[2] * Math.cos(a)), z = (int) Math.floor(site[1] + f * site[2] * Math.sin(a));
                if (inBiome(w, id, raised, x, z)) return new int[]{x, z};
            }
        return null;
    }

    /** As GeoLandformPlacer.biomes decides it. */
    private static boolean inBiome(GeoWorld w, String id, @Nullable Boolean raised, int x, int z) {
        GeoColumn c = w.column(x, z);
        if (id.equals(GeoLandformPlacer.SALT_FLAT)) return c.terrain().salt();
        return !c.terrain().salt()
                && (raised == null || GeoLandformPlacer.raised(c, id) == raised) && c.terrain().kind() == TerrainColumn.Kind.LAND
                && id.equals(w.siteAt(x + 0.5, z + 0.5))
                && (!w.karstWet() || !id.equals(GeoLandformPlacer.TOWER_KARST) || GeoLandformPlacer.tower(c));
    }
}
