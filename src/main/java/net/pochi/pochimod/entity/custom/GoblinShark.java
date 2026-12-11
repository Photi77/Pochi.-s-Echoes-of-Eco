package net.pochi.pochimod.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.pochi.pochimod.entity.custom.base.AgeableaterAnimal;
import net.pochi.pochimod.entity.custom.base.DolphinLikeAnimal;
import net.pochi.pochimod.item.ModItems;


/** ミツクリザメ（登録途中）（泳ぎ・乾き・AI は {@link DolphinLikeAnimal}）。大人はときどきキャビアを産む */
public class GoblinShark extends DolphinLikeAnimal {
    public int eggTime = this.random.nextInt(6000) + 600;

    public GoblinShark(EntityType<? extends AgeableaterAnimal> type, Level level) {
        super(type, level);
    }

    // 登録途中。登録するときは ModEntityAttributes の表に移す
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.MOVEMENT_SPEED, (double) 1.2F).add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.isAlive() && !this.isBaby() && --this.eggTime <= 0) {
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.spawnAtLocation((ServerLevel) this.level(), ModItems.CAVIAR.get());
            this.gameEvent(GameEvent.ENTITY_PLACE);
            this.eggTime = this.random.nextInt(6000) + 600;
        }
    }
}
