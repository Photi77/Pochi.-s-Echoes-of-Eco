package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.pochi.pochimod.PochiMod;

import java.util.function.Function;

/**
 * モデルとテクスチャを1つずつ持つだけの、単純な Mob の描画。
 * 状態で見た目が変わるものやレイヤーを持つものは、専用の Renderer を作る。
 */
public class SimpleMobRenderer<T extends Mob, M extends EntityModel<? super LivingEntityRenderState>> extends MobRenderer<T, LivingEntityRenderState, M> {
    private static final float SHADOW_RADIUS = 0.5F;

    private final Identifier texture;

    public SimpleMobRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Function<ModelPart, M> model, Identifier texture) {
        super(context, model.apply(context.bakeLayer(layer)), SHADOW_RADIUS);
        this.texture = texture;
    }

    /** @param texture {@code textures/entity/} の下のファイル名（拡張子なし） */
    public static <T extends Mob, M extends EntityModel<? super LivingEntityRenderState>> EntityRendererProvider<T> provider(
            ModelLayerLocation layer, Function<ModelPart, M> model, String texture) {
        Identifier location = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/" + texture + ".png");
        return context -> new SimpleMobRenderer<>(context, layer, model, location);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return this.texture;
    }
}
