package net.pochi.pochimod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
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
 *
 * <p>モデルは作りやすい大きさで作ってあるので、描画のときに {@code scale} 倍してバニラの動物の大きさに合わせる。
 * 子供はさらに {@link LivingEntityRenderState#ageScale}（バニラの子供は 0.5、当たり判定と同じ）倍する。
 * 影の半径は大人の値を渡す。子供の影は MobRenderer が ageScale 倍する。
 */
public class SimpleMobRenderer<T extends Mob, M extends EntityModel<? super LivingEntityRenderState>> extends MobRenderer<T, LivingEntityRenderState, M> {
    private final Identifier texture;
    private final float scale;

    public SimpleMobRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Function<ModelPart, M> model, Identifier texture,
                             float scale, float shadowRadius) {
        super(context, model.apply(context.bakeLayer(layer)), shadowRadius);
        this.texture = texture;
        this.scale = scale;
    }

    /**
     * @param texture      {@code textures/entity/} の下のファイル名（拡張子なし）
     * @param scale        大人のモデルの倍率
     * @param shadowRadius 大人の影の半径
     */
    public static <T extends Mob, M extends EntityModel<? super LivingEntityRenderState>> EntityRendererProvider<T> provider(
            ModelLayerLocation layer, Function<ModelPart, M> model, String texture, float scale, float shadowRadius) {
        Identifier location = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/" + texture + ".png");
        return context -> new SimpleMobRenderer<>(context, layer, model, location, scale, shadowRadius);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new FlyPose.State();
    }

    @Override
    public void extractRenderState(T entity, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (state instanceof FlyPose.State fly) {
            fly.extract(entity);
        }
    }

    @Override
    protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
        float s = this.scale * state.ageScale;
        poseStack.scale(s, s, s);
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return this.texture;
    }
}
