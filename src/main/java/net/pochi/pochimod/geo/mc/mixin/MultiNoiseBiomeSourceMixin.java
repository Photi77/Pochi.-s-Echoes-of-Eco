package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.pochi.pochimod.geo.mc.GeoBiomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

/** Lists the landform biomes as possible in the overworld (GeoBiomes), so that their features are placed. */
@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin {

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true, require = 1)
    private void pochimod$landformBiomes(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        List<Holder<Biome>> extra = GeoBiomes.extra();
        if (extra.isEmpty()) return;
        List<Holder<Biome>> own = cir.getReturnValue().toList();
        // only the overworld: the Nether's features are in another order
        if (own.stream().noneMatch(h -> h.is(Biomes.PLAINS))) { cir.setReturnValue(own.stream()); return; }
        cir.setReturnValue(Stream.concat(own.stream(), extra.stream()).distinct());
    }
}
