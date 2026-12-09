package net.pochi.pochimod.advancement;

import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;

/** 実績の独自の条件 */
public final class ModCriteriaTriggers {

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, PochiMod.MOD_ID);

    /** {@code pochimod:bestiary} 図鑑の登録状況 */
    public static final DeferredHolder<CriterionTrigger<?>, BestiaryTrigger> BESTIARY =
            TRIGGERS.register("bestiary", BestiaryTrigger::new);

    /** {@code pochimod:milestone} MOD の仕組みに触れた */
    public static final DeferredHolder<CriterionTrigger<?>, MilestoneTrigger> MILESTONE =
            TRIGGERS.register("milestone", MilestoneTrigger::new);

    private ModCriteriaTriggers() {}

    public static void register(IEventBus eventBus) {
        TRIGGERS.register(eventBus);
    }
}
