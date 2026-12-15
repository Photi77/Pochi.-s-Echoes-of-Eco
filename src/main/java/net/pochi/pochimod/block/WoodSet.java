package net.pochi.pochimod.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.custom.FlammablePlanksBlock;
import net.pochi.pochimod.block.custom.ModFlammableRotatedPillarBlock;
import net.pochi.pochimod.block.custom.modleaves.FlammableLeavesBlock;
import net.pochi.pochimod.block.custom.modleaves.FruitLeavesBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 1種類の木から作られるブロック一式（原木、板材、葉、苗木、階段、ドアなど）。
 * <p>
 * 新しい木は {@link ModBlocks} に次の1文を足すだけで、全ブロックとアイテムの登録、クリエイティブタブへの追加まで済む。
 * <pre>{@code
 * public static final WoodSet MANGO = WoodSet.builder("mango", () -> MangoTreeGrower.INSTANCE).build();
 * }</pre>
 * 登録名は {@code <木>_log}、{@code stripped_<木>_log}、{@code <木>_planks} のように決まる。
 * <p>
 * モデル、テクスチャ、言語、レシピ、ルートテーブル、タグは別に用意すること。ボタンは未実装。
 */
public final class WoodSet {
    private static final List<WoodSet> ALL = new ArrayList<>();

    private final String name;
    private final DeferredHolder<Block, Block> log;
    private final DeferredHolder<Block, Block> wood;
    private final DeferredHolder<Block, Block> strippedLog;
    private final DeferredHolder<Block, Block> strippedWood;
    private final DeferredHolder<Block, Block> planks;
    private final DeferredHolder<Block, Block> leaves;
    private final DeferredHolder<Block, Block> sapling;
    private final DeferredHolder<Block, Block> stairs;
    private final DeferredHolder<Block, Block> slab;
    private final DeferredHolder<Block, Block> fence;
    private final DeferredHolder<Block, Block> fenceGate;
    private final DeferredHolder<Block, Block> pressurePlate;
    private final DeferredHolder<Block, Block> door;
    private final DeferredHolder<Block, Block> trapdoor;

