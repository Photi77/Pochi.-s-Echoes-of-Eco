package net.pochi.pochimod;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.entity.ModBlockEntities;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.effect.ModEffects;
import net.pochi.pochimod.enchantment.ModEnchantments;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.ferm.CropNutrientRegistry;
import net.pochi.pochimod.fluid.ModFluidTypes;
import net.pochi.pochimod.fluid.ModFluids;
import net.pochi.pochimod.geo.mc.GeoRegistration;
import net.pochi.pochimod.item.ModCreativeModeTabs;
import net.pochi.pochimod.item.ModItems;
import net.pochi.pochimod.item.custom.CompostItem;
import net.pochi.pochimod.loot.ModLootModifiers;
import net.pochi.pochimod.mineral.MineralEffectHandler;
import net.pochi.pochimod.networking.ModMessages;
import net.pochi.pochimod.nutrition.FoodNutritionRegistry;
import net.pochi.pochimod.potion.ModPotions;
import net.pochi.pochimod.recipe.ModRecipes;
import net.pochi.pochimod.screen.ModMenuTypes;
import net.pochi.pochimod.sound.ModSounds;
import net.pochi.pochimod.util.ModCauldronInteraction;
import net.pochi.pochimod.world.biome.ModTerraBlenderAPI;
import net.pochi.pochimod.world.biome.surface.ModSurfaceRules;
import net.pochi.pochimod.world.feature.ModFeature;
import net.pochi.pochimod.world.feature.ModTreeDecoratorType;
import net.pochi.pochimod.world.feature.ModTrunkPlacerTypes;
import org.slf4j.Logger;
import terrablender.api.SurfaceRuleManager;

/**
 * MOD の入口。登録の呼び出しだけを置く。
 * <ul>
 *   <li>クリエイティブタブの中身：{@link net.pochi.pochimod.item.CreativeTabContents}</li>
 *   <li>エンティティの属性とスポーン条件：{@link net.pochi.pochimod.entity.ModEntityAttributes}、{@link net.pochi.pochimod.entity.ModSpawnPlacements}</li>
 *   <li>描画などクライアントの初期化：{@code net.pochi.pochimod.client.ClientSetup}</li>
 * </ul>
 */
@Mod(PochiMod.MOD_ID)
public class PochiMod {
    public static final String MOD_ID = "pochimod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PochiMod(IEventBus modEventBus, ModContainer container) {
        ModCreativeModeTabs.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModEntityTypes.register(modEventBus);
        ModEffects.register(modEventBus);
        ModSounds.register(modEventBus);
        ModFluids.register(modEventBus);
        ModFluidTypes.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModTreeDecoratorType.register(modEventBus);
        ModTrunkPlacerTypes.register(modEventBus);
        ModTerraBlenderAPI.registerRegions();
        ModEnchantments.register(modEventBus);
        ModFeature.register(modEventBus);
        ModPotions.register(modEventBus);
        GeoRegistration.register(modEventBus, MOD_ID);
        ModAttachments.register(modEventBus);

        container.registerConfig(ModConfig.Type.COMMON, VitalConfig.SPEC, "EchoesOfEco/vital.toml");

        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(MineralEffectHandler.class);
        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModCauldronInteraction.bootstrap();
            ModMessages.regiser();
            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, MOD_ID, ModSurfaceRules.makeRules());
            FoodNutritionRegistry.init();
        });
        CompostItem.registerDefaults();
        CropNutrientRegistry.registerDefaults();
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;

        MineralEffectHandler.onLivingTick(event.getEntity());
    }
}
