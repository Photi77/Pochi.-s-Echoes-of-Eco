package net.pochi.pochimod.world.biome;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.world.feature.ModPlacedFeatures;

public class ModBiomes {
    public static final ResourceKey<Biome> RAINBOW_WOOD_BIOME = register("rainbow_wood_biome");
    public static final ResourceKey<Biome> SALT_FIELD_BIOME = register("salt_field_biome");
    public static final ResourceKey<Biome> BLACKROCK_BIOME = register("blackrock_biome");
    public static final ResourceKey<Biome> CAPPADOCIA_BIOME = register("cappadocia_biome");
    public static final ResourceKey<Biome> PAMUKKALE_BIOME = register("pamukkale_biome");
    public static final ResourceKey<Biome> GUYANA_BIOME = register("guyana_biome");

    public static final ResourceKey<Biome> CALDERA_BIOME = register("caldera_biome");
    public static final ResourceKey<Biome> TENSHI_BIOME = register("tenshi_biome");

    public static final ResourceKey<Biome> ZHANGJAI_BIOME = register("zhangjia_biome");



    public static final ResourceKey<Biome> CRYSTAL_CAVE = register("crystal_cave");
    public static final ResourceKey<Biome> BEACH_HEAD_BIOME = register("beach_head_biome");
    public static final ResourceKey<Biome> GIANT_CAUSEWAY_BIOME = register("giant_causeway_biome");
    public static final ResourceKey<Biome> TABLE_MOUNTAIN_BIOME = register("table_mountain_biome");

    public static final ResourceKey<Biome> NATRON_LAKE_BIOME = register("natron_lake_biome");

    /**
     * Sandstone pillars (geo/landform/Wulingyuan). Written by hand in src/main/resources, not by datagen:
     * a copy of vanilla taiga, warmer. It is never chosen by climate; GeoLandformPlacer sets it inside the sites.
     */
    public static final ResourceKey<Biome> WULINGYUAN = register("wulingyuan");

    /** Limestone towers (geo/landform/TowerKarst). Written by hand like WULINGYUAN: warm and wet, never chosen by climate. */
    public static final ResourceKey<Biome> TOWER_KARST = register("tower_karst");

    /** Tepuis (geo/landform/Tepui). Written by hand like WULINGYUAN: wet and mild, never chosen by climate. */
    public static final ResourceKey<Biome> TEPUI = register("tepui");

    /** Fairy chimneys (geo/landform/Cappadocia). Written by hand like WULINGYUAN: dry, never chosen by climate. */
    public static final ResourceKey<Biome> CAPPADOCIA = register("cappadocia");

    /** The Giant's Causeway (geo/landform/BasaltCoast). Written by hand like WULINGYUAN: cool and wet, never chosen by climate. */
    public static final ResourceKey<Biome> BASALT_COAST = register("basalt_coast");

    /** Travertine terraces (geo/landform/Pamukkale). Written by hand like WULINGYUAN: mild, never chosen by climate. */
    public static final ResourceKey<Biome> PAMUKKALE = register("pamukkale");

    /** Salt flats: dry lakes (geo/river/RiverField, TerrainColumn.salt). Written by hand like WULINGYUAN: dry, never chosen by climate. */
    public static final ResourceKey<Biome> SALT_FLAT = register("salt_flat");

    /** The Rainbow Forest: petrified wood on painted badlands (geo/landform/RainbowForest). Written by hand like WULINGYUAN: dry, never chosen by climate. */
    public static final ResourceKey<Biome> RAINBOW_FOREST = register("rainbow_forest");

    /*
     * Landform biomes with plants of their own (landforms "landform_vegetation", docs/BUGS.md L-16), apart for the
     * raised rock (pillars, tops, towers) and the ground round it. Written by hand; the older ones above stay for
     * the worlds that have them.
     */
    public static final ResourceKey<Biome> WULINGYUAN_PEAK = register("wulingyuan_peak");
    public static final ResourceKey<Biome> WULINGYUAN_VALLEY = register("wulingyuan_valley");
    public static final ResourceKey<Biome> TOWER_KARST_PEAK = register("tower_karst_peak");
    public static final ResourceKey<Biome> TOWER_KARST_FOOT = register("tower_karst_foot");
    public static final ResourceKey<Biome> TEPUI_TOP = register("tepui_top");
    public static final ResourceKey<Biome> TEPUI_FOOT = register("tepui_foot");
    public static final ResourceKey<Biome> CAPPADOCIA_ROCK = register("cappadocia_rock");
    public static final ResourceKey<Biome> CAPPADOCIA_VALLEY = register("cappadocia_valley");
    /** The same grass on and round the columns. */
    public static final ResourceKey<Biome> BASALT_COAST_GRASS = register("basalt_coast_grass");

