package net.pochi.pochimod.item.custom.armor;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.pochi.pochimod.item.client.GeoArmorProvider;
import net.pochi.pochimod.item.client.PerissoArmorRenderer;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.object.PlayState;
import java.util.function.Consumer;

public class PerissoArmor extends Item implements GeoItem, ArmorEffect {

    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    public PerissoArmor(Properties p_40388_) {
        super(p_40388_);
    }
    private PlayState predicate(AnimationTest animationState) {
        return PlayState.STOP;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController("controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** 悪い効果をすべて取り除く */
    @Override
    public void tick(ServerPlayer player, State state) {
        for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
            if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                player.removeEffect(effect.getEffect());
            }
        }
    }

    /** クライアントでだけ呼ばれる */
    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoArmorProvider(PerissoArmorRenderer::new));
    }
}
