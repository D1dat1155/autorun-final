package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter; // <-- правильный импорт
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class AirListRenderer implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) { // <-- RenderTickCounter
        if (!AutoRunMod.isAirListEnabled) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        int x = 10;
        int y = 10;

        drawContext.drawTextWithShadow(mc.textRenderer, Text.literal("§6§lAirList"), x, y, 0xFFFFFFFF);
        y += 12;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (!player.isOnGround() && !player.isTouchingWater()) {
                String name = player.getName().getString();
                drawContext.drawTextWithShadow(mc.textRenderer, Text.literal("§7" + name), x, y, 0xFFFFFFFF);
                y += 10;
            }
        }
    }
}