    /** The limestone crystal caves under volcanoes (geo/cave/CrystalCave). Written by hand: no features, never chosen by climate. The old CRYSTAL_CAVE stays for TerraBlender. */
    public static final ResourceKey<Biome> CRYSTAL_CAVERN = register("crystal_cavern");


    public static void bootstrap(BootstrapContext<Biome> context){
        context.register(RAINBOW_WOOD_BIOME,rainbowWoodBiome(context));
        context.register(SALT_FIELD_BIOME,saltFieldBiome(context));
        context.register(BLACKROCK_BIOME,blackRockBiome(context));
        context.register(CAPPADOCIA_BIOME,cappadociaBiome(context));
        context.register(PAMUKKALE_BIOME,pamukaleBiome(context));
        context.register(GUYANA_BIOME,guyanaBiome(context));
        context.register(TENSHI_BIOME,tenshiBiome(context));
        context.register(CRYSTAL_CAVE,crystalCaveBiome(context));
        context.register(ZHANGJAI_BIOME,zhangjiaBiome(context));
        context.register(NATRON_LAKE_BIOME,natronLakeBiome(context));
        //context.register(CALDERA_BIOME,calderBiome(context));
    }


    public static void globalOverworldGeneration(BiomeGenerationSettings.Builder builder) {
        BiomeDefaultFeatures.addDefaultCarversAndLakes(builder);
        BiomeDefaultFeatures.addDefaultCrystalFormations(builder);
        BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
        BiomeDefaultFeatures.addDefaultSprings(builder);
        BiomeDefaultFeatures.addSurfaceFreezing(builder);
    }

