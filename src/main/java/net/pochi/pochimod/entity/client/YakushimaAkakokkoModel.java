package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class YakushimaAkakokkoModel extends EntityModel<LivingEntityRenderState> {

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart wing_l;
    private final ModelPart wing_r;

    public YakushimaAkakokkoModel(ModelPart root) {
        super(root.getChild("root"));
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.wing_l = this.body.getChild("wing_l");
        this.wing_r = this.body.getChild("wing_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        PartDefinition root = part.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -4.0F, -3.5F, 5.0F, 5.0F, 7.0F),
                PartPose.offset(0.0F, -5.0F, 0.0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 12).addBox(-2.0F, -4.0F, -3.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -3.5F, -2.5F));
        body.addOrReplaceChild("wing_l",
                CubeListBuilder.create().texOffs(24, 0).addBox(0.0F, -2.0F, -2.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(2.5F, -2.0F, 0.0F));
        body.addOrReplaceChild("wing_r",
                CubeListBuilder.create().texOffs(24, 10).addBox(-1.0F, -2.0F, -2.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(-2.5F, -2.0F, 0.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    //@Override
    //public void setupAnim(LivingEntityRenderState state) {
    //    this.root().getAllParts().forEach(ModelPart::resetPose);
    //    float flapSpeed = (float) Math.sin(state.ageInTicks * 0.3F) * 0.4F;
    //    this.wing_l.zRot = -flapSpeed;
    //    this.wing_r.zRot = flapSpeed;
    //    this.head.xRot = state.xRot * (float) Math.PI / 180.0F;
    //    float netHeadYaw = state.yHeadRot - state.yBodyRot;
    //    this.head.yRot = netHeadYaw * (float) Math.PI / 180.0F;
    //}

}
