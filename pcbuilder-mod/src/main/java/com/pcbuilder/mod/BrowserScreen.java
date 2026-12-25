package com.pcbuilder.mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public class BrowserScreen extends Screen implements MenuAccess<BrowserMenu> {
    private static final int W = 300, H = 200;
    private final BrowserMenu menu;
    private EditBox address;
    private Button open;
    private int left, top;
    private String page = "";

    public BrowserScreen(BrowserMenu menu, Inventory inv, Component title) {
        super(title);
        this.menu = menu;
    }

    @Override
    public BrowserMenu getMenu() {
        return menu;
    }

    @Override
    protected void init() {
        this.left = (this.width - W) / 2;
        this.top = (this.height - H) / 2;
        this.address = new EditBox(this.font, left + 10, top + 24, W - 90, 16, Component.literal("Адрес"));
        this.address.setMaxLength(100);
        this.addRenderableWidget(address);
        this.open = Button.builder(Component.literal("Открыть"), b -> page = pageFor(address.getValue()))
                .bounds(left + W - 76, top + 22, 66, 20)
                .build();
        this.addRenderableWidget(open);
        this.setInitialFocus(address);
    }

    @Override
    public void tick() {
        if (open != null) {
            open.active = menu.status() == BrowserMenu.ONLINE;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(left, top, left + W, top + H, 0xFF1E2630);
        g.fill(left + 4, top + 4, left + W - 4, top + 18, 0xFF2C3846);
        super.render(g, mouseX, mouseY, partialTick);

        g.drawString(this.font, this.title.getString(), left + 10, top + 8, 0xFFFFFF);

        int status = menu.status();
        String text = switch (status) {
            case BrowserMenu.NO_MONITOR -> "Монитор не подключён к ПК";
            case BrowserMenu.PC_OFF -> "ПК выключен: нажмите ПКМ по ПК";
            case BrowserMenu.NO_NETWORK -> "Нет сети";
            default -> "Сеть подключена";
        };
        int color = status == BrowserMenu.ONLINE ? 0xFF55FF55 : 0xFFFF6666;
        g.drawString(this.font, text, left + 10, top + 46, color);

        if (status == BrowserMenu.ONLINE) {
            int y = top + 70;
            for (String line : page.split("\n")) {
                g.drawString(this.font, line, left + 10, y, 0xFFFFFF);
                y += 12;
            }
        }
    }

    private static String pageFor(String query) {
        String s = query.trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty()) return "Введите адрес или запрос и нажмите «Открыть»";
        if (s.contains("minecraft")) return "Minecraft: новости, гайды и моды.\nДемо-страница, текст придуман для игры.";
        if (s.contains("pc") || s.contains("пк") || s.contains("сбор")) {
            return "Советы по сборке ПК:\nберите блок питания с запасом 20%.\nДля мощного процессора нужен кулер.";
        }
        if (s.contains("погода")) return "Погода: солнечно, +12 °C (демо).";
        return "Сайт не найден: " + query.trim();
    }
}
