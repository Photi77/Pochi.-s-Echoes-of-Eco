package net.pochi.pochimod.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.Items;

import java.util.Optional;

/**
 * ミツオシエが教えてくれる効果。近くのハチの巣（自然の巣）までハチミツの粒で道を示す。
 * 巣はブロックを総当たりせず POI（村人の職業ブロックと同じしくみ）から探す。2秒に1回だけ。
 */
public class IndicateHoney extends MobEffect {

    private static final int SEARCH_RADIUS = 48;
    private static final int INTERVAL = 40;

    protected IndicateHoney(MobEffectCategory p_19451_, int p_19452_) {
        super(p_19451_, p_19452_);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        Optional<BlockPos> nest = level.getPoiManager().findClosest(
                holder -> holder.is(PoiTypes.BEE_NEST),
                entity.blockPosition(), SEARCH_RADIUS, PoiManager.Occupancy.ANY);
        nest.ifPresent(pos -> {
            double dx = pos.getX() + 0.5 - entity.getX();
            double dy = pos.getY() + 0.5 - (entity.getY() + 0.5);
            double dz = pos.getZ() + 0.5 - entity.getZ();
            // 巣の方向へ 1〜8 ブロック先まで粒を並べる
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 1.0E-3) return;
            for (int i = 1; i <= 8 && i < len; i++) {
                double t = i / len;
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.HONEYCOMB.getDefaultInstance()),
                        entity.getX() + dx * t, entity.getY() + 0.5 + dy * t, entity.getZ() + dz * t,
                        1, 0, 0, 0, 0);
            }
        });
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % INTERVAL == 0;
    }
}
