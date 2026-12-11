package net.pochi.pochimod.entity.custom;
import net.pochi.pochimod.sound.VanillaSounds;

import net.pochi.pochimod.entity.custom.base.WalkingAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.item.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import net.pochi.pochimod.entity.ai.ForageBlockGoal;

public class Giraffe extends WalkingAnimal {

    private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.PUMPKIN, Items.MELON,Items.WHEAT, ModItems.CABBAGE_LEAF.get());

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(Items.CARROT_ON_A_STICK), false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, FOOD_ITEMS, false));
        this.goalSelector.addGoal(3, ForageBlockGoal.builder(this)
                .target(s -> s.getBlock() instanceof LeavesBlock)
                .resetWait()
                .action((m, state, pos) -> this.eatLeaves(state, pos))
                .build(1.0F, 12, 4));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public Giraffe(EntityType<? extends Animal> p_27557_, Level p_27558_) {
        super(p_27557_, p_27558_);
    }

    protected SoundEvent getAmbientSound() {
        return VanillaSounds.PIG_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_29502_) {
        return VanillaSounds.PIG_HURT;
    }

    protected SoundEvent getDeathSound() {
        return VanillaSounds.PIG_DEATH;
    }

    protected void playStepSound(BlockPos p_29492_, BlockState p_29493_) {
        this.playSound(VanillaSounds.PIG_STEP, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.GIRAFFE.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(ModItems.ROW_COFFEE_BEANS.get());
    }

    /** 葉を食べる：葉を消し、苗木を 1 つ（最大 20 回ルートを引き直す）と、1 回目のルートの残りを落とす */
    private void eatLeaves(BlockState state, BlockPos pos) {
        ServerLevel serverLevel = (ServerLevel) this.level();
        ItemStack saplingDrop = ItemStack.EMPTY;
        List<ItemStack> otherDrops = new ArrayList<>();
        for (int attempt = 0; attempt < 20 && saplingDrop.isEmpty(); attempt++) {
            List<ItemStack> drops = getDropsFromBlock(state, serverLevel, pos);
            for (ItemStack drop : drops) {
                if (drop.is(ItemTags.SAPLINGS)) {
                    saplingDrop = drop.copy();
                    break;
                } else if (attempt == 0) {
                    otherDrops.add(drop.copy());
                }
            }
        }
        serverLevel.destroyBlock(pos, false);
        if (!saplingDrop.isEmpty()) {
            Block.popResource(serverLevel, pos, saplingDrop);
        }
        for (ItemStack drop : otherDrops) {
            Block.popResource(serverLevel, pos, drop);
        }
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
    }

    private static List<ItemStack> getDropsFromBlock(BlockState state, ServerLevel level, BlockPos pos) {
        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, null)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos));
        return state.getDrops(builder);
    }
}
