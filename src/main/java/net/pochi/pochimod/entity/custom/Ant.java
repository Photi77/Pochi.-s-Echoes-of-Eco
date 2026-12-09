package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.entity.ai.AntPickUpitemGoal;
import net.pochi.pochimod.entity.ai.WantToChestGoal;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Ant extends Animal implements InventoryCarrier {

    /** プレイヤーが死んで落とした物に付ける印（AntEventHandler） */
    public static final String PLAYER_DEATH_DROP = "pochimod.player_death_drop";

    private static final Vec3i ITEM_PICKUP_REACH = new Vec3i(1, 1, 1);
    private final SimpleContainer inventory = new SimpleContainer(1);
    public final net.minecraft.world.entity.AnimationState idleAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;

    //private static final EntityDataAccessor<Optional<BlockPos>> DATA_START_POS = SynchedEntityData.defineId(Ant.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Optional<BlockPos>> DATA_GOAL_POS = SynchedEntityData.defineId(Ant.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);

    private static final List<Item> WANT = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().toList();
    private static final Set<Item> WANTED_ITEMS = new HashSet<Item>(WANT);

    public Ant(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(4, new AntPickUpitemGoal(this));
        this.goalSelector.addGoal(5, new WantToChestGoal(this));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.2D, Ingredient.of(Items.SUGAR), false));
        //this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GOAL_POS, Optional.empty());
    }

    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput p_32520_) {
        super.addAdditionalSaveData(p_32520_);
        this.writeInventoryToTag(p_32520_);
        BlockPos pos = this.getChestPos();
        if (pos != null) {
            p_32520_.store("pos", net.minecraft.core.BlockPos.CODEC, pos);
        }
    }

    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput p_32511_) {
        super.readAdditionalSaveData(p_32511_);
        this.readInventoryFromTag(p_32511_);
        p_32511_.read("pos", net.minecraft.core.BlockPos.CODEC).ifPresent(this::setChestPos);
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_29502_) {
        return SoundEvents.SILVERFISH_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    protected void playStepSound(BlockPos p_29492_, BlockState p_29493_) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.ANT.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            --this.idleAnimationTimeout;
        }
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
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.SUGAR);
    }

    public void setChestPos(@javax.annotation.Nullable BlockPos p_32522_) {
        this.entityData.set(DATA_GOAL_POS, Optional.ofNullable(p_32522_));
    }

    @javax.annotation.Nullable
    public BlockPos getChestPos() {
        return this.entityData.get(DATA_GOAL_POS).orElse((BlockPos) null);
    }


    @Override
    public SimpleContainer getInventory() {
        return this.inventory;
    }

    /** 拾えるか。プレイヤーが死んで落とした物と、拾えない状態の物は拾わない */
    public boolean canTake(ItemEntity itemEntity) {
        return itemEntity.isAlive() && !itemEntity.hasPickUpDelay() && !itemEntity.getTags().contains(PLAYER_DEATH_DROP)
                && this.inventory.canAddItem(itemEntity.getItem());
    }

    /** 持てるだけ拾い、残りはその場に置いておく */
    public void pickUpItem(ItemEntity itemEntity) {
        ItemStack rest = this.inventory.addItem(itemEntity.getItem());
        if (rest.isEmpty()) itemEntity.discard();
        else itemEntity.setItem(rest);
    }

    /** 死んだら、持っている物を落とす */
    @Override
    protected void dropEquipment(ServerLevel level) {
        super.dropEquipment(level);
        this.inventory.removeAllItems().forEach(stack -> this.spawnAtLocation(level, stack));
    }

    public boolean wantsToPickUp(ItemStack p_35543_) {
        Item item = p_35543_.getItem();
        return WANTED_ITEMS.contains(item) && this.getInventory().canAddItem(p_35543_);
    }

    /** 入るだけチェストに入れ、残りは持っておく */
    public void moveItemsToChest(BlockEntity blockEntity) {
        if (blockEntity instanceof ChestBlockEntity chest) {
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stack = this.inventory.getItem(i);
                if (!stack.isEmpty()) this.inventory.setItem(i, HopperBlockEntity.addItem(null, chest, stack.copy(), null));
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
            return;
        }
        if (!this.isAlive()) return;     // 死ぬときに落とした物を拾い直さない
        this.pickupNearbyItems();
        // 運んでいるときだけ、すぐ近くのチェストに入れる
        if (!this.inventory.isEmpty()) {
            BlockPos chestPos = findNearestChest(this.blockPosition(), 2);
            if (chestPos != null && this.distanceToSqr(chestPos.getX(), chestPos.getY(), chestPos.getZ()) < 4.0D) {
                moveItemsToChest(level().getBlockEntity(chestPos));
            }
        }
    }

    /** 上下左右 radius ブロックまでで、いちばん近いチェスト。ブロックではなく、読み込み済みチャンクのブロックエンティティから探す */
    @Nullable
    private BlockPos findNearestChest(BlockPos center, int radius) {
        BlockPos nearest = null;
        for (int x = center.getX() - radius >> 4; x <= center.getX() + radius >> 4; x++) {
            for (int z = center.getZ() - radius >> 4; z <= center.getZ() + radius >> 4; z++) {
                LevelChunk chunk = this.level().getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getBlockPos();
                    if (blockEntity.getBlockState().getBlock() instanceof ChestBlock && pos.distChessboard(center) <= radius
                            && (nearest == null || pos.distSqr(center) < nearest.distSqr(center))) {
                        nearest = pos;
                    }
                }
            }
        }
        return nearest;
    }

    public void pickupNearbyItems() {
        // エンティティの位置を取得
        AABB boundingBox = this.getBoundingBox().inflate(2.0D, 2.0D, 2.0D); // 半径2ブロックの範囲を探索
        List<ItemEntity> itemsNearby = this.level().getEntitiesOfClass(ItemEntity.class, boundingBox);

        // 見つけたItemEntityを拾う
        for (ItemEntity itemEntity : itemsNearby) {
            if (canTake(itemEntity)) {
                // エンティティがアイテムを拾う処理
                pickUpItem(itemEntity);
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player p_27584_, InteractionHand p_27585_) {
        if(p_27584_.getMainHandItem().is(Items.STICK)) {
            if (this.level().isClientSide()) return InteractionResult.SUCCESS;
            BlockPos pos = findNearestChest(this.getOnPos(), 30);
            if(pos != null){
                setChestPos(pos);
                return InteractionResult.SUCCESS;
            } else {
                p_27584_.displayClientMessage(Component.literal("近くにチェストがない！"), false);
            }
        }
        return super.mobInteract(p_27584_, p_27585_);
    }
}
