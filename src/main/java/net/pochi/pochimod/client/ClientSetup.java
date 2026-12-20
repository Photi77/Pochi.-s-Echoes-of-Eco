package net.pochi.pochimod.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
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
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.RegisterEvent;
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

        event.enqueueWork(ModItemProperties::addCustomItemProperties);
    }

    /**
     * 26.4 から描画の登録はクライアントのレジストリ（ClientRegistries.ENTITY_RENDERER など）になった。
     * 下の登録の書き方はそのままにして、Renderers がレジストリに渡す。
     */
    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)
                || event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
            registerRenderers(new Renderers(event));
        }
    }

    /** 26.3 までの EntityRenderersEvent.RegisterRenderers と同じ呼び方で、クライアントのレジストリに登録する */
    private record Renderers(RegisterEvent event) {
        <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
            event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> provider);
        }

        <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
                BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> provider);
        }
    }

    private static void registerRenderers(Renderers event) {
        event.registerEntityRenderer(SPARROW.get(), SparrowRenderer::new);
        simple(event, DEER, ModModelLayers.DEER_LAYER, DeerModel::new, "deer", 0.65F, 0.7F);
        simple(event, DOE, ModModelLayers.DOE_LAYER, DoeModel::new, "doe", 0.6F, 0.65F);
        event.registerEntityRenderer(SAKABAN.get(), SakabanRenderer::new);
        event.registerEntityRenderer(CICADA.get(), CicadaRenderer::new);
        event.registerEntityRenderer(DRAGONFLY.get(), DragonflyRenderer::new);
        event.registerEntityRenderer(BUTTERFLY.get(), ButterflyRenderer::new);
        simple(event, LONG_TIT, ModModelLayers.LONGTIT_LAYER, LongTailTitModel::new, "long_tailed_tit_texture", 0.45F, 0.3F);
        simple(event, SEAL, ModModelLayers.SEAL_LAYER, SealModel::new, "seal", 0.7F, 0.65F);
        event.registerEntityRenderer(HERMIT_CRAB.get(), HermitCrabRenderer::new);
        simple(event, MINI_HIPO, ModModelLayers.MINI_HIPO_LAYER, MiniHipoModel::new, "minihipo", 0.7F, 0.8F);
        simple(event, MONGOOSE, ModModelLayers.MONGOOSE_LAYER, MongooseModel::new, "mongoose", 0.55F, 0.35F);
        simple(event, ANT, ModModelLayers.ANT_LAYER, AntModel::new, "ant", 0.35F, 0.2F);
        simple(event, ETUPIRKA, ModModelLayers.ETUPIRKA_LAYER, EtupirkaModel::new, "etupirka", 0.65F, 0.35F);
        event.registerEntityRenderer(SNAKE.get(), SnakeRenderer::new);
        simple(event, PEACOCK, ModModelLayers.PEACOCK_LAYER, PeacockModel::new, "peacock", 0.65F, 0.6F);
        simple(event, BURROWING_OWL, ModModelLayers.BURROWING_LAYER, BurrowingOwlModel::new, "burrowing_owl", 0.5F, 0.2F);
        simple(event, FOLIVORE, ModModelLayers.FPLIVORE_LAYER, FolivoreModel::new, "folivore", 0.55F, 0.4F);
        simple(event, GUYANA_RUPICOLA, ModModelLayers.RUPICO_LAYER, GuyanaRupicolaModel::new, "guyana_rupicola", 0.6F, 0.3F);
        simple(event, GIANT_OTTER, ModModelLayers.GIANT_OTTER_LAYER, GiantOtterModel::new, "giant_otter", 0.55F, 0.6F);
        simple(event, HARPY_EAGLE, ModModelLayers.HARPY_LAYER, HarpyEagleModel::new, "harpy_eagle", 0.8F, 0.5F);
        simple(event, PERISSO, ModModelLayers.PERISSO_LAYER, PerissoModel::new, "perisso", 0.6F, 0.35F);
        simple(event, RATEL, ModModelLayers.RATEL_LAYER, RatelModel::new, "ratel", 0.5F, 0.45F);
        simple(event, MUSK_CAT, ModModelLayers.MUSK_LAYER, MuskCatModel::new, "musk_cat", 0.5F, 0.45F);
        simple(event, WOMBAT, ModModelLayers.WOMBAT_LAYER, WombatModel::new, "wombat", 0.6F, 0.45F);
        simple(event, BEAVER, ModModelLayers.BEAVER_LAYER, BeaverModel::new, "beaver", 0.55F, 0.45F);
        simple(event, HAMMER_HEAD, ModModelLayers.HAMMER_HEAD_LAYER, HammerHeadSharkModel::new, "hammerhead", 1.1F, 1F);
        simple(event, LEAFY_SEA, ModModelLayers.LEAFY_LAYER, LeafySeaDragonModel::new, "leafyseadragon", 0.3F, 0.3F);
        simple(event, KIWI, ModModelLayers.KIWI_LAYER, KiwiModel::new, "kiwi", 0.5F, 0.35F);
        simple(event, SKUNK, ModModelLayers.SKUNK_LAYER, SkunkModel::new, "skunk", 0.55F, 0.35F);
        simple(event, STURGEON, ModModelLayers.STURGEON_LAYER, SturgeonModel::new, "sturgeon", 0.75F, 0.9F);
        simple(event, ROCK_PENGUIN, ModModelLayers.ROCK_PENGUIN_LAYER, RockPenguinModel::new, "penguin", 0.6F, 0.25F);
        simple(event, QUOKKA, ModModelLayers.QUOKKA_LAYER, QuokkaModel::new, "quokka", 0.5F, 0.3F);
        simple(event, WOOD_PECKER, ModModelLayers.WOODPECKER_LAYER, WoodPeckerModel::new, "woodpeacker", 0.6F, 0.25F);

        simple(event, FELIS, ModModelLayers.FELIS_LAYER, FelisModel::new, "felis", 0.6F, 0.4F);
        simple(event, FRUIT_FLY, ModModelLayers.FRUIT_FLY_LAYER, FruitFlyModel::new, "fruit_fly", 0.3F, 0.15F);
        simple(event, INDICATOR_IDAE, ModModelLayers.INDICATOR_LAYER, IndicatoridaeModel::new, "indicator", 0.55F, 0.25F);
        simple(event, MANTIS_SHRIMP, ModModelLayers.MANTIS_SHRIMP_LAYER, MantisShrimpModel::new, "mantis_shrimp", 0.5F, 0.25F);
        simple(event, MEERKAT, ModModelLayers.MEERKAT_LAYER, MeerkatModel::new, "meerkat", 0.5F, 0.3F);
        simple(event, PALLAS_CAT, ModModelLayers.PALLAS_CAT_LAYER, PallasCatModel::new, "pallas_cat", 0.65F, 0.5F);
        simple(event, PANGOLIN, ModModelLayers.PANGOLIN_LAYER, PangolinModel::new, "pangolin", 0.55F, 0.45F);
        simple(event, PORCUPINE, ModModelLayers.PORCUPINE_LAYER, PorcupineModel::new, "porcupine", 0.6F, 0.4F);
        simple(event, TAPIR, ModModelLayers.TAPIR_LAYER, TapirModel::new, "tapir", 0.7F, 0.75F);
        event.registerEntityRenderer(CHAMELEON.get(), ChameleonRenderer::new); // 直下のブロックの模様を体に重ねる

        simple(event, BETTA, ModModelLayers.BETTA_LAYER, BettaModel::new, "betta", 0.3F, 0.2F);
        //event.registerEntityRenderer(ALBATROSS.get(), AlbatrossRenderer::new);
        event.registerEntityRenderer(FLAMINGO.get(), FlamingoRenderer::new);
        event.registerEntityRenderer(OCTOPUS.get(), OctopusRenderer::new);   // 擬態で半透明になる
        event.registerEntityRenderer(WOBBEGONG.get(), WobbegongRenderer::new); // 擬態で半透明になる
        event.registerEntityRenderer(YAKUSHIMA_AKAKOKKO.get(), YakushimaAkakokkoRenderer::new);
        event.registerEntityRenderer(YAKUSHIMA_DEER.get(), YakushimaDeerRenderer::new);
        event.registerEntityRenderer(YAKUSHIMA_MOUSE.get(), YakushimaMouseRenderer::new);
        simple(event, IBERIAN_PIG, ModModelLayers.IBERIAN_PIG_LAYER, IberianPigModel::new, "iberian_pig", 1F, 0.6F);
        simple(event, EMU, ModModelLayers.EMU_LAYER, EmuModel::new, "emu", 1.15F, 0.6F);
        simple(event, CAPYBARA, ModModelLayers.CAPYBARA_LAYER, CapybaraModel::new, "capybara", 0.9F, 0.5F);
        simple(event, PLATYPUS, ModModelLayers.PLATYPUS_LAYER, PlatypusModel::new, "platypus", 0.5F, 0.35F);
        simple(event, GIRAFFE, ModModelLayers.GIRAFFE_LAYER, GiraffeModel::new, "giraffe", 1.15F, 1F);
        simple(event, CLIONE, ModModelLayers.CLIONE_LAYER, ClioneModel::new, "clione", 0.3F, 0.15F);
        simple(event, SOOTY_SHEARWATER, ModModelLayers.SOOTY_SHEARWATER_LAYER, SootyShearwaterModel::new, "sooty_shearwater", 0.6F, 0.35F);
        event.registerEntityRenderer(ASIAN_BEAR.get(), AsianBearRenderer::new);
        simple(event, ELECTRIC_CATFISH, ModModelLayers.ELECTRIC_CATFISH_LAYER, ElectricCatfishModel::new, "electric_catfish", 0.6F, 0.4F);
        simple(event, FLOWER_MANTIS, ModModelLayers.FLOWER_MANTIS_LAYER, FlowerMantisModel::new, "flower_mantis", 0.55F, 0.2F);
        simple(event, CASSOWARY, ModModelLayers.CASSOWARY_LAYER, CassowaryModel::new, "cassowary", 1F, 0.6F);
        simple(event, ANCIENT_LIZARD, ModModelLayers.ANCIENT_LIZARD_LAYER, AncientLizardModel::new, "ancient_lizard", 0.5F, 0.35F);
        simple(event, MOLE, ModModelLayers.MOLE_LAYER, MoleModel::new, "mole", 0.4F, 0.25F);
        simple(event, URAL_OWL, ModModelLayers.URAL_OWL_LAYER, UralOwlModel::new, "ural_owl", 0.85F, 0.3F);
        simple(event, LEOPARD_GECKO, ModModelLayers.LEOPARD_GECKO_LAYER, LeopardGeckoModel::new, "leopard_gecko", 0.3F, 0.2F);
        simple(event, CROCODILE, ModModelLayers.CROCODILE_LAYER, CrocodileModel::new, "crocodile", 1.1F, 0.9F);
        simple(event, RHINO, ModModelLayers.RHINO_LAYER, RhinoModel::new, "rhino", 1.4F, 1F);
        simple(event, SQUIRREL, ModModelLayers.SQUIRREL_LAYER, SquirrelModel::new, "squirrel", 1F, 0.3F);

        event.registerEntityRenderer(DIRT_GOLEM.get(), DirtGolemRenderer::new);
        event.registerEntityRenderer(ORE_SEARCH.get(), OreSlimeRenderer::new);
        event.registerEntityRenderer(DELTA_BLOCK_O.get(), DeltaMovementBlockEntityRenderer::new);
        event.registerEntityRenderer(BLOCK_ARROW.get(), BlockArrowEntityRenderer::new);
        event.registerEntityRenderer(PICKAXE_HOOK.get(), ctx -> new WebHookRenderer<>(ctx, WebHookRenderer.FISHING_HOOK));
        event.registerEntityRenderer(PICKAXE_HEAD.get(), PickaxeHeadRenderer::new);

        event.registerEntityRenderer(HOOK_ARROW.get(), ctx -> new WebHookRenderer<>(ctx, WebHookRenderer.HOOK_ARROW));
        event.registerEntityRenderer(WEB_HOOK.get(), ctx -> new WebHookRenderer<>(ctx, WebHookRenderer.WEB_HOOK));
        event.registerEntityRenderer(ICE_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(SCYTHE_PROJECTILE.get(), ThrownItemRenderer::new);
        simple(event, SUMMONED_CLIONE, ModModelLayers.CLIONE_LAYER, SummonedClioneEntityModel::new, "clione", 1F, 0.5F);
        event.registerEntityRenderer(FLOWER_BOMB.get(), NoopRenderer::new);
        event.registerEntityRenderer(JAW_CHAIN_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(DECOY_TAIL.get(), NoopRenderer::new);
        //event.registerEntityRenderer(CREATE_TNT.get(), CreateTntRenderer::new);

        event.registerEntityRenderer(FLY_BOAT.get(), FlyBoatRenderer::new);
        event.registerEntityRenderer(FLY_CHEST_BOAT.get(), FlyChestBoatRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.POTTERY_ON_WHEEL.get(), PotteryOnWheelRenderer::new);
    }

    /**
     * モデルとテクスチャが1つずつの Mob。モデルのレイヤーは ModEventBusEvents で登録する。
     * scale は大人のモデルの倍率（バニラの動物の大きさに合わせる）、shadowRadius は大人の影の半径。子供はどちらも自動で半分になる
     */
    private static <T extends Mob, M extends EntityModel<? super LivingEntityRenderState>> void simple(
            Renderers event, Supplier<EntityType<T>> type, ModelLayerLocation layer, Function<ModelPart, M> model, String texture,
            float scale, float shadowRadius) {
        event.registerEntityRenderer(type.get(), SimpleMobRenderer.provider(layer, model, texture, scale, shadowRadius));
    }
}
