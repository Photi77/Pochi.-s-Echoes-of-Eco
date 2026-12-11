package net.pochi.pochimod.entity.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.entity.ai.ForageBlockGoal;
import net.pochi.pochimod.entity.custom.base.RestingFlyer;

/** チョウ。休んだり飛んだりは {@link RestingFlyer}。月下美人の花を摘む */
public class Butterfly extends RestingFlyer {

    public Butterfly(EntityType<? extends Butterfly> type, Level level) {
        super(type, level);
    }

    @Override
    protected String animationPrefix() {
        return "animation.butterfly";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, ForageBlockGoal.builder(this)
                .target(s -> s.is(ModBlocks.QUEEN_OF_NIGHT.get()))
                .stepSound(SoundEvents.HOE_TILL.value(), 0.5F)
                .action((m, state, pos) -> {
                    int j = 1 + m.level().getRandom().nextInt(2);
                    ForageBlockGoal.holdOrDrop(m, pos, () -> ModBlocks.QUEEN_OF_NIGHT.get().asItem(), j);
                    m.playSound(SoundEvents.FOX_SNIFF, 50.0F, 50.0F);
                    m.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                })
                .build(1.0F, 12, 4));
    }
}
