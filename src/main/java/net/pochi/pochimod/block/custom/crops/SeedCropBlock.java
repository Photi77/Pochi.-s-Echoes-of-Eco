package net.pochi.pochimod.block.custom.crops;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BeetrootBlock;

import java.util.function.Supplier;

/**
 * 成長段階が4つ（AGE 0〜3）の作物。作物ごとの違いは種だけなので、種を受け取って使い回す。
 * 種のアイテムはブロックより後に登録されるため、Supplier で受け取る。
 */
public class SeedCropBlock extends BeetrootBlock {
    private final Supplier<? extends ItemLike> seed;

    public SeedCropBlock(Properties properties, Supplier<? extends ItemLike> seed) {
        super(properties);
        this.seed = seed;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return this.seed.get();
    }
}
