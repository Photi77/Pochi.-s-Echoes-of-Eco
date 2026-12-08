package net.pochi.pochimod.event;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.advancement.Milestones;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.nutrition.NutritionType;
import net.pochi.pochimod.nutrition.PlayerVitalData;
import net.pochi.pochimod.vital.VitalDeficiencyEffects;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * バイタル不足時のデバフ効果を適用
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class VitalDebuffHandler {

    private static final Map<UUID, Integer> EFFECT_CHECK_COUNTERS = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        if (player.level().isClientSide()) {
            return;
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        UUID playerId = player.getUUID();
        int counter = EFFECT_CHECK_COUNTERS.getOrDefault(playerId, 0);
        counter++;

        if (counter >= VitalConfig.EFFECT_CHECK_INTERVAL.get()) {
            counter = 0;
            applyDeficiencyEffects(player);
        }

        EFFECT_CHECK_COUNTERS.put(playerId, counter);
    }

    private static void applyDeficiencyEffects(Player player) {
        if (!VitalConfig.ENABLE_DEFICIENCY_EFFECTS.get()) {
            return;
        }

        PlayerVitalData vitalData = player.getData(ModAttachments.PLAYER_VITAL);

        if (VitalConfig.ENABLE_HYDRATION_DEBUFFS.get()) {
            VitalDeficiencyEffects.Level level = VitalDeficiencyEffects.Level.deficiency(vitalData.getHydration());
            addEffects(player, VitalDeficiencyEffects.DEHYDRATION.at(level));
        }
        for (NutritionType type : NutritionType.getAllTypes()) {
            if (VitalConfig.ENABLE_NUTRITION_DEBUFFS.get())
                addEffects(player, VitalDeficiencyEffects.deficiency(type, vitalData.getNutrition(type)));
        }
        for (NutritionType type : NutritionType.getAllTypes()) {
            if (VitalConfig.ENABLE_EXCESS_EFFECTS.get())
                addEffects(player, VitalDeficiencyEffects.excess(type, vitalData.getNutrition(type)));
        }

        awardGuideMilestones(player, vitalData);
    }

    /** ガイドの実績：不足や過剰で不調が出た */
    private static void awardGuideMilestones(Player player, PlayerVitalData vitalData) {
        boolean deficient = VitalConfig.ENABLE_HYDRATION_DEBUFFS.get()
                && VitalDeficiencyEffects.Level.deficiency(vitalData.getHydration()) != VitalDeficiencyEffects.Level.NONE;
        boolean excess = false;
        for (NutritionType type : NutritionType.getAllTypes()) {
            int value = vitalData.getNutrition(type);
            if (VitalConfig.ENABLE_NUTRITION_DEBUFFS.get()
                    && VitalDeficiencyEffects.Level.deficiency(value) != VitalDeficiencyEffects.Level.NONE) {
                deficient = true;
            }
            if (VitalConfig.ENABLE_EXCESS_EFFECTS.get()
                    && VitalDeficiencyEffects.Level.excess(value) != VitalDeficiencyEffects.Level.NONE) {
                excess = true;
            }
        }
        if (deficient) Milestones.award(player, Milestones.DEFICIENCY);
        if (excess) Milestones.award(player, Milestones.EXCESS);
    }

    private static void addEffects(Player player, List<VitalDeficiencyEffects.EffectEntry> effects) {
        for (VitalDeficiencyEffects.EffectEntry entry : effects) {
            MobEffectInstance existing = player.getEffect(entry.effect());
            // 同じ強さなら、切れる前に延ばす
            if (existing == null || existing.getAmplifier() < entry.amplifier()
                    || existing.getAmplifier() == entry.amplifier() && existing.endsWithin(VitalConfig.EFFECT_DURATION.get())) {
                player.addEffect(new MobEffectInstance(entry.effect(), VitalConfig.EFFECT_DURATION.get(),
                        entry.amplifier(), false, true, true));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        EFFECT_CHECK_COUNTERS.remove(event.getEntity().getUUID());
    }
}
