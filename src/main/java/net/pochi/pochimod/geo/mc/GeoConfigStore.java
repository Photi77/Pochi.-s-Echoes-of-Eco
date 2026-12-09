package net.pochi.pochimod.geo.mc;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * The terrain settings of the running world, kept in {@code <world>/pochimod/geo.json}.
 *
 * Loaded when the server is about to start, before any level (and its RandomState) exists.
 *   - no file, new world:       the defaults are written and used
 *   - no file, existing world:  the world is older than this file; GeoConfig.legacy(), nothing is written
 *   - file, new world:          used (values that are missing get their default and are written back)
 *   - file, existing world:     used; must be valid and hold every terrain parameter. Anything else stops
 *                               the start: falling back to other numbers would leave steps in the terrain
 *                               for good. Only landform parameters may be missing (the file is older than
 *                               they are); they take their default and the file is left as it is.
 *
 * The world creation screen (GeoSettingsScreen) leaves its choice here as pending; the next new world without
 * a file takes it instead of the defaults. It is dropped when the player leaves the creation screen without
 * making a world (GeoClientEvents), so that it cannot reach a world made later. "Re-Create" puts the old
 * world's settings there (pendingFromWorld), so the new world gets the same terrain.
 */
public final class GeoConfigStore {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int FORMAT = 1;
    private static volatile GeoConfig current = GeoConfig.defaults();
    private static volatile Pending pending;

    /** What the creation screen chose: the numbers it changed and every landform entry. */
    public record Pending(Map<String, Double> values, Map<String, Frequency> landforms) {
        public Pending {
            values = Map.copyOf(values);
            landforms = Map.copyOf(landforms);
        }
    }

    public static Pending pending() { return pending; }

    /** Only values within their ranges (the sliders cannot leave them); anything else is refused. */
    public static void setPending(Pending p) {
        List<String> bad = GeoConfig.problems(p.values());
        if (!bad.isEmpty()) throw new IllegalArgumentException(String.join("; ", bad));
        pending = p;
    }

    public static void clearPending() { pending = null; }

    /**
     * "Re-Create" of a world (docs/BUGS.md L-13): its terrain settings become pending, so that the new world
     * gets the same terrain as the old one and the creation screen starts from them. A world without the file
     * is older than it: GeoConfig.legacy() cannot be written as a file (its marginCells and cutLoops are outside
     * what a file holds), so that new world starts from the defaults, as does one whose file cannot be used.
     */
    public static void pendingFromWorld(Path worldRoot) {
        Path file = worldRoot.resolve("pochimod").resolve("geo.json");
        pending = null;
        if (!Files.exists(file)) {
            LOGGER.info("Re-created world: the old world has no {}, the new one starts from the defaults", file);
            return;
        }
        try {
            Stored stored = parse(file);
            if (stored.format != FORMAT) throw new IllegalArgumentException("formatVersion " + stored.format + " is not supported");
            setPending(new Pending(stored.parameters, stored.landforms));
            LOGGER.info("Re-created world: terrain settings from {}", file);
        } catch (IOException | RuntimeException e) {
            pending = null;
            LOGGER.warn("Re-created world: cannot use the terrain settings in {}, the defaults are used: {}", file, e.getMessage());
        }
    }

    private GeoConfigStore() {}

    /** @param created checksum of the values the world was created with; 0 in a file written by hand */
    private record Stored(int format, int created, Map<String, Double> parameters, Map<String, Frequency> landforms) {
        private static final Codec<Frequency> FREQUENCY = Codec.STRING.comapFlatMap(s -> {
            for (Frequency f : Frequency.values())
                if (f.name().equalsIgnoreCase(s)) return DataResult.success(f);
            return DataResult.error(() -> "unknown frequency: " + s);
        }, f -> f.name().toLowerCase(Locale.ROOT));

        static final Codec<Stored> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("formatVersion").forGetter(Stored::format),
                Codec.INT.optionalFieldOf("createdWith", 0).forGetter(Stored::created),
                Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).fieldOf("parameters").forGetter(Stored::parameters),
                Codec.unboundedMap(Codec.STRING, FREQUENCY).fieldOf("landforms").forGetter(Stored::landforms)
        ).apply(i, Stored::new));

        static Stored of(GeoConfig c) { return new Stored(FORMAT, checksum(c.values(), c.landforms()), c.values(), c.landforms()); }

        /** Of the file's own entries, so that parameters added by a later version do not count as a change. */
        private static int checksum(Map<String, Double> parameters, Map<String, Frequency> landforms) {
            StringBuilder s = new StringBuilder().append(new TreeMap<>(parameters));
            new TreeMap<>(landforms).forEach((id, f) -> s.append(id).append(f.name()));
            return s.toString().hashCode();
        }
    }

    public static GeoConfig current() { return current; }

    static void unload() { current = GeoConfig.defaults(); }

    static void load(MinecraftServer server) {
        Path file = server.getWorldPath(LevelResource.ROOT).resolve("pochimod").resolve("geo.json");
        boolean existing = server.getWorldData().overworldData().isInitialized();
        if (Files.exists(file)) {
            current = read(file, existing);
        } else if (existing) {
            current = GeoConfig.legacy();
            LOGGER.info("This world has no {}: it keeps the terrain from before settings were stored per world", file);
        } else {
            Pending p = pending;
            pending = null;
            current = p == null ? GeoConfig.defaults() : GeoConfig.of(p.values(), p.landforms());
            if (p != null) LOGGER.info("New world: terrain settings from the creation screen");
            write(file, Stored.of(current));
        }
    }

    private static GeoConfig read(Path file, boolean existing) {
        Stored stored;
        try {
            stored = parse(file);
        } catch (IOException | JsonParseException e) {
            throw refuse(file, List.of(String.valueOf(e.getMessage())), e);
        }
        List<String> bad = new ArrayList<>();
        if (stored.format != FORMAT) bad.add("formatVersion " + stored.format + " is not supported (expected " + FORMAT + ")");
        bad.addAll(GeoConfig.problems(stored.parameters));
        if (existing)
            for (GeoConfig.Param p : GeoConfig.PARAMS)
                if (p.required() && !stored.parameters.containsKey(p.name())) bad.add("missing parameter: " + p.name());
        if (!bad.isEmpty()) throw refuse(file, bad, null);

        GeoConfig config = GeoConfig.of(stored.parameters, stored.landforms);
        if (!existing) write(file, Stored.of(config));
        else if (stored.created != Stored.checksum(stored.parameters, stored.landforms))
            LOGGER.warn("{} was changed after the world was created: new chunks will not fit the existing ones", file);
        return config;
    }

    private static Stored parse(Path file) throws IOException {
        JsonElement json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
        return Stored.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
    }

    private static IllegalStateException refuse(Path file, List<String> problems, Throwable cause) {
        String text = "Cannot use the terrain settings in " + file + ": " + String.join("; ", problems);
        LOGGER.error(text);
        return new IllegalStateException(text, cause);
    }

    private static void write(Path file, Stored stored) {
        JsonElement json = Stored.CODEC.encodeStart(JsonOps.INSTANCE, stored).getOrThrow();
        String text = new GsonBuilder().setPrettyPrinting().create().toJson(json);
        Path part = file.resolveSibling("geo.json.part");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(part, text, StandardCharsets.UTF_8);
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw refuse(file, List.of("cannot write it: " + e.getMessage()), e);
        }
    }
}
