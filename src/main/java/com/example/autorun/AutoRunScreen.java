package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;
    
    // Флаг для открытия палитры цветов
    private boolean showColorPicker = false;

    public AutoRunScreen() { super(Text.literal("")); }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 450) / 2;
        int y = (this.height - 280) / 2;

        addTabButton("Combat", Tab.COMBAT, x + 5, y + 40);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 65);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 90);
        addTabButton("Targets", Tab.TARGETS, x + 5, y + 115);
        addTabButton("Misc", Tab.MISC, x + 5, y + 140);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 235);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cX"), button -> this.close())
                .dimensions(x + 425, y + 10, 20, 20).build());

        // --- ВКЛАДКА SETTINGS ---
        if (currentTab == Tab.SETTINGS) {
            
            // Кнопка "Размытие" (Прозрачность)
            this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                @Override protected void applyValue() {}
            });

            // КНОПКА ОТКРЫТИЯ ПАЛИТРЫ ЦВЕТОВ
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Цвет меню..."), button -> {
                this.showColorPicker = !this.showColorPicker; // Переключаем палитру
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
            this.showColorPicker = false; // Закрываем палитру при смене вкладки
            this.clearAndInit(); 
        }).dimensions(x, y, 90, 20).build());
    }

    // --- МЕТОДЫ ДЛЯ РИСОВАНИЯ ЗАКРУГЛЕННЫХ УГЛОВ ---
    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x + 2, y, x + width - 2, y + height, color);
        context.fill(x, y + 2, x + width, y + height - 2, color);
    }

    private void drawRoundedBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x + 2, y, x + width - 2, y + 1, color); // Верх
        context.fill(x + 2, y + height - 1, x + width - 2, y + height, color); // Низ
        context.fill(x, y + 2, x + 1, y + height - 2, color); // Лево
        context.fill(x + width - 1, y + 2, x + width, y + height - 2, color); // Право
        // Углы
        context.fill(x + 1, y + 1, x + 2, y + 2, color);
        context.fill(x + width - 2, y + 1, x + width - 1, y + 2, color);
        context.fill(x + 1, y + height - 2, x + 2, y + height - 1, color);
        context.fill(x + width - 2, y + height - 2, x + width - 1, y + height - 1, color);
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int w = 450;
        int h = 280;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // Цвет из настроек
        int r = (int)(AutoRunMod.menuRed * 255);
        int g = (int)(AutoRunMod.menuGreen * 255);
        int b = (int)(AutoRunMod.menuBlue * 255);
        int a = (int)(AutoRunMod.menuOpacity * 255);
        int bgColor = (a << 24) | (r << 16) | (g << 8) | b;

        // --- РИСУЕМ ЗАКРУГЛЕННОЕ МЕНЮ ---
        drawRoundedRect(context, x, y, w, h, bgColor);
        drawRoundedBorder(context, x, y, w, h, 0xFF333333);

        // Левая панель (тоже закругляем)
        drawRoundedRect(context, x, y, 100, h, 0xE50A0A0A);
        drawRoundedBorder(context, x, y, 100, h, 0xFF222222);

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

        // --- РИСУЕМ ПАЛИТРУ ЦВЕТОВ (ПОВЕРХ МЕНЮ) ---
        if (showColorPicker) {
            int px = x + 120;
            int py = y + 140;
            int pw = 200;
            int ph = 100;

            // Фон палитры (тоже закругленный)
            drawRoundedRect(context, px, py, pw, ph, 0xFF151515);
            drawRoundedBorder(context, px, py, pw, ph, 0xFF555555);

            context.drawTextWithShadow(this.textRenderer, Text.literal("Выберите цвет:"), px + 10, py + 10, 0xFFFFFFFF);

            // Рисуем квадратики с цветами
            // Красный
            context.fill(px + 10, py + 30, px + 30, py + 50, 0xFFFF0000);
            // Зеленый
            context.fill(px + 40, py + 30, px + 60, py + 50, 0xFF00FF00);
            // Синий
            context.fill(px + 70, py + 30, px + 90, py + 50, 0xFF0000FF);
            // Фиолетовый (по умолчанию)
            context.fill(px + 100, py + 30, px + 120, py + 50, 0xFF8800FF);
            // Белый
            context.fill(px + 130, py + 30, px + 150, py + 50, 0xFFFFFFFF);
            // Черный/Темный
            context.fill(px + 160, py + 30, px + 180, py + 50, 0xFF1A1A1A);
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

            // Проверяем, попал ли клик в квадратики (размер 20х20)
            if (mouseX >= px + 10 && mouseX <= px + 30 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 0.0f; // Красный
                showColorPicker = false; return true;
            }
            if (mouseX >= px + 40 && mouseX <= px + 60 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 0.0f; // Зеленый
                showColorPicker = false; return true;
            }
            if (mouseX >= px + 70 && mouseX <= px + 90 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; // Синий
                showColorPicker = false; return true;
            }
            if (mouseX >= px + 100 && mouseX <= px + 120 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.53f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; // Фиолетовый
                showColorPicker = false; return true;
            }
            if (mouseX >= px + 130 && mouseX <= px + 150 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 1.0f; // Белый
                showColorPicker = false; return true;
            }
            if (mouseX >= px + 160 && mouseX <= px + 180 && mouseY >= py + 30 && mouseY <= py + 50) {
                AutoRunMod.menuRed = 0.1f; AutoRunMod.menuGreen = 0.1f; AutoRunMod.menuBlue = 0.1f; // Темный
                showColorPicker = false; return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}
