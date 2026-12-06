package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Structures pick their place from the biome source, which does not know the landforms: villages and temples
 * could start on the pillars of the Wulingyuan or among the mesas (docs/BUGS.md L-06). In new worlds
 * (landforms "no_site_structures"), a structure above ground does not start inside a landform site.
 * Structures below ground (mineshafts, strongholds, ancient cities, trial chambers) are left alone.
 */
@Mixin(Structure.class)
public abstract class StructureMixin {

    @Shadow
    public abstract GenerationStep.Decoration step();

    @Inject(method = "findValidGenerationPoint", at = @At("RETURN"), cancellable = true, require = 1)
    private void pochimod$keepOffLandforms(Structure.GenerationContext context,
                                           CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
        Optional<Structure.GenerationStub> stub = cir.getReturnValue();
        if (stub.isEmpty() || step() != GenerationStep.Decoration.SURFACE_STRUCTURES) return;
        GeoWorld world = ((GeoRandomStateAccess) (Object) context.randomState()).pochimod$geo();
        if (world == null || !world.noSiteStructures()) return;
        BlockPos p = stub.get().position();
        if (world.landforms().siteAt(p.getX() + 0.5, p.getZ() + 0.5) != null) cir.setReturnValue(Optional.empty());
    }
}
