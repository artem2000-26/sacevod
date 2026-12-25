package com.pcbuilder.mod;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

public class BrowserMenu extends AbstractContainerMenu {
    public static final int NO_MONITOR = 0, PC_OFF = 1, NO_NETWORK = 2, ONLINE = 3;

    // Статус синхронизируется с клиентом автоматически
    private final DataSlot status = DataSlot.standalone();

    public BrowserMenu(int id, int status) {
        super(ModMenus.BROWSER.get(), id);
        this.status.set(status);
        this.addDataSlot(this.status);
    }

    public static BrowserMenu fromNetwork(int id, Inventory inv) {
        return new BrowserMenu(id, NO_MONITOR);
    }

    public int status() {
        return status.get();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
