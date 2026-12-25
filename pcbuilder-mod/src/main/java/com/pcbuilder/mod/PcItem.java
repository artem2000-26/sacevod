package com.pcbuilder.mod;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

// Собранный ПК ставится в мир как системный блок
public class PcItem extends BlockItem {
    public PcItem(Item.Properties properties) {
        super(ModBlocks.PC_BLOCK.get(), properties.stacksTo(1));
    }
}
