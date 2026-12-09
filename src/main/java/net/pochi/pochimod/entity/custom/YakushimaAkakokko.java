package net.pochi.pochimod.entity.custom;
import net.pochi.pochimod.sound.VanillaSounds;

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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.entity.ai.FlockGoal;
import org.jetbrains.annotations.Nullable;

/**
 * ヤクシマアカコッコ（屋久島バイオーム固有の小鳥）
 * 能力「果実散布」: 400tick ごとに、周囲の草ブロック上に甘い木の実の低木（age=0）を植える。
 * 能力「果実歌唱」: 甘い木の実を与えると、周囲のプレイヤー全員に LUCK 効果（60秒）を付与。
 */
public class YakushimaAkakokko extends Animal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.SWEET_BERRIES);
    private int berryCooldown = 0;
    private boolean isSinging = false;
    private int singingTimer = 0;

    public YakushimaAkakokko(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FlockGoal.Builder<>(this, YakushimaAkakokko.class)
                .perceptionRadius(8.0).maxSpeed(0.18).playerFleeRadius(10.0f)
                .personality(FlockGoal.Personality.TIMID).flockType(FlockGoal.FlockType.AERIAL)
                .predators(java.util.List.of(HarpyEagle.class), 12.0f).build());
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.4D));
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
            // 果実散布
            if (this.berryCooldown > 0) {
                this.berryCooldown--;
            } else {
                this.berryCooldown = 2400; // 2分に1回
                if (this.level() instanceof ServerLevel serverLevel) {
                    this.tryPlantBerryBush(serverLevel);
                }
            }
            // 歌唱カウントダウン
            if (this.isSinging) {
                this.singingTimer--;
                if (this.singingTimer <= 0) {
                    this.isSinging = false;
                }
            }
        }
    }

    private void tryPlantBerryBush(ServerLevel serverLevel) {
        BlockPos myPos = this.blockPosition();
        // 周り（半径5）にスイートベリーの茂みがもう3つ以上あれば植えない（とげで歩けなくならないように）
        if (countNearby(serverLevel, myPos, 5, s -> s.is(Blocks.SWEET_BERRY_BUSH)) >= 3) return;
        for (int attempts = 0; attempts < 10; attempts++) {
            int dx = this.random.nextInt(11) - 5;
            int dz = this.random.nextInt(11) - 5;
            BlockPos target = myPos.offset(dx, 0, dz);
            BlockState targetState = serverLevel.getBlockState(target);
            BlockState belowTarget = serverLevel.getBlockState(target.below());
            if (targetState.isAir() && belowTarget.is(Blocks.GRASS_BLOCK)) {
                serverLevel.setBlock(target, Blocks.SWEET_BERRY_BUSH.defaultBlockState(), 3);
                break;
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        boolean berries = itemstack.is(Items.SWEET_BERRIES);
        int before = itemstack.getCount();
        InteractionResult result = super.mobInteract(player, hand);
        // ベリーを食べたとき（繁殖のエサとして減ったとき）だけ歌う
        if (berries && !this.level().isClientSide() && !this.isSinging && itemstack.getCount() < before) {
            this.isSinging = true;
            this.singingTimer = 200;
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10))
                        .forEach(p -> p.addEffect(new MobEffectInstance(MobEffects.LUCK, 60 * 20, 0)));
            }
        }
        return result;
    }

    @Override
    public boolean isFood(ItemStack pStack) {
        return FOOD_ITEMS.test(pStack);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mob) {
        return ModEntityTypes.YAKUSHIMA_AKAKOKKO.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pPos, BlockState pBlock) {
        this.playSound(VanillaSounds.CHICKEN_STEP, 0.1F, 1.0F);
    }

    private static int countNearby(ServerLevel level, BlockPos center, int radius, java.util.function.Predicate<BlockState> test) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            if (test.test(level.getBlockState(p))) count++;
        }
        return count;
    }
}
