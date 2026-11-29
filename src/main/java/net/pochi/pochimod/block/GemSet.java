package net.pochi.pochimod.block;

import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.pochi.pochimod.block.custom.budding.BuddingGemBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * 1種類の宝石のブロック一式（塊、芽生えたブロック、芽3段階、クラスター）。アメジストと同じ構成。
 * <p>
 * 新しい宝石は {@link ModBlocks} に {@code GemSet.register("名前")} を足す。
 */
public final class GemSet {
    private static final List<GemSet> ALL = new ArrayList<>();

    private final String name;
    private final DeferredHolder<Block, Block> block;
    private final DeferredHolder<Block, Block> budding;
    private final DeferredHolder<Block, Block> smallBud;
    private final DeferredHolder<Block, Block> mediumBud;
    private final DeferredHolder<Block, Block> largeBud;
    private final DeferredHolder<Block, Block> cluster;

    private GemSet(String name, Function<Properties, Block> buddingFactory) {
        this.name = name;
        this.block = ModBlocks.registryBlock(name + "_block", AmethystBlock::new,
                () -> base().lightLevel(state -> 8).requiresCorrectToolForDrops());
        this.smallBud = bud("small_" + name + "_bud", 3, 4, 1);
        this.mediumBud = bud("medium_" + name + "_bud", 4, 3, 2);
        this.largeBud = bud("large_" + name + "_bud", 5, 3, 4);
        this.cluster = bud(name + "_cluster", 7, 3, 5);
        this.budding = ModBlocks.registryBlock("budding_" + name,
                buddingFactory != null ? buddingFactory : props -> new BuddingGemBlock(props, smallBud, mediumBud, largeBud, cluster),
                () -> base().requiresCorrectToolForDrops());
        ALL.add(this);
    }

    public static GemSet register(String name) {
        return new GemSet(name, null);
    }

    /** 芽生えたブロックだけ、独自の育ち方にする */
    public static GemSet register(String name, Function<Properties, Block> buddingFactory) {
        return new GemSet(name, buddingFactory);
    }

    private static Properties base() {
        return Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).strength(3f);
    }

    private static DeferredHolder<Block, Block> bud(String name, int height, int width, int light) {
        return ModBlocks.registryBlock(name, props -> new AmethystClusterBlock(height, width, props),
                () -> base().lightLevel(state -> light).pushReaction(PushReaction.DESTROY));
    }

    /** 登録したすべての宝石（登録した順） */
    public static List<GemSet> all() {
        return Collections.unmodifiableList(ALL);
    }

    public String name() { return name; }

    public DeferredHolder<Block, Block> block() { return block; }

    public DeferredHolder<Block, Block> budding() { return budding; }

    public DeferredHolder<Block, Block> smallBud() { return smallBud; }

    public DeferredHolder<Block, Block> mediumBud() { return mediumBud; }

    public DeferredHolder<Block, Block> largeBud() { return largeBud; }

    public DeferredHolder<Block, Block> cluster() { return cluster; }
}
