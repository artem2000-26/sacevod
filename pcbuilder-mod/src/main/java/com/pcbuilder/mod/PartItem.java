package com.pcbuilder.mod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PartItem extends Item {
    public final Catalog.Part part;

    public PartItem(Item.Properties properties, Catalog.Part part) {
        super(properties.stacksTo(1));
        this.part = part;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(Catalog.label(part.kind()) + part.name());
    }
}
