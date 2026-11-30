package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    public AutoRunScreen() {
        super(Text.literal("My Custom Mod (Ware Base)"));
    }

    @Override
    protected void init() {
        int buttonWidth = 200;
        int buttonHeight = 20;
        int x = (this.width - buttonWidth) / 2;
        int startY = this.height / 2 - 70; // Начинаем чуть выше центра

        // 1. Автобег
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("AutoRun: " + (AutoRunMod.autoRunEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.autoRunEnabled = !AutoRunMod.autoRunEnabled;
                    button.setMessage(Text.literal("AutoRun: " + (AutoRunMod.autoRunEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, startY, buttonWidth, buttonHeight).build());

        // 2. ESP
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("ESP: " + (AutoRunMod.isEspEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.isEspEnabled = !AutoRunMod.isEspEnabled;
                    button.setMessage(Text.literal("ESP: " + (AutoRunMod.isEspEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, startY + 25, buttonWidth, buttonHeight).build());

        // 3. Аимбот
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("AimBot: " + (AutoRunMod.isAimBotEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.isAimBotEnabled = !AutoRunMod.isAimBotEnabled;
                    button.setMessage(Text.literal("AimBot: " + (AutoRunMod.isAimBotEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, startY + 50, buttonWidth, buttonHeight).build());

        // 4. Ватермарка
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Watermark: " + (AutoRunMod.isWatermarkEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled;
                    button.setMessage(Text.literal("Watermark: " + (AutoRunMod.isWatermarkEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, startY + 75, buttonWidth, buttonHeight).build());

        // 5. AirList
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("AirList: " + (AutoRunMod.isAirListEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled;
                    button.setMessage(Text.literal("AirList: " + (AutoRunMod.isAirListEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, startY + 100, buttonWidth, buttonHeight).build());

        // 6. China Hat
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("China Hat: " + (AutoRunMod.isChinaHatEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled;
                    button.setMessage(Text.literal("China Hat: " + (AutoRunMod.isChinaHatEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, startY + 125, buttonWidth, buttonHeight).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Рисуем фон (чтобы не было видно чата/кнопок лаунчера)
        this.renderBackground(context, mouseX, mouseY, delta);
        
        // Заголовок меню
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        
        // Рисуем кнопки
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
