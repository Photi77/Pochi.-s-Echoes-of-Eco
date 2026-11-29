package net.pochi.pochimod.entity.ai;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WallSurfaceHelper {
    private static final float RAYCAST_DIST = 0.6f;

    /** エンティティが接触している面を返す。空中なら DOWN */
    public static Direction detectSurface(Entity entity) {
        Vec3 pos = entity.position();
        Direction closest = null;
        double closestDist = RAYCAST_DIST;
        for (Direction dir : Direction.values()) {
            Vec3 offset = new Vec3(dir.getStepX(), dir.getStepY(), dir.getStepZ()).scale(RAYCAST_DIST);
            BlockHitResult hit = entity.level().clip(new ClipContext(
                pos, pos.add(offset),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
            if (hit.getType() == HitResult.Type.BLOCK) {
                double d = hit.getLocation().distanceTo(pos);
                if (d < closestDist) {
                    closestDist = d;
                    closest = hit.getDirection().getOpposite();
                }
            }
        }
        return closest != null ? closest : Direction.DOWN;
    }

    /** PoseStack に面に応じた回転を適用（gecko モブ・プレイヤー共用） */

    public static void applyFaceRotation(PoseStack ps, Direction face) {
        switch (face) {
            case UP    -> ps.mulPose(Axis.XP.rotationDegrees(180));
            case NORTH -> ps.mulPose(Axis.XP.rotationDegrees(90));
            case SOUTH -> ps.mulPose(Axis.XP.rotationDegrees(-90));
            case EAST  -> ps.mulPose(Axis.ZP.rotationDegrees(90));
            case WEST  -> ps.mulPose(Axis.ZP.rotationDegrees(-90));
            default    -> {}
        }
    }
}
