package net.pochi.pochimod.item.custom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

/** 薪。1000 tick 燃える（26.3 から燃料は COOKING_FUEL コンポーネントで決める）。 */
public class FireWood extends Item {
    public FireWood(Properties properties) {
        super(properties.component(DataComponents.COOKING_FUEL,
                new CookingFuel(new ResolvableInt.Constant(1000), new ResolvableFloat.Constant(1.0F))));
    }
}
