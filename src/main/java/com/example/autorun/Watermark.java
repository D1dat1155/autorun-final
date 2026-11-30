package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

public class Watermark implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        String text = "Gravity | 570 FPS"; // Пока без реального FPS, чтобы точно собралось

        int x = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(text) - 10;
        int y = 10;

        drawContext.drawTextWithShadow(client.textRenderer, Text.literal(text), x, y, 0xFFFFFF);
    }
}
