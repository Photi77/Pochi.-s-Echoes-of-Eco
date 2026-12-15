package net.pochi.pochimod.eco.mc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.eco.core.EcoSpecies;
import net.pochi.pochimod.eco.core.Habitat;
import net.pochi.pochimod.eco.core.Species;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 土地ごとの豊かさ（{@link Habitat}）をワールドに保存し、外から動物を来させる。
 * 記録されるのは、新しい AI の動物がいたことのある土地と種だけ（ほかの土地には何も起きない）。
 */
public class EcoLand extends SavedData {
    /** 土地 1 つの大きさ（ブロック） */
    private static final int CELL = 128;
    private static final double DAY_TICKS = 24000.0;
    /** 近くの数を数える範囲、来る動物が現れる距離、プレイヤーから最低限離す距離 */
    private static final double COUNT_RADIUS = 64, MIN_DIST = 28, MAX_DIST = 56, HIDDEN = 24;

    private record Entry(long cell, long time, Map<String, Double> richness) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("cell").forGetter(Entry::cell),
                Codec.LONG.fieldOf("time").forGetter(Entry::time),
                Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).fieldOf("richness").forGetter(Entry::richness)
        ).apply(i, Entry::new));
    }

    private static final Codec<EcoLand> CODEC = Entry.CODEC.listOf().xmap(EcoLand::new, EcoLand::entries);
    public static final SavedDataType<EcoLand> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "eco_land"), EcoLand::new, CODEC, null);

    private static final class Cell {
        final Habitat habitat = new Habitat();
        long time;
    }

    private final Map<Long, Cell> cells = new HashMap<>();

    public EcoLand() {}

    private EcoLand(List<Entry> entries) {
        for (Entry e : entries) {
            Cell c = new Cell();
            c.time = e.time();
            e.richness().forEach(c.habitat::set);
            this.cells.put(e.cell(), c);
        }
    }

    private List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        this.cells.forEach((k, c) -> out.add(new Entry(k, c.time, Map.copyOf(c.habitat.richness()))));
        return out;
    }

    public static EcoLand of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private static long key(double x, double z) {
        return ((long) Math.floorDiv((int) Math.floor(x), CELL) << 32) | (Math.floorDiv((int) Math.floor(z), CELL) & 0xFFFFFFFFL);
    }

    /** その場所の土地を、今の時刻まで進めて返す。記録が無ければ null */
    @Nullable
    Habitat at(ServerLevel level, Vec3 pos) {
        Cell c = this.cells.get(key(pos.x, pos.z));
        if (c == null) {
            return null;
        }
        long now = level.getGameTime();
        if (now > c.time) {
            c.habitat.advance((now - c.time) / DAY_TICKS);
            c.time = now;
            this.setDirty();
        }
        return c.habitat;
    }

    /** この動物が今いる土地に、種を記録する */
    void note(ServerLevel level, PathfinderMob mob) {
        Cell c = this.cells.computeIfAbsent(key(mob.getX(), mob.getZ()), k -> {
            Cell made = new Cell();
            made.time = level.getGameTime();
            return made;
        });
        if (c.habitat.note(kindOf(mob))) {
            this.setDirty();
        }
    }

    void died(ServerLevel level, Entity e) {
        Habitat h = this.at(level, e.position());
        if (h != null) {
            h.died(kindOf(e));
            this.setDirty();
        }
    }

    void born(ServerLevel level, Entity e) {
        Habitat h = this.at(level, e.position());
        if (h != null) {
            h.born(kindOf(e));
            this.setDirty();
        }
    }

    /** 旅立った。周りの土地へ散ったとみなして、旅を始めた土地に足す（着いた先にはまだ記録が無いことがある） */
    void left(ServerLevel level, Entity e, Vec3 from) {
        Habitat h = this.at(level, from);
        if (h != null) {
            h.left(kindOf(e));
            this.setDirty();
        }
    }

    /** 1 分に 1 回：プレイヤーのいる土地ごとに、外から来る動物を決める */
    void minute(ServerLevel level) {
        if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }
        Set<Long> done = new HashSet<>();
        for (ServerPlayer p : level.players()) {
            if (!p.isSpectator() && done.add(key(p.getX(), p.getZ()))) {
                this.arrive(level, p.position(), false);
            }
        }
    }

    /**
     * 外から来る動物を決めて出す。
     * @param sure 確率を無視する（/eco arrive。数の条件はそのまま）
     * @return 来た数
     */
    int arrive(ServerLevel level, Vec3 center, boolean sure) {
        Habitat h = this.at(level, center);
        if (h == null) {
            return 0;
        }
        int total = 0;
        RandomSource random = level.getRandom();
        for (String id : List.copyOf(h.species())) {
            int n = h.arrivals(id, count(level, center, id), countPrey(level, center, id), sure ? 0 : random.nextDouble());
            BlockPos spot = n > 0 ? findSpot(level, center, random, EcoSpecies.get(id).traits().ambushes() || EcoSpecies.get(id).traits().dives() || EcoSpecies.get(id).traits().aquatic()) : null;
            if (spot == null) {
                continue;
            }
            int made = 0;
            for (int i = 0; i < n; i++) {
                Entity e = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, EcoSpecies.member(id, i)))
                        .create(level, EntitySpawnReason.NATURAL);
                if (e == null) {
                    continue;
                }
                e.snapTo(spot.getX() + 0.5 + random.nextDouble() - 0.5, spot.getY(), spot.getZ() + 0.5 + random.nextDouble() - 0.5,
                        random.nextFloat() * 360, 0);
                e.addTag(EcoGoal.TAG);
                if (level.addFreshEntity(e)) {
                    made++;
                }
            }
            h.arrived(id, made);
            total += made;
        }
        this.setDirty();
        return total;
    }

    /** 土地に記録する名前（オスとメスが別の種類でも 1 つにまとめる） */
    private static String kindOf(Entity e) {
        return EcoSpecies.kind(EcoGoal.idOf(e));
    }

    static int count(ServerLevel level, Vec3 c, String id) {
        return level.getEntitiesOfClass(PathfinderMob.class, new AABB(c, c).inflate(COUNT_RADIUS),
                m -> m.isAlive() && EcoSpecies.sameKind(EcoGoal.idOf(m), id)).size();
    }

    private static int countPrey(ServerLevel level, Vec3 c, String id) {
        Species s = EcoSpecies.get(id);
        return level.getEntitiesOfClass(PathfinderMob.class, new AABB(c, c).inflate(COUNT_RADIUS),
                m -> m.isAlive() && s.eats(EcoGoal.idOf(m), m.isBaby())).size();
    }

    /** プレイヤーから見えにくい、動いているチャンクの地面を探す */
    @Nullable
    private static BlockPos findSpot(ServerLevel level, Vec3 c, RandomSource random, boolean inWater) {
        for (int i = 0; i < (inWater ? 48 : 16); i++) {
            double a = random.nextDouble() * Math.PI * 2, r = MIN_DIST + random.nextDouble() * (MAX_DIST - MIN_DIST);
            BlockPos flat = BlockPos.containing(c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r);
            if (!level.isPositionEntityTicking(flat)) {
                continue;
            }
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat);
            BlockPos ground = pos.below();
            if (inWater) {
                // 水に潜む種は、水面に出す
                if (Math.abs(pos.getY() - c.y) <= 24 && level.getFluidState(ground).is(FluidTags.WATER)
                        && level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), HIDDEN, false) == null) {
                    return ground;
                }
                continue;
            }
            if (Math.abs(pos.getY() - c.y) > 24 || !level.getFluidState(ground).isEmpty() || !level.getFluidState(pos).isEmpty()
                    || !level.getBlockState(ground).isFaceSturdy(level, ground, net.minecraft.core.Direction.UP)
                    || level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), HIDDEN, false) != null) {
                continue;
            }
            return pos;
        }
        return null;
    }

    /** 試すため：その場所の土地だけ days 日進める */
    void skip(Habitat h, double days) {
        h.advance(days);
        this.setDirty();
    }
}
