package net.pochi.pochimod.world.biome.custom;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.pochi.pochimod.world.biome.ModBiomes;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class ModOverworldRareRegion extends Region {
    public ModOverworldRareRegion(Identifier name, int weight){
        super(name, RegionType.OVERWORLD,weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
       this.addModifiedVanillaOverworldBiomes(mapper, modifiedVanillaOverworldBuilder -> {
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.BADLANDS, ModBiomes.RAINBOW_WOOD_BIOME);
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.STONY_PEAKS, ModBiomes.SALT_FIELD_BIOME);
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.STONY_SHORE, ModBiomes.BLACKROCK_BIOME);
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.SAVANNA, ModBiomes.CAPPADOCIA_BIOME);
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.MEADOW, ModBiomes.PAMUKKALE_BIOME);
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.LUSH_CAVES, ModBiomes.CRYSTAL_CAVE);
           modifiedVanillaOverworldBuilder.replaceBiome(Biomes.SAVANNA_PLATEAU, ModBiomes.GUYANA_BIOME);
       });
       // Far outside every climate value, so it is never chosen; listed only so that the biome source
       // counts it as possible and decorates it where GeoLandformPlacer puts it.
       Climate.Parameter far = Climate.Parameter.point(10f);
       mapper.accept(Pair.of(Climate.parameters(far, far, far, far, far, far, 0f), ModBiomes.WULINGYUAN));
       Climate.Parameter farther = Climate.Parameter.point(11f);
       mapper.accept(Pair.of(Climate.parameters(farther, farther, farther, farther, farther, farther, 0f), ModBiomes.TOWER_KARST));
       Climate.Parameter farthest = Climate.Parameter.point(12f);
       mapper.accept(Pair.of(Climate.parameters(farthest, farthest, farthest, farthest, farthest, farthest, 0f), ModBiomes.TEPUI));
       Climate.Parameter beyond = Climate.Parameter.point(13f);
       mapper.accept(Pair.of(Climate.parameters(beyond, beyond, beyond, beyond, beyond, beyond, 0f), ModBiomes.CAPPADOCIA));
       Climate.Parameter outer = Climate.Parameter.point(14f);
       mapper.accept(Pair.of(Climate.parameters(outer, outer, outer, outer, outer, outer, 0f), ModBiomes.BASALT_COAST));
       Climate.Parameter outmost = Climate.Parameter.point(15f);
       mapper.accept(Pair.of(Climate.parameters(outmost, outmost, outmost, outmost, outmost, outmost, 0f), ModBiomes.PAMUKKALE));
       Climate.Parameter past = Climate.Parameter.point(16f);
       mapper.accept(Pair.of(Climate.parameters(past, past, past, past, past, past, 0f), ModBiomes.SALT_FLAT));
       Climate.Parameter beyondAll = Climate.Parameter.point(17f);
       mapper.accept(Pair.of(Climate.parameters(beyondAll, beyondAll, beyondAll, beyondAll, beyondAll, beyondAll, 0f), ModBiomes.RAINBOW_FOREST));
       Climate.Parameter deep = Climate.Parameter.point(18f);
       mapper.accept(Pair.of(Climate.parameters(deep, deep, deep, deep, deep, deep, 0f), ModBiomes.CRYSTAL_CAVERN));
    }
}
