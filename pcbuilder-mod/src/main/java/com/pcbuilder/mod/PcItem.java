package com.pcbuilder.mod;

import net.minecraft.world.item.Item;

public class PcItem extends Item {
    public PcItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }
}
