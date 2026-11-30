package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;
    private boolean isRussian = true;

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

        if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"), button -> {
                AutoRunMod.isAimBotEnabled = !AutoRunMod.isAimBotEnabled; button.setMessage(Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());

            this.addDrawableChild(new SliderWidget(x + 120, y + 90, 150, 20, Text.literal("Range: " + AutoRunMod.aimBotRange), AutoRunMod.aimBotRange / 10.0) {
                @Override protected void updateMessage() { AutoRunMod.aimBotRange = (float)(this.value * 10.0); this.setMessage(Text.literal("Range: " + String.format("%.1f", AutoRunMod.aimBotRange))); }
                @Override protected void applyValue() {}
            });

            this.addDrawableChild(new SliderWidget(x + 120, y + 120, 150, 20, Text.literal("Speed: " + AutoRunMod.aimBotSpeed), AutoRunMod.aimBotSpeed) {
                @Override protected void updateMessage() { AutoRunMod.aimBotSpeed = (float)this.value; this.setMessage(Text.literal("Speed: " + String.format("%.2f", AutoRunMod.aimBotSpeed))); }
                @Override protected void applyValue() {}
            });
        }
        else if (currentTab == Tab.SETTINGS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(isRussian ? "Язык: Русский" : "Language: English"), button -> {
                isRussian = !isRussian; button.setMessage(Text.literal(isRussian ? "Язык: Русский" : "Language: English"));
            }).dimensions(x + 120, y + 60, 150, 20).build());

            // Настройка цвета меню (ползунки RGB)
            this.addDrawableChild(new SliderWidget(x + 120, y + 100, 150, 20, Text.literal("Red: " + (int)(AutoRunMod.menuRed * 255)), AutoRunMod.menuRed) {
                @Override protected void updateMessage() { AutoRunMod.menuRed = (float)this.value; this.setMessage(Text.literal("Red: " + (int)(AutoRunMod.menuRed * 255))); }
                @Override protected void applyValue() {}
            });
            this.addDrawableChild(new SliderWidget(x + 120, y + 125, 150, 20, Text.literal("Green: " + (int)(AutoRunMod.menuGreen * 255)), AutoRunMod.menuGreen) {
                @Override protected void updateMessage() { AutoRunMod.menuGreen = (float)this.value; this.setMessage(Text.literal("Green: " + (int)(AutoRunMod.menuGreen * 255))); }
                @Override protected void applyValue() {}
            });
            this.addDrawableChild(new SliderWidget(x + 120, y + 150, 150, 20, Text.literal("Blue: " + (int)(AutoRunMod.menuBlue * 255)), AutoRunMod.menuBlue) {
                @Override protected void updateMessage() { AutoRunMod.menuBlue = (float)this.value; this.setMessage(Text.literal("Blue: " + (int)(AutoRunMod.menuBlue * 255))); }
                @Override protected void applyValue() {}
            });

            // "Размытие" (на самом деле прозрачность фона)
            this.addDrawableChild(new SliderWidget(x + 120, y + 180, 150, 20, Text.literal("Blur: " + (int)(AutoRunMod.blurRadius * 100) + "%"), AutoRunMod.blurRadius) {
                @Override protected void updateMessage() { AutoRunMod.blurRadius = (float)this.value; this.setMessage(Text.literal("Blur: " + (int)(AutoRunMod.blurRadius * 100) + "%")); }
                @Override protected void applyValue() {}
            });
        }
        // ... (Другие вкладки: Movement, Visuals, Targets, Misc - можно добавить по аналогии)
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

        // Цвет меню с учетом настроек
        int r = (int)(AutoRunMod.menuRed * 255);
        int g = (int)(AutoRunMod.menuGreen * 255);
        int b = (int)(AutoRunMod.menuBlue * 255);
        int bgColor = (0xE5 << 24) | (r << 16) | (g << 8) | b; // Прозрачность E5

        context.fill(x, y, x + w, y + h, bgColor);
        context.drawBorder(x, y, w, h, 0xFF333333);

        // Левая панель
        context.fill(x, y, x + 100, y + h, 0xE50A0A0A);
        context.drawBorder(x, y, 100, h, 0xFF222222);

        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6WARE"), x + 15, y + 15, 0xFFFFFFFF);
        context.fill(x + 15, y + 30, x + 85, y + 31, 0xFF333333);

        String title = switch (currentTab) {
            case COMBAT -> "Combat"; case MOVEMENT -> "Movement"; case VISUALS -> "Visuals"; case TARGETS -> "Targets"; case MISC -> "Misc"; case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 120, y + 25, 0xFFFFFFFF);
        context.fill(x + 120, y + 40, x + w - 20, y + 41, 0xFF333333);

        if (currentTab == Tab.SETTINGS) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Интерфейс и Цвет"), x + 120, y + 48, 0xFF888888);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
            }
