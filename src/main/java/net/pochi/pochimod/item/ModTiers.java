package net.pochi.pochimod.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.pochi.pochimod.PochiMod;

public class ModTiers {

    public static final ToolMaterial FLUORITE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 64, 1.5f, 1f, 50, repairTag("fluorite"));

    public static final ToolMaterial STAINLESS = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1000, 4.5f, 2f, 12, repairTag("stainless"));

    /** 道具と防具の修理に使えるアイテム（{@code data/pochimod/tags/item/repair/<素材名>.json}） */
    static TagKey<Item> repairTag(String material) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "repair/" + material));
    }
}
