package net.pochi.pochimod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.PochiMod;
import net.minecraft.world.entity.projectile.Projectile;

/**
 * 投げたフックと、持ち主の手からのロープを描く（蜘蛛の糸・フック矢・ツルハシのフック）。
 * フック矢とツルハシのフックの描画は 1.21.9 の描画の仕組みの変更で呼ばれなくなっていたので、26.3 でこれに揃えた。
 */
public class WebHookRenderer<T extends Projectile> extends EntityRenderer<T, WebHookRenderState> {

    public static final Identifier WEB_HOOK = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/web_hook.png");
    public static final Identifier HOOK_ARROW = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/hook_arrow.png");
    public static final Identifier FISHING_HOOK = Identifier.withDefaultNamespace("textures/entity/fishing_hook.png");

    private final Identifier textureLocation;
    private final RenderType renderType;

    public WebHookRenderer(EntityRendererProvider.Context context, Identifier texture) {
        super(context);
        this.textureLocation = texture;
        this.renderType = RenderTypes.entityCutout(texture);
    }

    @Override
    public WebHookRenderState createRenderState() {
        return new WebHookRenderState();
    }

    @Override
    public void extractRenderState(T entity, WebHookRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);

        net.minecraft.world.entity.Entity ownerEntity = entity.getOwner();
        if (!(ownerEntity instanceof Player player)) {
            state.lineOriginOffset = Vec3.ZERO;
            return;
        }

        float attackAnim = player.getSwingAnimation(partialTick);
        float swingProg = Mth.sin(Mth.sqrt(attackAnim) * (float) Math.PI);
        Vec3 handPos = getPlayerHandPos(player, swingProg, partialTick);
        Vec3 hookPos = entity.getPosition(partialTick).add(0.0, 0.25, 0.0);
        state.lineOriginOffset = handPos.subtract(hookPos);
    }

    private Vec3 getPlayerHandPos(Player player, float swingProg, float partialTick) {
        int side = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson()
                && player == Minecraft.getInstance().player) {
            float fov = this.entityRenderDispatcher.options.fov().get().intValue();
            double fovScale = 960.0 / fov;
            Vec3 nearPoint = this.entityRenderDispatcher.camera
                    .getNearPlane(fov)
                    .getPointOnPlane(side * 0.525F, -0.1F)
                    .scale(fovScale)
                    .yRot(swingProg * 0.5F)
                    .xRot(-swingProg * 0.7F);
            return player.getEyePosition(partialTick).add(nearPoint);
        } else {
            float yaw = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * (float) (Math.PI / 180.0F);
            double sinYaw = Mth.sin(yaw);
            double cosYaw = Mth.cos(yaw);
            float scale = player.getScale();
            double armOffset = side * 0.35 * scale;
            float crouchOffset = player.isCrouching() ? -0.1875F : 0.0F;
            return player.getEyePosition(partialTick)
                    .add(-cosYaw * armOffset - sinYaw * 0.8 * scale,
                            crouchOffset - 0.45 * scale,
                            -sinYaw * armOffset + cosYaw * 0.8 * scale);
        }
    }

    public void submit(WebHookRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();

        // Hook icon (billboard sprite)
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.rotate(cameraState.orientation);
        collector.submitCustomGeometry(poseStack, this.renderType, (pose, consumer) -> {
            vertex(consumer, pose, state.lightCoords, 0.0F, 0, 0, 1);
            vertex(consumer, pose, state.lightCoords, 1.0F, 0, 1, 1);
            vertex(consumer, pose, state.lightCoords, 1.0F, 1, 1, 0);
            vertex(consumer, pose, state.lightCoords, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();

        // Rope line
        float f  = (float) state.lineOriginOffset.x;
        float f1 = (float) state.lineOriginOffset.y;
        float f2 = (float) state.lineOriginOffset.z;
        float lineWidth = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, consumer) -> {
            for (int k = 0; k < 16; k++) {
                float t0 = fraction(k, 16);
                float t1 = fraction(k + 1, 16);
                stringVertex(f, f1, f2, consumer, pose, t0, t1, lineWidth);
                stringVertex(f, f1, f2, consumer, pose, t1, t0, lineWidth);
            }
        });

        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }

    @Override
    protected boolean affectedByCulling(T entity) {
        return false;
    }

    public Identifier getTextureLocation(WebHookRenderState state) {
        return this.textureLocation;
    }

    private static float fraction(int numerator, int denominator) {
        return (float) numerator / (float) denominator;
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose,
                                int light, float x, int y, int u, int v) {
        consumer.addVertex(pose, x - 0.5F, (float) y - 0.5F, 0.0F)
                .setColor(-1)
                .setUv((float) u, (float) v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void stringVertex(float dx, float dy, float dz,
                                     VertexConsumer consumer, PoseStack.Pose pose,
                                     float t0, float t1, float lineWidth) {
        float x0 = dx * t0;
        float y0 = dy * (t0 * t0 + t0) * 0.5F + 0.25F;
        float z0 = dz * t0;
        float nx = dx * t1 - x0;
        float ny = dy * (t1 * t1 + t1) * 0.5F + 0.25F - y0;
        float nz = dz * t1 - z0;
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= len;
        ny /= len;
        nz /= len;
        consumer.addVertex(pose, x0, y0, z0)
                .setColor(-16777216)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(lineWidth);
    }
}
