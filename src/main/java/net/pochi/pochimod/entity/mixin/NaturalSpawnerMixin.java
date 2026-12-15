package net.pochi.pochimod.entity.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.phys.AABB;
import net.pochi.pochimod.entity.ModSpawnPlacements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * チャンクを作るときの出現（{@link NaturalSpawner#spawnMobsForChunkGeneration}）は、ブロックの真ん中ではなく角を中心に
 * 体の箱を置いて「ぶつからないか」を調べるので、箱が 4 ブロックにまたがる。狭い川や浅い沼では、そのどれかが岸や川底の段差に
 * かかって、水の動物がほとんど出なかった。この Mod の水の動物だけ、ブロックの真ん中で調べて、真ん中に出す。
 * バニラの動物と陸の動物は変えない。
 */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Redirect(method = "spawnMobsForChunkGeneration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityType;getSpawnAABB(DDD)Lnet/minecraft/world/phys/AABB;"))
    private static AABB pochimod$centeredBox(EntityType<?> type, double x, double y, double z) {
        return ModSpawnPlacements.isAquatic(type) ? type.getSpawnAABB(Math.floor(x) + 0.5, y, Math.floor(z) + 0.5) : type.getSpawnAABB(x, y, z);
    }

    @Redirect(method = "spawnMobsForChunkGeneration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;snapTo(DDDFF)V"))
    private static void pochimod$centeredSpawn(Entity entity, double x, double y, double z, float yRot, float xRot) {
        if (ModSpawnPlacements.isAquatic(entity.getType())) {
            entity.snapTo(Math.floor(x) + 0.5, y, Math.floor(z) + 0.5, yRot, xRot);
        } else {
            entity.snapTo(x, y, z, yRot, xRot);
        }
    }
}
