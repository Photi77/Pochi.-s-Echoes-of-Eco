package net.pochi.pochimod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.pochi.pochimod.PochiMod;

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
        //inWater(event, SEAL, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Seal::checkSealSpawnRules);
        onGround(event, HERMIT_CRAB, Animal::checkAnimalSpawnRules);
        onGround(event, MINI_HIPO, Animal::checkAnimalSpawnRules);
        onGround(event, MONGOOSE, Animal::checkAnimalSpawnRules);
        onGround(event, ANT, Animal::checkAnimalSpawnRules);
        //onGround(event, ETUPIRKA, Animal::checkAnimalSpawnRules);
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
        onGround(event, IBERIAN_PIG, Animal::checkAnimalSpawnRules);
        onGround(event, EMU, Animal::checkAnimalSpawnRules);
        onGround(event, CAPYBARA, Animal::checkAnimalSpawnRules);
        onGround(event, GIRAFFE, Animal::checkAnimalSpawnRules);
        inWater(event, CLIONE, Heightmap.Types.OCEAN_FLOOR, Mob::checkMobSpawnRules);
        onGround(event, ASIAN_BEAR, Animal::checkAnimalSpawnRules);
        //inWater(event, ELECTRIC_CATFISH, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        onGround(event, FLOWER_MANTIS, Animal::checkAnimalSpawnRules);
        onGround(event, ANCIENT_LIZARD, Animal::checkAnimalSpawnRules);
        onGround(event, URAL_OWL, Animal::checkAnimalSpawnRules);
        onGround(event, LEOPARD_GECKO, Animal::checkAnimalSpawnRules);
        onGround(event, CROCODILE, Animal::checkAnimalSpawnRules);
        onGround(event, RHINO, Animal::checkAnimalSpawnRules);
        onGround(event, SQUIRREL, Animal::checkAnimalSpawnRules);
        //inWater(event, HAMMER_HEAD, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        //inWater(event, LEAFY_SEA, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
        //inWater(event, STURGEON, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
    }

    private static <T extends Mob> void onGround(RegisterSpawnPlacementsEvent event, Supplier<EntityType<T>> type, SpawnPlacements.SpawnPredicate<T> rule) {
        event.register(type.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rule,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Mob> void inWater(RegisterSpawnPlacementsEvent event, Supplier<EntityType<T>> type, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> rule) {
        event.register(type.get(), SpawnPlacementTypes.IN_WATER, heightmap, rule,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