    public static void geode(BiomeGenerationSettings.Builder builder) {
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, CavePlacements.AMETHYST_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.ALEXANDRITE_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.EUCLASE_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.GOSHENITE_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.CINNABAR_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.JADE_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.BLACK_DIAMOND_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.YELLOW_DIAMOND_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.RUTILE_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.PHOSPHOPHYLITE_GEODE);
        builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.MORGANITE_GEODE);
    }

    public static Biome rainbowWoodBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder mobspawnsettings$builder = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings$builder);
        BiomeGenerationSettings.Builder biomegenerationsettings$builder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        globalOverworldGeneration(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addExtraGold(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addBadlandsTrees(biomegenerationsettings$builder);

        BiomeDefaultFeatures.addBadlandGrass(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addBadlandExtraVegetation(biomegenerationsettings$builder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.8f)
                .temperature(0.7f)
                .generationSettings(biomegenerationsettings$builder.build())
                .mobSpawnSettings(mobspawnsettings$builder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome saltFieldBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        spawnBuilder.addSpawn(EntityTypes.WOLF, MobCategory.CREATURE, 5, UniformInt.of(4, 4));

        BiomeDefaultFeatures.farmAnimals(spawnBuilder);
        BiomeDefaultFeatures.commonSpawns(spawnBuilder);

        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        globalOverworldGeneration(biomeBuilder);
        BiomeDefaultFeatures.addForestFlowers(biomeBuilder);
        BiomeDefaultFeatures.addFerns(biomeBuilder);
        BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
        BiomeDefaultFeatures.addExtraGold(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_PLAINS);

        BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.8f)
                .temperature(0.7f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome cappadociaBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        spawnBuilder.addSpawn(EntityTypes.WOLF, MobCategory.CREATURE, 5, UniformInt.of(4, 4));

        BiomeDefaultFeatures.farmAnimals(spawnBuilder);
        BiomeDefaultFeatures.commonSpawns(spawnBuilder);

        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        globalOverworldGeneration(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.OBSIDIAN_PILLAR);
        BiomeDefaultFeatures.addForestFlowers(biomeBuilder);
        BiomeDefaultFeatures.addFerns(biomeBuilder);
        BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
        BiomeDefaultFeatures.addExtraGold(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_PLAINS);
        BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.0f)
                .temperature(0.7f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0xFFFFFF)
                        .build())
                .build();
    }

    public static Biome zhangjiaBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        spawnBuilder.addSpawn(EntityTypes.WOLF, MobCategory.CREATURE, 5, UniformInt.of(4, 4));

        BiomeDefaultFeatures.farmAnimals(spawnBuilder);
        BiomeDefaultFeatures.commonSpawns(spawnBuilder);

        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        globalOverworldGeneration(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.STONE_PILLAR_PLACED);
        biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.NATURAL_BRIDGE_PLACED);
        BiomeDefaultFeatures.addForestFlowers(biomeBuilder);
        BiomeDefaultFeatures.addFerns(biomeBuilder);
        BiomeDefaultFeatures.addSwampVegetation(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_PLAINS);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.0f)
                .temperature(0.7f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome guyanaBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.GUYANA_LAND);
        //biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.GUYANA_LAKE);
        BiomeDefaultFeatures.addForestFlowers(biomeBuilder);
        BiomeDefaultFeatures.addDefaultSprings(biomeBuilder);
        BiomeDefaultFeatures.addFerns(biomeBuilder);
        BiomeDefaultFeatures.addSwampVegetation(biomeBuilder);
        BiomeDefaultFeatures.addLushCavesVegetationFeatures(biomeBuilder);
        BiomeDefaultFeatures.addFossilDecoration(biomeBuilder);
        BiomeDefaultFeatures.addSurfaceFreezing(biomeBuilder);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .downfall(0.0f)
                .temperature(0.7f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome tenshiBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.TENSHI_LAND);
        //biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.GUYANA_LAKE);
        BiomeDefaultFeatures.addForestFlowers(biomeBuilder);
        BiomeDefaultFeatures.addDefaultSprings(biomeBuilder);
        BiomeDefaultFeatures.addFerns(biomeBuilder);
        BiomeDefaultFeatures.addSwampVegetation(biomeBuilder);
        BiomeDefaultFeatures.addLushCavesVegetationFeatures(biomeBuilder);
        BiomeDefaultFeatures.addFossilDecoration(biomeBuilder);
        BiomeDefaultFeatures.addSurfaceFreezing(biomeBuilder);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .downfall(0.0f)
                .temperature(0.7f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome pamukaleBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();

        spawnBuilder.addSpawn(EntityTypes.WOLF, MobCategory.CREATURE, 5, UniformInt.of(4, 4));

        BiomeDefaultFeatures.farmAnimals(spawnBuilder);
        BiomeDefaultFeatures.commonSpawns(spawnBuilder);

        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        globalOverworldGeneration(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModPlacedFeatures.LAKE_PAMUKALE_SURFACE);
        BiomeDefaultFeatures.addForestFlowers(biomeBuilder);
        BiomeDefaultFeatures.addFerns(biomeBuilder);
        BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
        BiomeDefaultFeatures.addExtraGold(biomeBuilder);
        biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_PLAINS);

        BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);

        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.8f)
                .temperature(0.7f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome blackRockBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder mobspawnsettings$builder = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings$builder);
        BiomeGenerationSettings.Builder biomegenerationsettings$builder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        globalOverworldGeneration(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addExtraGold(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addBadlandsTrees(biomegenerationsettings$builder);
        biomegenerationsettings$builder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ModPlacedFeatures.STONE_PECK);

        BiomeDefaultFeatures.addBadlandGrass(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings$builder);
        BiomeDefaultFeatures.addBadlandExtraVegetation(biomegenerationsettings$builder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.8f)
                .temperature(0.7f)
                .generationSettings(biomegenerationsettings$builder.build())
                .mobSpawnSettings(mobspawnsettings$builder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome crystalCaveBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.dripstoneCavesSpawns(spawnBuilder);
        BiomeGenerationSettings.Builder biomegenerationsettings$builder = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));
        //geode(biomegenerationsettings$builder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .downfall(0.8f)
                .temperature(0.7f)
                .generationSettings(biomegenerationsettings$builder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .build())
                .build();
    }

    public static Biome calderBiome(BootstrapContext<Biome> context) {
        BiomeGenerationSettings.Builder biomeBuilder = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));

        // 基本的な地形フィーチャー
        BiomeDefaultFeatures.addDefaultCarversAndLakes(biomeBuilder);
        BiomeDefaultFeatures.addDefaultCrystalFormations(biomeBuilder);
        BiomeDefaultFeatures.addDefaultMonsterRoom(biomeBuilder);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(biomeBuilder);
        BiomeDefaultFeatures.addDefaultSprings(biomeBuilder);

        // 火山特有のフィーチャー
        BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
        BiomeDefaultFeatures.addExtraGold(biomeBuilder);

        // スポーン設定
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();
        spawnBuilder.addSpawn(EntityTypes.MAGMA_CUBE, MobCategory.MONSTER, 100, UniformInt.of(2, 5));
        spawnBuilder.addSpawn(EntityTypes.BLAZE, MobCategory.MONSTER, 10, UniformInt.of(1, 2));

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(2.0F)
                .downfall(0.0F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3F76E4)
                        .grassColorOverride(0x8B6914)
                        .foliageColorOverride(0x8B6914)
                        .build())
                .mobSpawnSettings(spawnBuilder.build())
                .generationSettings(biomeBuilder.build())
                .build();
    }

    public static Biome natronLakeBiome(BootstrapContext<Biome> context) {
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(spawnBuilder);
        BiomeGenerationSettings.Builder biomeBuilder =
                new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));
        globalOverworldGeneration(biomeBuilder);
        BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .downfall(0.0f)
                .temperature(1.5f)
                .generationSettings(biomeBuilder.build())
                .mobSpawnSettings(spawnBuilder.build())
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0xD4C870)
                        .build())
                .build();
    }

    public static ResourceKey<Biome> register(String name) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, name));
    }
}
