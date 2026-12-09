package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.pochi.pochimod.entity.ModEntityTypes;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class HermitCrab extends Animal {
    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.COD_BUCKET, Items.SALMON_BUCKET);
    public final net.minecraft.world.entity.AnimationState idleAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;
    private static final EntityDataAccessor<Optional<BlockState>> DATA_CARRY_STATE = SynchedEntityData.defineId(HermitCrab.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    /** 種類（HermitCrabVariant の並び順）。殻の色と、背負えるブロックが決まる */
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(HermitCrab.class, EntityDataSerializers.INT);
    public int eggTime = this.random.nextInt(6000) + 600;
    public HermitCrab(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }

    public HermitCrabVariant getVariant() {
        HermitCrabVariant[] all = HermitCrabVariant.values();
        int i = this.entityData.get(DATA_VARIANT);
        return i >= 0 && i < all.length ? all[i] : HermitCrabVariant.SAND;
    }

    public void setVariant(HermitCrabVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.ordinal());
    }

    /** 湧いたとき（自然湧き・スポーンエッグ・コマンド）に種類を決める。繁殖で生まれた子は getBreedOffspring で決める */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
                                                                   net.minecraft.world.DifficultyInstance difficulty,
                                                                   net.minecraft.world.entity.EntitySpawnReason reason,
                                                                   @Nullable net.minecraft.world.entity.SpawnGroupData spawnData) {
        if (reason != net.minecraft.world.entity.EntitySpawnReason.BREEDING) {
            setVariant(HermitCrabVariant.random(level.getRandom()));
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public InteractionResult mobInteract(Player p_28298_, InteractionHand p_28299_) {
        ItemStack itemstack = p_28298_.getItemInHand(p_28299_);
        if (itemstack.getItem() instanceof BlockItem blockItem && !this.isBaby()) {
            // 背負えるブロックは種類（殻の色）で決まる
            if (!getVariant().canCarry(blockItem.getBlock().defaultBlockState())) {
                if (!this.level().isClientSide()) {
                    p_28298_.displayClientMessage(net.minecraft.network.chat.Component.translatable("entity.pochimod.hermit_crab.cannot_carry"), true);
                }
                return InteractionResult.FAIL;
            }
            // 渡したブロックは1個減り、前に背負っていたブロックは返す
            if (!this.level().isClientSide()) {
                BlockState old = getCarriedBlock();
                if (old != null) {
                    this.spawnAtLocation((ServerLevel) this.level(), old.getBlock().asItem().getDefaultInstance());
                }
                setCarriedBlock(blockItem.getBlock().defaultBlockState());
                itemstack.consume(1, p_28298_);
            }
            p_28298_.playSound(SoundEvents.CHEST_OPEN, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(p_28298_, p_28299_);
        }
    }

    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CARRY_STATE, Optional.empty());
        builder.define(DATA_VARIANT, HermitCrabVariant.SAND.ordinal());
    }

    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput p_32520_) {
        super.addAdditionalSaveData(p_32520_);
        p_32520_.putString("variant", getVariant().id());
        BlockState blockstate = this.getCarriedBlock();
        if (blockstate != null) {
            p_32520_.store("carried", net.minecraft.world.level.block.state.BlockState.CODEC, blockstate);
        }
    }

    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput p_32511_) {
        super.readAdditionalSaveData(p_32511_);
        // 種類がない古いデータは砂色にする
        setVariant(HermitCrabVariant.byId(p_32511_.getStringOr("variant", HermitCrabVariant.SAND.id())));
        setCarriedBlock(p_32511_.read("carried", net.minecraft.world.level.block.state.BlockState.CODEC)
                .filter(s -> !s.isAir()).orElse(null));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        HermitCrab child = ModEntityTypes.HERMIT_CRAB.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
        if (child != null) {
            HermitCrabVariant other = p_146744_ instanceof HermitCrab crab ? crab.getVariant() : getVariant();
            child.setVariant(HermitCrabVariant.inherit(getVariant(), other, this.random));
        }
        return child;
    }

    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.isAlive() && !this.isBaby() && --this.eggTime <= 0) {
            BlockState carried = getCarriedBlock();
            // 種類を分ける前に背負わせた、今の種類では背負えないブロックは、増やさずに一度だけ返して降ろす
            if (carried != null && !getVariant().canCarry(carried)) {
                this.spawnAtLocation((ServerLevel) this.level(), carried.getBlock().asItem().getDefaultInstance());
                setCarriedBlock(null);
                return;
            }
            if(!(getCarriedBlock() == null)) {
                BlockState state = getCarriedBlock();
                ItemStack stack = state.getBlock().asItem().getDefaultInstance();
                this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                this.spawnAtLocation((ServerLevel) this.level(), stack);
                this.gameEvent(GameEvent.ENTITY_PLACE);
                this.eggTime = this.random.nextInt(6000) + 6000; // 5〜10分
            }
        }
    }

    public void setCarriedBlock(@javax.annotation.Nullable BlockState p_32522_) {
        this.entityData.set(DATA_CARRY_STATE, Optional.ofNullable(p_32522_));
    }

    @javax.annotation.Nullable
    public BlockState getCarriedBlock() {
        return this.entityData.get(DATA_CARRY_STATE).orElse((BlockState)null);
    }

    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            --this.idleAnimationTimeout;
        }
    }

    public int getIdleAnimationTimeout(){
        return this.idleAnimationTimeout;
    }

    protected void updateWalkAnimation(float v) {
        float f;
        if (this.getPose() == Pose.STANDING) {
            f = Math.min(v * 6.0F, 1.0F);
        } else {
            f = 0.0F;
        }

        this.walkAnimation.update(f, 0.2F, this.isBaby() ? 3.0F : 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
        }
        adaptTextureToBlockBelow();
    }

    private void adaptTextureToBlockBelow() {
        // エンティティの現在位置の下にあるブロックの位置を取得
        BlockPos belowPos = this.blockPosition().below();
        BlockState blockState = this.level().getBlockState(belowPos);

        // ブロックのテクスチャ情報を取得してエンティティに適用するロジックを実装
        // 具体的な実装はレンダリング部分で行います
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.SALMON);
    }

    public boolean isTame() {
        return false;
    }

    public enum BlockBehavior {
        ANVIL, OBSIDIAN, TNT, MAGMA, FIRE, SAND_GRAVEL, CACTUS, NONE;

        public static BlockBehavior of(BlockState state) {
            Block block = state.getBlock();
            if (block == Blocks.ANVIL || block == Blocks.CHIPPED_ANVIL || block == Blocks.DAMAGED_ANVIL) return ANVIL;
            if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN) return OBSIDIAN;
            if (block == Blocks.TNT) return TNT;
            if (block == Blocks.MAGMA_BLOCK) return MAGMA;
            if (block == Blocks.FIRE || block == Blocks.SOUL_FIRE) return FIRE;
            if (block == Blocks.SAND || block == Blocks.RED_SAND || block == Blocks.GRAVEL) return SAND_GRAVEL;
            if (block == Blocks.CACTUS) return CACTUS;
            return NONE;
        }
    }
}
