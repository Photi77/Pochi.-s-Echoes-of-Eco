package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

/**
 * GeckoLib で描く動物。SimpleMobRenderer と同じく、大人のモデルを scale 倍し、子供はさらに ageScale（0.5）倍する。
 * GeckoLib は子供を小さくしないので、ここで縮める。
 *
 * <p>描画状態の型 R はここでは総称型のままにする。GeckolibEntityRenderState と書いて上書きすると、
 * コンパイラが作る中継メソッドにそのクラスへのキャストが入る。実行時に GeckoLib が渡すのは
 * LivingEntityRenderState なので、ClassCastException になる。
 */
public class AnimalGeoRenderer<T extends Entity & GeoAnimatable, R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<T, R> {

    /**
     * @param scale        大人のモデルの倍率
     * @param shadowRadius 大人の影の半径
     */
    public AnimalGeoRenderer(EntityRendererProvider.Context context, GeoModel<T> model, float scale, float shadowRadius) {
        super(context, model);
        this.withScale(scale);
        this.shadowRadius = shadowRadius;
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
        float age = ageScale(renderPassInfo.renderState());
        super.scaleModelForRender(renderPassInfo, widthScale * age, heightScale * age);
    }

    @Override
    protected float getShadowRadius(R state) {
        return super.getShadowRadius(state) * ageScale(state);
    }

    private static float ageScale(Object state) {
        return state instanceof LivingEntityRenderState living ? living.ageScale : 1.0F;
    }
}
