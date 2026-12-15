package net.pochi.pochimod.datagen;


import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.world.biome.ModBiomes;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;
import net.pochi.pochimod.world.feature.ModPlacedFeatures;

/**
 * データ生成。{@code gradlew runClientData} で、言語、レシピ、ルートテーブル、地形をすべて生成する。
 * <p>
 * 生成のたびに、登録していない Provider が前に作ったファイルは消される。Provider を減らすときは注意。
 * 手で書いたファイルも消されることがあるので、src/generated ではなく src/main/resources に置くこと。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(ModLangProvider.ModLangJP::new);
        event.addProvider(ModLangProvider.ModLangUS::new);
    }

    /**
     * データパックレジストリの中身。26.4 からワールド（地物・バイオーム）とリロード可能（ルートテーブル・レシピ・進捗）の
     * 区別は NeoForge がするので、まとめてここで渡す。--mod に指定した MOD の分だけが書き出される。
     */
    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
                .add(Registries.BIOME, ModBiomes::bootstrap)
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(Registries.LOOT_TABLE, ModLootTableProvider.create())
                .add(ModRecipeProvider.create());
    }
}
