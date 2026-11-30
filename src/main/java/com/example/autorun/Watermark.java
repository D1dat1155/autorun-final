package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class Watermark implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int fps = client.getCurrentFps();
        String text = "Gravity | " + fps + " FPS";

        int x = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(text) - 10;
        int y = 10;

        drawContext.drawTextWithShadow(client.textRenderer, Text.literal(text), x, y, 0xFFFFFF);
    }
}
