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

import java.util.function.Predicate;

public class WorkbenchMenu extends AbstractContainerMenu {
    // Слоты деталей: 0-4 одиночные, 5-8 планки ОЗУ (до 4 штук)
    public static final int CPU = 0, GPU = 1, MOTHERBOARD = 2, PSU = 3, CASE = 4;
    public static final int RAM_FIRST = 5, RAM_SLOTS = 4;
    public static final int PART_SLOTS = 5 + RAM_SLOTS;

    // Потребление в ваттах
    public static final int CPU_W = 95, GPU_W = 220, MB_W = 40, RAM_W = 5;
    public static final int PSU_BASIC_W = 400, PSU_STRONG_W = 650;

    /** Итог сборки: считается по содержимому слотов и на сервере, и на клиенте. */
    public record Build(boolean ready, int sticks, int score, int draw, int psuWatts, int status) {
        public static final int OK = 0, EDGE = 1, UNSTABLE = 2, MISSING = 3;

        public static String keyFor(int status) {
            return switch (status) {
                case OK -> "gui.pcbuilder.status.ok";
                case EDGE -> "gui.pcbuilder.status.edge";
                case UNSTABLE -> "gui.pcbuilder.status.unstable";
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

        addSlot(new PartSlot(parts, CPU, 16, 18, s -> s.is(ModItems.CPU.get())));
        addSlot(new PartSlot(parts, GPU, 38, 18, s -> s.is(ModItems.GPU.get())));
        addSlot(new PartSlot(parts, MOTHERBOARD, 60, 18, s -> s.is(ModItems.MOTHERBOARD.get())));
        addSlot(new PartSlot(parts, PSU, 82, 18, s -> s.is(ModItems.PSU.get()) || s.is(ModItems.PSU_STRONG.get())));
        addSlot(new PartSlot(parts, CASE, 104, 18, s -> s.is(ModItems.PC_CASE.get())));
        for (int i = 0; i < RAM_SLOTS; i++) {
            addSlot(new PartSlot(parts, RAM_FIRST + i, 16 + i * 22, 40, s -> s.is(ModItems.RAM.get())));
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

    private boolean has(int index) {
        return !parts.getItem(index).isEmpty();
    }

    /** Считает сборку: мощность (очки) и питание. */
    public Build evaluate() {
        int sticks = 0;
        for (int i = RAM_FIRST; i < PART_SLOTS; i++) {
            if (has(i)) sticks++;
        }
        boolean ready = has(CPU) && has(GPU) && has(MOTHERBOARD) && has(PSU) && has(CASE) && sticks > 0;

        int draw = (has(CPU) ? CPU_W : 0) + (has(GPU) ? GPU_W : 0)
                + (has(MOTHERBOARD) ? MB_W : 0) + sticks * RAM_W;

        int psuWatts = 0;
        if (has(PSU)) {
            psuWatts = parts.getItem(PSU).is(ModItems.PSU_STRONG.get()) ? PSU_STRONG_W : PSU_BASIC_W;
        }

        if (!ready) {
            return new Build(false, sticks, 0, draw, psuWatts, Build.MISSING);
        }

        // Очки за детали: процессор 20, видеокарта 30, материнская плата 5, каждая планка ОЗУ 8
        int points = (has(CPU) ? 20 : 0) + (has(GPU) ? 30 : 0) + (has(MOTHERBOARD) ? 5 : 0) + sticks * 8;
        // Две и больше планки работают в двухканальном режиме: +20%
        if (sticks >= 2) {
            points = points * 12 / 10;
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
