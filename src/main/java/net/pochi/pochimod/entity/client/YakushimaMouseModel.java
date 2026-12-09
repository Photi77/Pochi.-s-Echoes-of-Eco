package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class YakushimaMouseModel extends EntityModel<LivingEntityRenderState> {

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leg_fl;
    private final ModelPart leg_fr;
    private final ModelPart leg_bl;
    private final ModelPart leg_br;

    public YakushimaMouseModel(ModelPart root) {
        super(root.getChild("root"));
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.leg_fl = this.body.getChild("leg_fl");
        this.leg_fr = this.body.getChild("leg_fr");
        this.leg_bl = this.body.getChild("leg_bl");
        this.leg_br = this.body.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        PartDefinition root = part.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 3.0F, 10.0F),
                PartPose.offset(0.0F, -3.0F, 0.0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 13).addBox(-2.5F, -4.0F, -4.0F, 5.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, -2.5F, -4.0F));
        body.addOrReplaceChild("leg_fl",
                CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(-2.0F, -1.0F, -3.0F));
        body.addOrReplaceChild("leg_fr",
                CubeListBuilder.create().texOffs(4, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(2.0F, -1.0F, -3.0F));
        body.addOrReplaceChild("leg_bl",
                CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(-2.0F, -1.0F, 3.0F));
        body.addOrReplaceChild("leg_br",
                CubeListBuilder.create().texOffs(4, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(2.0F, -1.0F, 3.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    //@Override
    //public void setupAnim(LivingEntityRenderState state) {
    //    this.root().getAllParts().forEach(ModelPart::resetPose);
    //    float swing = (float) Math.sin(state.walkAnimationPos * 0.6662F) * state.walkAnimationSpeed;
    //    this.leg_fl.xRot = swing;
    //    this.leg_br.xRot = swing;
    //    this.leg_fr.xRot = -swing;
    //    this.leg_bl.xRot = -swing;
    //    this.head.xRot = state.xRot * (float) Math.PI / 180.0F;
    //    float netHeadYaw = state.yHeadRot - state.yBodyRot;
    //    this.head.yRot = netHeadYaw * (float) Math.PI / 180.0F;
    //}

}
