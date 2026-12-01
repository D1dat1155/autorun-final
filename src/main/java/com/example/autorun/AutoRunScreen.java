package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;

    public AutoRunScreen() { super(Text.literal("")); }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 450) / 2;
        int y = (this.height - 280) / 2;

        // Левая панель
        addTabButton("Combat", Tab.COMBAT, x + 5, y + 40);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 65);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 90);
        addTabButton("Targets", Tab.TARGETS, x + 5, y + 115);
        addTabButton("Misc", Tab.MISC, x + 5, y + 140);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 235); // Кнопка сеттинга внизу

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cX"), button -> this.close())
                .dimensions(x + 425, y + 10, 20, 20).build());

        // --- СОДЕРЖИМОЕ ВКЛАДКИ SETTINGS ---
        if (currentTab == Tab.SETTINGS) {
            
            // Ползунок Красного
            this.addDrawableChild(new SliderWidget(x + 120, y + 70, 150, 20, Text.literal("Red: " + (int)(AutoRunMod.menuRed * 255)), AutoRunMod.menuRed) {
                @Override protected void updateMessage() { AutoRunMod.menuRed = (float)this.value; this.setMessage(Text.literal("Red: " + (int)(AutoRunMod.menuRed * 255))); }
                @Override protected void applyValue() {}
            });

            // Ползунок Зеленого
            this.addDrawableChild(new SliderWidget(x + 120, y + 100, 150, 20, Text.literal("Green: " + (int)(AutoRunMod.menuGreen * 255)), AutoRunMod.menuGreen) {
                @Override protected void updateMessage() { AutoRunMod.menuGreen = (float)this.value; this.setMessage(Text.literal("Green: " + (int)(AutoRunMod.menuGreen * 255))); }
                @Override protected void applyValue() {}
            });

            // Ползунок Синего
            this.addDrawableChild(new SliderWidget(x + 120, y + 130, 150, 20, Text.literal("Blue: " + (int)(AutoRunMod.menuBlue * 255)), AutoRunMod.menuBlue) {
                @Override protected void updateMessage() { AutoRunMod.menuBlue = (float)this.value; this.setMessage(Text.literal("Blue: " + (int)(AutoRunMod.menuBlue * 255))); }
                @Override protected void applyValue() {}
            });

            // Ползунок Прозрачности (Размытия)
            this.addDrawableChild(new SliderWidget(x + 120, y + 170, 150, 20, Text.literal("Opacity: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Opacity: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                @Override protected void applyValue() {}
            });
            
            // Кнопка сброса цвета
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Colors"), button -> {
                AutoRunMod.menuRed = 0.1f; AutoRunMod.menuGreen = 0.1f; AutoRunMod.menuBlue = 0.1f; AutoRunMod.menuOpacity = 0.85f;
                this.clearAndInit(); // Перезагружаем экран для обновления ползунков
            }).dimensions(x + 120, y + 210, 150, 20).build());
        }
        // Заглушки для других вкладок (чтобы кнопки были на месте)
        else if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"), button -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; button.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> { this.currentTab = tab; this.clearAndInit(); }).dimensions(x, y, 90, 20).build());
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

        // --- ПРИМЕНЯЕМ ЦВЕТ ИЗ НАСТРОЕК ---
        int r = (int)(AutoRunMod.menuRed * 255);
        int g = (int)(AutoRunMod.menuGreen * 255);
        int b = (int)(AutoRunMod.menuBlue * 255);
        int a = (int)(AutoRunMod.menuOpacity * 255);
        int customBgColor = (a << 24) | (r << 16) | (g << 8) | b;

        // Фон меню (теперь он зависит от настроек)
        context.fill(x, y, x + w, y + h, customBgColor);
        context.drawBorder(x, y, w, h, 0xFF333333); // Рамка

        // Левая панель (остается всегда темной, как на скрине)
        context.fill(x, y, x + 100, y + h, 0xE50A0A0A);
        context.drawBorder(x, y, 100, h, 0xFF222222);

        // Логотип
        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6WARE"), x + 15, y + 15, 0xFFFFFFFF);
        context.fill(x + 15, y + 30, x + 85, y + 31, 0xFF333333);

        // Заголовок текущей вкладки
        String title = switch (currentTab) {
            case COMBAT -> "Combat"; 
            case MOVEMENT -> "Movement"; 
            case VISUALS -> "Visuals"; 
            case TARGETS -> "Targets"; 
            case MISC -> "Misc"; 
            case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 120, y + 25, 0xFFFFFFFF);
        context.fill(x + 120, y + 40, x + w - 20, y + 41, 0xFF333333); // Линия под заголовком

        // Подсказки для вкладки Settings
        if (currentTab == Tab.SETTINGS) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Menu Customization"), x + 120, y + 50, 0xFFAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
