package net.pochi.pochimod.event;

import net.neoforged.fml.common.EventBusSubscriber;
import net.pochi.pochimod.PochiMod;

@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class NatronLakeEventHandler {

    //@SubscribeEvent
    //public static void onPlayerTick(PlayerTickEvent.Pre event) {
    //    Player player = event.getEntity();
    //    Level level = player.level();
    //    if (level.isClientSide()) return;
//
    //    if (player.isInWater() && isInNatronLake(player, level)) {
    //        if (hasFlamingoFeather(player)) {
    //            player.removeEffect(ModEffects.PETRIFICATION);
    //        } else {
    //            MobEffectInstance existing = player.getEffect(ModEffects.PETRIFICATION);
    //            int amp = (existing != null && existing.getDuration() > 40)
    //                    ? Math.min(existing.getAmplifier() + 1, 2) : 0;
    //            player.addEffect(new MobEffectInstance(
    //                    ModEffects.PETRIFICATION, 60, amp, false, true, true));
    //        }
    //    }
    //}
//
    //private static boolean isInNatronLake(Player player, Level level) {
    //    return level.getBiome(player.blockPosition()).is(ModBiomes.NATRON_LAKE_BIOME);
    //}
//
    //private static boolean hasFlamingoFeather(Player player) {
    //    return player.getOffhandItem().is(ModItems.FLAMINGO_FEATHER.get())
    //            || player.getInventory().hasAnyMatching(s -> s.is(ModItems.FLAMINGO_FEATHER.get()));
    //}
}
