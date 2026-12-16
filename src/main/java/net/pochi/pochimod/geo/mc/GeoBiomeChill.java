package net.pochi.pochimod.geo.mc;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * Biomes that do not grow colder with height (tag pochimod:no_height_chill): vanilla takes 0.05 off a biome's
 * temperature for every 40 blocks above sea level + 17, so in tall worlds the top of a tepui or of Wulingyuan's
 * pillars (warm biomes, 0.7 .. 0.8) fell below 0.15 and got snow from freeze_top_layer and from the weather. The flag
 * sits on each Biome (BiomeMixin) and is set from the tag whenever tags are bound, on the server and on the client.
 */
public interface GeoBiomeChill {
    TagKey<Biome> NO_HEIGHT_CHILL = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("pochimod", "no_height_chill"));

    void pochimod$setNoHeightChill(boolean value);

    /** Marks every biome of these registries from the tag. */
    static void bind(RegistryAccess registries) {
        registries.lookup(Registries.BIOME).ifPresent(reg -> reg.listElements().forEach(h -> {
            if ((Object) h.value() instanceof GeoBiomeChill b) b.pochimod$setNoHeightChill(h.is(NO_HEIGHT_CHILL));
        }));
    }
}
