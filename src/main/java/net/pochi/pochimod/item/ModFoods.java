package net.pochi.pochimod.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;

public class ModFoods {

    /*
     * 1.21.1 の FoodProperties.Builder と同じ値になるように書いている。
     * - saturationModifier(m) は、満腹度の回復量を nutrition × m × 2 にする（Builder#build が計算する）。
     *   new FoodProperties(n, m, false) と書くと m がそのまま回復量になり、1.21.1 と値が変わるので使わない。
     * - 1.21.1 の .fast() は、1.21.2 以降 Consumable の食べる時間（0.8 秒）で表す。
     *   アイテムの登録では .food(FOOD, FAST) のように、FAST と組にして渡す。
     */

    /** 1.21.1 の .fast() に当たる、食べる時間 0.8 秒の Consumable */
    public static final Consumable FAST = Consumables.defaultFood().consumeSeconds(0.8F).build();

    //農作物
    public static final FoodProperties VEGETABLE1 = food(1, 0.2F);

    public static final FoodProperties VEGETABLE2 = food(2, 0.2F);

    public static final FoodProperties VEGETABLE3 = food(3, 0.2F);

    public static final FoodProperties VEGETABLE4 = food(4, 0.2F);

    //frypanで作る食べ物
    public static final FoodProperties FRYPAN5 = food(5, 1.2F);

    public static final FoodProperties FRYPAN6 = food(6, 1.2F);

    public static final FoodProperties FRYPAN7 = food(7, 1.2F);

    public static final FoodProperties FRYPAN8 = food(8, 1.2F);

    //飲み物
    // 以下は 1.21.1 では状態異常の効果付きだったが、1.21.1 でも 1.21.11 でも、どのアイテムからも使われていない。
    // 使うときは、効果を Consumable#onConsume（ApplyStatusEffectsConsumeEffect）で付け直すこと。
    public static final FoodProperties NON = food(0, 0F);
    public static final FoodProperties ARROW = food(1, 0F);
    public static final FoodProperties INV = food(1, 0F);
    public static final FoodProperties CRIME = food(1, 0F);
    public static final FoodProperties MAGNET = food(1, 0F);
    public static final FoodProperties MOON = food(1, 0F);
    public static final FoodProperties SHIELD = food(1, 0F);
    public static final FoodProperties FIRE_RES = food(1, 0F);
    public static final FoodProperties REGEN = food(1, 0F);
    public static final FoodProperties DAMAGE_BOOST = food(1, 0F);
    public static final FoodProperties MOVE = food(1, 0F);
    public static final FoodProperties DAMAGE_RES = food(1, 0F);
    public static final FoodProperties WATER_BREATH = food(1, 0F);
    public static final FoodProperties DIG = food(1, 0F);
    public static final FoodProperties LUCK = food(1, 0F);
    public static final FoodProperties HABU = food(1, 0F);

    private static FoodProperties food(int nutrition, float saturationModifier) {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturationModifier)
                .build();
    }
}
