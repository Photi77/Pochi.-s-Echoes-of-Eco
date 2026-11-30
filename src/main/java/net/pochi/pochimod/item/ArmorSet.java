package net.pochi.pochimod.item;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 1種類の金属の防具4種。防御力、耐久、修理素材、見た目は {@link ModArmorMaterials} で決まる。
 * 装備したときの見た目には、{@code assets/pochimod/equipment/<素材名>.json} とテクスチャが必要。
 */
public final class ArmorSet {
    private static final List<ArmorSet> ALL = new ArrayList<>();

    private final DeferredHolder<Item, Item> helmet;
    private final DeferredHolder<Item, Item> chestplate;
    private final DeferredHolder<Item, Item> leggings;
    private final DeferredHolder<Item, Item> boots;

    private final Supplier<? extends ItemLike> ingredient;

    private ArmorSet(String name, Holder<ArmorMaterial> material, Supplier<? extends ItemLike> ingredient, Function<Item.Properties, Item> factory) {
        this.ingredient = ingredient;
        this.helmet = piece(name + "_helmet", material, ArmorType.HELMET, factory);
        this.chestplate = piece(name + "_chestplate", material, ArmorType.CHESTPLATE, factory);
        this.leggings = piece(name + "_leggings", material, ArmorType.LEGGINGS, factory);
        this.boots = piece(name + "_boots", material, ArmorType.BOOTS, factory);
        ALL.add(this);
    }

    /** 4部位を {@code <名前>_helmet} のような名前で登録する */
    public static ArmorSet register(String name, Holder<ArmorMaterial> material, Supplier<? extends ItemLike> ingredient) {
        return new ArmorSet(name, material, ingredient, Item::new);
    }

    /** 独自の効果を持つ防具として登録する */
    public static ArmorSet register(String name, Holder<ArmorMaterial> material, Supplier<? extends ItemLike> ingredient, Function<Item.Properties, Item> factory) {
        return new ArmorSet(name, material, ingredient, factory);
    }

    /** 防具を1部位だけ登録する */
    public static DeferredHolder<Item, Item> piece(String name, Holder<ArmorMaterial> material, ArmorType type, Function<Item.Properties, Item> factory) {
        return ModItems.ITEMS.registerItem(name, props -> factory.apply(props.humanoidArmor(material.value(), type)));
    }

    /** 登録したすべての防具（登録した順） */
    public static List<ArmorSet> all() {
        return Collections.unmodifiableList(ALL);
    }

    public DeferredHolder<Item, Item> helmet() { return helmet; }

    public DeferredHolder<Item, Item> chestplate() { return chestplate; }

    public DeferredHolder<Item, Item> leggings() { return leggings; }

    public DeferredHolder<Item, Item> boots() { return boots; }

    public List<DeferredHolder<Item, Item>> items() {
        return List.of(helmet, chestplate, leggings, boots);
    }

    /** レシピの材料 */
    public ItemLike ingredient() { return ingredient.get(); }

    /** 4部位すべてを装備しているか */
    public boolean isFullyWornBy(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(helmet)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(chestplate)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(leggings)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(boots);
    }
}
