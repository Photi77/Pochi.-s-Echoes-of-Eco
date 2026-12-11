package net.pochi.pochimod.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.entity.custom.base.AgeableaterAnimal;
import net.pochi.pochimod.entity.custom.base.DolphinLikeAnimal;

import javax.annotation.Nullable;

/** シュモクザメ（泳ぎ・乾き・AI は {@link DolphinLikeAnimal}） */
public class HammerHeadShark extends DolphinLikeAnimal {

    public HammerHeadShark(EntityType<? extends AgeableaterAnimal> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntityTypes.HAMMER_HEAD.get().create(level, EntitySpawnReason.MOB_SUMMONED);
    }
}
