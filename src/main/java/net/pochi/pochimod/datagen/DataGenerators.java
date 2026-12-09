package net.pochi.pochimod.datagen;


import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.pochi.pochimod.PochiMod;

import java.util.Set;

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
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();

        generator.addProvider(true, new ModLangProvider.ModLangJP(packOutput));
        generator.addProvider(true, new ModLangProvider.ModLangUS(packOutput));
        // 26.3 から地物・バイオームは「ワールド」、ルートテーブル・レシピ・進捗は「リロード可能」なデータパックレジストリ
        event.getDefaultPackGenerator().createWorldRegistryObjects(ModWorldGenProvider.BUILDER, Set.of(PochiMod.MOD_ID));
        event.getDefaultPackGenerator().createReloadableRegistryObjects(new RegistrySetBuilder()
                .add(Registries.LOOT_TABLE, ModLootTableProvider.create())
                .add(ModRecipeProvider.create()), Set.of(PochiMod.MOD_ID));
    }
}
