package net.pochi.pochimod.bestiary;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.bestiary.client.BestiaryClient;

import java.util.function.Consumer;

/**
 * 動物図鑑。
 * <ul>
 *   <li>右クリックで図鑑を開く（画面はクライアントで直接開く。VitalCheckItem と同じ作り）</li>
 *   <li>オフハンドに持って望遠鏡をのぞくと、見た動物が載る（{@link BestiaryEvents}）</li>
 * </ul>
 */
public class BestiaryItem extends Item {

    public BestiaryItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            BestiaryClient.openScreen();
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.pochimod.bestiary.tooltip.1")
                .withStyle(style -> style.withColor(0xAAAAAA)));
        tooltip.accept(Component.translatable("item.pochimod.bestiary.tooltip.2")
                .withStyle(style -> style.withColor(0xAAAAAA)));
    }
}
