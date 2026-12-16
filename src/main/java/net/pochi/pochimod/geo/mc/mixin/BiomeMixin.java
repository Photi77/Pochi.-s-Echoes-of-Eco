package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.pochi.pochimod.geo.mc.GeoBiomeChill;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Biomes tagged pochimod:no_height_chill keep their temperature at any height (GeoBiomeChill). */
@Mixin(Biome.class)
public abstract class BiomeMixin implements GeoBiomeChill {
    @Shadow @Final private Biome.ClimateSettings climateSettings;

    @Shadow public abstract float getBaseTemperature();

    @Unique
    private volatile boolean pochimod$noHeightChill;

    @Override
    public void pochimod$setNoHeightChill(boolean value) {
        pochimod$noHeightChill = value;
    }

    @Inject(method = "getHeightAdjustedTemperature", at = @At("HEAD"), cancellable = true)
    private void pochimod$noHeightChill(BlockPos pos, int seaLevel, CallbackInfoReturnable<Float> cir) {
        if (pochimod$noHeightChill)
            cir.setReturnValue(climateSettings.temperatureModifier().modifyTemperature(pos, getBaseTemperature()));
    }
}
