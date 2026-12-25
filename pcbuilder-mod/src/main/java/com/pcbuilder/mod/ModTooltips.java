package com.pcbuilder.mod;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.stream.Collectors;

public final class ModTooltips {
    private ModTooltips() {}

    public static void onTooltip(ItemTooltipEvent event) {
        Catalog.Part p = WorkbenchMenu.partOf(event.getItemStack());
        if (p == null) return;
        List<Component> tip = event.getToolTip();
        tip.add(Component.literal("Потребление: " + p.watts() + " Вт"));
        switch (p.kind()) {
            case "cpu" -> {
                tip.add(Component.literal("Память: " + p.ram() + ", до " + size(p.value())));
                tip.add(Component.literal("Материнские платы: " + names(boardsFor(p))));
            }
            case "mobo" -> {
                tip.add(Component.literal("Память: " + p.ram()));
                tip.add(Component.literal("Процессоры: " + names(cpusFor(p))));
            }
            case "ram" -> tip.add(Component.literal("Тип: " + p.ram() + ", объём " + size(p.value())));
            case "gpu" -> tip.add(Component.literal("Видеопамять: " + size(p.value()) + " " + p.ram()));
            default -> {}
        }
    }

    static List<String> boardsFor(Catalog.Part cpu) {
        return Catalog.PARTS.stream()
                .filter(m -> m.kind().equals("mobo") && cpu.sockets().contains(m.name()) && m.ram().equals(cpu.ram()))
                .map(Catalog.Part::name)
                .collect(Collectors.toList());
    }

    static List<String> cpusFor(Catalog.Part mobo) {
        return Catalog.PARTS.stream()
                .filter(c -> c.kind().equals("cpu") && c.sockets().contains(mobo.name()) && c.ram().equals(mobo.ram()))
                .map(Catalog.Part::name)
                .collect(Collectors.toList());
    }

    static String names(List<String> list) {
        return list.isEmpty() ? "нет данных" : String.join(", ", list);
    }

    static String size(int mb) {
        return mb >= 1024 ? (mb / 1024) + " ГБ" : mb + " МБ";
    }
}
