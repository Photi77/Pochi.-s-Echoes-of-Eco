package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * オオセのモデル（空実装）
 * Blockbenchでモデルが完成したら置き換え予定。
 * 現在はプレースホルダーとして最小限のボックスのみ。
 */
public class WobbegongModel extends EntityModel<CamouflageRenderState> {

    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart ear_l;
    private final ModelPart ear_r;
    private final ModelPart hand_r;
    private final ModelPart hand_l;
    private final ModelPart leg_r;
    private final ModelPart leg_l;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart tail3;

    public WobbegongModel(ModelPart root) {
        super(root.getChild("root"));
        this.body = this.root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.ear_l = this.neck.getChild("ear_l");
        this.ear_r = this.neck.getChild("ear_r");
        this.hand_r = this.body.getChild("hand_r");
        this.hand_l = this.body.getChild("hand_l");
        this.leg_r = this.body.getChild("leg_r");
        this.leg_l = this.body.getChild("leg_l");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 8).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 16).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(30, 4).addBox(4.0F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 32).addBox(-5.0F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 32).addBox(1.0F, -1.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(18, 45).addBox(3.0F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(48, 0).addBox(2.0F, -2.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(26, 16).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(44, 7).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(22, 24).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(10, 45).addBox(-4.0F, -1.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(28, 38).addBox(-3.0F, -1.0F, -5.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(38, 48).addBox(-3.0F, -2.0F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -4.0F));

        PartDefinition ear_l = neck.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(40, 22).addBox(5.0F, -1.0F, -4.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(44, 15).addBox(7.0F, -1.0F, -3.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(10, 49).addBox(8.0F, -1.0F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 2.0F));

        PartDefinition ear_r = neck.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(42, 28).addBox(-7.0F, -1.0F, -4.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(28, 44).addBox(-8.0F, -1.0F, -3.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 49).addBox(-9.0F, -1.0F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 2.0F));

        PartDefinition hand_r = body.addOrReplaceChild("hand_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition hand_l = body.addOrReplaceChild("hand_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition leg_r = body.addOrReplaceChild("leg_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition leg_l = body.addOrReplaceChild("leg_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 24).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(30, 0).addBox(-3.0F, -2.0F, 0.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(42, 34).addBox(-2.0F, -3.0F, 0.0F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 28).addBox(-3.0F, -1.0F, 3.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(30, 11).addBox(-2.0F, -2.0F, 3.0F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 1.0F));

        PartDefinition cube_r1 = tail.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(28, 49).addBox(-3.0F, -1.0F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.001F))
                .texOffs(42, 43).addBox(-2.0F, -1.0F, -2.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(-0.001F)), PartPose.offsetAndRotation(-2.5F, 0.0F, 4.0F, 0.0F, 0.2618F, 0.0F));

        PartDefinition cube_r2 = tail.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(22, 49).addBox(2.0F, -1.0F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.001F))
                .texOffs(42, 38).addBox(0.0F, -1.0F, -2.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(-0.001F)), PartPose.offsetAndRotation(2.5F, 0.0F, 4.0F, 0.0F, -0.2618F, 0.0F));

        PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 39).addBox(-1.0F, -1.0F, 2.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(44, 4).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(14, 39).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 45).addBox(-0.5F, -3.0F, 2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 50).addBox(-0.5F, -4.0F, 3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(46, 48).addBox(-0.5F, -2.0F, 5.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(14, 32).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(44, 10).addBox(-0.5F, -2.0F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 7.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }


    //@Override
    //public void setupAnim(CamouflageRenderState state) {
    //    this.root().getAllParts().forEach(ModelPart::resetPose);
    //    if (state.walkAnimationSpeed > 0.01F) {
    //        ModAnimationDefinitions.WOBBEGONG_SWIM.bake(this.root()).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2f, 2.5f);
    //    }
    //}

}
