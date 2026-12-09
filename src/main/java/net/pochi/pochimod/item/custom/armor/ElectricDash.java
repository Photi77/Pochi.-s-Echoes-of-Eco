package net.pochi.pochimod.item.custom.armor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 電気をまとった突進（エレクトロンの防具、ヒクイドリの靴） */
final class ElectricDash {

    private ElectricDash() {}

    static void tick(ServerPlayer player) {
        ServerLevel level = player.level();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY(), player.getZ(), 20, 0, 0, 0, 0.5);

        player.syncVelocity = true;
        player.setDeltaMovement(player.getLookAngle());

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10))) {
            if (player.distanceToSqr(entity) < 3.0D && !(entity instanceof Player)) {
                entity.hurtServer(level, player.damageSources().playerAttack(player), 10);
            }
        }
    }
}
