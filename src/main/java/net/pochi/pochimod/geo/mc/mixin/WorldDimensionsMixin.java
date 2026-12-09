package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.pochi.pochimod.geo.mc.GeoWorldSize;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The larger worlds (docs/landforms/scale.md) have an overworld of their own dimension type
 * (pochimod:overworld_large / overworld_huge). Vanilla takes any overworld whose type is not minecraft:overworld
 * for experimental settings and warns each time the world is created or opened; these are only taller.
 */
@Mixin(WorldDimensions.class)
public abstract class WorldDimensionsMixin {
    @Inject(method = "isStableOverworld", at = @At("HEAD"), cancellable = true, require = 1)
    private static void pochimod$largerWorldsAreStable(LevelStem stem, CallbackInfoReturnable<Boolean> cir) {
        if (GeoWorldSize.of(stem.type()) != GeoWorldSize.STANDARD) cir.setReturnValue(true);
    }
}
