package net.pochi.pochimod.item;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * 1種類の金属の道具5種。採掘の速さ、耐久、修理素材は {@link ToolMaterial}（{@link ModTiers}）で決まる。
 * 攻撃力と攻撃速度の補正は、すべての金属で共通（バニラの鉄と同じ）。
 */
public final class ToolSet {
    private static final List<ToolSet> ALL = new ArrayList<>();

    private final DeferredHolder<Item, Item> sword;
    private final DeferredHolder<Item, Item> pickaxe;
    private final DeferredHolder<Item, Item> shovel;
    private final DeferredHolder<Item, Item> axe;
    private final DeferredHolder<Item, Item> hoe;

    private final Supplier<? extends ItemLike> ingredient;

    private ToolSet(String name, ToolMaterial material, Supplier<? extends ItemLike> ingredient) {
        this.ingredient = ingredient;
        this.sword = ModItems.ITEMS.registerItem(name + "_sword", props -> new Item(props.sword(material, 3.0F, -2.4F)));
        this.pickaxe = ModItems.ITEMS.registerItem(name + "_pickaxe", props -> new Item(props.pickaxe(material, 1.0F, -2.8F)));
        this.shovel = ModItems.ITEMS.registerItem(name + "_shovel", props -> new ShovelItem(material, 1.5F, -3.0F, props));
        this.axe = ModItems.ITEMS.registerItem(name + "_axe", props -> new AxeItem(material, 6.0F, -3.1F, props));
        this.hoe = ModItems.ITEMS.registerItem(name + "_hoe", props -> new HoeItem(material, -2.0F, -1.0F, props));
        ALL.add(this);
    }

    /** 5種の道具を {@code <名前>_sword} のような名前で登録する */
    public static ToolSet register(String name, ToolMaterial material, Supplier<? extends ItemLike> ingredient) {
        return new ToolSet(name, material, ingredient);
    }

    /** 登録したすべての道具（登録した順） */
    public static List<ToolSet> all() {
        return Collections.unmodifiableList(ALL);
    }

    public DeferredHolder<Item, Item> sword() { return sword; }

    public DeferredHolder<Item, Item> pickaxe() { return pickaxe; }

    public DeferredHolder<Item, Item> shovel() { return shovel; }

    public DeferredHolder<Item, Item> axe() { return axe; }

    public DeferredHolder<Item, Item> hoe() { return hoe; }

    public List<DeferredHolder<Item, Item>> items() {
        return List.of(axe, hoe, pickaxe, shovel, sword);
    }

    /** レシピの材料 */
    public ItemLike ingredient() { return ingredient.get(); }
}
