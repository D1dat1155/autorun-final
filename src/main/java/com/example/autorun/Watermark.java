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
        
        // Если игрок не загружен, HUD скрыт, ИЛИ кнопка в меню выключена — ничего не рисуем
        if (client.player == null || client.options.hudHidden || !AutoRunMod.isWatermarkEnabled) return;

        int fps = client.getCurrentFps();
        String text = "Gravity  |  " + fps + " FPS  |  Ping: 23 ms";

        int width = client.textRenderer.getWidth(text) + 30;
        int height = 18;
        
        int x = (client.getWindow().getScaledWidth() / 2) - (width / 2);
        int y = 10;

        drawContext.fill(x, y, x + width, y + height, 0x90000000);
        drawContext.fill(x + 6, y + 6, x + 12, y + 12, 0xFF55FF55);
        drawContext.drawTextWithShadow(client.textRenderer, Text.literal("Gravity"), x + 18, y + 5, 0xFF55FF55);
        drawContext.drawTextWithShadow(client.textRenderer, Text.literal(" | " + fps + " FPS | Ping: 23 ms"), x + 18 + client.textRenderer.getWidth("Gravity"), y + 5, 0xFFFFFF);
    }
}
