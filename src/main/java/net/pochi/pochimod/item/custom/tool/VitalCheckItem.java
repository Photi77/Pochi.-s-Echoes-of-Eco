package net.pochi.pochimod.item.custom.tool;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.advancement.Milestones;
import net.pochi.pochimod.client.VitalCheckClient;
import net.pochi.pochimod.nutrition.NutritionDebug;

import java.util.function.Consumer;

/**
 * バイタルチェックマシン
 * 右クリックで現在のバイタルデータ（水分・栄養）を表示
 *
 * 画面はクライアント側で直接開く（パケットや Menu は使わない）。
 * クライアント専用のクラスは {@link VitalCheckClient} にまとめ、ここでは import しない。
 */
public class VitalCheckItem extends Item {

    public VitalCheckItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        NutritionDebug.log("[GUI 1/5] VitalCheckItem#use clientSide={}", level.isClientSide());

        if (level.isClientSide()) {
            VitalCheckClient.openScreen(player);
        } else {
            Milestones.award(player, Milestones.VITAL_CHECK);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.pochimod.vital_check.tooltip.1")
                .withStyle(style -> style.withColor(0xAAAAAA)));
        tooltip.accept(Component.translatable("item.pochimod.vital_check.tooltip.2")
                .withStyle(style -> style.withColor(0xAAAAAA)));
    }
}
