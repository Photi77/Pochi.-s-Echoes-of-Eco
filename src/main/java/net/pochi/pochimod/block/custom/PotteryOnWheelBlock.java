package net.pochi.pochimod.block.custom;
import net.minecraft.world.item.DyeColor;


import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.pochi.pochimod.block.entity.custom.PotteryOnWheelBlockEntity;
import net.pochi.pochimod.pottery.PotteryState;
import org.jetbrains.annotations.Nullable;

public class PotteryOnWheelBlock extends Block implements EntityBlock {

    public static final IntegerProperty VISUAL_HEIGHT = IntegerProperty.create("visual_height", 1, 10);

    public PotteryOnWheelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(VISUAL_HEIGHT, 5));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VISUAL_HEIGHT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int height = state.getValue(VISUAL_HEIGHT);
        return Block.box(2, 0, 2, 14, height * 1.6, 14);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack heldItem, BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof PotteryOnWheelBlockEntity potteryBE)) {
            return InteractionResult.PASS;
        }

        PotteryState currentState = potteryBE.getState();

        // 焼成中の場合：素手で右クリックすると取得
        if (currentState == PotteryState.FIRING && heldItem.isEmpty()) {
            ItemStack firedPottery = potteryBE.retrieveFiredPottery();

            if (!firedPottery.isEmpty()) {
                // プレイヤーに渡す
                player.addItem(firedPottery);

                // 焼成時間を表示
                CustomData cd = firedPottery.get(DataComponents.CUSTOM_DATA);
                int firingTime = cd != null ? cd.copyTag().getIntOr("FiringTime", 0) : 0;
                float seconds = firingTime / 20f;

                player.sendOverlayMessage(Component.translatable("message.yourmod.pottery.retrieved",
                                        String.format("%.1f", seconds))
                                .withStyle(ChatFormatting.GOLD));

                // ブロックを削除
                level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);

                return InteractionResult.SUCCESS;
            }
        }

        // スニーク時：詳細情報を表示
        if (player.isCrouching() && heldItem.isEmpty()) {
            displayDetailedInfo(player, potteryBE);
            return InteractionResult.SUCCESS;
        }

        // 成形中のみツールで形状変更可能
        if (currentState == PotteryState.SHAPING) {
            if (heldItem.is(ItemTags.SWORDS)) {
                potteryBE.adjustHeight(player.isCrouching() ? -1 : 1);
                playShapingSound(level, pos);
                return InteractionResult.SUCCESS;
            } else if (heldItem.is(ItemTags.SHOVELS)) {
                potteryBE.adjustDiameter(player.isCrouching() ? -1 : 1);
                playShapingSound(level, pos);
                return InteractionResult.SUCCESS;
            } else if (heldItem.is(ItemTags.PICKAXES)) {
                potteryBE.adjustThickness(player.isCrouching() ? -1 : 1);
                playShapingSound(level, pos);
                return InteractionResult.SUCCESS;
            } else if (heldItem.is(ItemTags.AXES)) {
                potteryBE.adjustMouth(player.isCrouching() ? -1 : 1);
                playShapingSound(level, pos);
                return InteractionResult.SUCCESS;
            } else if (heldItem.is(ItemTags.HOES)) {
                potteryBE.cycleShape();
                playShapingSound(level, pos);
                return InteractionResult.SUCCESS;
            } else if (heldItem.isEmpty()) {
                potteryBE.finishShaping();
                level.playSound(null, pos, SoundEvents.MUD.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                player.sendOverlayMessage(Component.translatable("message.yourmod.pottery.drying_started"));
                return InteractionResult.SUCCESS;
            }
        }

        // 釉薬塗布可能状態で染料を使用
        if (currentState == PotteryState.GLAZEABLE) {
            DyeColor dye = heldItem.get(DataComponents.DYE);   // 26.1 から染料の色は DYE コンポーネント
            if (dye != null) {
                int color = net.minecraft.world.item.component.FireworkExplosion.defaultFireworkTint(dye);
                potteryBE.setGlazeColor(color);
                level.playSound(null, pos, SoundEvents.HONEY_BLOCK.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 1.0F, 1.2F);
                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }
                return InteractionResult.SUCCESS;
            } else if (heldItem.isEmpty()) {
                potteryBE.startFiring();
                player.sendOverlayMessage(Component.translatable("message.yourmod.pottery.firing_started"));
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    private void playShapingSound(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GRAVEL.hitSound().orElseThrow().value(), SoundSource.BLOCKS, 0.5F, 1.5F);
    }

    private void displayDetailedInfo(Player player, PotteryOnWheelBlockEntity be) {
        player.sendSystemMessage(Component.literal("=== Pottery Details ===").withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(Component.literal("State: " + be.getState().getName()));
        player.sendSystemMessage(Component.literal(String.format("Height: %d, Diameter: %d, Thickness: %d, Mouth: %d",
                        be.getHeight(), be.getDiameter(), be.getWallThickness(), be.getMouthWidth())));
        player.sendSystemMessage(Component.literal("Shape: " + be.getShape().getName()));

        if (be.getState() == PotteryState.FIRING) {
            float seconds = be.getFiringTime() / 20f;
            player.sendSystemMessage(Component.literal(String.format("Firing Time: %.1fs (%d ticks)", seconds, be.getFiringTime()))
                            .withStyle(ChatFormatting.AQUA));
        }

        if (be.getGlazeColor() != 0xFFFFFF) {
            player.sendSystemMessage(Component.literal(String.format("Glaze Color: #%06X", be.getGlazeColor())));
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PotteryOnWheelBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide() ? null :
                (lvl, pos, st, be) -> {
                    if (be instanceof PotteryOnWheelBlockEntity potteryBE) {
                        PotteryOnWheelBlockEntity.tick(lvl, pos, st, potteryBE);
                    }
                };
    }

}