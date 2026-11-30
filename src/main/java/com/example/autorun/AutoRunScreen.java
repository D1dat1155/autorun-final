package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;
    private float menuScale = 1.0f;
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

        if (currentTab == Tab.MOVEMENT) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"), button -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; button.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
        } 
        else if (currentTab == Tab.MISC) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"), button -> {
                AutoRunMod.isFlyEnabled = !AutoRunMod.isFlyEnabled; button.setMessage(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"), button -> {
                AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled; button.setMessage(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"));
            }).dimensions(x + 120, y + 90, 150, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§cTRIGGER JUMPSCARE"), button -> {
                AutoRunMod.triggerJumpscare = true;
            }).dimensions(x + 120, y + 120, 150, 20).build());
        }
        else if (currentTab == Tab.TARGETS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"), button -> {
                AutoRunMod.isEspEnabled = !AutoRunMod.isEspEnabled; button.setMessage(Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
        }
        else if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), button -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled; button.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), button -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled; button.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }).dimensions(x + 120, y + 90, 150, 20).build());
        }
        else if (currentTab == Tab.SETTINGS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(isRussian ? "Язык: Русский" : "Language: English"), button -> {
                isRussian = !isRussian; button.setMessage(Text.literal(isRussian ? "Язык: Русский" : "Language: English"));
            }).dimensions(x + 120, y + 60, 150, 20).build());
            this.addDrawableChild(new SliderWidget(x + 120, y + 150, 150, 20, Text.literal("Масштаб: " + (int)(menuScale * 100) + "%"), menuScale) {
                @Override protected void updateMessage() { menuScale = (float) this.value; this.setMessage(Text.literal("Масштаб: " + (int)(menuScale * 100) + "%")); }
                @Override protected void applyValue() {}
            });
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> { this.currentTab = tab; this.clearAndInit(); }).dimensions(x, y, 90, 20).build());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int w = (int)(450 * menuScale);
        int h = (int)(280 * menuScale);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        context.fillGradient(x, y, x + w, y + h, 0xE5151515, 0xE5101010);
        context.drawBorder(x, y, w, h, 0xFF333333);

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
            context.drawTextWithShadow(this.textRenderer, Text.literal("Интерфейс"), x + 120, y + 48, 0xFF888888);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
                             }
