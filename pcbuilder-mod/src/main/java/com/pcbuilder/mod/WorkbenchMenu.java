package com.pcbuilder.mod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.function.Predicate;

public class WorkbenchMenu extends AbstractContainerMenu {
    // Слоты: 0 процессор, 1 видеокарта, 2 материнская плата, 3 блок питания,
    // 4 корпус, 5 кулер, 6 накопитель, 7-10 планки ОЗУ
    public static final int CPU = 0, GPU = 1, MOTHERBOARD = 2, PSU = 3, CASE = 4, COOLER = 5, STORAGE = 6;
    public static final int RAM_FIRST = 7, RAM_SLOTS = 4;
    public static final int PART_SLOTS = RAM_FIRST + RAM_SLOTS;

    static final int[] GPU_W = {150, 220, 320};
    static final int[] GPU_PTS = {15, 30, 50};
    static final int[] PSU_W = {300, 400, 650, 850};
    static final int[] STORAGE_W = {5, 8};
    static final int[] STORAGE_PTS = {10, 4};
    static final int MB_W = 40, MB_PTS = 5;
    static final int COOLER_W = 5, COOLER_PTS = 3;
    static final int RAM_W = 5, RAM_PTS = 8;
    // Процессор от этой мощности требует кулер
    static final int COOLER_NEEDED_FROM_W = 125;

    /** Итог сборки: считается по содержимому слотов и на сервере, и на клиенте. */
    public record Build(boolean ready, int sticks, int score, int draw, int psuWatts, int status) {
        public static final int OK = 0, EDGE = 1, UNSTABLE = 2, MISSING = 3, NEED_COOLER = 4, INCOMPAT = 5;

        public static String keyFor(int status) {
            return switch (status) {
                case OK -> "gui.pcbuilder.status.ok";
                case EDGE -> "gui.pcbuilder.status.edge";
                case UNSTABLE -> "gui.pcbuilder.status.unstable";
                case NEED_COOLER -> "gui.pcbuilder.status.cooler";
                case INCOMPAT -> "gui.pcbuilder.status.incompat";
                default -> "gui.pcbuilder.status.missing";
            };
        }

        public String statusKey() {
            return keyFor(status);
        }
    }

    private final Container parts;

    public WorkbenchMenu(int id, Inventory inv) {
        this(id, inv, new SimpleContainer(PART_SLOTS));
    }

