package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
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
        float tickDelta = tickCounter.getTickDelta(true);
        
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isInvisible()) continue;

            Vec3d lerpedPos = player.getLerpedPos(tickDelta);
            Box box = player.getBoundingBox().offset(lerpedPos.subtract(player.getPos()));

            Vector4f pMin = project(box.minX, box.minY, box.minZ, matrix, mc);
            Vector4f pMax = project(box.maxX, box.maxY, box.maxZ, matrix, mc);

            if (pMin != null && pMax != null) {
                int x1 = (int) Math.min(pMin.x, pMax.x);
                int y1 = (int) Math.min(pMin.y, pMax.y);
                int x2 = (int) Math.max(pMin.x, pMax.x);
                int y2 = (int) Math.max(pMin.y, pMax.y);

                // Рисуем увеличенный 2D бокс (белый, чтобы было видно)
                if (AutoRunMod.espBox) {
                    context.drawBorder(x1, y1, x2 - x1, y2 - y1, 0xFFFFFFFF); 
                    context.drawBorder(x1 - 1, y1 - 1, x2 - x1 + 2, y2 - y1 + 2, 0xFF000000); // Обводка
                }
                
                if (AutoRunMod.espSkeleton) {
                    drawSkeleton(context, player, box, matrix, mc);
                }
            }
        }
    }

    private void drawSkeleton(DrawContext context, PlayerEntity player, Box box, Matrix4f matrix, MinecraftClient mc) {
        double x = (box.minX + box.maxX) / 2;
        double z = (box.minZ + box.maxZ) / 2;
        double headY = box.maxY - 0.2;
        double chestY = box.minY + (box.maxY - box.minY) * 0.6;
        double hipsY = box.minY + (box.maxY - box.minY) * 0.4;
        double legY = box.minY;
        
        Vector4f head = project(x, headY, z, matrix, mc);
        Vector4f chest = project(x, chestY, z, matrix, mc);
        Vector4f hips = project(x, hipsY, z, matrix, mc);
        Vector4f leftArm = project(box.minX, chestY, z, matrix, mc);
        Vector4f rightArm = project(box.maxX, chestY, z, matrix, mc);
        Vector4f leftLeg = project(x - 0.2, legY, z, matrix, mc);
        Vector4f rightLeg = project(x + 0.2, legY, z, matrix, mc);

        int color = 0xFF00FFFF;
        if (head != null && chest != null) drawLine(context, head, chest, color);
        if (chest != null && hips != null) drawLine(context, chest, hips, color);
        if (chest != null && leftArm != null) drawLine(context, chest, leftArm, color);
        if (chest != null && rightArm != null) drawLine(context, chest, rightArm, color);
        if (hips != null && leftLeg != null) drawLine(context, hips, leftLeg, color);
        if (hips != null && rightLeg != null) drawLine(context, hips, rightLeg, color);
    }

    private Vector4f project(double x, double y, double z, Matrix4f matrix, MinecraftClient mc) {
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        Vector4f pos = new Vector4f((float)(x - camPos.x), (float)(y - camPos.y), (float)(z - camPos.z), 1.0f);
        pos.mul(matrix);
        if (pos.w <= 0) return null;
        float screenX = (pos.x / pos.w) * 0.5f + 0.5f;
        float screenY = -(pos.y / pos.w) * 0.5f + 0.5f;
        return new Vector4f(screenX * mc.getWindow().getScaledWidth(), screenY * mc.getWindow().getScaledHeight(), 0, 1);
    }

    private void drawLine(DrawContext context, Vector4f p1, Vector4f p2, int color) {
        int x1 = (int) p1.x, y1 = (int) p1.y;
        int x2 = (int) p2.x, y2 = (int) p2.y;
        int dx = Math.abs(x2 - x1), dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1, sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            context.fill(x1, y1, x1 + 1, y1 + 1, color);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x1 += sx; }
            if (e2 < dx) { err += dx; y1 += sy; }
        }
    }
}
