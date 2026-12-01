package net.pochi.pochimod.vital;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.nutrition.NutritionType;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 栄養と水分の不足・過剰で付く効果。境目の値は VitalConfig（既定は下のとおり、MAX=150）
 *   0   ~ 5   : SEVERE   deficiency (重篤な欠乏)
 *   6   ~ 15  : MODERATE deficiency
 *   16  ~ 30  : MILD     deficiency
 *   31  ~ 120 : HEALTHY  (健全ゾーン)
 *   121 ~ 135 : MILD     excess (軽度の過剰)
 *   136 ~ 145 : MODERATE excess
 *   146 ~ 150 : SEVERE   excess (重篤な過剰)
 */
public final class VitalDeficiencyEffects {

    private VitalDeficiencyEffects() {}

    /** 不足や過剰の重さ */
    public enum Level {
        NONE, MILD, MODERATE, SEVERE;

        /** 不足の重さ */
        public static Level deficiency(int value) {
            if (value <= VitalConfig.DEFICIENCY_SEVERE.get()) return SEVERE;
            if (value <= VitalConfig.DEFICIENCY_MODERATE.get()) return MODERATE;
            return value <= VitalConfig.DEFICIENCY_MILD.get() ? MILD : NONE;
        }

        /** 過剰の重さ */
        public static Level excess(int value) {
            if (value > VitalConfig.EXCESS_SEVERE.get()) return SEVERE;
            if (value > VitalConfig.EXCESS_MODERATE.get()) return MODERATE;
            return value > VitalConfig.EXCESS_MILD.get() ? MILD : NONE;
        }
    }

    /** 効果1つと、その強さ */
    public record EffectEntry(Holder<MobEffect> effect, int amplifier) {}

    /** 重さごとの効果 */
    public record Effects(List<EffectEntry> mild, List<EffectEntry> moderate, List<EffectEntry> severe) {
        private static final Effects NONE = new Effects(List.of(), List.of(), List.of());

        public List<EffectEntry> at(Level level) {
            return switch (level) {
                case NONE -> List.of();
                case MILD -> mild;
                case MODERATE -> moderate;
                case SEVERE -> severe;
            };
        }
    }

    /** 水分の不足。重くなるほど、軽い方の効果に重ねて付く */
    public static final Effects DEHYDRATION = new Effects(
            List.of(entry(MobEffects.MINING_FATIGUE, 0)),
            List.of(entry(MobEffects.MINING_FATIGUE, 0), entry(MobEffects.SLOWNESS, 0)),
            List.of(entry(MobEffects.MINING_FATIGUE, 0), entry(MobEffects.SLOWNESS, 0), entry(MobEffects.WEAKNESS, 1)));

    private static final Map<NutritionType, Effects> DEFICIENCY = new EnumMap<>(Map.of(
            NutritionType.CARBOHYDRATE, deficiency(MobEffects.MINING_FATIGUE, MobEffects.SLOWNESS, MobEffects.WEAKNESS),
            NutritionType.PROTEIN, new Effects(
                    List.of(entry(MobEffects.WEAKNESS, 0)),
                    List.of(entry(MobEffects.MINING_FATIGUE, 0)),
                    List.of(entry(MobEffects.WEAKNESS, 1), entry(MobEffects.MINING_FATIGUE, 1))),
            NutritionType.LIPID, deficiency(MobEffects.HUNGER, MobEffects.SLOWNESS, MobEffects.WEAKNESS),
            NutritionType.VITAMIN, new Effects(
                    List.of(entry(MobEffects.HUNGER, 0)),
                    List.of(entry(MobEffects.NAUSEA, 0)),
                    List.of(entry(MobEffects.POISON, 0))),
            NutritionType.MINERAL, deficiency(MobEffects.MINING_FATIGUE, MobEffects.WEAKNESS, MobEffects.SLOWNESS)));

    private static final Map<NutritionType, Effects> EXCESS = new EnumMap<>(Map.of(
            // 肥満：移動が遅くなり、重くなると採掘も遅くなる
            NutritionType.LIPID, new Effects(
                    List.of(entry(MobEffects.SLOWNESS, 0)),
                    List.of(entry(MobEffects.SLOWNESS, 1)),
                    List.of(entry(MobEffects.SLOWNESS, 2), entry(MobEffects.MINING_FATIGUE, 0))),
            // 血糖値の急な上昇：空腹感（インスリンの反応）
            NutritionType.CARBOHYDRATE, new Effects(
                    List.of(entry(MobEffects.HUNGER, 0)),
                    List.of(entry(MobEffects.HUNGER, 1)),
                    List.of(entry(MobEffects.HUNGER, 1), entry(MobEffects.NAUSEA, 0))),
            // 腎臓への負担：空腹感、重くなると吐き気
            NutritionType.PROTEIN, new Effects(
                    List.of(entry(MobEffects.HUNGER, 0)),
                    List.of(entry(MobEffects.NAUSEA, 0)),
                    List.of(entry(MobEffects.POISON, 0))),
            // 過剰症（ビタミンA・D中毒）
            NutritionType.VITAMIN, new Effects(
                    List.of(),
                    List.of(entry(MobEffects.NAUSEA, 0)),
                    List.of(entry(MobEffects.POISON, 0))),
            // 重金属のような症状：脱力
            NutritionType.MINERAL, new Effects(
                    List.of(entry(MobEffects.WEAKNESS, 0)),
                    List.of(entry(MobEffects.WEAKNESS, 1)),
                    List.of(entry(MobEffects.WEAKNESS, 1), entry(MobEffects.SLOWNESS, 0)))));

    /** 栄養の不足で付く効果 */
    public static List<EffectEntry> deficiency(NutritionType type, int value) {
        return DEFICIENCY.getOrDefault(type, Effects.NONE).at(Level.deficiency(value));
    }

    /** 栄養の過剰で付く効果 */
    public static List<EffectEntry> excess(NutritionType type, int value) {
        return EXCESS.getOrDefault(type, Effects.NONE).at(Level.excess(value));
    }

    /** 不足：重さごとに1つ。重いときだけ強さ II */
    private static Effects deficiency(Holder<MobEffect> mild, Holder<MobEffect> moderate, Holder<MobEffect> severe) {
        return new Effects(List.of(entry(mild, 0)), List.of(entry(moderate, 0)), List.of(entry(severe, 1)));
    }

    private static EffectEntry entry(Holder<MobEffect> effect, int amplifier) {
        return new EffectEntry(effect, amplifier);
    }
}
