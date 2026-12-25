package com.pcbuilder.mod;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PcBuilderMod.MODID);

    public static final DeferredItem<Item> SILICON_WAFER = material("silicon_wafer");
    public static final DeferredItem<Item> PCB = material("pcb");
    public static final DeferredItem<Item> CAPACITOR = material("capacitor");
    public static final DeferredItem<Item> CORE_BASIC = material("core_basic");
    public static final DeferredItem<Item> CORE_ADVANCED = material("core_advanced");
    public static final DeferredItem<Item> RAM_CHIP = material("ram_chip");

    public static final DeferredItem<Item> PSU_BUDGET = part("psu_budget");
    public static final DeferredItem<Item> PSU = part("psu");
    public static final DeferredItem<Item> PSU_STRONG = part("psu_strong");
    public static final DeferredItem<Item> PSU_ULTRA = part("psu_ultra");
    public static final DeferredItem<Item> PC_CASE = part("pc_case");
    public static final DeferredItem<Item> COOLER = part("cooler");
    public static final DeferredItem<Item> SSD = part("ssd");
    public static final DeferredItem<Item> HDD = part("hdd");

    public static final DeferredItem<PcItem> PC = ITEMS.registerItem("pc", PcItem::new);
    public static final DeferredItem<BlockItem> WORKBENCH = ITEMS.registerSimpleBlockItem(ModBlocks.WORKBENCH);
    public static final DeferredItem<BlockItem> MONITOR = ITEMS.registerSimpleBlockItem(ModBlocks.MONITOR);
    public static final DeferredItem<BlockItem> ROUTER = ITEMS.registerSimpleBlockItem(ModBlocks.ROUTER);
    public static final DeferredItem<BlockItem> NETWORK_PANEL = ITEMS.registerSimpleBlockItem(ModBlocks.NETWORK_PANEL);
    public static final DeferredItem<DmiCableItem> DMI_CABLE = ITEMS.registerItem("dmi_cable", DmiCableItem::new);
    public static final DeferredItem<EthernetCableItem> ETHERNET_10 = ITEMS.registerItem("ethernet_10", p -> new EthernetCableItem(p, 2));
    public static final DeferredItem<EthernetCableItem> ETHERNET_20 = ITEMS.registerItem("ethernet_20", p -> new EthernetCableItem(p, 4));
    public static final DeferredItem<EthernetCableItem> ETHERNET_50 = ITEMS.registerItem("ethernet_50", p -> new EthernetCableItem(p, 8));

    // Процессоры, материнские платы, планки ОЗУ и видеокарты — из catalog.txt
    public static final List<DeferredItem<PartItem>> ALL_PARTS = new ArrayList<>();

    static {
        for (Catalog.Part p : Catalog.PARTS) {
            ALL_PARTS.add(ITEMS.registerItem(p.id(), props -> new PartItem(props, p)));
        }
    }

    private static DeferredItem<Item> material(String name) {
        return ITEMS.registerSimpleItem(name);
    }

    // Детали не складываются в стопку: в слот сборочного стола кладётся ровно одна штука
    private static DeferredItem<Item> part(String name) {
        return ITEMS.registerItem(name, props -> new Item(props.stacksTo(1)));
    }
}
