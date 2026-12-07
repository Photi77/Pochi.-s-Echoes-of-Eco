package net.pochi.pochimod.geo.mc.mixin.client;

import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.pochi.pochimod.geo.mc.GeoConfigStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * "Re-Create" on the world list made the new world from the defaults, not from the old world's
 * pochimod/geo.json (docs/BUGS.md L-13). While the old world is open for reading, its terrain settings become
 * pending: the creation screen starts from them and the new world takes them.
 */
@Mixin(WorldSelectionList.WorldListEntry.class)
public abstract class WorldListEntryMixin {

    @ModifyArg(method = "recreateWorld", require = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/worldselection/WorldOpenFlows;recreateWorldData(Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;)Lcom/mojang/datafixers/util/Pair;"))
    private LevelStorageSource.LevelStorageAccess pochimod$keepTerrainSettings(LevelStorageSource.LevelStorageAccess access) {
        GeoConfigStore.pendingFromWorld(access.getLevelPath(LevelResource.ROOT));
        return access;
    }
}
