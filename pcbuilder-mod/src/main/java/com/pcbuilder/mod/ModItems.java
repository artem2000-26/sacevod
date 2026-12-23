package com.pcbuilder.mod;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PcBuilderMod.MODID);

    public static final DeferredItem<Item> CPU = part("cpu");
    public static final DeferredItem<Item> GPU = part("gpu");
    public static final DeferredItem<Item> RAM = part("ram");
    public static final DeferredItem<Item> MOTHERBOARD = part("motherboard");
    public static final DeferredItem<Item> PSU = part("psu");
    public static final DeferredItem<Item> PSU_STRONG = part("psu_strong");
    public static final DeferredItem<Item> PC_CASE = part("pc_case");
    public static final DeferredItem<PcItem> PC = ITEMS.register("pc", () -> new PcItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> WORKBENCH = ITEMS.registerSimpleBlockItem(ModBlocks.WORKBENCH);

    // Детали не складываются в стопку: в слот сборочного стола кладётся ровно одна штука
    private static DeferredItem<Item> part(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1)));
    }
}
