package net.pochi.pochimod.geo.mc;

import net.minecraft.commands.suggestions.SuggestionProviders;

import net.minecraft.commands.arguments.StringArgument;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.climate.ClimateField;
import net.pochi.pochimod.geo.landform.LandformColumn;
import net.pochi.pochimod.geo.landform.Site;
import net.pochi.pochimod.geo.river.RiverSettings;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.shape.Hotspot;
import net.pochi.pochimod.geo.shape.Stratovolcano;
import net.pochi.pochimod.geo.world.GeoColumn;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Commands to look at the terrain from inside the game (operators only). They read the same pure functions
 * the chunk generator uses, so they change nothing in the world.
 *
 *   /geo info [x z]   plates, rivers, landform and climate at a column (default: where the command runs)
 *   /geo locate <id>  the nearest site of a landform (or volcano, caldera, salt_flat, hotspot, atoll,
 *                     yellowstone, horst_graben: the middle of a rift valley, canyon, ria and fjord: the mouth, shield_volcano, glacial_valleys: the peak, delta, alluvial_fan: the apex,
 *                     sand_bar: the coast it starts from), like /locate
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class GeoCommand {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SimpleCommandExceptionType NO_GEO =
            new SimpleCommandExceptionType(Component.literal("このディメンションは PochiMod の地形ではありません"));
    /** Half sizes of the squares searched one after another; the last one is the search limit. */
    private static final double[] SEARCH = {4000, 8000, 16000, 32000, 64000};
    /** Salt flats are read from the drainage cell by cell, which must be built for the whole square: nearer. */
    private static final double[] SEARCH_SALT = {2000, 4000, 8000, 16000};
    private static final double[] SEARCH_RIFT = {4000, 8000, 16000, 32000};
    private static final String RIFT = "horst_graben";
    private static final String CANYON = "canyon";
    private static final String RIA = "ria";
    private static final String FJORD = "fjord";
    private static final String GLACIAL = "glacial_valleys";
    private static final String DELTA = "delta";
    private static final String FAN = "alluvial_fan";
    private static final String BAR = "sand_bar";
    private static final String SHIELD = "shield_volcano";
    private static final String BASIN = "intermontane_basin";
    /** One search for salt flats at a time, beside the server thread. */
    private static final ExecutorService SLOW = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "PochiMod /geo locate");
        t.setDaemon(true);
        return t;
    });

    private GeoCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("geo")
                .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("info")
                        .executes(ctx -> info(ctx, here(ctx)))
                        .then(Commands.argument("pos", ColumnPosArgument.columnPos())
                                .executes(ctx -> info(ctx, ColumnPosArgument.getColumnPos(ctx, "pos")))))
                .then(Commands.literal("locate")
                        .then(Commands.argument("id", StringArgument.word())
                                .suggests(SuggestionProviders.serverOnly((server, ctx, b) -> {
                                    GeoWorld w = geo(server.overworld());
                                    return SuggestionContext.suggest(w == null ? List.of() : locatable(w), b);
                                }))
                                .executes(ctx -> locate(ctx, StringArgument.getString(ctx, "id"))))));
    }

    private static GeoWorld geo(ServerLevel level) {
        return ((GeoRandomStateAccess) (Object) level.getChunkSource().randomState()).pochimod$geo();
    }

    private static GeoWorld geoOrThrow(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        GeoWorld w = geo(ctx.getSource().getLevel());
        if (w == null) throw NO_GEO.create();
        return w;
    }

    private static ColumnPos here(CommandContext<CommandSourceStack> ctx) {
        var p = ctx.getSource().getPosition();
        return new ColumnPos((int) Math.floor(p.x), (int) Math.floor(p.z));
    }

    private static List<String> locatable(GeoWorld w) {
        List<String> ids = new ArrayList<>(w.landforms().ids());
        ids.add("volcano");
        ids.add("caldera");
        if (w.hasSaltFlats()) ids.add(GeoWorld.SALT_FLAT);
        if (w.hasHotspots()) ids.add("hotspot");
        if (w.hasReefs()) ids.add("atoll");
        if (w.hasSprings()) ids.add("yellowstone");
        if (w.hasHorstGraben()) ids.add(RIFT);
        if (w.shapes().stream().anyMatch(m -> m instanceof net.pochi.pochimod.geo.shape.Canyon)) ids.add(CANYON);
        if (w.shapes().stream().anyMatch(m -> m instanceof net.pochi.pochimod.geo.shape.Ria)) ids.add(RIA);
        if (w.shapes().stream().anyMatch(m -> m instanceof net.pochi.pochimod.geo.shape.Fjord)) ids.add(FJORD);
        if (w.shapes().stream().anyMatch(m -> m instanceof net.pochi.pochimod.geo.shape.GlacialValleys)) ids.add(GLACIAL);
        if (w.deltaSites() != null) ids.add(DELTA);
        if (w.fanSites() != null) ids.add(FAN);
        if (w.sandBarSites() != null) ids.add(BAR);
        if (w.shapes().stream().anyMatch(m -> m instanceof net.pochi.pochimod.geo.shape.Shield)) ids.add(SHIELD);
        if (w.shapes().stream().anyMatch(m -> m instanceof net.pochi.pochimod.geo.shape.Basin)) ids.add(BASIN);
        return ids;
    }

    /**
     * Things of this kind whose centre lies in the square: {x, z, radius} each. Hotspot islands count once
     * they stand above the sea; "atoll" is a ring of reef left by a sunken island.
     */
    static List<double[]> candidates(GeoWorld w, String id, double minX, double minZ, double maxX, double maxZ) {
        List<double[]> out = new ArrayList<>();
        switch (id) {
            case "volcano", "caldera" -> {
                for (Stratovolcano.Cone v : w.volcanoes(minX, minZ, maxX, maxZ))
                    if (id.equals("volcano") || v.caldera() != null) out.add(new double[]{v.x(), v.z(), v.radius()});
            }
            case GeoWorld.SALT_FLAT -> out.addAll(w.saltFlats(minX, minZ, maxX, maxZ));
            case "hotspot", "atoll" -> {
                double sea = w.settings().seaLevel();
                for (Hotspot.Island i : w.hotspotIslands(minX, minZ, maxX, maxZ)) {
                    if (id.equals("hotspot") ? i.top() > sea : i.reef() == Hotspot.ATOLL_REEF)
                        out.add(new double[]{i.x(), i.z(), id.equals("atoll") ? i.ring() : i.radius()});
                }
            }
            case "yellowstone" -> out.addAll(w.yellowstones(minX, minZ, maxX, maxZ));
            case RIFT -> out.addAll(w.riftValleys(minX, minZ, maxX, maxZ));
            case CANYON -> out.addAll(w.canyons(minX, minZ, maxX, maxZ));
            case RIA -> out.addAll(w.rias(minX, minZ, maxX, maxZ));
            case FJORD -> out.addAll(w.fjords(minX, minZ, maxX, maxZ));
            case GLACIAL -> out.addAll(w.glacialValleys(minX, minZ, maxX, maxZ));
            case DELTA -> out.addAll(w.deltaMouths(minX, minZ, maxX, maxZ));
            case FAN -> out.addAll(w.fanApexes(minX, minZ, maxX, maxZ));
            case BAR -> out.addAll(w.sandBarStarts(minX, minZ, maxX, maxZ));
            case SHIELD -> out.addAll(w.shields(minX, minZ, maxX, maxZ));
            case BASIN -> out.addAll(w.basins(minX, minZ, maxX, maxZ));
            default -> {
                out.addAll(w.sites(id, minX, minZ, maxX, maxZ));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ info

    private static int info(CommandContext<CommandSourceStack> ctx, ColumnPos pos) throws CommandSyntaxException {
        GeoWorld w = geoOrThrow(ctx);
        int x = pos.x(), z = pos.z();
        GeoColumn c = w.column(x, z);
        GeoSample s = c.sample();
        TerrainColumn t = c.terrain();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal("== 地形 (" + x + ", " + z + ") ==").withStyle(ChatFormatting.GOLD));

        lines.add(line("プレート", "#" + Long.toHexString(s.plateId() & 0xFFFFF) + (s.continental() ? " 大陸" : " 海洋")
                + f("、境界まで %.0f", s.edgeDist())
                + f("、地殻 %.2f、uplift %.2f、rift %.2f、ridge %.2f", s.crust(), s.uplift(), s.rift(), s.ridge())));
        lines.add(line("プレート（続き）", f("火山弧 %.2f、海溝 %.2f、断層 %.2f、海底の年齢 %.2f", s.arc(), s.trench(), s.fault(), s.age())));
        if (s.riftLand() > 0.05)
            lines.add(line("大陸の裂け目", f("強さ %.2f、谷の中心線まで %.0f", s.riftLand(), Math.abs(s.riftSide()))
                    + (w.hasHorstGraben() ? "、地塁・地溝あり" : "")));

        RiverSettings rs = w.network().settings();
        int cell = rs.cellSize();
        double km2 = w.drainageKm2(x + 0.5, z + 0.5);
        String water = switch (t.kind()) {
            case LAND -> t.salt() ? "塩原" : "陸";
            case RIVER -> f("川（幅 %.1f、水面 %.1f）", t.width(), t.waterY());
            case LAKE -> f("湖（水面 %.1f）", t.waterY());
            case OCEAN -> "海";
        };
        lines.add(line("川", water + f("、地面 %.1f（削る前 %.1f）、集水面積 %.3f km²", t.terrainY(), t.baseY(), km2)
                + (t.kind() == TerrainColumn.Kind.LAND && t.bank() < TerrainColumn.MAX_BANK ? f("、川・湖まで約 %.0f", t.bank()) : "")));

        String site = w.siteAt(x + 0.5, z + 0.5);
        LandformColumn lf = c.landform();
        if (site == null) lines.add(line("ランドフォーム", "なし"));
        else {
            Site st = w.siteOf(site, x + 0.5, z + 0.5);
            double k = w.scale();
            String where = st == null ? "" : f("（中心 %.0f, %.0f、半径 %.0f、中心から %.0f）", st.x() * k, st.z() * k, st.radius() * k,
                    st.distance(w.model(x + 0.5), w.model(z + 0.5)) * k);
            lines.add(line("ランドフォーム", site + where + (lf == null ? "、この列は地面のまま" : f("、高さ %.1f", lf.exact()))));
        }
        Stratovolcano.Cone v = w.volcano(x + 0.5, z + 0.5);
        if (v != null)
            lines.add(line("火山", (v.caldera() != null ? "カルデラ" : "成層火山") + f("（中心 %.0f, %.0f、半径 %.0f、山頂 %.0f）", v.x(), v.z(), v.radius(), v.summit())
                    + (v.island() ? "、島" : "")));
        int reef = w.reef(x + 0.5, z + 0.5, t.terrainY());
        if (reef != Hotspot.NONE)
            lines.add(line("サンゴ礁", reef == Hotspot.REEF ? "礁" : reef == Hotspot.LAGOON ? "礁湖" : "州島（モツ）"));
        if (w.crystalCave(x + 0.5, z + 0.5) != null) lines.add(line("地下", "水晶洞窟の範囲"));

        double[] cl = w.climateAt(x + 0.5, z + 0.5);
        if (cl == null) lines.add(line("気候", "このワールドには気候の場がない"));
        else {
            lines.add(line("気候", f("乾燥 %.2f、暖かさ %.2f、風の向き（%+.2f, %+.2f）", cl[0], cl[1], cl[2], cl[3])
                    + (w.climateBiomes() ? "、バイオームはこの気候で選ぶ" : "")));
        }
        for (Component l : lines) ctx.getSource().sendSuccess(() -> l, false);
        return 1;
    }

    private static Component line(String label, String text) {
        return Component.literal(label + "：").withStyle(ChatFormatting.YELLOW).append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    private static String f(String format, Object... args) { return String.format(Locale.ROOT, format, args); }

    // ------------------------------------------------------------------ locate

    private static int locate(CommandContext<CommandSourceStack> ctx, String id) throws CommandSyntaxException {
        GeoWorld w = geoOrThrow(ctx);
        if (!locatable(w).contains(id)) {
            ctx.getSource().sendFailure(Component.literal("このワールドに無い地形です：" + id + "（探せるもの：" + String.join("、", locatable(w)) + "）"));
            return 0;
        }
        CommandSourceStack src = ctx.getSource();
        var p = src.getPosition();
        boolean salt = id.equals(GeoWorld.SALT_FLAT);
        boolean slow = salt || id.equals(RIFT) || id.equals(DELTA) || id.equals(FAN) || id.equals(BAR);
        if (!slow) return report(src, search(w, id, p.x, p.z, SEARCH));
        // salt flats, rifts, deltas, fans and bars take seconds: off the server thread, the answer comes when it is found
        String name = switch (id) {
            case GeoWorld.SALT_FLAT -> "塩原";
            case DELTA -> "三角州";
            case FAN -> "扇状地";
            case BAR -> "砂州";
            default -> "地溝（地塁・地溝の谷）";
        };
        src.sendSuccess(() -> Component.literal(name + "を探しています（数秒〜数十秒かかります）").withStyle(ChatFormatting.GRAY), false);
        SLOW.execute(() -> {
            Found r;
            try {
                r = search(w, id, p.x, p.z, salt ? SEARCH_SALT : SEARCH_RIFT);
            } catch (RuntimeException e) {
                r = new Found(Component.literal(name + "を探せませんでした：" + e), false, 0);
            }
            Found done = r;
            LOGGER.info("/geo locate {} at ({}, {}): {}", id, (int) p.x, (int) p.z, r.message().getString());
            src.getServer().execute(() -> report(src, done));
        });
        return 1;
    }

    private record Found(Component message, boolean ok, int distance) {}

    private static int report(CommandSourceStack src, Found r) {
        if (r.ok()) src.sendSuccess(r::message, false);
        else src.sendFailure(r.message());
        return r.ok() ? r.distance() : 0;
    }

    private static Found search(GeoWorld w, String id, double px, double pz, double[] search) {
        for (double h : search) {
            double bestD = Double.MAX_VALUE, bx = 0, bz = 0, br = 0;
            for (double[] c : candidates(w, id, px - h, pz - h, px + h, pz + h)) {
                double d = Math.hypot(c[0] - px, c[1] - pz);
                if (d < bestD) { bestD = d; bx = c[0]; bz = c[1]; br = c[2]; }
            }
            // a site in the square may still be farther than one just outside it: only accept what lies within h
            if (bestD <= h) {
                int ix = (int) Math.floor(bx), iz = (int) Math.floor(bz);
                int y = (int) Math.ceil(w.column(ix, iz).surfaceY()) + 2;
                MutableComponent coords = ComponentUtils.wrapInSquareBrackets(Component.literal(ix + ", ~, " + iz))
                        .withStyle(st -> st.withColor(ChatFormatting.GREEN)
                                .withClickEvent(new ClickEvent.SuggestCommand("/tp @s " + ix + " " + y + " " + iz)));
                Component msg = Component.literal(id + " の中心 ").append(coords)
                        .append(Component.literal(f("（%.0f ブロック先、半径 %.0f）", bestD, br)));
                return new Found(msg, true, (int) Math.min(Integer.MAX_VALUE, bestD));
            }
        }
        return new Found(Component.literal(f("%.0f ブロック以内に %s は見つかりませんでした", search[search.length - 1], id)), false, 0);
    }
}
