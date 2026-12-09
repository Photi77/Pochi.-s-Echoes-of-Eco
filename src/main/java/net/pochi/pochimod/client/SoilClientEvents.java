package net.pochi.pochimod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.networking.packet.SoilDataClientCache;

/** 土の養分の表示（クライアント専用） */
@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public final class SoilClientEvents {

    private SoilClientEvents() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() != Items.WOODEN_HOE) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.player.isShiftKeyDown()) return;

        event.getToolTip().add(Component.literal("§7[スニーク中] /soil get で土壌値を確認できます"));
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiLayerEvent.Post event) {
        // レイヤーごとに呼ばれるので、1回だけ描く
        if (!event.getName().equals(VanillaGuiLayers.HOTBAR)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit)) return;
        if (!(mc.level.getBlockState(hit.getBlockPos()).getBlock() instanceof FarmlandBlock)) return;
        if (!SoilDataClientCache.hasData(hit.getBlockPos())) return;

        event.getGuiGraphics().text(mc.font,
                String.format("N: %.0f%%  P: %.0f%%  K: %.0f%%",
                        SoilDataClientCache.getN() * 100, SoilDataClientCache.getP() * 100, SoilDataClientCache.getK() * 100),
                4, 4, 0xFFAAFFAA);
    }
}
