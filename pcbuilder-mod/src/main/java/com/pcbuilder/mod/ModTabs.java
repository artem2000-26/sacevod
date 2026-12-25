package com.pcbuilder.mod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PcBuilderMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = tab("main",
            () -> ModItems.WORKBENCH.get(),
            (params, out) -> {
                out.accept(ModItems.WORKBENCH.get());
                out.accept(ModItems.PC.get());
                out.accept(ModItems.MONITOR.get());
                out.accept(ModItems.ROUTER.get());
                out.accept(ModItems.NETWORK_PANEL.get());
                out.accept(ModItems.DMI_CABLE.get());
            });

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MATERIALS = tab("materials",
            () -> ModItems.PCB.get(),
            (params, out) -> {
                out.accept(ModItems.SILICON_WAFER.get());
                out.accept(ModItems.PCB.get());
                out.accept(ModItems.CAPACITOR.get());
                out.accept(ModItems.CORE_BASIC.get());
                out.accept(ModItems.CORE_ADVANCED.get());
                out.accept(ModItems.RAM_CHIP.get());
            });

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CPU = tab("cpu",
            () -> partsOf("cpu").get(0),
            (params, out) -> addAll(out, partsOf("cpu")));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MOBO = tab("mobo",
            () -> partsOf("mobo").get(0),
            (params, out) -> addAll(out, partsOf("mobo")));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RAM = tab("ram",
            () -> partsOf("ram").get(0),
            (params, out) -> addAll(out, partsOf("ram")));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GPU = tab("gpu",
            () -> partsOf("gpu").get(0),
            (params, out) -> addAll(out, partsOf("gpu")));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PSU = tab("psu",
            () -> ModItems.PSU.get(),
            (params, out) -> {
                out.accept(ModItems.PSU_BUDGET.get());
                out.accept(ModItems.PSU.get());
                out.accept(ModItems.PSU_STRONG.get());
                out.accept(ModItems.PSU_ULTRA.get());
            });

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CASE_PARTS = tab("case_parts",
            () -> ModItems.PC_CASE.get(),
            (params, out) -> {
                out.accept(ModItems.PC_CASE.get());
                out.accept(ModItems.COOLER.get());
                out.accept(ModItems.SSD.get());
                out.accept(ModItems.HDD.get());
                out.accept(ModItems.ETHERNET_10.get());
                out.accept(ModItems.ETHERNET_20.get());
                out.accept(ModItems.ETHERNET_50.get());
            });

    private ModTabs() {}

    private static DeferredHolder<CreativeModeTab, CreativeModeTab> tab(String id,
            Supplier<ItemLike> icon, CreativeModeTab.DisplayItemsGenerator contents) {
        return TABS.register(id, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.pcbuilder." + id))
                .icon(() -> new ItemStack(icon.get()))
                .displayItems(contents)
                .build());
    }

    private static List<ItemLike> partsOf(String kind) {
        return ModItems.ALL_PARTS.stream()
                .filter(h -> h.get().part.kind().equals(kind))
                .map(h -> (ItemLike) h.get())
                .toList();
    }

    private static void addAll(CreativeModeTab.Output out, List<ItemLike> items) {
        for (ItemLike item : items) {
            out.accept(item);
        }
    }
}
