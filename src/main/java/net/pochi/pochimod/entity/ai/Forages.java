package net.pochi.pochimod.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.effect.ModEffects;
import net.pochi.pochimod.item.ModItems;

/**
 * 何種類かの動物が同じように使う {@link ForageBlockGoal}。
 * 1 種類だけが使うものは、その動物のクラスの registerGoals に書く。
 */
public final class Forages {
    private Forages() {}

    /** シカ・メスジカ：シナモンの原木からシナモン。strip で皮を剥いだ原木にする。 */
    public static ForageBlockGoal cinnamon(PathfinderMob mob, boolean strip) {
        return ForageBlockGoal.builder(mob)
                .target(s -> s.is(ModBlocks.CINNAMON.log().get()))
                .waitTicks(1200)
                .meal()
                .stepSound(SoundEvents.HORSE_STEP)
                .resetWait()
                .action((m, state, pos) -> {
                    int j = 1 + m.level().getRandom().nextInt(2);
                    ForageBlockGoal.holdOrDrop(m, pos, ModItems.CINNAMON, j);
                    m.playSound(SoundEvents.AXE_STRIP.value(), 1.0F, 1.0F);
                    if (strip) {
                        m.level().setBlock(pos, ModBlocks.CINNAMON.strippedLog().get().defaultBlockState(), 11);
                    }
                })
                .build(1.0F, 12, 4);
    }

    /** ジャコウネコ・ミツツボアリ：熟したコーヒーの実からコーヒー豆、実は若返る。 */
    public static ForageBlockGoal coffeeBeans(PathfinderMob mob) {
        return ForageBlockGoal.builder(mob)
                .target(s -> s.is(ModBlocks.COFFEE_FRUIT.get()) && s.getValue(BlockStateProperties.AGE_2) >= 2)
                .recheck(s -> s.is(ModBlocks.COFFEE_FRUIT.get()))
                .stepSound(SoundEvents.HORSE_STEP)
                .action((m, state, pos) -> {
                    int j = 5 + m.level().getRandom().nextInt(10);
                    ForageBlockGoal.holdOrDrop(m, pos, ModItems.MUSK_COFFEE_BEANS, j);
                    m.playSound(SoundEvents.AXE_STRIP.value(), 1.0F, 1.0F);
                    m.level().setBlock(pos, state.setValue(BlockStateProperties.AGE_2, 0), 11);
                })
                .build(1.0F, 12, 4);
    }

    /** スカンク・ラーテル・ポッサム：蜂蜜の満ちた巣を荒らし、周りに「蜂蜜」の効果。 */
    public static ForageBlockGoal honeyRaid(PathfinderMob mob) {
        return ForageBlockGoal.builder(mob)
                .target(s -> (s.is(Blocks.BEEHIVE) || s.is(Blocks.BEE_NEST))
                        && s.getValue(BlockStateProperties.LEVEL_HONEY) >= 5)
                .recheck(s -> s.is(Blocks.BEEHIVE) || s.is(Blocks.BEE_NEST))
                .stepSound(SoundEvents.HORSE_STEP)
                .action((m, state, pos) -> {
                    for (LivingEntity entity : m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(10, 10, 10))) {
                        if (m.distanceToSqr(entity.getX(), entity.getY(), entity.getZ()) < 10.0D) {
                            entity.addEffect(new MobEffectInstance(ModEffects.HONEY, 5 + m.getRandom().nextInt(20)));
                        }
                    }
                    m.playSound(SoundEvents.AXE_STRIP.value(), 1.0F, 1.0F);
                    m.level().setBlock(pos, state.setValue(BlockStateProperties.LEVEL_HONEY, 0), 11);
                })
                .build(1.0F, 12, 4);
    }

    /** カラス・Folivore・オニオオハシ：葉を消して骨粉。 */
    public static ForageBlockGoal leafBoneMeal(PathfinderMob mob) {
        return ForageBlockGoal.builder(mob)
                .target(s -> s.getBlock() instanceof LeavesBlock)
                .resetWait()
                .action((m, state, pos) -> {
                    int j = 1 + m.level().getRandom().nextInt(2);
                    ForageBlockGoal.holdOrDrop(m, pos, () -> Items.BONE_MEAL, j, 8);
                    m.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                    m.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                })
                .build(1.0F, 12, 4);
    }
}
