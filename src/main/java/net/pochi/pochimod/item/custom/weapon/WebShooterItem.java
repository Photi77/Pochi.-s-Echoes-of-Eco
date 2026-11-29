package net.pochi.pochimod.item.custom.weapon;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.pochi.pochimod.entity.projectile.WebHookProjectile;

import java.util.List;

public class WebShooterItem extends Item {

    /** Shift + 右クリックで飛び出す速度 (blocks/tick) */
    private static final float DASH_SPEED = 5.5F;

    public WebShooterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        // Check if a hook is already attached to this player
        List<WebHookProjectile> existing = level.getEntitiesOfClass(
                WebHookProjectile.class,
                new AABB(
                        player.getX() - 200, player.getY() - 200, player.getZ() - 200,
                        player.getX() + 200, player.getY() + 200, player.getZ() + 200
                ),
                e -> e.getOwner() == player
        );

        if (!existing.isEmpty()) {
            // Space + 右クリック: 視点方向に高速ダッシュしてフック解除
            boolean dashRequested;
            if (level.isClientSide()) {
                dashRequested = net.minecraft.client.Minecraft.getInstance().options.keyJump.isDown();
            } else {
                dashRequested = player instanceof net.minecraft.server.level.ServerPlayer sp
                        && sp.getLastClientInput().jump();
            }

            if (dashRequested) {
                if (level.isClientSide()) {
                    player.setDeltaMovement(player.getLookAngle().scale(DASH_SPEED));
                }
                if (!level.isClientSide()) {
                    existing.forEach(net.minecraft.world.entity.Entity::discard);
                }
                player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
            } else {
                // 右クリックのみ: フック解除（慣性維持）
                if (!level.isClientSide()) {
                    existing.forEach(net.minecraft.world.entity.Entity::discard);
                }
            }
            return InteractionResult.SUCCESS;
        }

        // Fire new web hook
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.4F);

        if (!level.isClientSide()) {
            WebHookProjectile hook = new WebHookProjectile(level, player);
            hook.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 4.5F, 0);
            level.addFreshEntity(hook);
        }

        player.getCooldowns().addCooldown(player.getItemInHand(hand), 5);
        return InteractionResult.SUCCESS;
    }
}
