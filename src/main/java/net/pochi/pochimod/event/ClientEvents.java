package net.pochi.pochimod.event;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.client.renderer.MineralItemRenderer;
import net.pochi.pochimod.client.renderer.MineralTintSource;
import net.pochi.pochimod.entity.custom.Rhino;
import net.pochi.pochimod.networking.ModMessages;
import net.pochi.pochimod.networking.packet.RhinoChargePacket;
import net.pochi.pochimod.nutrition.VitalHudOverlay;
import net.pochi.pochimod.screen.*;
import net.pochi.pochimod.util.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    @EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        private static boolean wasControlPressed = false;

        @SubscribeEvent
        public static void onClientTickRhino(ClientTickEvent.Post event) {
            handleRhinoInput();
        }

        private static void handleRhinoInput() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }

            LocalPlayer player = mc.player;

            if (player.getVehicle() instanceof Rhino rhino) {
                // Ctrl繧ｭ繝ｼ縺ｮ迥ｶ諷九ｒ蜿門ｾ・
                boolean controlPressed = InputConstants.isKeyDown(
                        mc.getWindow(),
                        GLFW.GLFW_KEY_LEFT_CONTROL
                ) || InputConstants.isKeyDown(
                        mc.getWindow(),
                        GLFW.GLFW_KEY_RIGHT_CONTROL
                );

                // Ctrl繧ｭ繝ｼ縺梧款縺輔ｌ縺溽椪髢薙ｒ讀懃衍
                if (controlPressed && !wasControlPressed) {
                    // 繧ｵ繝ｼ繝舌・縺ｫ遯・ｲ髢句ｧ九ヱ繧ｱ繝・ヨ繧帝∽ｿ｡
                    ModMessages.sendToServer(new RhinoChargePacket());
                }

                wasControlPressed = controlPressed;
            } else {
                wasControlPressed = false;
            }
        }
    }

    @EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
    public static class ClientModBusEvents {

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.BFURNACE_MENU.get(), BFurnaceScreen::new);
            event.register(ModMenuTypes.DISTILLER_MENU.get(), DistillerScreen::new);
            event.register(ModMenuTypes.SAKEDARU_MENU.get(), SakeDaruScreen::new);
            event.register(ModMenuTypes.FRYPAN_MENU.get(), FrypanScreen::new);
            event.register(ModMenuTypes.MIXER_MENU.get(), MixerScreen::new);

        }
        /**
         * 繧｢繧､繝・Β繧ｫ繝ｩ繝ｼ繝上Φ繝峨Λ繝ｼ逋ｻ骭ｲ
         * mineral_chunk縺ｮ蜍慕噪逹濶ｲ繧偵％縺薙〒逋ｻ骭ｲ
         */
        // TODO: RegisterColorHandlersEvent.Item removed in MC 1.21.11, migrate to ItemTintSource
        // @SubscribeEvent
        // public static void registerMineralColors(RegisterColorHandlersEvent.Item event) {
            // mineral_chunk: MineralData の color_hex を tintIndex=0 に適用
            // event.register(
                    // MineralChunkItem::getItemColor,
                    // ModItems.MINERAL_CHUNK.get()
            // );

            // mineral ツール類: ToolData の color_hex を tintIndex=0 に適用
            // item/generated / item/handheld は layer0 → tintIndex=0 を自動付与するため
            // 各 model JSON に tintindex を書く必要はない
            // event.register(
                    // AbstractMineralItem::getItemColor,
                    // ModItems.MINERAL_SWORD.get(),
                    // ModItems.MINERAL_AXE.get(),
                    // ModItems.MINERAL_PICKAXE.get(),
                    // ModItems.MINERAL_SHOVEL.get(),
                    // ModItems.MINERAL_HELMET.get(),
                    // ModItems.MINERAL_CHESTPLATE.get(),
                    // ModItems.MINERAL_LEGGINGS.get(),
                    // ModItems.MINERAL_BOOTS.get()
            // );
        // }


        @SubscribeEvent
        public static void registerGuiLayers(RegisterGuiLayersEvent event) {
            event.registerAboveAll(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "vital_hud"),
                    new VitalHudOverlay()
            );
        }

        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(KeyBinding.JUMP_KEY);
            event.register(KeyBinding.RIGHT);
        }

        // TODO: RegisterColorHandlersEvent.Item removed in MC 1.21.11, migrate to ItemTintSource
        // @SubscribeEvent
        // public static void registerItemColors(RegisterColorHandlersEvent.Item event)         //{
        //            // 髯ｶ蝎ｨ繧｢繧､繝・Β縺ｮ濶ｲ繧・NBT 縺九ｉ蜿門ｾ・
        //            event.register((stack, tintIndex) -> {
        //                if (tintIndex == 0) {
        //                    net.minecraft.world.item.component.CustomData customData = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        //                    if (customData != null) {
        //                        net.minecraft.nbt.CompoundTag tag = customData.copyTag();
        //                        if (tag.getInt("GlazeColor").isPresent()) {
        //                            return tag.getInt("GlazeColor");
        //                        }
        //                    }
        //                }
        //                return 0xFFFFFF;
        //            }, ModItems.FIRED_POTTERY.get(), ModItems.UNFIRED_POTTERY.get());
        //        }

        //@SubscribeEvent
        //public static void onCommandRegister(RegisterCommandsEvent event) {
        //    ExportPotteryCommand.register(event.getDispatcher());
        //}

        //@SubscribeEvent
        //public static void registerChunk(RegisterEvent event){
        //    event.register(Registries.CHUNK_GENERATOR,codecRegisterHelper ->
        //            codecRegisterHelper.register(Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "guyane"), GuyaneMountain.CODEC));
        //}

        /**
         * 緑の葉っぱにバイオームの葉の色を掛ける（バニラのオークと同じ）。
         * テクスチャは灰色で、モデルの親が minecraft:block/leaves（tintindex 0）。
         * 花の咲く木（cherry, peach, plum, almond）と maple は色付きのテクスチャなので入れない。
         */
        @SubscribeEvent
        public static void registerBlockColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
            event.register(
                (state, level, pos, tintIndex) -> level != null && pos != null
                    ? net.minecraft.client.renderer.BiomeColors.getAverageFoliageColor(level, pos)
                    : -12012264,
                net.pochi.pochimod.block.ModBlocks.BANANA.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.CABERNET_SAUVIGNON.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.CINNAMON.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.COCONUT.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.COFFEE.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.COLA.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.DURIAN.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.KIWI.leaves().get(),
                net.pochi.pochimod.block.ModBlocks.LEMON.leaves().get()
            );
        }

        /** mineral_color tint source を登録（MOD バスのみで動作） */
        @SubscribeEvent
        public static void registerItemTintSources(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.ItemTintSources event) {
            event.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "mineral_color"),
                MineralTintSource.CODEC
            );
        }

        /** mineral 系アイテムのベースモデルを登録（MOD バスのみで動作） */
        @SubscribeEvent
        public static void onRegisterStandaloneModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone event) {
            MineralItemRenderer.registerModels(event);
        }
    }
}

