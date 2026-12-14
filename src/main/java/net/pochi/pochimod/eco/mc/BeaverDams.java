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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.eco.core.DamPlan;
import net.pochi.pochimod.eco.core.PondPlan;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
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

    /**
     * 計画と、うまく置けなかった回数（多いとあきらめる）、上流の池。
     *
     * @param pond 池にする列（x と z を 1 つの数にしたもの、ダムに近い行から）。まだ決めていなければ空
     * @param rows 今、水が入っている行
     */
    private record Entry(DamPlan plan, int fails, List<Long> pond, int rows) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(e -> e.plan.x()),
                Codec.INT.fieldOf("z").forGetter(e -> e.plan.z()),
                Codec.BOOL.fieldOf("along_x").forGetter(e -> e.plan.alongX()),
                Codec.INT.fieldOf("surface").forGetter(e -> e.plan.surface()),
                Codec.INT.listOf().fieldOf("depths").forGetter(e -> e.plan.depths()),
                Codec.INT.fieldOf("fails").forGetter(Entry::fails),
                Codec.LONG.listOf().optionalFieldOf("pond", List.of()).forGetter(Entry::pond),
                Codec.INT.optionalFieldOf("pond_rows", 0).forGetter(Entry::rows),
                Codec.INT.optionalFieldOf("before", 0).forGetter(e -> e.plan.before()),
                Codec.INT.optionalFieldOf("after", 0).forGetter(e -> e.plan.after())
        ).apply(i, (x, z, a, s, d, f, p, r, b, e) -> new Entry(new DamPlan(x, z, a, s, d, b, e), f, p, r)));

        Entry withFails(int n) {
            return new Entry(this.plan, n, this.pond, this.rows);
        }

        int row(long c) {
            return PondPlan.row(this.plan, new PondPlan.Col(ChunkPos.getX(c), ChunkPos.getZ(c)));
        }

        int lastRow() {
            return this.pond.isEmpty() ? 0 : this.row(this.pond.getLast());
        }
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
        this.dams.replaceAll(e -> e.plan.equals(plan) ? e.withFails(e.fails + 1) : e);
        this.setDirty();
    }

    public void worked(DamPlan plan) {
        this.dams.replaceAll(e -> e.plan.equals(plan) && e.fails > 0 ? e.withFails(0) : e);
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

    /** 近くの川からダムの場所を探して決める。無ければ null。pondOnly なら、上流に池ができる所だけ */
    @Nullable
    public DamPlan search(ServerLevel level, BlockPos from, RandomSource random, boolean pondOnly) {
        // あきらめたダムは忘れて、場所を探しなおす（ずっと残すと、その川には二度と作れない）
        if (this.dams.removeIf(e -> e.fails >= GIVE_UP && e.rows == 0 && center(e.plan).distSqr(from) < APART * APART)) {
            this.setDirty();
        }
        if (this.nearest(from, APART, true) != null) {
            return null;
        }
        DamPlan best = choose(level, candidates(level, from, random), pondOnly);
        if (best != null) {
            this.dams.add(new Entry(best, 0, List.of(), 0));
            this.setDirty();
        }
        return best;
    }

    private static List<DamPlan> candidates(ServerLevel level, BlockPos from, RandomSource random) {
        Set<DamPlan> out = new HashSet<>();
        for (int i = 0; i < 40; i++) {
            int x = from.getX() + random.nextInt(65) - 32, z = from.getZ() + random.nextInt(65) - 32;
            int surface = surface(level, x, from.getY() + 3, z);
            if (surface == Integer.MIN_VALUE) {
                continue;
            }
            DamPlan.Water water = (wx, wz) -> depth(level, wx, surface, wz);
            for (boolean alongX : new boolean[]{true, false}) {
                DamPlan p = DamPlan.through(water, x, z, surface, alongX);
                if (p != null) {
                    out.add(p);
                }
            }
        }
        return out.stream().sorted(Comparator.comparingInt(DamPlan::size)).toList();
    }

    /** 少ないブロックで作れる所から見て、上流に池ができる所を選ぶ。無ければ、一番少ないブロックの所 */
    @Nullable
    private static DamPlan choose(ServerLevel level, List<DamPlan> candidates, boolean pondOnly) {
        for (DamPlan p : candidates.subList(0, Math.min(8, candidates.size()))) {
            PondPlan pond = pond(level, p);
            if (pond != null) {
                return pond.dam();
            }
        }
        return pondOnly || candidates.isEmpty() ? null : candidates.getFirst();
    }

    @Nullable
    private static PondPlan pond(ServerLevel level, DamPlan plan) {
        int y = plan.surface() + 1;
        return PondPlan.behind(plan, (x, z) -> ground(level, new BlockPos(x, y, z)));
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

    // ---- 上流の池 ----

    /** 池の水を動かす間隔と、池の形を決めなおす間隔（tick） */
    public static final int POND_STEP = 40;
    private static final int POND_SEARCH = 400;

    /** ダムができていれば 1 行ずつ水がたまり、壊れていれば遠い側から 1 行ずつ引く */
    public void tickPonds(ServerLevel level) {
        for (int i = 0; i < this.dams.size(); i++) {
            Entry e = this.dams.get(i);
            if (!level.hasChunksAt(center(e.plan).offset(-40, 0, -40), center(e.plan).offset(40, 0, 40))) {
                continue;
            }
            Entry next = this.stepPond(level, e);
            if (next != e) {
                this.dams.set(i, next);
                this.setDirty();
            }
        }
    }

    private Entry stepPond(ServerLevel level, Entry e) {
        if (!missing(level, e.plan).isEmpty()) {
            if (e.rows == 0) {
                return e;
            }
            // 1 行まるごと消す（1 つずつだと、両どなりの水源からまた水源ができる）
            this.setRow(level, e, e.rows, false);
            return new Entry(e.plan, e.fails, e.rows == 1 ? List.of() : e.pond, e.rows - 1);
        }
        if (e.rows == 0) {
            if (level.getGameTime() % POND_SEARCH != 0 || !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
                return e;
            }
            PondPlan p = pond(level, e.plan);
            if (p == null) {
                return e;
            }
            if (!p.dam().equals(e.plan)) {
                // 袖を足せば池になる。ビーバーが袖を作るのを待つ
                return new Entry(p.dam(), 0, List.of(), 0);
            }
            e = new Entry(e.plan, e.fails, p.cells().stream().map(c -> ChunkPos.pack(c.x(), c.z())).toList(), 0);
        }
        if (e.rows >= e.lastRow()) {
            return e;
        }
        this.setRow(level, e, e.rows + 1, true);
        return new Entry(e.plan, e.fails, e.pond, e.rows + 1);
    }

    private void setRow(ServerLevel level, Entry e, int row, boolean fill) {
        for (long c : e.pond) {
            if (e.row(c) != row) {
                continue;
            }
            BlockPos pos = new BlockPos(ChunkPos.getX(c), e.plan.surface() + 1, ChunkPos.getZ(c));
            BlockState s = level.getBlockState(pos);
            if (fill ? isOpen(s) : s.is(Blocks.WATER)) {
                level.setBlock(pos, (fill ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 3);
            }
        }
    }

    /** 水を入れてよい所（空気・草花・水草） */
    private static boolean isOpen(BlockState s) {
        return s.canBeReplaced() || s.getBlock() instanceof VegetationBlock || s.is(Blocks.SUGAR_CANE);
    }

    private static PondPlan.Ground ground(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return PondPlan.Ground.NO;
        }
        BlockState s = level.getBlockState(pos);
        if (s.getFluidState().is(FluidTags.WATER)) {
            return PondPlan.Ground.HIGHER;
        }
        if (isBuilding(s)) {
            return PondPlan.Ground.NO;
        }
        if (!isOpen(s)) {
            return s.isCollisionShapeFullBlock(level, pos) ? PondPlan.Ground.WALL : PondPlan.Ground.NO;
        }
        BlockState below = level.getBlockState(pos.below());
        return below.getFluidState().is(FluidTags.WATER) ? PondPlan.Ground.WATER
                : isGround(below) ? PondPlan.Ground.LAND : PondPlan.Ground.NO;
    }

    /** 池の今の行と全部の行、水を入れる列の数（{@code /eco dam} 用） */
    public int[] pond(DamPlan plan) {
        for (Entry e : this.dams) {
            if (e.plan.equals(plan)) {
                return new int[]{e.rows, e.lastRow(), e.pond.size()};
            }
        }
        return new int[3];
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
