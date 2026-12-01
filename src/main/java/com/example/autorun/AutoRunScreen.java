package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;
    private boolean showColorPicker = false;

    public AutoRunScreen() { super(Text.literal("")); }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 450) / 2;
        int y = (this.height - 280) / 2;

        // Вкладки
        addTabButton("Combat", Tab.COMBAT, x + 5, y + 40);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 65);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 90);
        addTabButton("Targets", Tab.TARGETS, x + 5, y + 115);
        addTabButton("Misc", Tab.MISC, x + 5, y + 140);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 235);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cX"), button -> this.close())
                .dimensions(x + 420, y + 10, 20, 20).build());

        // Содержимое вкладки SETTINGS
        if (currentTab == Tab.SETTINGS) {
            // Ползунок прозрачности (Размытие)
            this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Размытие/Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Размытие/Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                @Override protected void applyValue() {}
            });

            // Кнопка вызова палитры
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Цвет меню..."), button -> {
                this.showColorPicker = !this.showColorPicker;
            }).dimensions(x + 120, y + 110, 200, 20).build());
        }
        else if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"), button -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; button.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> { 
            this.currentTab = tab; 
            this.showColorPicker = false;
            this.clearAndInit(); 
        }).dimensions(x, y, 90, 20).build());
    }

    // --- АЛГОРИТМ РИСОВАНИЯ ЗАКРУГЛЕННЫХ УГЛОВ ---
    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {
        int r = 6; // Радиус закругления
        // Центральные части
        context.fill(x + r, y, x + width - r, y + height, color);
        context.fill(x, y + r, x + r, y + height - r, color);
        context.fill(x + width - r, y + r, x + width, y + height - r, color);
        
        // Углы (рисуем пиксельные круги)
        for (int i = 0; i < r; i++) {
            int offset = r - i;
            context.fill(x + r - i, y + r - offset, x + r, y + r - offset + 1, color); // Верх-лево
            context.fill(x + width - r, y + r - offset, x + width - r + i, y + r - offset + 1, color); // Верх-право
            context.fill(x + r - i, y + height - r + offset - 1, x + r, y + height - r + offset, color); // Низ-лево
            context.fill(x + width - r, y + height - r + offset - 1, x + width - r + i, y + height - r + offset, color); // Низ-право
        }
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона игры
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int w = 450;
        int h = 280;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // Получаем цвет из настроек
        int r = (int)(AutoRunMod.menuRed * 255);
        int g = (int)(AutoRunMod.menuGreen * 255);
        int b = (int)(AutoRunMod.menuBlue * 255);
        int a = (int)(AutoRunMod.menuOpacity * 255);
        int bgColor = (a << 24) | (r << 16) | (g << 8) | b;

        // Рисуем ЗАКРУГЛЕННОЕ меню
        drawRoundedRect(context, x, y, w, h, bgColor);
        
        // Рисуем ЗАКРУГЛЕННУЮ левую панель
        drawRoundedRect(context, x, y, 100, h, 0xE50A0A0A);

        // Текст
        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6Gravity"), x + 15, y + 15, 0xFFFFFFFF);
        context.fill(x + 15, y + 30, x + 85, y + 31, 0xFF333333);

        String title = switch (currentTab) {
            case COMBAT -> "Combat"; case MOVEMENT -> "Movement"; case VISUALS -> "Visuals"; case TARGETS -> "Targets"; case MISC -> "Misc"; case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 120, y + 25, 0xFFFFFFFF);
        context.fill(x + 120, y + 40, x + w - 20, y + 41, 0xFF333333);

        if (currentTab == Tab.SETTINGS) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Настройки интерфейса"), x + 120, y + 50, 0xFFAAAAAA);
        }

        // --- ПАЛИТРА ЦВЕТОВ (ПОВЕРХ МЕНЮ) ---
        if (showColorPicker) {
            int px = x + 120;
            int py = y + 140;
            int pw = 200;
            int ph = 90;

            // Фон палитры (тоже закругленный)
            drawRoundedRect(context, px, py, pw, ph, 0xFF151515);

            context.drawTextWithShadow(this.textRenderer, Text.literal("Выберите цвет:"), px + 10, py + 10, 0xFFFFFFFF);

            // Квадратики цветов
            context.fill(px + 10, py + 30, px + 30, py + 50, 0xFFFF0000); // Красный
            context.fill(px + 40, py + 30, px + 60, py + 50, 0xFF00FF00); // Зеленый
            context.fill(px + 70, py + 30, px + 90, py + 50, 0xFF0000FF); // Синий
            context.fill(px + 100, py + 30, px + 120, py + 50, 0xFF8800FF); // Фиолетовый
            context.fill(px + 130, py + 30, px + 150, py + 50, 0xFFFFFFFF); // Белый
            context.fill(px + 160, py + 30, px + 180, py + 50, 0xFF1A1A1A); // Темный
        }

        super.render(context, mouseX, mouseY, delta);
    }

    // --- ОБРАБОТКА КЛИКОВ ПО ПАЛИТРЕ ---
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (showColorPicker && button == 0) {
            int x = (this.width - 450) / 2;
            int y = (this.height - 280) / 2;
            int px = x + 120;
            int py = y + 140;

            // Проверяем клики по квадратикам
            if (mouseX >= px + 10 && mouseX <= px + 30 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 0.0f; showColorPicker = false; return true;
            }
            if (mouseX >= px + 40 && mouseX <= px + 60 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 0.0f; showColorPicker = false; return true;
            }
            if (mouseX >= px + 70 && mouseX <= px + 90 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true;
            }
            if (mouseX >= px + 100 && mouseX <= px + 120 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.53f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true;
            }
            if (mouseX >= px + 130 && mouseX <= px + 150 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true;
            }
            if (mouseX >= px + 160 && mouseX <= px + 180 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.1f; AutoRunMod.menuGreen = 0.1f; AutoRunMod.menuBlue = 0.1f; showColorPicker = false; return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}
