package net.pochi.pochimod.client;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.pochi.pochimod.fluid.ModFluids;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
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

    /**
     * 液体のテクスチャと色（26.1 から FluidModel。旧版の IClientFluidTypeExtensions#getStillTexture などの代わり）。
     * 旧版で ItemBlockRenderTypes に TRANSLUCENT を指定していた液体は、forceTranslucent で半透明にする。
     */
    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        fluid(event, ModFluids.SOURCE_CLEAN, ModFluids.FLOWING_CLEAN, false);
        fluid(event, ModFluids.SOURCE_WHISKEY, ModFluids.FLOWING_WHISKEY, true);
        fluid(event, ModFluids.SOURCE_MAPLE, ModFluids.FLOWING_MAPLE, true);
        fluid(event, ModFluids.SOURCE_SAKE, ModFluids.FLOWING_SAKE, true);
        fluid(event, ModFluids.SOURCE_WINE, ModFluids.FLOWING_WINE, true);
        fluid(event, ModFluids.SOURCE_WHITE_WINE, ModFluids.FLOWING_WHITE_WINE, true);
        fluid(event, ModFluids.SOURCE_MASH, ModFluids.FLOWING_MASH, false);
        fluid(event, ModFluids.SOURCE_YEAST, ModFluids.FLOWING_YEAST, false);
    }

    private static void fluid(RegisterFluidModelsEvent event, Supplier<? extends FlowingFluid> source,
                              Supplier<? extends FlowingFluid> flowing, boolean translucent) {
        if (!(source.get().getFluidType() instanceof BaseFluidType type)) return;
        int tint = type.getTintColor();
        event.register(new FluidModel.Unbaked(
                new Material(type.getStillTexture(), translucent),
                new Material(type.getFlowingTexture(), translucent),
                null,   // 横がガラスのときの面。旧版の overlay は textures/misc にあり、26.x のブロックアトラスに入らないので使わない
                (FluidTintSource) state -> tint), source, flowing);
    }

    /** 液体の中に入ったときの霧 */
    private record FluidExtensions(BaseFluidType type) implements IClientFluidTypeExtensions {
        @Override
        public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
            fluidFogColor.set(type.getFogColor().x(), type.getFogColor().y(), type.getFogColor().z(), 1.0f);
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
