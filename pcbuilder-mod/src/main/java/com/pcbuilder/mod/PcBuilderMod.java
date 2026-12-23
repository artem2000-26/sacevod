package com.pcbuilder.mod;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(PcBuilderMod.MODID)
public class PcBuilderMod {
    public static final String MODID = "pcbuilder";

    public PcBuilderMod(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ClientEvents::registerScreens);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.SILICON_WAFER);
            event.accept(ModItems.PCB);
            event.accept(ModItems.CAPACITOR);
            event.accept(ModItems.CORE_BASIC);
            event.accept(ModItems.CORE_ADVANCED);
            event.accept(ModItems.RAM_CHIP);
            for (var part : ModItems.ALL_PARTS) {
                event.accept(part);
            }
            event.accept(ModItems.GPU_BUDGET);
            event.accept(ModItems.GPU);
            event.accept(ModItems.GPU_HIGH);
            event.accept(ModItems.PSU_BUDGET);
            event.accept(ModItems.PSU);
            event.accept(ModItems.PSU_STRONG);
            event.accept(ModItems.PSU_ULTRA);
            event.accept(ModItems.PC_CASE);
            event.accept(ModItems.COOLER);
            event.accept(ModItems.SSD);
            event.accept(ModItems.HDD);
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.WORKBENCH);
        }
    }
}
