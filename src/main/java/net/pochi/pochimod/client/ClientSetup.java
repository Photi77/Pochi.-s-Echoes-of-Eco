package net.pochi.pochimod.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.entity.ModBlockEntities;
import net.pochi.pochimod.block.entity.client.PotteryOnWheelRenderer;
import net.pochi.pochimod.entity.client.*;
import net.pochi.pochimod.entity.layer.ModModelLayers;
import net.pochi.pochimod.fluid.ModFluids;
import net.pochi.pochimod.item.ModItemProperties;

import java.util.function.Function;
import java.util.function.Supplier;

import static net.pochi.pochimod.entity.ModEntityTypes.*;

/** クライアントの初期化（液体の描画、エンティティとブロックエンティティの描画） */
@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ItemBlockRenderTypes.setRenderLayer(ModFluids.SOURCE_WHISKEY.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_WHISKEY.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.SOURCE_MAPLE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_MAPLE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.SOURCE_SAKE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_SAKE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.SOURCE_WINE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_WINE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.SOURCE_WHITE_WINE.get(), ChunkSectionLayer.TRANSLUCENT);
        ItemBlockRenderTypes.setRenderLayer(ModFluids.FLOWING_WHITE_WINE.get(), ChunkSectionLayer.TRANSLUCENT);

        event.enqueueWork(ModItemProperties::addCustomItemProperties);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SPARROW.get(), SparrowRenderer::new);
        simple(event, DEER, ModModelLayers.DEER_LAYER, DeerModel::new, "deer");
        simple(event, DOE, ModModelLayers.DOE_LAYER, DoeModel::new, "doe");
        event.registerEntityRenderer(SAKABAN.get(), SakabanRenderer::new);
        event.registerEntityRenderer(CICADA.get(), CicadaRenderer::new);
        event.registerEntityRenderer(DRAGONFLY.get(), DragonflyRenderer::new);
        event.registerEntityRenderer(BUTTERFLY.get(), ButterflyRenderer::new);
        simple(event, LONG_TIT, ModModelLayers.LONGTIT_LAYER, LongTailTitModel::new, "long_tailed_tit_texture");
        simple(event, SEAL, ModModelLayers.SEAL_LAYER, SealModel::new, "seal");
        event.registerEntityRenderer(HERMIT_CRAB.get(), HermitCrabRenderer::new);
        simple(event, MINI_HIPO, ModModelLayers.MINI_HIPO_LAYER, MiniHipoModel::new, "minihipo");
        simple(event, MONGOOSE, ModModelLayers.MONGOOSE_LAYER, MongooseModel::new, "mongoose");
        simple(event, ANT, ModModelLayers.ANT_LAYER, AntModel::new, "ant");
        simple(event, ETUPIRKA, ModModelLayers.ETUPIRKA_LAYER, EtupirkaModel::new, "etupirka");
        event.registerEntityRenderer(SNAKE.get(), SnakeRenderer::new);
        simple(event, PEACOCK, ModModelLayers.PEACOCK_LAYER, PeacockModel::new, "peacock");
        simple(event, BURROWING_OWL, ModModelLayers.BURROWING_LAYER, BurrowingOwlModel::new, "burrowing_owl");
        simple(event, FOLIVORE, ModModelLayers.FPLIVORE_LAYER, FolivoreModel::new, "folivore");
        simple(event, GUYANA_RUPICOLA, ModModelLayers.RUPICO_LAYER, GuyanaRupicolaModel::new, "guyana_rupicola");
        simple(event, GIANT_OTTER, ModModelLayers.GIANT_OTTER_LAYER, GiantOtterModel::new, "giant_otter");
        simple(event, HARPY_EAGLE, ModModelLayers.HARPY_LAYER, HarpyEagleModel::new, "harpy_eagle");
        simple(event, PERISSO, ModModelLayers.PERISSO_LAYER, PerissoModel::new, "perisso");
        simple(event, RATEL, ModModelLayers.RATEL_LAYER, RatelModel::new, "ratel");
        simple(event, MUSK_CAT, ModModelLayers.MUSK_LAYER, MuskCatModel::new, "musk_cat");
        simple(event, WOMBAT, ModModelLayers.WOMBAT_LAYER, WombatModel::new, "wombat");
        simple(event, BEAVER, ModModelLayers.BEAVER_LAYER, BeaverModel::new, "beaver");
        simple(event, HAMMER_HEAD, ModModelLayers.HAMMER_HEAD_LAYER, HammerHeadSharkModel::new, "hammerhead");
        simple(event, LEAFY_SEA, ModModelLayers.LEAFY_LAYER, LeafySeaDragonModel::new, "leafyseadragon");
        simple(event, KIWI, ModModelLayers.KIWI_LAYER, KiwiModel::new, "kiwi");
        simple(event, SKUNK, ModModelLayers.SKUNK_LAYER, SkunkModel::new, "skunk");
        simple(event, STURGEON, ModModelLayers.STURGEON_LAYER, SturgeonModel::new, "sturgeon");
        simple(event, ROCK_PENGUIN, ModModelLayers.ROCK_PENGUIN_LAYER, RockPenguinModel::new, "penguin");
        simple(event, QUOKKA, ModModelLayers.QUOKKA_LAYER, QuokkaModel::new, "quokka");
        simple(event, WOOD_PECKER, ModModelLayers.WOODPECKER_LAYER, WoodPeckerModel::new, "woodpeacker");

        simple(event, FELIS, ModModelLayers.FELIS_LAYER, FelisModel::new, "felis");
        simple(event, FRUIT_FLY, ModModelLayers.FRUIT_FLY_LAYER, FruitFlyModel::new, "fruit_fly");
        simple(event, INDICATOR_IDAE, ModModelLayers.INDICATOR_LAYER, IndicatoridaeModel::new, "indicator");
        simple(event, MANTIS_SHRIMP, ModModelLayers.MANTIS_SHRIMP_LAYER, MantisShrimpModel::new, "mantis_shrimp");
        simple(event, MEERKAT, ModModelLayers.MEERKAT_LAYER, MeerkatModel::new, "meerkat");
        simple(event, PALLAS_CAT, ModModelLayers.PALLAS_CAT_LAYER, PallasCatModel::new, "pallas_cat");
        simple(event, PANGOLIN, ModModelLayers.PANGOLIN_LAYER, PangolinModel::new, "pangolin");
        simple(event, PORCUPINE, ModModelLayers.PORCUPINE_LAYER, PorcupineModel::new, "porcupine");
        simple(event, TAPIR, ModModelLayers.TAPIR_LAYER, TapirModel::new, "tapir");
        simple(event, CHAMELEON, ModModelLayers.CHAMELEON_LAYER, ChameleonModel::new, "chameleon");

        simple(event, BETTA, ModModelLayers.BETTA_LAYER, BettaModel::new, "betta");
        //event.registerEntityRenderer(ALBATROSS.get(), AlbatrossRenderer::new);
        simple(event, IBERIAN_PIG, ModModelLayers.IBERIAN_PIG_LAYER, IberianPigModel::new, "iberian_pig");
        simple(event, EMU, ModModelLayers.EMU_LAYER, EmuModel::new, "emu");
        simple(event, CAPYBARA, ModModelLayers.CAPYBARA_LAYER, CapybaraModel::new, "capybara");
        simple(event, PLATYPUS, ModModelLayers.PLATYPUS_LAYER, PlatypusModel::new, "platypus");
        simple(event, GIRAFFE, ModModelLayers.GIRAFFE_LAYER, GiraffeModel::new, "giraffe");
        simple(event, CLIONE, ModModelLayers.CLIONE_LAYER, ClioneModel::new, "clione");
        simple(event, SOOTY_SHEARWATER, ModModelLayers.SOOTY_SHEARWATER_LAYER, SootyShearwaterModel::new, "sooty_shearwater");
        event.registerEntityRenderer(ASIAN_BEAR.get(), AsianBearRenderer::new);
        simple(event, ELECTRIC_CATFISH, ModModelLayers.ELECTRIC_CATFISH_LAYER, ElectricCatfishModel::new, "electric_catfish");
        simple(event, FLOWER_MANTIS, ModModelLayers.FLOWER_MANTIS_LAYER, FlowerMantisModel::new, "flower_mantis");
        simple(event, CASSOWARY, ModModelLayers.CASSOWARY_LAYER, CassowaryModel::new, "cassowary");
        simple(event, ANCIENT_LIZARD, ModModelLayers.ANCIENT_LIZARD_LAYER, AncientLizardModel::new, "ancient_lizard");
        simple(event, MOLE, ModModelLayers.MOLE_LAYER, MoleModel::new, "mole");
        simple(event, URAL_OWL, ModModelLayers.URAL_OWL_LAYER, UralOwlModel::new, "ural_owl");
        simple(event, LEOPARD_GECKO, ModModelLayers.LEOPARD_GECKO_LAYER, LeopardGeckoModel::new, "leopard_gecko");
        simple(event, CROCODILE, ModModelLayers.CROCODILE_LAYER, CrocodileModel::new, "crocodile");
        simple(event, RHINO, ModModelLayers.RHINO_LAYER, RhinoModel::new, "rhino");
        simple(event, SQUIRREL, ModModelLayers.SQUIRREL_LAYER, SquirrelModel::new, "squirrel");

        event.registerEntityRenderer(DIRT_GOLEM.get(), DirtGolemRenderer::new);
        event.registerEntityRenderer(ORE_SEARCH.get(), OreSlimeRenderer::new);
        event.registerEntityRenderer(DELTA_BLOCK_O.get(), DeltaMovementBlockEntityRenderer::new);
        event.registerEntityRenderer(BLOCK_ARROW.get(), BlockArrowEntityRenderer::new);
        event.registerEntityRenderer(PICKAXE_HOOK.get(), PickaxeHookRenderer::new);
        event.registerEntityRenderer(PICKAXE_HEAD.get(), PickaxeHeadRenderer::new);

        event.registerEntityRenderer(HOOK_ARROW.get(), HookArrowRenderer::new);
        event.registerEntityRenderer(WEB_HOOK.get(), WebHookRenderer::new);
        event.registerEntityRenderer(ICE_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(SCYTHE_PROJECTILE.get(), ThrownItemRenderer::new);
        simple(event, SUMMONED_CLIONE, ModModelLayers.CLIONE_LAYER, SummonedClioneEntityModel::new, "clione");
        event.registerEntityRenderer(FLOWER_BOMB.get(), NoopRenderer::new);
        event.registerEntityRenderer(JAW_CHAIN_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(DECOY_TAIL.get(), NoopRenderer::new);
        //event.registerEntityRenderer(CREATE_TNT.get(), CreateTntRenderer::new);

        event.registerEntityRenderer(FLY_BOAT.get(), FlyBoatRenderer::new);
        event.registerEntityRenderer(FLY_CHEST_BOAT.get(), FlyChestBoatRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.POTTERY_ON_WHEEL.get(), PotteryOnWheelRenderer::new);
    }

    /** モデルとテクスチャが1つずつの Mob。モデルのレイヤーは ModEventBusEvents で登録する */
    private static <T extends Mob, M extends EntityModel<? super LivingEntityRenderState>> void simple(
            EntityRenderersEvent.RegisterRenderers event, Supplier<EntityType<T>> type, ModelLayerLocation layer, Function<ModelPart, M> model, String texture) {
        event.registerEntityRenderer(type.get(), SimpleMobRenderer.provider(layer, model, texture));
    }
}
