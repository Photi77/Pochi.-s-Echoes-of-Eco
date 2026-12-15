package net.pochi.pochimod.client;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.fluid.ModFluids;
import net.pochi.pochimod.item.ModItems;
import net.pochi.pochimod.mineral.MineralColorCalculator;
import net.pochi.pochimod.mineral.tools.AbstractMineralItem;
import net.pochi.pochimod.mineral.tools.ToolNBTHelper;
import org.jspecify.annotations.Nullable;
import org.joml.Vector4f;

/**
 * 液体と防具の、クライアント側の見た目。
 * 1.21.2 以降は initializeClient が呼ばれないので、ここで登録する。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public final class ModClientExtensions {

    private ModClientExtensions() {}

    /**
     * 液体の見た目。26.3 までは FluidType（BaseFluidType）が持っていたが、26.4 で FluidType が無くなったのでここに置く。
     * translucent は、旧版で ItemBlockRenderTypes に TRANSLUCENT を指定していた液体。
     */
    private record FluidLook(Supplier<? extends Fluid> fluid, String still, String flowing,
                             int tint, int fogRgb, boolean translucent) {}

    private static final List<FluidLook> FLUIDS = List.of(
            new FluidLook(ModFluids.SOURCE_CLEAN, "block/sake_still", "block/sake_flow", 0xAAFEEEEA, 0xAFEEEE, false),
            new FluidLook(ModFluids.SOURCE_WHISKEY, "block/whiskey_still", "block/whiskey_flow", 0xA8B0000A, 0x8B0000, true),
            new FluidLook(ModFluids.SOURCE_MAPLE, "block/whiskey_still", "block/whiskey_flow", 0xA185512A, 0xE038D0, true),
            new FluidLook(ModFluids.SOURCE_SAKE, "block/sake_still", "block/sake_flow", 0xAAFEEEEA, 0xAFEEEE, true),
            new FluidLook(ModFluids.SOURCE_WINE, "block/grape_still", "block/grape_flow", 0xAC71585A, 0xC71585, true),
            new FluidLook(ModFluids.SOURCE_WHITE_WINE, "block/green_still", "block/green_flow", 0xA90EE90A, 0x90EE90, true),
            new FluidLook(ModFluids.SOURCE_MASH, "block/mash", "block/mash", 0xAAFEEEEA, 0xAFEEEE, false),
            new FluidLook(ModFluids.SOURCE_YEAST, "block/yeast", "block/yeast", 0xAAFEEEEA, 0xAFEEEE, false));

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        for (FluidLook look : FLUIDS) {
            event.registerFluid(new FluidFog(look.fogRgb()), look.fluid().get());
        }

        event.registerItem(new MineralArmorExtensions(),
                ModItems.MINERAL_HELMET.get(), ModItems.MINERAL_CHESTPLATE.get(),
                ModItems.MINERAL_LEGGINGS.get(), ModItems.MINERAL_BOOTS.get());
    }

    /** 液体のテクスチャと色（26.1 から FluidModel。26.4 から流れと水源は 1 つの液体なので 1 回だけ登録する） */
    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        for (FluidLook look : FLUIDS) {
            int tint = look.tint();
            event.register(look.fluid(), new FluidModel.Unbaked(
                    new Material(id(look.still()), look.translucent()),
                    new Material(id(look.flowing()), look.translucent()),
                    null,   // 横がガラスのときの面。旧版の overlay は textures/misc にあり、ブロックアトラスに入らないので使わない
                    (FluidTintSource) state -> tint));
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, path);
    }

    /** 液体の中に入ったときの霧 */
    private record FluidFog(int rgb) implements IClientFluidExtensions {
        @Override
        public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
            fluidFogColor.set(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f, 1.0f);
        }

        @Override
        public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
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
