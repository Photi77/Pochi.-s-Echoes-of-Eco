package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.entity.ai.FlockGoal;
import org.jetbrains.annotations.Nullable;

/**
 * ヤクシカ（屋久島バイオーム固有の小型シカ）
 * 能力「林床再生」: 200tick ごとに、草/苔ブロックの上にいる場合、周囲の地面に植物を自然発生させる。
 */
public class YakushimaDeer extends Animal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.WHEAT);
    private int bonemealCooldown = 0;

    public YakushimaDeer(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(2, new FlockGoal.Builder<>(this, YakushimaDeer.class)
                .perceptionRadius(10.0).maxSpeed(0.18).playerFleeRadius(10.0f)
                .personality(FlockGoal.Personality.TIMID).flockType(FlockGoal.FlockType.LAND)
                .predators(java.util.List.of(HarpyEagle.class, Jackal.class), 12.0f).build());
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.2D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.bonemealCooldown > 0) {
                this.bonemealCooldown--;
            } else {
                this.bonemealCooldown = 1200; // 1分に1回
                BlockState below = this.level().getBlockState(this.blockPosition().below());
                if (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.MOSS_BLOCK)) {
                    if (this.level() instanceof ServerLevel serverLevel) {
                        this.tryPlantNearby(serverLevel);
                    }
                }
            }
        }
    }

    private void tryPlantNearby(ServerLevel serverLevel) {
        BlockPos myPos = this.blockPosition();
        // 周り（半径3）に花やシダがもう6本以上あれば植えない（一面が埋まらないように）
        if (countNearby(serverLevel, myPos, 3, s -> s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS) || s.is(Blocks.FERN)) >= 6) return;
        for (int attempts = 0; attempts < 10; attempts++) {
            int dx = this.random.nextInt(5) - 2;
            int dz = this.random.nextInt(5) - 2;
            BlockPos target = myPos.offset(dx, 0, dz);
            BlockState targetState = serverLevel.getBlockState(target);
            BlockState belowTarget = serverLevel.getBlockState(target.below());
            if (targetState.isAir() && belowTarget.is(Blocks.GRASS_BLOCK)) {
                int choice = this.random.nextInt(4);
                net.minecraft.world.level.block.Block plant = switch (choice) {
                    case 0 -> Blocks.DANDELION;
                    case 1 -> Blocks.POPPY;
                    case 2 -> Blocks.FERN;
                    default -> Blocks.AZURE_BLUET;
                };
                serverLevel.setBlock(target, plant.defaultBlockState(), 3);
                break;
            }
        }
    }

    @Override
    public boolean isFood(ItemStack pStack) {
        return FOOD_ITEMS.test(pStack);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mob) {
        return ModEntityTypes.YAKUSHIMA_DEER.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pPos, BlockState pBlock) {
        this.playSound(SoundEvents.HORSE_STEP, 0.15F, 1.0F);
    }

    private static int countNearby(ServerLevel level, BlockPos center, int radius, java.util.function.Predicate<BlockState> test) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            if (test.test(level.getBlockState(p))) count++;
        }
        return count;
    }
}
