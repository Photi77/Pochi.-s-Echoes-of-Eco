package net.pochi.pochimod.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.pochi.pochimod.bestiary.BestiaryCategory;
import net.pochi.pochimod.bestiary.BestiaryData;
import net.pochi.pochimod.bestiary.BestiaryRegistry;

import java.util.Optional;

/**
 * 図鑑の登録状況で達成する実績の条件（{@code pochimod:bestiary}）。
 * <pre>
 * "conditions": {
 *   "entity":   "pochimod:clione",  // その動物を登録した（省略可）
 *   "category": "bird",             // 数える範囲をその分類に絞る（省略可。省略すると全体）
 *   "count":    { "min": 10 },      // 登録数（省略可）
 *   "complete": true                // 範囲の動物をすべて登録した（省略可）
 * }
 * </pre>
 * 新しく登録したときと、ログインしたときに調べる。
 */
public class BestiaryTrigger extends SimpleCriterionTrigger<BestiaryTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, BestiaryData data) {
        this.trigger(player, instance -> instance.matches(data));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<Identifier> entity,
                                  Optional<String> category, MinMaxBounds.Ints count, boolean complete)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Identifier.CODEC.optionalFieldOf("entity").forGetter(TriggerInstance::entity),
                Codec.STRING.optionalFieldOf("category").forGetter(TriggerInstance::category),
                MinMaxBounds.Ints.CODEC.optionalFieldOf("count", MinMaxBounds.Ints.ANY).forGetter(TriggerInstance::count),
                Codec.BOOL.optionalFieldOf("complete", false).forGetter(TriggerInstance::complete)
        ).apply(inst, TriggerInstance::new));

        public boolean matches(BestiaryData data) {
            if (entity.isPresent() && !data.isDiscovered(entity.get())) return false;

            int have;
            int total;
            if (category.isPresent()) {
                BestiaryCategory c = BestiaryCategory.byId(category.get());
                if (c == null) return false;
                have = data.countsByCategory().get(c);
                total = BestiaryRegistry.size(c);
            } else {
                have = data.count();
                total = BestiaryRegistry.size();
            }

            if (complete && have < total) return false;
            return count.matches(have);
        }
    }
}
