package net.pochi.pochimod.bestiary;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.function.Supplier;

/**
 * 図鑑の1ページ分。
 * <p>
 * 説明と能力の文章は言語ファイルに置く（{@link #descriptionKey()}、{@link #abilityKey()}）。
 * 落とすもの・採れるものは、ルートテーブルと各エンティティの処理を見て手で並べている。
 * ルートテーブルを変えたら {@link BestiaryRegistry} のほうも直すこと。
 *
 * @param type     エンティティの種類
 * @param category 分類
 * @param drops    倒すと落とすもの、または育てると採れるもの
 */
public record BestiaryEntry(Supplier<? extends EntityType<?>> type, BestiaryCategory category,
                            List<Supplier<? extends ItemLike>> drops) {

    public Identifier id() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type.get());
    }

    /** 例：bestiary.pochimod.deer.description、bestiary.minecraft.cow.description */
    public String descriptionKey() {
        return keyPrefix() + ".description";
    }

    public String abilityKey() {
        return keyPrefix() + ".ability";
    }

    private String keyPrefix() {
        Identifier id = id();
        return "bestiary." + id.getNamespace() + "." + id.getPath();
    }

    public List<ItemStack> dropStacks() {
        return drops.stream().map(s -> new ItemStack(s.get())).toList();
    }
}
