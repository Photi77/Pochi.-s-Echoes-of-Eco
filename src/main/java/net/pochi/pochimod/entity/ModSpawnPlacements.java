package net.pochi.pochimod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.pochi.pochimod.PochiMod;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import static net.pochi.pochimod.entity.ModEntityTypes.*;

/**
 * エンティティが自然にスポーンできる場所の条件。
 * スポーンはサーバーの処理なので、クライアント専用にしないこと。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class ModSpawnPlacements {

    private ModSpawnPlacements() {}

    @SubscribeEvent
    public static void register(RegisterSpawnPlacementsEvent event) {
        onGround(event, SPARROW, Animal::checkAnimalSpawnRules);
        onGround(event, DEER, Animal::checkAnimalSpawnRules);
        onGround(event, DOE, Animal::checkAnimalSpawnRules);
        onGround(event, CICADA, Animal::checkAnimalSpawnRules);
        onGround(event, DRAGONFLY, Animal::checkAnimalSpawnRules);
        onGround(event, BUTTERFLY, Animal::checkAnimalSpawnRules);
        onGround(event, LONG_TIT, Animal::checkAnimalSpawnRules);
        onGround(event, HERMIT_CRAB, Animal::checkAnimalSpawnRules);
        onGround(event, MINI_HIPO, Animal::checkAnimalSpawnRules);
        onGround(event, MONGOOSE, Animal::checkAnimalSpawnRules);
        onGround(event, ANT, Animal::checkAnimalSpawnRules);
        onGround(event, SNAKE, Animal::checkAnimalSpawnRules);
        onGround(event, PEACOCK, Animal::checkAnimalSpawnRules);
        onGround(event, BURROWING_OWL, Animal::checkAnimalSpawnRules);
        onGround(event, FOLIVORE, Animal::checkAnimalSpawnRules);
        onGround(event, GUYANA_RUPICOLA, Animal::checkAnimalSpawnRules);
        onGround(event, GIANT_OTTER, Animal::checkAnimalSpawnRules);
        onGround(event, HARPY_EAGLE, Animal::checkAnimalSpawnRules);
        onGround(event, PERISSO, Animal::checkAnimalSpawnRules);
        onGround(event, RATEL, Animal::checkAnimalSpawnRules);
        onGround(event, MUSK_CAT, Animal::checkAnimalSpawnRules);
        onGround(event, WOMBAT, Animal::checkAnimalSpawnRules);
        onGround(event, BEAVER, Animal::checkAnimalSpawnRules);
        onGround(event, KIWI, Animal::checkAnimalSpawnRules);
        onGround(event, SKUNK, Animal::checkAnimalSpawnRules);
        onGround(event, ROCK_PENGUIN, Goat::checkGoatSpawnRules);
        onGround(event, SOOTY_SHEARWATER, Goat::checkGoatSpawnRules);
        onGround(event, QUOKKA, Animal::checkAnimalSpawnRules);
        onGround(event, WOOD_PECKER, Animal::checkAnimalSpawnRules);
        onGround(event, IBERIAN_PIG, ModSpawnPlacements::anyGround);
        onGround(event, EMU, Animal::checkAnimalSpawnRules);
        onGround(event, CAPYBARA, Animal::checkAnimalSpawnRules);
        onGround(event, GIRAFFE, Animal::checkAnimalSpawnRules);
        inWater(event, CLIONE, Heightmap.Types.OCEAN_FLOOR, Mob::checkMobSpawnRules);
        onGround(event, ASIAN_BEAR, Animal::checkAnimalSpawnRules);
        onGround(event, FLOWER_MANTIS, Animal::checkAnimalSpawnRules);
        onGround(event, ANCIENT_LIZARD, ModSpawnPlacements::anyGround);
        onGround(event, URAL_OWL, Animal::checkAnimalSpawnRules);
        onGround(event, LEOPARD_GECKO, ModSpawnPlacements::caveGround); // 繁茂した洞窟
        onGround(event, CROCODILE, Animal::checkAnimalSpawnRules);
        onGround(event, RHINO, Animal::checkAnimalSpawnRules);
        onGround(event, SQUIRREL, ModSpawnPlacements::anyGround);
        // 2026-12-15：出る場所の条件が無かった動物と、新しく出すようにした動物
        // 草の地面でなくても出る（砂漠・荒野・雪山・川岸・森の落ち葉の上など）
        onGround(event, FELIS, ModSpawnPlacements::anyGround);
        onGround(event, MEERKAT, ModSpawnPlacements::anyGround);
        onGround(event, PALLAS_CAT, ModSpawnPlacements::anyGround);
        onGround(event, PANGOLIN, ModSpawnPlacements::anyGround);
        onGround(event, PORCUPINE, ModSpawnPlacements::anyGround);
        onGround(event, TAPIR, ModSpawnPlacements::anyGround);
        onGround(event, INDICATOR_IDAE, ModSpawnPlacements::anyGround);
        onGround(event, FRUIT_FLY, ModSpawnPlacements::anyGround);
        onGround(event, ETUPIRKA, ModSpawnPlacements::anyGround);
        onGround(event, CHAMELEON, ModSpawnPlacements::anyGround);
        onGround(event, CASSOWARY, ModSpawnPlacements::anyGround);
        onGround(event, PLATYPUS, ModSpawnPlacements::anyGround);
        onGround(event, MOLE, ModSpawnPlacements::anyGround);
        onGround(event, YAKUSHIMA_DEER, ModSpawnPlacements::anyGround);
        onGround(event, YAKUSHIMA_MOUSE, ModSpawnPlacements::anyGround);
        onGround(event, YAKUSHIMA_AKAKOKKO, ModSpawnPlacements::anyGround);
        // 水の中に出る（チャンクを作るときの出現は、水面の上ではなく水底から探させる）
        inWater(event, SEAL, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, ELECTRIC_CATFISH, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, HAMMER_HEAD, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, LEAFY_SEA, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, STURGEON, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, SAKABAN, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, BETTA, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater);
        inWater(event, MANTIS_SHRIMP, Heightmap.Types.OCEAN_FLOOR, ModSpawnPlacements::inWater); // 海底を歩く
    }

    /** どんな地面でも出る（その上に立てるブロックで、バニラの動物と同じく明るい所＝洞窟の中には出ない） */
    private static boolean anyGround(EntityType<? extends Mob> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return Mob.checkMobSpawnRules(type, level, reason, pos, random)
                && (EntitySpawnReason.ignoresLightRequirements(reason) || level.getRawBrightness(pos, 0) > 8);
    }

    /** どんな地面でも出る。暗くてもよい（洞窟に住む動物） */
    private static boolean caveGround(EntityType<? extends Mob> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    /** 水の中に出る（その位置が水。チャンクを作るときは水面に出る） */
    private static boolean inWater(EntityType<? extends Mob> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    private static <T extends Mob> void onGround(RegisterSpawnPlacementsEvent event, Supplier<EntityType<T>> type, SpawnPlacements.SpawnPredicate<T> rule) {
        event.register(type.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rule,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** 水の中に出る種類（{@link #onPositionCheck} で、暗さと水に浸かっていることを理由に弾かれないようにする） */
    private static final Set<EntityType<?>> AQUATIC = new HashSet<>();

    /**
     * 水の動物の多くは陸の動物（Animal）を元にしているので、そのままだと「暗い所には出ない」「水の中には出ない」という
     * 陸の動物の決まりで弾かれる。水の中で、ほかの体とぶつからなければ出てよいことにする。
     */
    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        Mob mob = event.getEntity();
        if (AQUATIC.contains(mob.getType()) && event.getSpawner() == null
                && event.getLevel().getFluidState(mob.blockPosition()).is(FluidTags.WATER) // 出たばかりで isInWater はまだ使えない
                && event.getLevel().isUnobstructed(mob)) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.SUCCEED);
        }
    }

    /** 水の中に出る種類か（チャンクを作るときの出現を、ブロックの真ん中で調べるのに使う。NaturalSpawnerMixin） */
    public static boolean isAquatic(EntityType<?> type) {
        return AQUATIC.contains(type);
    }

    private static <T extends Mob> void inWater(RegisterSpawnPlacementsEvent event, Supplier<EntityType<T>> type, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> rule) {
        AQUATIC.add(type.get());
        event.register(type.get(), SpawnPlacementTypes.IN_WATER, heightmap, rule,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
