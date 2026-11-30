package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { RENDER, PLAYER, MISC, ESP, AIRLIST, VISUALS, JOKES, SETTINGS }
    private Tab currentTab = Tab.RENDER;
    public static float menuScale = 1.0f;
    public static int blurRadius = 7;

    public AutoRunScreen() { super(Text.literal("")); }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        addTabButton("Render", Tab.RENDER, x + 5, y + 30);
        addTabButton("Player", Tab.PLAYER, x + 5, y + 55);
        addTabButton("Misc", Tab.MISC, x + 5, y + 80);
        addTabButton("ESP", Tab.ESP, x + 5, y + 105);
        addTabButton("AirList", Tab.AIRLIST, x + 5, y + 130);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 155);
        addTabButton("Jokes", Tab.JOKES, x + 5, y + 180);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 205);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§6X"), button -> this.close())
                .dimensions(x + 365, y + 10, 25, 20).build());

        if (currentTab == Tab.SETTINGS) {
            this.addDrawableChild(new SliderWidget(x + 100, y + 60, 200, 20, Text.literal("Blur: " + blurRadius), blurRadius / 18.0) {
                @Override protected void updateMessage() { blurRadius = (int)(this.value * 18); this.setMessage(Text.literal("Blur: " + blurRadius)); }
                @Override protected void applyValue() {}
            });
            this.addDrawableChild(new SliderWidget(x + 100, y + 100, 200, 20, Text.literal("Scale: " + (int)(menuScale * 100) + "%"), menuScale) {
                @Override protected void updateMessage() { menuScale = (float) this.value; this.setMessage(Text.literal("Scale: " + (int)(menuScale * 100) + "%")); }
                @Override protected void applyValue() {}
            });
        }
        else if (currentTab == Tab.AIRLIST) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"), button -> {
                AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled; button.setMessage(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"));
            }).dimensions(x + 90, y + 60, 120, 20).build());
        }
        else if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), button -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled; button.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }).dimensions(x + 90, y + 70, 140, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), button -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled; button.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }).dimensions(x + 90, y + 100, 140, 20).build());
        }
        else if (currentTab == Tab.JOKES) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isJumpscareEnabled ? "§aJumpscare: ON" : "§cJumpscare: OFF"), button -> {
                AutoRunMod.isJumpscareEnabled = !AutoRunMod.isJumpscareEnabled; button.setMessage(Text.literal(AutoRunMod.isJumpscareEnabled ? "§aJumpscare: ON" : "§cJumpscare: OFF"));
            }).dimensions(x + 90, y + 60, 140, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§cTRIGGER"), button -> {
                if (AutoRunMod.isJumpscareEnabled) AutoRunMod.triggerJumpscare = true;
            }).dimensions(x + 90, y + 100, 140, 20).build());
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> { this.currentTab = tab; this.clearAndInit(); }).dimensions(x, y, 70, 20).build());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);
        int menuWidth = (int)(400 * menuScale);
        int menuHeight = (int)(260 * menuScale);
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        context.fillGradient(x, y, x + menuWidth, y + menuHeight, 0xE5101010, 0xE5080808);
        context.fill(x, y, x + 80, y + menuHeight, 0xE5151515);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§6Ware Client"), x + 10, y + 10, 0xFFFFFFFF);

        String title = switch (currentTab) {
            case RENDER -> "Render"; case SETTINGS -> "Settings"; case AIRLIST -> "AirList"; case VISUALS -> "Visuals"; case JOKES -> "Jokes"; default -> "Module";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 90, y + 15, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
