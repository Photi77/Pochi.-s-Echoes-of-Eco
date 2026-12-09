package net.pochi.pochimod.ferm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.networking.ModMessages;
import net.pochi.pochimod.networking.packet.SoilDataPacket;

/** 素手で農地を右クリックしたとき、土の養分をクライアントへ送る。表示は client.SoilClientEvents */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class SoilTooltipHandler {

    // SoilTooltipHandler.java・域里蟄倥け繝ｩ繧ｹ縺ｫ霑ｽ險假ｼ・
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        // Farmland縺ｮ縺ｿ蟇ｾ雎｡
        if (!(state.getBlock() instanceof FarmlandBlock)) return;

        // 謇九′遨ｺ縺ｮ譎ゅ・縺ｿ騾∽ｿ｡
        Player player = event.getEntity();
        if (!player.getMainHandItem().isEmpty()) return;

        // SoilTooltipHandler.java 縺ｮ騾∽ｿ｡驛ｨ蛻・
        SoilDataCapability.get(level, pos).ifPresent(data -> {
            float n = SoilNutrientHelper.get(level, pos, SoilNutrientHelper.KEY_NITROGEN);
            float p = SoilNutrientHelper.get(level, pos, SoilNutrientHelper.KEY_PHOSPHORUS);
            float k = SoilNutrientHelper.get(level, pos, SoilNutrientHelper.KEY_POTASSIUM);

            ModMessages.sendToPlayer(new SoilDataPacket(pos, n, p, k),
                    (ServerPlayer) player);
        });
    }
}
