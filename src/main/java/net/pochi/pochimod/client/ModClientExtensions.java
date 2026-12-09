package net.pochi.pochimod.client;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.fluid.BaseFluidType;
import net.pochi.pochimod.fluid.ModFluidTypes;
import net.pochi.pochimod.item.ModItems;
import net.pochi.pochimod.mineral.MineralColorCalculator;
import net.pochi.pochimod.mineral.tools.AbstractMineralItem;
import net.pochi.pochimod.mineral.tools.ToolNBTHelper;
import org.joml.Vector4f;

/**
 * 液体と防具の、クライアント側の見た目。
 * 1.21.2 以降は initializeClient が呼ばれないので、ここで登録する。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public final class ModClientExtensions {

    private ModClientExtensions() {}

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        ModFluidTypes.FLUID_TYPES.getEntries().forEach(holder -> {
            if (holder.get() instanceof BaseFluidType fluidType) {
                event.registerFluidType(new FluidExtensions(fluidType), fluidType);
            }
        });

        event.registerItem(new MineralArmorExtensions(),
                ModItems.MINERAL_HELMET.get(), ModItems.MINERAL_CHESTPLATE.get(),
                ModItems.MINERAL_LEGGINGS.get(), ModItems.MINERAL_BOOTS.get());
    }

    private record FluidExtensions(BaseFluidType type) implements IClientFluidTypeExtensions {
        @Override
        public Identifier getStillTexture() {
            return type.getStillTexture();
        }

        @Override
        public Identifier getFlowingTexture() {
            return type.getFlowingTexture();
        }

        @Override
        public Identifier getOverlayTexture() {
            return type.getOverlayTexture();
        }

        @Override
        public int getTintColor() {
            return type.getTintColor();
        }

        @Override
        public Vector4f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
            return new Vector4f(type.getFogColor().x(), type.getFogColor().y(), type.getFogColor().z(), 1.0f);
        }

        @Override
        public void modifyFogRender(Camera camera, FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
            fogData.environmentalStart = 1f;
            fogData.environmentalEnd = 6f;
        }
    }

    /** 鉱物の防具は、素材の色で染めて描く */
    private static final class MineralArmorExtensions implements IClientItemExtensions {
        @Override
        public int getDefaultDyeColor(ItemStack stack) {
            ToolNBTHelper.ToolData data = AbstractMineralItem.getToolData(stack);
            if (data != null && data.colorHex() != null && !data.colorHex().isEmpty()) {
                return 0xFF000000 | MineralColorCalculator.hexToInt(data.colorHex());
            }
            return 0xFFFFFFFF;
        }
    }
}
