package net.pochi.pochimod.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * 燃料。26.3 から燃料かどうか・何 tick 燃えるかはアイテムの COOKING_FUEL コンポーネントで決まり、
 * 燃える時間はかまどと同じルートコンテキスト（CONTAINER_PROCESS）で解決する。
 */
public final class ModFuel {
    private ModFuel() {}

    public static boolean isFuel(ItemStack stack) {
        return stack.has(DataComponents.COOKING_FUEL);
    }

    /** 燃える tick 数。燃料でなければ 0。クライアント側では 0。 */
    public static int burnTime(Level level, BlockEntity machine, ItemStack fuel) {
        if (!(level instanceof ServerLevel server) || !isFuel(fuel)) return 0;
        LootContext context = new LootContext.Builder(
                new LootParams.Builder(server)
                        .withParameter(LootContextParams.BLOCK_STATE, machine.getBlockState())
                        .withParameter(LootContextParams.BLOCK_ENTITY, machine)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(machine.getBlockPos()))
                        .withParameter(LootContextParams.CONTAINER, new SimpleContainer(fuel))
                        .withOptionalParameter(net.neoforged.neoforge.common.loot.NeoForgeLootContextParams.QUERIED_STACK, fuel)
                        .create(LootContextParamSets.CONTAINER_PROCESS))
                .create(Optional.empty());
        return ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }
}
