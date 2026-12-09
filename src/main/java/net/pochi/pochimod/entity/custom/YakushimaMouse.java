package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import org.jetbrains.annotations.Nullable;

/**
 * ヤクシマヒメネズミ（屋久島バイオーム固有の極小ネズミ）
 * 能力「種子散布」: 150tick ごとに、隣接する草ブロック上にシダや花を植える。
 * 能力「種倍返し」: 小麦の種でインタラクト時、50%の確率で種 2 個をドロップ。
 */
public class YakushimaMouse extends Animal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.WHEAT_SEEDS);
    private int seedCooldown = 0;

    public YakushimaMouse(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 4.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.seedCooldown > 0) {
                this.seedCooldown--;
            } else {
                this.seedCooldown = 1200; // 1分に1回
                if (this.level() instanceof ServerLevel serverLevel) {
                    this.tryPlantNearby(serverLevel);
                }
            }
        }
    }

    private void tryPlantNearby(ServerLevel serverLevel) {
        BlockPos myPos = this.blockPosition();
        // 周り（半径3）に花やシダがもう6本以上あれば植えない（一面が埋まらないように）
        if (countNearby(serverLevel, myPos, 3, s -> s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS) || s.is(Blocks.FERN)) >= 6) return;
        for (int attempts = 0; attempts < 8; attempts++) {
            int dx = this.random.nextInt(3) - 1;
            int dz = this.random.nextInt(3) - 1;
            BlockPos target = myPos.offset(dx, 0, dz);
            BlockState targetState = serverLevel.getBlockState(target);
            BlockState belowTarget = serverLevel.getBlockState(target.below());
            if (targetState.isAir() && (belowTarget.is(Blocks.GRASS_BLOCK) || belowTarget.is(Blocks.DIRT))) {
                net.minecraft.world.level.block.Block plant = (this.random.nextInt(2) == 0) ? Blocks.FERN : Blocks.DANDELION;
                serverLevel.setBlock(target, plant.defaultBlockState(), 3);
                break;
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        boolean seeds = itemstack.is(Items.WHEAT_SEEDS);
        int before = itemstack.getCount();
        InteractionResult result = super.mobInteract(player, hand);
        // 種を食べたとき（繁殖のエサとして減ったとき）だけ、ためこんだ種を分けてくれる
        if (seeds && !this.level().isClientSide() && itemstack.getCount() < before && this.random.nextFloat() < 0.5f) {
            this.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), new ItemStack(Items.WHEAT_SEEDS, 2));
        }
        return result;
    }

    @Override
    public boolean isFood(ItemStack pStack) {
        return FOOD_ITEMS.test(pStack);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mob) {
        return ModEntityTypes.YAKUSHIMA_MOUSE.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pPos, BlockState pBlock) {
        this.playSound(SoundEvents.RABBIT_JUMP, 0.1F, 1.0F);
    }

    private static int countNearby(ServerLevel level, BlockPos center, int radius, java.util.function.Predicate<BlockState> test) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            if (test.test(level.getBlockState(p))) count++;
        }
        return count;
    }
}
