package net.pochi.pochimod.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.projectile.WebHookProjectile;

import java.util.List;

@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public class WebHookClientHandler {

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) return;

        // Find active hook attached to this player
        List<WebHookProjectile> hooks = player.level().getEntitiesOfClass(
                WebHookProjectile.class,
                player.getBoundingBox().inflate(300),
                hook -> hook.getOwner() == player && hook.isAttached()
        );
        if (hooks.isEmpty()) return;

        WebHookProjectile hook = hooks.get(0);
        float ropeLength = hook.getRopeLength();

        Vec3 anchor = hook.position();
        Vec3 playerCenter = player.position().add(0, player.getBbHeight() / 2.0, 0);
        Vec3 dir = playerCenter.subtract(anchor);   // anchor → player
        double dist = dir.length();

        Vec3 radialOut = dist > 0.001 ? dir.normalize() : Vec3.ZERO;  // anchor→player unit vec

        // ── Rope constraint ──────────────────────────────────────────────
        // When taut: remove outward velocity + add elastic inward pull
        if (dist > ropeLength && dist > 0.001) {
            Vec3 vel = player.getDeltaMovement();
            double outward = vel.dot(radialOut);
            if (outward > 0) {
                vel = vel.subtract(radialOut.scale(outward));
            }
            // Elastic pull proportional to overshoot (max 0.5 blocks/tick)
            double pull = Math.min((dist - ropeLength) * 0.8, 0.5);
            vel = vel.add(radialOut.scale(-pull));
            player.setDeltaMovement(vel);
        }

        // ── Reeling (Shift) ──────────────────────────────────────────────
        // Actively pull player toward anchor; ensure minimum inward speed
        if (player.isShiftKeyDown() && dist > WebHookProjectile.MIN_ROPE + 0.1) {
            Vec3 toAnchor = radialOut.scale(-1);   // anchor←player  =  inward direction
            Vec3 vel = player.getDeltaMovement();
            double inwardNow = vel.dot(toAnchor);
            if (inwardNow < WebHookProjectile.REEL_PULL_SPEED) {
                player.setDeltaMovement(
                        vel.add(toAnchor.scale(WebHookProjectile.REEL_PULL_SPEED - inwardNow)));
            }
        }

        // ── WASD pump ────────────────────────────────────────────────────
        // player.zza: +1 = W (forward), -1 = S (backward)
        // player.xxa: +1 = A (left),    -1 = D (right)
        float fwd    = player.zza;
        float strafe = player.xxa;

        if ((fwd != 0 || strafe != 0) && dist > 0.001) {
            float yaw = player.getYRot() * (float) (Math.PI / 180.0);
            Vec3 lookH  = new Vec3(-Math.sin(yaw), 0,  Math.cos(yaw));
            Vec3 rightH = new Vec3( Math.cos(yaw), 0,  Math.sin(yaw));
            // -strafe: xxa positive = left, rightH points right → negate to align
            Vec3 force = lookH.scale(fwd * WebHookProjectile.PUMP_STRENGTH)
                    .add(rightH.scale(strafe * WebHookProjectile.PUMP_STRENGTH));

            // Remove radial component, keep only tangential
            Vec3 radial = dir.normalize();
            Vec3 tangential = force.subtract(radial.scale(force.dot(radial)));

            double hSpeed = player.getDeltaMovement().horizontalDistance();
            if (hSpeed < WebHookProjectile.MAX_SWING_SPEED) {
                player.setDeltaMovement(player.getDeltaMovement().add(tangential));
            }
        }

        // ── Prevent fall damage ──────────────────────────────────────────
        player.fallDistance = 0;
    }
}
