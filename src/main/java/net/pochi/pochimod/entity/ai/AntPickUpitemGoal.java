package net.pochi.pochimod.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.pochi.pochimod.entity.custom.Ant;

import java.util.List;

/** 周囲10ブロックの、拾えるアイテムへ向かう（拾うのは Ant#tick） */
public class AntPickUpitemGoal extends Goal implements EcoSkill {

    private final Ant entity;

    public AntPickUpitemGoal(Ant entity) {
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        return !nearbyItems().isEmpty();
    }

    @Override
    public void tick() {
        List<ItemEntity> items = nearbyItems();
        if (!items.isEmpty()) this.entity.getNavigation().moveTo(items.get(0), 1.0D);
    }

    private List<ItemEntity> nearbyItems() {
        return this.entity.level().getEntitiesOfClass(ItemEntity.class, this.entity.getBoundingBox().inflate(10.0D), this.entity::canTake);
    }
}
