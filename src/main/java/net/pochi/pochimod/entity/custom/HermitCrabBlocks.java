package net.pochi.pochimod.entity.custom;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ヤドカリが背負える（増やせる）ブロックの抽選。
 * <p>
 * 湧いたときに、すべてのブロックの中から {@link #MIN_COUNT}〜{@link #MAX_COUNT} 個を同じ確率で選ぶ。
 * 繁殖で生まれた子は、両親のブロックを合わせた中から選び、ときどき新しいブロックが 1 つ混ざる。
 */
public final class HermitCrabBlocks {

    public static final int MIN_COUNT = 3;
    public static final int MAX_COUNT = 5;
    /** 繁殖で生まれた子に、両親の持っていない新しいブロックが 1 つ混ざる確率 */
    private static final float MUTATION_CHANCE = 0.1F;

    /** サバイバルで手に入らない・増やすと困るブロック。抽選に入れない */
    private static final Set<Block> EXCLUDED = Set.of(
            Blocks.BEDROCK, Blocks.BARRIER, Blocks.LIGHT,
            Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.REPEATING_COMMAND_BLOCK,
            Blocks.STRUCTURE_BLOCK, Blocks.STRUCTURE_VOID, Blocks.JIGSAW,
            Blocks.TEST_BLOCK, Blocks.TEST_INSTANCE_BLOCK,
            Blocks.SPAWNER, Blocks.TRIAL_SPAWNER, Blocks.VAULT,
            Blocks.END_PORTAL_FRAME, Blocks.REINFORCED_DEEPSLATE, Blocks.BUDDING_AMETHYST,
            Blocks.PETRIFIED_OAK_SLAB);

    /** 抽選の候補。レジストリが固まってから初めて使うときに作る */
    private static volatile List<Block> candidates;

    private HermitCrabBlocks() {}

    /** 抽選の候補（アイテムになるブロックだけ。壁掛けたいまつのような、別のブロックと同じアイテムになるものは除く） */
    public static List<Block> candidates() {
        List<Block> list = candidates;
        if (list == null) {
            List<Block> built = new ArrayList<>();
            for (Block block : BuiltInRegistries.BLOCK) {
                if (isCandidate(block)) built.add(block);
            }
            candidates = list = List.copyOf(built);
        }
        return list;
    }

    public static boolean isCandidate(Block block) {
        if (block.defaultBlockState().isAir() || EXCLUDED.contains(block)) return false;
        return block.asItem() instanceof BlockItem item && item.getBlock() == block;
    }

    /** 湧いたときの抽選。候補から重ならないように 3〜5 個選ぶ */
    public static List<Block> roll(RandomSource random) {
        return pick(candidates(), count(random), random);
    }

    /** 古いデータ用。背負っているブロックがあれば、それを残して残りを抽選する */
    public static List<Block> rollKeeping(Block keep, RandomSource random) {
        if (keep == null || !isCandidate(keep)) return roll(random);
        Set<Block> result = new LinkedHashSet<>();
        result.add(keep);
        int n = count(random);
        List<Block> all = candidates();
        while (result.size() < n) result.add(all.get(random.nextInt(all.size())));
        return List.copyOf(result);
    }

    /** 繁殖で生まれる子のブロック。両親のブロックを合わせた中から選び、10% で 1 つを新しいブロックに入れ替える */
    public static List<Block> inherit(List<Block> a, List<Block> b, RandomSource random) {
        Set<Block> pool = new LinkedHashSet<>(a);
        pool.addAll(b);
        if (pool.isEmpty()) return roll(random);
        List<Block> picked = new ArrayList<>(pick(new ArrayList<>(pool), count(random), random));
        if (random.nextFloat() < MUTATION_CHANCE) {
            List<Block> all = candidates();
            Block fresh = all.get(random.nextInt(all.size()));
            if (!picked.contains(fresh)) picked.set(random.nextInt(picked.size()), fresh);
        }
        return List.copyOf(picked);
    }

    private static int count(RandomSource random) {
        return MIN_COUNT + random.nextInt(MAX_COUNT - MIN_COUNT + 1);
    }

    /** from から重ならないように n 個選ぶ（足りなければ全部） */
    private static List<Block> pick(List<Block> from, int n, RandomSource random) {
        if (from.size() <= n) return List.copyOf(from);
        Set<Block> result = new LinkedHashSet<>();
        while (result.size() < n) result.add(from.get(random.nextInt(from.size())));
        return List.copyOf(result);
    }
}
