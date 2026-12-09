package net.pochi.pochimod.event;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.Ant;

/** プレイヤーが死んで落とした物に、アリが拾わない印を付ける */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class AntEventHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) event.getDrops().forEach(drop -> drop.addTag(Ant.PLAYER_DEATH_DROP));
    }
}
