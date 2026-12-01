package net.pochi.pochimod.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.entity.projectile.DecoyTailEntity;
import net.pochi.pochimod.item.custom.armor.LeopardGeckoArmor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class LeopardGeckoArmorEventHandler {

    private static final net.minecraft.resources.Identifier SPEED_MODIFIER_ID = net.minecraft.resources.Identifier.fromNamespaceAndPath("pochimod", "leopard_gecko_speed");

    // 手動の自切：スニークを押している tick 数
    private static final Map<UUID, Integer> SHIFT_HOLD_TICKS = new HashMap<>();

    /**
     * 満腹のときに食べると、尻尾に栄養を蓄える
     */
    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (player.level().isClientSide()) {
            return;
        }

        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        if (!(leggings.getItem() instanceof LeopardGeckoArmor)) {
            return;
        }

        if (LeopardGeckoArmor.isRegenerating(leggings)) {
            return;
        }

        ItemStack foodItem = event.getItem();
        if (!foodItem.has(net.minecraft.core.component.DataComponents.FOOD)) {
            return;
        }

        FoodData foodData = player.getFoodData();
        if (foodData.getFoodLevel() >= 20) {
            net.minecraft.world.food.FoodProperties foodProps = foodItem.get(net.minecraft.core.component.DataComponents.FOOD);
            float foodValue = foodProps != null ? (float) foodProps.nutrition() : 0;
            LeopardGeckoArmor.addNutrition(leggings, foodValue);

            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            String.format("尻尾に栄養蓄積: +%.1f (合計: %.1f/%.1f)",
                                    foodValue,
                                    LeopardGeckoArmor.getNutrition(leggings),
                                    LeopardGeckoArmor.maxNutrition())
                    ).withStyle(net.minecraft.ChatFormatting.YELLOW),
                    true
            );
        }
    }

    /**
     * 体力が少ないときにダメージを受けると、自動で自切する
     */
    @SubscribeEvent
    public static void onPlayerAttacked(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (player.level().isClientSide()) {
            return;
        }

        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        if (!(leggings.getItem() instanceof LeopardGeckoArmor)) {
            return;
        }

        // 体力の割合を調べる
        float healthPercentage = player.getHealth() / player.getMaxHealth();
        if (healthPercentage > VitalConfig.TAIL_AUTOTOMY_HEALTH.get().floatValue()) {
            return;
        }

        // 自切する
        if (performAutotomy(player, leggings, false)) {
            // ダメージを打ち消す（無敵の代わり）
            event.setCanceled(true);
        }
    }

    /**
     * 再生、空腹の補い、速度、手動の自切
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        if (player.level().isClientSide()) {
            return;
        }

        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        if (!(leggings.getItem() instanceof LeopardGeckoArmor)) {
            removeSpeedModifier(player);
            SHIFT_HOLD_TICKS.remove(player.getUUID());
            return;
        }

        // 再生（自切のあと）の残り時間を進める。
        // onArmorTick は 1.21.1 でもどこからも呼ばれておらず、再生が終わらなかった（N-17）。
        // 装備している間だけ進める。
        ((LeopardGeckoArmor) leggings.getItem()).onArmorTick(leggings, player.level(), player);

        // 空腹を、蓄えた栄養で補う
        FoodData foodData = player.getFoodData();
        if (foodData.getFoodLevel() < 20) {
            float nutrition = LeopardGeckoArmor.getNutrition(leggings);
            if (nutrition > 0) {
                float toRestore = Math.min(VitalConfig.TAIL_RESTORE_PER_TICK.get().floatValue(), nutrition);
                float consumed = LeopardGeckoArmor.consumeNutrition(leggings, toRestore);

                if (consumed > 0) {
                    foodData.setFoodLevel(Math.min(20, foodData.getFoodLevel() + 1));
                }
            }
        }

        // 移動速度の補正
        updateSpeedModifier(player, leggings);

        // 手動の自切
        if (!LeopardGeckoArmor.isRegenerating(leggings)) {
            checkManualActivation(player, leggings);
        }
    }

    /**
     * 手動の自切（スニークの長押し）
     */
    private static void checkManualActivation(Player player, ItemStack belt) {
        UUID playerUUID = player.getUUID();

        if (player.isShiftKeyDown()) {
            // 押している時間を数える
            int ticks = SHIFT_HOLD_TICKS.getOrDefault(playerUUID, 0);
            ticks++;
            SHIFT_HOLD_TICKS.put(playerUUID, ticks);

            // 0.5秒ごとに残り時間を出す
            if (ticks % 10 == 0 && ticks < VitalConfig.TAIL_MANUAL_TICKS.get()) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                String.format("自切準備中... %.1f秒", (VitalConfig.TAIL_MANUAL_TICKS.get() - ticks) / 20.0)
                        ).withStyle(net.minecraft.ChatFormatting.GOLD),
                        true
                );
            }

            // 長押しが終わったら自切する
            if (ticks >= VitalConfig.TAIL_MANUAL_TICKS.get()) {
                performAutotomy(player, belt, true);
                SHIFT_HOLD_TICKS.remove(playerUUID);
            }
        } else {
            // 離したら数え直す
            SHIFT_HOLD_TICKS.remove(playerUUID);
        }
    }

    /**
     * 尻尾を自切する
     */
    private static boolean performAutotomy(Player player, ItemStack belt, boolean isManual) {
        // 再生中は使えない
        if (LeopardGeckoArmor.isRegenerating(belt)) {
            if (isManual) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("尻尾の再生中は使用できません")
                                .withStyle(net.minecraft.ChatFormatting.RED),
                        true
                );
            }
            return false;
        }

        // 耐久値が足りるか
        if (belt.getDamageValue() + VitalConfig.TAIL_AUTOTOMY_DURABILITY.get() > belt.getMaxDamage()) {
            if (isManual) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("耐久値が不足しています")
                                .withStyle(net.minecraft.ChatFormatting.RED),
                        true
                );
            }
            return false;
        }

        ServerLevel level = (ServerLevel) player.level();

        // おとりの尻尾を出す
        Vec3 tailPos = player.position();
        DecoyTailEntity decoyTail = new DecoyTailEntity(level, player, tailPos);
        level.addFreshEntity(decoyTail);

        // 蓄えた栄養（メッセージ用）
        float nutrition = LeopardGeckoArmor.getNutrition(belt);

        // 効果を付ける
        // 1. 体力を全回復
        player.setHealth(player.getMaxHealth());

        // 2. 短い間だけ無敵
        player.addEffect(new MobEffectInstance(
                MobEffects.RESISTANCE,
                VitalConfig.TAIL_INVULNERABLE_TICKS.get(),
                255, // 実質的に無敵
                false,
                false,
                true
        ));

        // 3. 短い間だけ速くなる
        player.addEffect(new MobEffectInstance(
                MobEffects.SPEED,
                VitalConfig.TAIL_SPEED_TICKS.get(),
                VitalConfig.TAIL_SPEED_AMPLIFIER.get(),
                false,
                true,
                true
        ));

        // 4. 再生を始める
        LeopardGeckoArmor.startRegeneration(belt);

        // 5. 耐久値を使う
        belt.hurtAndBreak(
                VitalConfig.TAIL_AUTOTOMY_DURABILITY.get(),
                player,
                EquipmentSlot.LEGS
        );

        // 演出
        spawnAutotomyEffects(level, player);

        // メッセージ
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        String.format("尻尾自切発動！ 栄養%.1fを消費して体力全回復", nutrition)
                ).withStyle(net.minecraft.ChatFormatting.GREEN),
                true
        );

        return true;
    }

    /**
     * 自切したときの演出
     */
    private static void spawnAutotomyEffects(ServerLevel level, Player player) {
        // 尻尾が切れる煙
        level.sendParticles(
                ParticleTypes.CLOUD,
                player.getX(), player.getY() + 0.5, player.getZ(),
                20,
                0.3, 0.3, 0.3,
                0.1
        );

        // 回復
        level.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 1.0, player.getZ(),
                30,
                0.5, 1.0, 0.5,
                0.1
        );

        // 無敵
        level.sendParticles(
                ParticleTypes.TOTEM_OF_UNDYING,
                player.getX(), player.getY() + 1.0, player.getZ(),
                50,
                0.5, 1.0, 0.5,
                0.2
        );

        // 音
        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP,
                SoundSource.PLAYERS,
                0.5F,
                2.0F
        );
    }

    /**
     * 移動速度の補正を付け直す
     */
    private static void updateSpeedModifier(Player player, ItemStack belt) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return;
        }

        AttributeModifier existing = movementSpeed.getModifier(SPEED_MODIFIER_ID);
        if (existing != null) {
            movementSpeed.removeModifier(SPEED_MODIFIER_ID);
        }

        float speedBonus = LeopardGeckoArmor.getSpeedBonus(belt);
        if (speedBonus != 0) {
            AttributeModifier modifier = new AttributeModifier(
                    SPEED_MODIFIER_ID,
                    speedBonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            );
            movementSpeed.addTransientModifier(modifier);
        }
    }

    /**
     * 移動速度の補正を外す
     */
    private static void removeSpeedModifier(Player player) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed != null) {
            AttributeModifier existing = movementSpeed.getModifier(SPEED_MODIFIER_ID);
            if (existing != null) {
                movementSpeed.removeModifier(SPEED_MODIFIER_ID);
            }
        }
    }
}

