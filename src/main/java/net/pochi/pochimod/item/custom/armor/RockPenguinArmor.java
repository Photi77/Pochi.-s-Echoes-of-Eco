package net.pochi.pochimod.item.custom.armor;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerPlayer;
import net.pochi.pochimod.item.client.GeoArmorProvider;
import net.pochi.pochimod.item.client.RockPenguinArmorRenderer;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.state.AnimationTest;
import software.bernie.geckolib.animation.object.PlayState;

import java.util.function.Consumer;

public class RockPenguinArmor extends Item implements GeoItem, ArmorEffect {

    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    public RockPenguinArmor(Properties p_40388_) {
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

    /** 高く跳び、速く泳げる */
    @Override
    public void tick(ServerPlayer player, State state) {
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 40, 4));
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 4));
        }
    }

    /** クライアントでだけ呼ばれる */
    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoArmorProvider(RockPenguinArmorRenderer::new));
    }
}
