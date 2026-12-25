package net.pochi.pochimod.entity.custom;

import net.pochi.pochimod.entity.custom.base.IdleAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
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

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HermitCrab extends IdleAnimal {
    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.COD_BUCKET, Items.SALMON_BUCKET);
    private static final EntityDataAccessor<Optional<BlockState>> DATA_CARRY_STATE = SynchedEntityData.defineId(HermitCrab.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    /** 殻の色（HermitCrabVariant の並び順）。背負えるブロックから決まる。描画のためにクライアントへ送る */
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(HermitCrab.class, EntityDataSerializers.INT);
    public int eggTime = this.random.nextInt(6000) + 600;
    /**
     * 背負える（増やせる）ブロック。湧いたときに抽選で 3〜5 個決まる（HermitCrabBlocks）。
     * サーバーだけが持つ。空なら次の aiStep で抽選する
     */
    private List<Block> carriableBlocks = List.of();
    /** carriable を保存データ（/summon の NBT を含む）から読んだか。読んだなら finalizeSpawn で抽選し直さない */
    private boolean carriableFromSave;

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

    /** 背負えるブロック（サーバーのみ。クライアントでは空） */
    public List<Block> getCarriableBlocks() {
        return carriableBlocks;
    }

    /** 背負えるブロックを決め、殻の色もそれに合わせる */
    public void setCarriableBlocks(List<Block> blocks) {
        this.carriableBlocks = List.copyOf(blocks);
        setVariant(HermitCrabVariant.forBlocks(this.carriableBlocks));
    }

    public boolean canCarry(BlockState state) {
        return carriableBlocks.contains(state.getBlock());
    }

    /** 望遠鏡でのぞいたときに出す文。背負っているブロックは黄色にする */
    public Component carriableInfo() {
        MutableComponent list = Component.empty();
        BlockState carried = getCarriedBlock();
        for (int i = 0; i < carriableBlocks.size(); i++) {
            if (i > 0) list.append(Component.literal(" / ").withStyle(ChatFormatting.GRAY));
            Block b = carriableBlocks.get(i);
            boolean isCarried = carried != null && carried.is(b);
            list.append(b.getName().withStyle(isCarried ? ChatFormatting.YELLOW : ChatFormatting.WHITE));
        }
        return Component.translatable("entity.pochimod.hermit_crab.carriable", list).withStyle(ChatFormatting.GREEN);
    }

    /** 湧いたとき（自然湧き・スポーンエッグ・コマンド）に背負えるブロックを抽選する。繁殖で生まれた子は getBreedOffspring で決める */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
                                                                   net.minecraft.world.DifficultyInstance difficulty,
                                                                   net.minecraft.world.entity.EntitySpawnReason reason,
                                                                   @Nullable net.minecraft.world.entity.SpawnGroupData spawnData) {
        boolean keep = carriableFromSave || reason == net.minecraft.world.entity.EntitySpawnReason.BREEDING;
        if (!keep || carriableBlocks.isEmpty()) {
            setCarriableBlocks(HermitCrabBlocks.roll(level.getRandom()));
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    public InteractionResult mobInteract(Player p_28298_, InteractionHand p_28299_) {
        ItemStack itemstack = p_28298_.getItemInHand(p_28299_);
        if (itemstack.getItem() instanceof BlockItem blockItem && !this.isBaby()) {
            // 背負えるブロックはサーバーだけが知っているので、クライアントでは成功として返し、判定はサーバーに任せる
            if (this.level().isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            BlockState given = blockItem.getBlock().defaultBlockState();
            if (!canCarry(given)) {
                p_28298_.sendOverlayMessage(Component.translatable("entity.pochimod.hermit_crab.cannot_carry"));
                return InteractionResult.FAIL;
            }
            // 渡したブロックは1個減り、前に背負っていたブロックは返す
            BlockState old = getCarriedBlock();
            if (old != null) {
                this.spawnAtLocation((ServerLevel) this.level(), old.getBlock().asItem().getDefaultInstance());
            }
            setCarriedBlock(given);
            itemstack.consume(1, p_28298_);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CHEST_OPEN,
                    this.getSoundSource(), 1.0F, 1.0F);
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
        if (!carriableBlocks.isEmpty()) {
            p_32520_.store("carriable", Identifier.CODEC.listOf(),
                    carriableBlocks.stream().map(BuiltInRegistries.BLOCK::getKey).toList());
        }
    }

    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput p_32511_) {
        super.readAdditionalSaveData(p_32511_);
        setVariant(HermitCrabVariant.byId(p_32511_.getStringOr("variant", HermitCrabVariant.SAND.id())));
        setCarriedBlock(p_32511_.read("carried", net.minecraft.world.level.block.state.BlockState.CODEC)
                .filter(s -> !s.isAir()).orElse(null));
        // 消えた Mod のブロックなど、今はないブロックは読み飛ばす
        List<Block> blocks = new ArrayList<>();
        for (Identifier id : p_32511_.read("carriable", Identifier.CODEC.listOf()).orElse(List.of())) {
            BuiltInRegistries.BLOCK.getOptional(id).filter(HermitCrabBlocks::isCandidate).ifPresent(blocks::add);
        }
        carriableFromSave = !blocks.isEmpty();
        if (blocks.isEmpty()) {
            // 抽選の前の古いデータ。背負っているブロックはそのまま増やせるように残して抽選する
            BlockState carried = getCarriedBlock();
            blocks = HermitCrabBlocks.rollKeeping(carried != null ? carried.getBlock() : null, this.random);
        }
        setCarriableBlocks(blocks);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        HermitCrab child = ModEntityTypes.HERMIT_CRAB.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
        if (child != null) {
            List<Block> other = p_146744_ instanceof HermitCrab crab ? crab.getCarriableBlocks() : List.of();
            child.setCarriableBlocks(HermitCrabBlocks.inherit(getCarriableBlocks(), other, this.random));
        }
        return child;
    }

    public void aiStep() {
        super.aiStep();
        // finalizeSpawn を通らずに作られたとき用
        if (!this.level().isClientSide() && carriableBlocks.isEmpty()) {
            setCarriableBlocks(HermitCrabBlocks.roll(this.random));
        }
        if (!this.level().isClientSide() && this.isAlive() && !this.isBaby() && --this.eggTime <= 0) {
            BlockState carried = getCarriedBlock();
            // 背負えないブロック（抽選の前に背負わせたもの）は、増やさずに一度だけ返して降ろす
            if (carried != null && !canCarry(carried)) {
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
