package net.pochi.pochimod.event;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.config.ActionCost;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.nutrition.NutritionDebug;
import net.pochi.pochimod.nutrition.NutritionType;
import net.pochi.pochimod.nutrition.PlayerVitalData;
import net.pochi.pochimod.nutrition.SyncVitalDataPacket;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * プレイヤーの行動に応じた栄養と水分の消費。量と間隔は VitalConfig（{@link ActionCost}）で決める
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class ActionBasedConsumptionHandler {

    /** プレイヤーごとの、設定の項目ごとの回数（または tick 数） */
    private static final Map<UUID, Map<Object, Integer>> COUNTERS = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!consumes(player)) return;

        boolean changed = false;
        if (player.isSprinting()) {
            changed |= act(player, VitalConfig.SPRINT);
            changed |= sweat(player, VitalConfig.SPRINT_HYDRATION_INTERVAL.get(), VitalConfig.SPRINT_HYDRATION_COST);
        }
        if (player.isSwimming()) {
            changed |= act(player, VitalConfig.SWIM);
            changed |= sweat(player, VitalConfig.SWIM_HYDRATION_INTERVAL.get(), VitalConfig.SWIM_HYDRATION_COST);
        }
        if (player.onClimbable()) {
            changed |= act(player, VitalConfig.CLIMB);
        } else {
            counters(player).remove(VitalConfig.CLIMB);     // 登っている間だけ数える
        }
        if (changed) sync(player);
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player) actAndSync(player, VitalConfig.JUMP);
    }

    @SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        actAndSync(event.getPlayer(), VitalConfig.BLOCK_BREAK);
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Post event) {     // 無敵時間で防いだものは数えない
        if (event.getSource().getEntity() instanceof Player attacker) actAndSync(attacker, VitalConfig.ATTACK);
        if (event.getEntity() instanceof Player victim && !fromEffect(event.getSource())) actAndSync(victim, VitalConfig.DAMAGE);
    }

    /** 毒とウィザーのダメージ。栄養の不足で付くことがあるので、これで栄養を減らすと止まらなくなる */
    private static boolean fromEffect(DamageSource source) {
        return source.is(NeoForgeMod.POISON_DAMAGE) || source.is(DamageTypes.WITHER);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        COUNTERS.remove(event.getEntity().getUUID());
    }

    private static boolean consumes(Player player) {
        return !player.level().isClientSide() && !player.isCreative() && !player.isSpectator()
                && VitalConfig.ENABLE_ACTION_CONSUMPTION.get();
    }

    private static void actAndSync(Player player, ActionCost action) {
        if (consumes(player) && act(player, action)) sync(player);
    }

    /** 行動を1回数え、決まった回数に達したら栄養を減らす */
    private static boolean act(Player player, ActionCost action) {
        if (!count(player, action, action.every())) return false;
        Map<NutritionType, Integer> costs = action.costs();
        if (costs.isEmpty()) return false;
        PlayerVitalData data = player.getData(ModAttachments.PLAYER_VITAL);
        costs.forEach(data::consumeNutrition);
        NutritionDebug.log("[ACTION] -{} → {}", costs, data);
        return true;
    }

    /** 1 tick 数え、interval に達したら水分を減らす。数はコストの設定項目ごとに持つ */
    private static boolean sweat(Player player, int interval, ModConfigSpec.IntValue cost) {
        if (!count(player, cost, interval) || cost.get() <= 0) return false;
        PlayerVitalData data = player.getData(ModAttachments.PLAYER_VITAL);
        data.consumeHydration(cost.get());
        NutritionDebug.log("[ACTION] 水分 -{} → {}", cost.get(), data);
        return true;
    }

    private static boolean count(Player player, Object key, int threshold) {
        Map<Object, Integer> counters = counters(player);
        int n = counters.getOrDefault(key, 0) + 1;
        counters.put(key, n >= threshold ? 0 : n);
        return n >= threshold;
    }

    private static Map<Object, Integer> counters(Player player) {
        return COUNTERS.computeIfAbsent(player.getUUID(), id -> new IdentityHashMap<>());
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) SyncVitalDataPacket.send(serverPlayer);
    }
}
