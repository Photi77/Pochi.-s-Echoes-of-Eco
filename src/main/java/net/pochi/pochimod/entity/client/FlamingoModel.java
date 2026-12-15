package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class FlamingoModel extends EntityModel<LivingEntityRenderState> {

    private final ModelPart body;
    private final ModelPart neck1;
    private final ModelPart neck2;
    private final ModelPart head;
    private final ModelPart wing_l;
    private final ModelPart wing_r;
    private final ModelPart leg_l;
    private final ModelPart leg_r;
    private final ModelPart foot_l;
    private final ModelPart foot_r;

    public FlamingoModel(ModelPart root) {
        super(root.getChild("root"));
        this.body = this.root.getChild("body");
        this.neck1 = this.body.getChild("neck1");
        this.neck2 = this.neck1.getChild("neck2");
        this.head = this.neck2.getChild("head");
        this.wing_l = this.body.getChild("wing_l");
        this.wing_r = this.body.getChild("wing_r");
        this.leg_l = this.body.getChild("leg_l");
        this.leg_r = this.body.getChild("leg_r");
        this.foot_l = this.leg_l.getChild("foot_l");
        this.foot_r = this.leg_r.getChild("foot_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -5.0F, 6.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition neck1 = body.addOrReplaceChild("neck1",
                CubeListBuilder.create().texOffs(28, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -6.0F, -3.0F));

        PartDefinition neck2 = neck1.addOrReplaceChild("neck2",
                CubeListBuilder.create().texOffs(28, 8).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.4F, 0.0F, 0.0F));

        PartDefinition head = neck2.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(36, 0).addBox(-1.5F, -3.0F, -2.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -5.0F, 0.0F));

        head.addOrReplaceChild("beak_upper",
                CubeListBuilder.create().texOffs(36, 6).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -1.0F, -2.0F));

        head.addOrReplaceChild("beak_lower",
                CubeListBuilder.create().texOffs(36, 10).addBox(-0.5F, 0.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -1.0F, -2.0F));

        body.addOrReplaceChild("wing_l",
                CubeListBuilder.create().texOffs(0, 14).addBox(0.0F, -1.0F, -3.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.0F, -4.0F, 0.0F));

        body.addOrReplaceChild("wing_r",
                CubeListBuilder.create().texOffs(0, 14).mirror().addBox(-1.0F, -1.0F, -3.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-3.0F, -4.0F, 0.0F));

        PartDefinition leg_l = body.addOrReplaceChild("leg_l",
                CubeListBuilder.create().texOffs(36, 14).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.5F, 0.0F, 0.0F));

        leg_l.addOrReplaceChild("foot_l",
                CubeListBuilder.create().texOffs(40, 14).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        PartDefinition leg_r = body.addOrReplaceChild("leg_r",
                CubeListBuilder.create().texOffs(36, 14).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-1.5F, 0.0F, 0.0F));

        leg_r.addOrReplaceChild("foot_r",
                CubeListBuilder.create().texOffs(40, 14).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    //@Override
    //public void setupAnim(LivingEntityRenderState state) {
    //    this.root().getAllParts().forEach(ModelPart::resetPose);
    //    float netHeadYaw = state.yHeadRot - state.yBodyRot;
    //    this.applyHeadRotation(netHeadYaw, state.xRot);
    //    if (state.walkAnimationSpeed > 0.01F) {
    //        ModAnimationDefinitions.FLAMINGO_WALK.bake(this.root()).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.5F, 2.5F);
    //    }
    //    // Idle animation: entity.idleAnimationState is not available in render state
    //}

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Math.clamp(netHeadYaw, -30.0F, 30.0F);
        headPitch = Math.clamp(headPitch, -25.0F, 45.0F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
    }

}
