package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    public AutoRunScreen() {
        super(Text.literal("My Mod"));
    }

    @Override
    protected void init() {
        int buttonWidth = 200;
        int buttonHeight = 20;
        int x = (this.width - buttonWidth) / 2;
        int y = this.height / 2;

        ButtonWidget toggleButton = ButtonWidget.builder(
                Text.literal("AutoRun: " + (AutoRunMod.autoRunEnabled ? "ON" : "OFF")),
                button -> {
                    AutoRunMod.autoRunEnabled = !AutoRunMod.autoRunEnabled;
                    button.setMessage(Text.literal("AutoRun: " + (AutoRunMod.autoRunEnabled ? "ON" : "OFF")));
                }
        ).dimensions(x, y, buttonWidth, buttonHeight).build();

        this.addDrawableChild(toggleButton);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
