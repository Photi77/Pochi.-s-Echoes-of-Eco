package net.pochi.pochimod.eco.mc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.eco.core.DamPlan;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ビーバーのダムの計画をワールドに保存する（家族で同じダムを作るため）。場所を探すのと、自然の木かを見分けるのもここ。
 */
public class BeaverDams extends SavedData {
    /** この距離のダムは、自分たちのダムとして作る・直す */
    private static final double HOME = 48;
    /** 新しいダムは、ほかのダムからこれだけ離す */
    private static final double APART = 72;
    /** 1 本の木とみなす原木の数の上限 */
    private static final int MAX_TREE = 48;

    /** 計画と、うまく置けなかった回数（多いとあきらめる） */
    private record Entry(DamPlan plan, int fails) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(e -> e.plan.x()),
                Codec.INT.fieldOf("z").forGetter(e -> e.plan.z()),
                Codec.BOOL.fieldOf("along_x").forGetter(e -> e.plan.alongX()),
                Codec.INT.fieldOf("surface").forGetter(e -> e.plan.surface()),
                Codec.INT.listOf().fieldOf("depths").forGetter(e -> e.plan.depths()),
                Codec.INT.fieldOf("fails").forGetter(Entry::fails)
        ).apply(i, (x, z, a, s, d, f) -> new Entry(new DamPlan(x, z, a, s, d), f)));
    }

    private static final int GIVE_UP = 30;
    private static final Codec<BeaverDams> CODEC = Entry.CODEC.listOf().xmap(BeaverDams::new, d -> List.copyOf(d.dams));
    public static final SavedDataType<BeaverDams> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "beaver_dams"), BeaverDams::new, CODEC, null);

    private final List<Entry> dams;

    public BeaverDams() {
        this(List.of());
    }

    private BeaverDams(List<Entry> dams) {
        this.dams = new ArrayList<>(dams);
    }

    public static BeaverDams of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public static BlockPos center(DamPlan p) {
        int half = p.width() / 2;
        return new BlockPos(p.x() + (p.alongX() ? half : 0), p.surface(), p.z() + (p.alongX() ? 0 : half));
    }

    @Nullable
    private Entry nearest(BlockPos pos, double range, boolean given) {
        Entry best = null;
        double bestD = range * range;
        for (Entry e : this.dams) {
            double d = center(e.plan).distSqr(pos);
            if (d < bestD && (given || e.fails < GIVE_UP)) {
                best = e;
                bestD = d;
            }
        }
        return best;
    }

    /** 近くのダムの計画（無ければ null） */
    @Nullable
    public DamPlan near(BlockPos pos) {
        Entry e = this.nearest(pos, HOME, false);
        return e != null ? e.plan : null;
    }

    /** 近くのダムのブロックの場所（横に生えた木といっしょに倒さないため） */
    private Set<BlockPos> cellsNear(BlockPos pos) {
        Set<BlockPos> out = new HashSet<>();
        Entry e = this.nearest(pos, HOME, true);
        if (e != null) {
            e.plan.cells().forEach(c -> out.add(new BlockPos(c.x(), c.y(), c.z())));
        }
        return out;
    }

    /** うまく置けなかった。続くとそのダムはあきらめる */
    public void failed(DamPlan plan) {
        this.dams.replaceAll(e -> e.plan.equals(plan) ? new Entry(plan, e.fails + 1) : e);
        this.setDirty();
    }

    public void worked(DamPlan plan) {
        this.dams.replaceAll(e -> e.plan.equals(plan) && e.fails > 0 ? new Entry(plan, 0) : e);
        this.setDirty();
    }

    /** まだ置いていないブロック（だれかが別のブロックを置いた所は、もうふさがっているとみなす） */
    public static List<DamPlan.Cell> missing(LevelReader level, DamPlan plan) {
        List<DamPlan.Cell> out = new ArrayList<>();
        for (DamPlan.Cell c : plan.cells()) {
            if (level.getBlockState(new BlockPos(c.x(), c.y(), c.z())).canBeReplaced()) {
                out.add(c);
            }
        }
        return out;
    }

    /** 近くの川から、一番少ないブロックでふさげる場所を探して決める。無ければ null */
    @Nullable
    public DamPlan search(ServerLevel level, BlockPos from, RandomSource random) {
        if (this.nearest(from, APART, true) != null) {
            return null;
        }
        DamPlan best = null;
        for (int i = 0; i < 40; i++) {
            int x = from.getX() + random.nextInt(65) - 32, z = from.getZ() + random.nextInt(65) - 32;
            int surface = surface(level, x, from.getY() + 3, z);
            if (surface == Integer.MIN_VALUE) {
                continue;
            }
            DamPlan.Water water = (wx, wz) -> depth(level, wx, surface, wz);
            for (boolean alongX : new boolean[]{true, false}) {
                DamPlan p = DamPlan.through(water, x, z, surface, alongX);
                if (p != null && (best == null || p.size() < best.size())) {
                    best = p;
                }
            }
        }
        if (best != null) {
            this.dams.add(new Entry(best, 0));
            this.setDirty();
        }
        return best;
    }

    private static int surface(ServerLevel level, int x, int top, int z) {
        if (!level.isLoaded(new BlockPos(x, top, z))) {
            return Integer.MIN_VALUE;
        }
        for (int y = top; y >= top - 9; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getFluidState(pos).is(FluidTags.WATER)) {
                return level.getBlockState(pos.above()).isAir() ? y : Integer.MIN_VALUE;
            }
        }
        return Integer.MIN_VALUE;
    }

    /** 列の水の深さ。岸と川底が自然のブロックでなければ（人が作った堀や橋）作らない */
    private static int depth(ServerLevel level, int x, int surface, int z) {
        BlockPos pos = new BlockPos(x, surface, z);
        if (!level.isLoaded(pos)) {
            return DamPlan.Water.NO;
        }
        if (!level.getFluidState(pos).is(FluidTags.WATER)) {
            return isGround(level.getBlockState(pos)) ? DamPlan.Water.BANK : DamPlan.Water.NO;
        }
        if (!level.getBlockState(pos.above()).canBeReplaced()) {
            return DamPlan.Water.NO;
        }
        for (int d = 1; d <= DamPlan.MAX_DEPTH; d++) {
            BlockState s = level.getBlockState(pos.below(d));
            if (!s.getFluidState().is(FluidTags.WATER)) {
                return isGround(s) ? d : DamPlan.Water.NO;
            }
        }
        return DamPlan.MAX_DEPTH + 1;
    }

    private static boolean isGround(BlockState s) {
        return s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA)
                || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(Blocks.SANDSTONE) || s.is(Blocks.CALCITE);
    }

    // ---- 自然の木 ----

    /**
     * 自然の木の根元か。そうなら、つながった原木を全部返す（違えば空）。
     * 条件：土の上から生えている・自然に付いた葉（人が置いていない葉）が 5 つ以上ある・建材に触れていない・大きすぎない。
     */
    public static Set<BlockPos> naturalTree(LevelReader level, BlockPos base) {
        BlockState log = level.getBlockState(base);
        if (!log.is(Blocks.OAK_LOG) || !level.getBlockState(base.below()).is(BlockTags.SUBSTRATE_OVERWORLD)) {
            return Set.of();
        }
        Set<BlockPos> dam = level instanceof ServerLevel server ? of(server).cellsNear(base) : Set.of();
        if (dam.contains(base)) {
            return Set.of();
        }
        Set<BlockPos> logs = new HashSet<>(), leaves = new HashSet<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        logs.add(base.immutable());
        open.add(base.immutable());
        while (!open.isEmpty()) {
            BlockPos p = open.poll();
            for (Direction d : Direction.values()) {
                if (isBuilding(level.getBlockState(p.relative(d)))) {
                    return Set.of();
                }
            }
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) {
                BlockState s = level.getBlockState(q);
                if (s.is(Blocks.OAK_LOG)) {
                    if (!dam.contains(q) && logs.add(q.immutable())) {
                        if (logs.size() > MAX_TREE) {
                            return Set.of();
                        }
                        open.add(q.immutable());
                    }
                } else if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT)) {
                    leaves.add(q.immutable());
                }
            }
        }
        return leaves.size() >= 5 ? logs : Set.of();
    }

    private static boolean isBuilding(BlockState s) {
        return s.is(BlockTags.PLANKS) || s.is(BlockTags.STAIRS) || s.is(BlockTags.SLABS) || s.is(BlockTags.FENCES) || s.is(BlockTags.FENCE_GATES)
                || s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.WALLS) || s.is(BlockTags.IMPERMEABLE) || s.is(BlockTags.WOOL)
                || s.is(BlockTags.ALL_SIGNS) || s.is(BlockTags.BEDS) || s.is(BlockTags.BUTTONS) || s.is(Blocks.GLASS_PANE) || s.is(Blocks.LADDER)
                || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.STONE_BRICKS)
                || s.is(Blocks.BRICKS) || s.is(Blocks.CRAFTING_TABLE) || s.is(Blocks.CHEST) || s.is(Blocks.STRIPPED_OAK_LOG);
    }
}
