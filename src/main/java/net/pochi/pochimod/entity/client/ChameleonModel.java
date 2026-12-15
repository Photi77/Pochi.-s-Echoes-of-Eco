package net.pochi.pochimod.entity.client;// Made with Blockbench 5.0.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.pochi.pochimod.entity.animations.ModAnimationDefinitions;
import net.pochi.pochimod.entity.custom.Chameleon;

public class ChameleonModel extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	//public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("modid", "ChameleonModel"), "main");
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

	public ChameleonModel(ModelPart root) {
		super(root.getChild("root"));
		this.body = this.root.getChild("body");
		this.neck = this.root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.ear_l = this.head.getChild("ear_l");
		this.ear_r = this.head.getChild("ear_r");
		this.hand_r = this.root.getChild("hand_r");
		this.hand_l = this.root.getChild("hand_l");
		this.leg_r = this.root.getChild("leg_r");
		this.leg_l = this.root.getChild("leg_l");
		this.tail = this.root.getChild("tail");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 12).addBox(-2.0F, -6.0F, 0.0F, 4.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(26, 0).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-3.0F, -7.0F, -7.0F, 6.0F, 5.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(22, 12).addBox(-2.0F, -8.0F, -7.0F, 4.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(30, 32).addBox(-2.0F, -6.0F, -8.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 7.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(30, 37).addBox(-1.0F, -9.0F, -3.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(38, 20).addBox(-1.0F, -8.0F, -5.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(24, 40).addBox(-1.0F, -6.0F, -6.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(16, 32).addBox(-2.0F, -4.0F, -6.0F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(26, 8).addBox(-2.0F, 1.0F, -4.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(38, 26).addBox(-1.0F, -3.0F, -8.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(36, 8).addBox(-1.0F, -2.0F, -9.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, -7.0F));

		// 舌（口の先から前へ伸びる。長さは setupAnim で zScale を変える）
		head.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(56, 56).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.5F, -9.0F));
		// 舌の先の玉（獲物にくっつく所）
		head.addOrReplaceChild("tongue_tip", CubeListBuilder.create().texOffs(56, 56).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.5F, -9.0F));

		PartDefinition ear_l = head.addOrReplaceChild("ear_l", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 7.0F));

		PartDefinition ear_r = head.addOrReplaceChild("ear_r", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 7.0F));

		PartDefinition hand_r = root.addOrReplaceChild("hand_r", CubeListBuilder.create().texOffs(42, 10).addBox(-5.0F, 3.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(16, 42).addBox(-8.0F, 3.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 43).addBox(-6.0F, 1.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(16, 40).addBox(-6.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, -6.0F));

		PartDefinition hand_l = root.addOrReplaceChild("hand_l", CubeListBuilder.create().texOffs(26, 10).addBox(3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(18, 23).addBox(5.0F, 1.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 34).addBox(3.0F, 3.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(0, 41).addBox(6.0F, 3.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, -6.0F));

		PartDefinition leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(40, 32).addBox(-7.0F, 2.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(38, 37).addBox(-5.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(18, 27).addBox(-5.0F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(6, 41).addBox(-4.0F, 2.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, 3.0F));

		PartDefinition leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(38, 39).addBox(2.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(12, 41).addBox(4.0F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(42, 8).addBox(5.0F, 2.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(38, 41).addBox(2.0F, 2.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, 3.0F));

		PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 23).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 7.0F));

		PartDefinition cube_r1 = tail.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(22, 20).addBox(-1.0F, -7.0F, 4.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		// 舌：模型は 0.4 倍で描くので、1 ブロックは 16 / 0.4 = 40 ピクセル
		ModelPart tongue = this.root().getChild("neck").getChild("head").getChild("tongue");
		float length = state instanceof ChameleonRenderer.State s ? s.tongue : 0;
		tongue.visible = length > 0.02F;
		tongue.zScale = Math.max(1.0F, length * 40.0F);
		tongue.yRot = state.yRot * Mth.DEG_TO_RAD; // 獲物の方へ（頭は動かないので、舌だけ向ける）
		tongue.xRot = -state.xRot * Mth.DEG_TO_RAD;
		// 先の玉は、舌の先（向きに沿って length 先）に置く
		ModelPart tip = this.root().getChild("neck").getChild("head").getChild("tongue_tip");
		tip.visible = tongue.visible;
		float reach = length * 40.0F;
		tip.x = tongue.x - reach * Mth.cos(tongue.xRot) * Mth.sin(tongue.yRot);
		tip.y = tongue.y + reach * Mth.sin(tongue.xRot);
		tip.z = tongue.z - reach * Mth.cos(tongue.xRot) * Mth.cos(tongue.yRot);

		if((state.walkAnimationSpeed > 0.01F)) {
			ModAnimationDefinitions.CHAMELEON_WALK.bake(this.root()).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2f, 2.5f);
		} else {
			//// TODO: idle animation state not available in render state
		}
	}
}