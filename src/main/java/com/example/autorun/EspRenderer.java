package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class EspRenderer implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (!AutoRunMod.isEspEnabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        Matrix4f matrix = mc.gameRenderer.getBasicProjectionMatrix(mc.options.getFov().getValue());
        Vector4f pos = new Vector4f();
        float scale = mc.getWindow().getScaleFactor();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isInvisible()) continue;
            
            Vec3d target = player.getPos().add(0, player.getHeight() / 2, 0);
            Vec3d cam = mc.gameRenderer.getCamera().getPos();
            Vec3d diff = target.subtract(cam);
            
            // Проверка, находится ли игрок впереди
            Vec3d look = mc.player.getRotationVec(1.0f);
            if (diff.dotProduct(look) < 0) continue; // Сзади

            pos.set((float)diff.x, (float)diff.y, (float)diff.z, 1.0f);
            pos.mul(matrix);
            
            if (pos.w > 0) {
                float screenX = (pos.x / pos.w) * 0.5f + 0.5f;
                float screenY = -(pos.y / pos.w) * 0.5f + 0.5f;
                
                int x = (int)(screenX * mc.getWindow().getScaledWidth());
                int y = (int)(screenY * mc.getWindow().getScaledHeight());
                
                int w = 20;
                int h = 40;
                context.drawBorder(x - w/2, y - h/2, w, h, 0xFFFF0000);
                // Если нужен скелет или трассер, рисуем здесь (но 2D)
            }
        }
    }
}
