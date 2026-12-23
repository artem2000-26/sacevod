package com.pcbuilder.mod;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class WorkbenchScreen extends AbstractContainerScreen<WorkbenchMenu> {
    private Button assembleButton;

    public WorkbenchScreen(WorkbenchMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
    }

    @Override
    protected void init() {
        super.init();
        assembleButton = Button.builder(
                        Component.translatable("gui.pcbuilder.assemble"),
                        b -> {
                            if (this.minecraft != null && this.minecraft.gameMode != null) {
                                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                            }
                        })
                .bounds(this.leftPos + 112, this.topPos + 56, 64, 20)
                .build();
        this.addRenderableWidget(assembleButton);
    }

    @Override
    public void tick() {
        super.tick();
        if (assembleButton != null) {
            assembleButton.active = this.menu.evaluate().ready();
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF3A3A3A);
        graphics.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, 0xFF222222);
        for (Slot slot : this.menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF555555);
        }

        WorkbenchMenu.Build b = this.menu.evaluate();
        Font font = this.font;
        graphics.drawString(font, Component.translatable("gui.pcbuilder.ram_count", b.sticks()).getString(), x + 8, y + 60, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("gui.pcbuilder.perf", b.score()).getString(), x + 8, y + 69, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("gui.pcbuilder.power", b.draw(), b.psuWatts()).getString(), x + 8, y + 78, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(b.statusKey()).getString(), x + 112, y + 80, statusColor(b.status()));
    }

    private static int statusColor(int status) {
        return switch (status) {
            case WorkbenchMenu.Build.OK -> 0xFF55FF55;
            case WorkbenchMenu.Build.EDGE -> 0xFFFFFF55;
            case WorkbenchMenu.Build.UNSTABLE -> 0xFFFF5555;
            default -> 0xFFAAAAAA;
        };
    }
}
