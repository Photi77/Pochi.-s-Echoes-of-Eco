package net.pochi.pochimod.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.pochi.pochimod.PochiMod;

/**
 * 動物の個体差。種の基準（{@link ModEntityAttributes} の値）を真ん中にして、個体ごとに少しずらす。
 *
 * <p>初めて世界に出たとき（生まれたとき・湧いたとき・コマンドで出したとき）に 1 回だけ決め、
 * 属性の補正（AttributeModifier）として個体に保存する。読み込み直しても変わらない。
 * どの AI で動いていても効く。ずらす幅は {@link ModEntityAttributes#speedSpread}。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class Individuality {
    /** 足の速さの補正の名前。陸・水の速さ（MOVEMENT_SPEED）と飛ぶ速さ（FLYING_SPEED）に同じ割合で付く */
    public static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "individual_speed");

    private Individuality() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
                || !BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals(PochiMod.MOD_ID)) {
            return;
        }
        AttributeInstance walk = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (walk == null || walk.getModifier(SPEED_ID) != null) {
            return; // もう決まっている
        }
        double spread = ModEntityAttributes.speedSpread(mob.getType());
        double amount = spread <= 0 ? 0 : spread * sample(mob.getRandom());
        AttributeModifier mod = new AttributeModifier(SPEED_ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        walk.addPermanentModifier(mod);
        AttributeInstance fly = mob.getAttribute(Attributes.FLYING_SPEED);
        if (fly != null && fly.getModifier(SPEED_ID) == null) {
            fly.addPermanentModifier(mod);
        }
    }

    /** -1〜1。真ん中ほど出やすい（山形）。幅いっぱいの個体はまれ */
    private static double sample(RandomSource random) {
        return random.nextDouble() + random.nextDouble() - 1.0;
    }

    /** この個体の速さが、種の基準の何倍か（新しい AI の飛ぶ・泳ぐ速さに掛ける） */
    public static double speedFactor(Mob mob) {
        AttributeInstance walk = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier mod = walk == null ? null : walk.getModifier(SPEED_ID);
        return mod == null ? 1.0 : 1.0 + mod.amount();
    }
}