    public WorkbenchMenu(int id, Inventory inv, Container parts) {
        super(ModMenus.WORKBENCH.get(), id);
        this.parts = parts;

        addSlot(new PartSlot(parts, CPU, 16, 18, kindIs("cpu")));
        addSlot(new PartSlot(parts, GPU, 38, 18, anyOf(gpuItems())));
        addSlot(new PartSlot(parts, MOTHERBOARD, 60, 18, kindIs("mobo")));
        addSlot(new PartSlot(parts, PSU, 82, 18, anyOf(psuItems())));
        addSlot(new PartSlot(parts, CASE, 104, 18, s -> s.is(ModItems.PC_CASE.get())));
        addSlot(new PartSlot(parts, COOLER, 126, 18, s -> s.is(ModItems.COOLER.get())));
        addSlot(new PartSlot(parts, STORAGE, 104, 40, anyOf(storageItems())));
        for (int i = 0; i < RAM_SLOTS; i++) {
            addSlot(new PartSlot(parts, RAM_FIRST + i, 16 + i * 22, 40, kindIs("ram")));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, 8 + col * 18, 160));
        }
    }

    private static DeferredItem<?>[] gpuItems() {
        return new DeferredItem<?>[] {ModItems.GPU_BUDGET, ModItems.GPU, ModItems.GPU_HIGH};
    }

    private static DeferredItem<?>[] psuItems() {
        return new DeferredItem<?>[] {ModItems.PSU_BUDGET, ModItems.PSU, ModItems.PSU_STRONG, ModItems.PSU_ULTRA};
    }

    private static DeferredItem<?>[] storageItems() {
        return new DeferredItem<?>[] {ModItems.SSD, ModItems.HDD};
    }

    private static int tierOf(ItemStack stack, DeferredItem<?>[] tiers) {
        for (int i = 0; i < tiers.length; i++) {
            if (stack.is(tiers[i].get())) return i;
        }
        return -1;
    }

    private static Predicate<ItemStack> anyOf(DeferredItem<?>[] items) {
        return stack -> tierOf(stack, items) >= 0;
    }

    static Catalog.Part partOf(ItemStack stack) {
        return stack.getItem() instanceof PartItem item ? item.part : null;
    }

    static Predicate<ItemStack> kindIs(String kind) {
        return s -> {
            Catalog.Part p = partOf(s);
            return p != null && p.kind().equals(kind);
        };
    }

    private boolean has(int index) {
        return !parts.getItem(index).isEmpty();
    }

    /** Считает сборку: совместимость, мощность (очки), потребление и питание. */
    public Build evaluate() {
        Catalog.Part cpu = partOf(parts.getItem(CPU));
        Catalog.Part mobo = partOf(parts.getItem(MOTHERBOARD));
        int gpuT = tierOf(parts.getItem(GPU), gpuItems());
        int psuT = tierOf(parts.getItem(PSU), psuItems());
        int storageT = tierOf(parts.getItem(STORAGE), storageItems());
        boolean hasCase = has(CASE);
        boolean hasCooler = has(COOLER);

        int sticks = 0;
        int stickMb = 0;
        boolean ramTypeMatches = true;
        for (int i = RAM_FIRST; i < PART_SLOTS; i++) {
            Catalog.Part stick = partOf(parts.getItem(i));
            if (stick == null) continue;
            sticks++;
            stickMb += stick.value();
            if (cpu != null && !stick.ram().equals(cpu.ram())) ramTypeMatches = false;
        }

        // Совместимость: чипсет платы в списке процессора, тип памяти одинаковый, объём не больше максимума
        boolean compatible = ramTypeMatches;
        if (cpu != null && mobo != null) {
            compatible &= cpu.sockets().contains(mobo.name()) && mobo.ram().equals(cpu.ram());
        }
        if (cpu != null && stickMb > cpu.value()) {
            compatible = false;
        }

        int draw = 0;
        int points = 0;
        if (cpu != null) { draw += cpu.watts(); points += cpu.watts() / 3; }
        if (mobo != null) { draw += MB_W; points += MB_PTS; }
        if (gpuT >= 0) { draw += GPU_W[gpuT]; points += GPU_PTS[gpuT]; }
        if (storageT >= 0) { draw += STORAGE_W[storageT]; points += STORAGE_PTS[storageT]; }
        if (hasCooler) { draw += COOLER_W; points += COOLER_PTS; }
        draw += sticks * RAM_W;
        points += sticks * RAM_PTS;
        // Две и больше планки ОЗУ работают в двухканальном режиме: +20%
        if (sticks >= 2) {
            points = points * 12 / 10;
        }

        int psuWatts = psuT >= 0 ? PSU_W[psuT] : 0;
        boolean ready = cpu != null && mobo != null && gpuT >= 0 && psuT >= 0
                && hasCase && storageT >= 0 && sticks > 0;
        if (!ready) {
            return new Build(false, sticks, 0, draw, psuWatts, Build.MISSING);
        }
        if (!compatible) {
            return new Build(false, sticks, 0, draw, psuWatts, Build.INCOMPAT);
        }
        if (cpu.watts() >= COOLER_NEEDED_FROM_W && !hasCooler) {
            return new Build(false, sticks, 0, draw, psuWatts, Build.NEED_COOLER);
        }

        int status = Build.OK;
        int score = points;
        if (draw * 100 > psuWatts * 100) {
            // Блок питания не тянет: ПК нестабилен и работает вдвое хуже
            status = Build.UNSTABLE;
            score = points / 2;
        } else if (draw * 100 > psuWatts * 80) {
            // Больше 80% мощности блока: на пределе, небольшая потеря производительности
            status = Build.EDGE;
            score = points * 9 / 10;
        }
        return new Build(true, sticks, score, draw, psuWatts, status);
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId != 0) return false;
        Build build = evaluate();
        if (!build.ready()) return false;

        for (int i = 0; i < PART_SLOTS; i++) {
            if (has(i)) parts.removeItem(i, 1);
        }

        ItemStack pc = new ItemStack(ModItems.PC.get());
        CompoundTag tag = new CompoundTag();
        tag.putInt("score", build.score());
        tag.putInt("status", build.status());
        pc.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        if (!player.getInventory().add(pc)) {
            player.drop(pc, false);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < PART_SLOTS) {
                if (!this.moveItemStackTo(stack, PART_SLOTS, this.slots.size(), true)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(stack, 0, PART_SLOTS, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.clearContainer(player, parts);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    private static final class PartSlot extends Slot {
        private final Predicate<ItemStack> accepts;

        PartSlot(Container container, int index, int x, int y, Predicate<ItemStack> accepts) {
            super(container, index, x, y);
            this.accepts = accepts;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return accepts.test(stack);
        }
    }
}
