package net.pochi.pochimod.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.entity.custom.base.AgeableaterAnimal;
import net.pochi.pochimod.entity.custom.base.DolphinLikeAnimal;
import net.pochi.pochimod.item.ModItems;

import javax.annotation.Nullable;

/** チョウザメ（泳ぎ・乾き・AI は {@link DolphinLikeAnimal}）。大人はときどきキャビアを産む */
public class Sturgeon extends DolphinLikeAnimal {
    public int eggTime = this.random.nextInt(12000) + 12000;

    public Sturgeon(EntityType<? extends AgeableaterAnimal> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntityTypes.STURGEON.get().create(level, EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.isAlive() && !this.isBaby() && --this.eggTime <= 0) {
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.spawnAtLocation((ServerLevel) this.level(), ModItems.CAVIAR.get());
            this.gameEvent(GameEvent.ENTITY_PLACE);
            this.eggTime = this.random.nextInt(12000) + 12000;
        }
    }
}
