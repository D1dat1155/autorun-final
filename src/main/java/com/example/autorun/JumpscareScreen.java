package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class JumpscareScreen extends Screen {
    private int ticks = 0;

    public JumpscareScreen() {
        super(Text.literal(""));
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (ticks > 20) { // Через 1 секунду закрывается
            this.close();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Черный экран
        context.fill(0, 0, this.width, this.height, 0xFF000000);
        // Текст по центру
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§4§lБУ!"), this.width / 2, this.height / 2, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
