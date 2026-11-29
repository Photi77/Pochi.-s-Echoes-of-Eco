package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * タコのモデル（空実装）
 * Blockbenchでモデルが完成したら置き換え予定。
 * 現在はプレースホルダーとして最小限のボックスのみ。
 * 本実装では球体ボディ＋8本腕を予定。
 */
public class OctopusModel extends EntityModel<CamouflageRenderState> {

    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart ear_l;
    private final ModelPart ear_r;
    private final ModelPart hand_r1;
    private final ModelPart hand_l1;
    private final ModelPart hand_r2;
    private final ModelPart hand_l2;
    private final ModelPart hand_r3;
    private final ModelPart hand_l3;
    private final ModelPart hand_r4;
    private final ModelPart hand_l4;

    public OctopusModel(ModelPart root) {
        super(root.getChild("root"));
        this.body = this.root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.ear_l = this.head.getChild("ear_l");
        this.ear_r = this.head.getChild("ear_r");
        this.hand_r1 = this.body.getChild("hand_r1");
        this.hand_l1 = this.body.getChild("hand_l1");
        this.hand_r2 = this.body.getChild("hand_r2");
        this.hand_l2 = this.body.getChild("hand_l2");
        this.hand_r3 = this.body.getChild("hand_r3");
        this.hand_l3 = this.body.getChild("hand_l3");
        this.hand_r4 = this.body.getChild("hand_r4");
        this.hand_l4 = this.body.getChild("hand_l4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(20, 34).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(30, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r1 = head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -6.0F, 3.0F, 8.0F, 7.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 22).addBox(-3.0F, -5.0F, 10.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 32).addBox(-3.0F, -5.0F, -1.0F, 6.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 1.0F, -0.4363F, 0.0F, 0.0F));

        PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 49).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.75F, -7.5F, 1.0F, 0.0F, 0.0F, 0.7418F));

        PartDefinition cube_r3 = head.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(48, 30).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.75F, -7.5F, 1.0F, 0.0F, 0.0F, -0.7418F));

        PartDefinition ear_l = head.addOrReplaceChild("ear_l", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition ear_r = head.addOrReplaceChild("ear_r", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition hand_r1 = body.addOrReplaceChild("hand_r1", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r4 = hand_r1.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(36, 46).addBox(-7.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -2.0F, 1.0F, -0.129F, 0.4265F, -0.4886F));

        PartDefinition cube_r5 = hand_r1.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 14).addBox(-11.6672F, -0.822F, -0.9177F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 5.0F, 0.076F, 0.4383F, -0.0073F));

        PartDefinition hand_l1 = body.addOrReplaceChild("hand_l1", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r6 = hand_l1.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 18).addBox(-0.3328F, -0.822F, -0.9177F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, 0.0F, 5.0F, 0.076F, -0.4383F, 0.0073F));

        PartDefinition cube_r7 = hand_l1.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(18, 41).addBox(0.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -2.0F, 1.0F, -0.129F, -0.4265F, 0.4886F));

        PartDefinition hand_r2 = body.addOrReplaceChild("hand_r2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r8 = hand_r2.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(18, 45).addBox(-7.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -2.0F, -1.0F, -0.0674F, 0.1611F, -0.3981F));

        PartDefinition cube_r9 = hand_r2.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(22, 22).addBox(-12.088F, -0.2193F, 0.2307F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, -1.0F, 0.0F, 0.0077F, 0.1744F, 0.0443F));

        PartDefinition hand_l2 = body.addOrReplaceChild("hand_l2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r10 = hand_l2.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(28, 18).addBox(0.088F, -0.2193F, 0.2307F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.0F, -1.0F, 0.0F, 0.0077F, -0.1744F, -0.0443F));

        PartDefinition cube_r11 = hand_l2.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(0, 41).addBox(0.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -2.0F, -1.0F, -0.0674F, -0.1611F, 0.3981F));

        PartDefinition hand_r3 = body.addOrReplaceChild("hand_r3", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r12 = hand_r3.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 45).addBox(-7.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -2.0F, -3.0F, 0.0341F, -0.1264F, -0.264F));

        PartDefinition cube_r13 = hand_r3.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(22, 26).addBox(-12.0375F, -1.1697F, -0.9137F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, -1.0F, -3.0F, 0.0F, -0.1309F, 0.0F));

        PartDefinition hand_l3 = body.addOrReplaceChild("hand_l3", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r14 = hand_l3.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(28, 14).addBox(0.0375F, -1.1697F, -0.9137F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, -1.0F, -3.0F, 0.0F, 0.1309F, 0.0F));

        PartDefinition cube_r15 = hand_l3.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(36, 38).addBox(0.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -2.0F, -3.0F, 0.0341F, 0.1264F, 0.264F));

        PartDefinition hand_r4 = body.addOrReplaceChild("hand_r4", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r16 = hand_r4.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(36, 42).addBox(-7.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.2631F, -0.9181F, -0.5231F));

        PartDefinition cube_r17 = hand_r4.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(30, 8).addBox(-10.522F, -1.7183F, 0.025F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 0.0F, -9.0F, -0.0903F, -0.9412F, -0.0847F));

        PartDefinition hand_l4 = body.addOrReplaceChild("hand_l4", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r18 = hand_l4.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(22, 30).addBox(-0.478F, -1.7183F, 0.025F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, 0.0F, -9.0F, -0.0903F, 0.9412F, 0.0847F));

        PartDefinition cube_r19 = hand_l4.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(36, 34).addBox(0.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -3.0F, 0.2631F, 0.9181F, 0.5231F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }


    //@Override
    //public void setupAnim(CamouflageRenderState state) {
    //    this.root().getAllParts().forEach(ModelPart::resetPose);
    //    if (state.walkAnimationSpeed > 0.01F) {
    //        ModAnimationDefinitions.OCTOPUS_SWIM.bake(this.root()).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2f, 2.5f);
    //    }
    //}

}