    private WoodSet(Builder builder) {
        this.name = builder.name;

        // 原木
        this.strippedLog = block("stripped_" + name + "_log", builder.strippedLogFactory, () -> Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG));
        this.strippedWood = block("stripped_" + name + "_wood", ModFlammableRotatedPillarBlock::new, () -> Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD));
        this.log = block(name + "_log",
                builder.logFactory != null ? builder.logFactory : pillar(strippedLog),
                () -> Properties.ofFullCopy(Blocks.OAK_LOG));
        this.wood = block(name + "_wood", pillar(strippedWood), () -> Properties.ofFullCopy(Blocks.OAK_WOOD));

        // 葉と苗木
        Supplier<? extends Block> fruit = builder.hangingFruit;
        if (fruit != null) {
            this.leaves = block(name + "_leaves", props -> new FruitLeavesBlock(props, fruit),
                    () -> Properties.ofFullCopy(Blocks.OAK_LEAVES).strength(0.2F).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion());
        } else {
            this.leaves = block(name + "_leaves", FlammableLeavesBlock::new, () -> Properties.ofFullCopy(Blocks.OAK_LEAVES));
        }
        this.sapling = block(name + "_sapling", props -> new SaplingBlock(builder.grower.get(), props), () -> Properties.ofFullCopy(Blocks.OAK_SAPLING));

        // 建材
        this.planks = block(name + "_planks", FlammablePlanksBlock::new, () -> Properties.ofFullCopy(Blocks.OAK_PLANKS));
        this.stairs = block(name + "_stairs", props -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), props), () -> Properties.ofFullCopy(Blocks.OAK_PLANKS));
        this.slab = block(name + "_slab", SlabBlock::new, () -> Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2f));
        this.fence = block(name + "_fence", FenceBlock::new, () -> Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2f));
        this.fenceGate = block(name + "_fence_gate", props -> new FenceGateBlock(WoodType.OAK, props),
                () -> Properties.ofFullCopy(builder.vanillaGateAndPlate ? Blocks.OAK_FENCE_GATE : Blocks.OAK_PLANKS).strength(2.0F, 3.0F));
        this.pressurePlate = block(name + "_pressure_plate", props -> new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, props),
                () -> Properties.ofFullCopy(builder.vanillaGateAndPlate ? Blocks.OAK_PRESSURE_PLATE : Blocks.OAK_PLANKS).noCollision().strength(0.5F));
        this.door = block(name + "_door", props -> new DoorBlock(BlockSetType.DEFAULT_WOOD, props),
                () -> Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(3.0F).noOcclusion().isValidSpawn(Blocks::never));
        this.trapdoor = block(name + "_trapdoor", props -> new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, props),
                () -> Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(3.0F).noOcclusion().isValidSpawn(Blocks::never));

        ALL.add(this);
    }

    private static DeferredHolder<Block, Block> block(String name, Function<Properties, Block> factory, Supplier<BlockBehaviour.Properties> properties) {
        return ModBlocks.registryBlock(name, factory, properties);
    }

    private static Function<Properties, Block> pillar(Supplier<Block> stripped) {
        return props -> new ModFlammableRotatedPillarBlock(props, stripped);
    }

    /**
     * @param name   登録名の元（例：{@code "maple"}）
     * @param grower 苗木から育つ木
     */
    public static Builder builder(String name, Supplier<TreeGrower> grower) {
        return new Builder(name, grower);
    }

    /** 登録したすべての木（登録した順） */
    public static List<WoodSet> all() {
        return Collections.unmodifiableList(ALL);
    }

    public String name() { return name; }

    /** 原木4種をまとめたアイテムタグ（{@code <木>_logs}） */
    public TagKey<Item> logsTag() {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, name + "_logs"));
    }

    public DeferredHolder<Block, Block> log() { return log; }

    public DeferredHolder<Block, Block> wood() { return wood; }

    public DeferredHolder<Block, Block> strippedLog() { return strippedLog; }

    public DeferredHolder<Block, Block> strippedWood() { return strippedWood; }

    public DeferredHolder<Block, Block> planks() { return planks; }

    public DeferredHolder<Block, Block> leaves() { return leaves; }

    public DeferredHolder<Block, Block> sapling() { return sapling; }

    public DeferredHolder<Block, Block> stairs() { return stairs; }

    public DeferredHolder<Block, Block> slab() { return slab; }

    public DeferredHolder<Block, Block> fence() { return fence; }

    public DeferredHolder<Block, Block> fenceGate() { return fenceGate; }

    public DeferredHolder<Block, Block> pressurePlate() { return pressurePlate; }

    public DeferredHolder<Block, Block> door() { return door; }

    public DeferredHolder<Block, Block> trapdoor() { return trapdoor; }

    /** 原木、葉、苗木など、木そのものを作るブロック */
    public List<DeferredHolder<Block, Block>> treeBlocks() {
        return List.of(log, wood, strippedLog, strippedWood, planks, leaves, sapling);
    }

    /** 板材から作る建材 */
    public List<DeferredHolder<Block, Block>> buildingBlocks() {
        return List.of(stairs, slab, fence, fenceGate, pressurePlate, door, trapdoor);
    }

    public static final class Builder {
        private final String name;
        private final Supplier<TreeGrower> grower;
        private Supplier<? extends Block> hangingFruit;
        private Function<Properties, Block> logFactory;
        private Function<Properties, Block> strippedLogFactory = ModFlammableRotatedPillarBlock::new;
        private boolean vanillaGateAndPlate = false;

        private Builder(String name, Supplier<TreeGrower> grower) {
            this.name = name;
            this.grower = grower;
        }

        /** 葉に骨粉を使うと、この実がぶら下がる */
        public Builder hangingFruit(Supplier<? extends Block> fruitBlock) {
            this.hangingFruit = fruitBlock;
            return this;
        }

        /** 原木と皮をはいだ原木を、独自のブロックにする */
        public Builder logs(Function<Properties, Block> factory) {
            this.logFactory = factory;
            this.strippedLogFactory = factory;
            return this;
        }

        /** フェンスゲートと感圧板の性質を、板材ではなくバニラのオークのものに合わせる */
        public Builder vanillaGateAndPlate() {
            this.vanillaGateAndPlate = true;
            return this;
        }

        public WoodSet build() {
            return new WoodSet(this);
        }
    }
}
