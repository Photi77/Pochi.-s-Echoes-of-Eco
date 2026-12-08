package net.pochi.pochimod.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * MOD の仕組みに触れたときに達成する実績の条件（{@code pochimod:milestone}）。
 * <pre>
 * "conditions": { "id": "vital_check" }
 * </pre>
 * id の一覧と、どこで起きるかは {@link Milestones}。
 */
public class MilestoneTrigger extends SimpleCriterionTrigger<MilestoneTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, String id) {
        this.trigger(player, instance -> instance.id().equals(id));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, String id)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.fieldOf("id").forGetter(TriggerInstance::id)
        ).apply(inst, TriggerInstance::new));
    }
}
