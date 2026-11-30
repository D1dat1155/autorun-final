package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public class EspRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!AutoRunMod.isEspEnabled) return;
            
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickDelta();

            // Настройка рендера (отключаем глубину, чтобы видеть сквозь стены)
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            RenderSystem.setShaderColor(1, 1, 1, 1);

            Tessellator tessellator = RenderSystem.renderThreadTesselator();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            
            matrices.push();
            matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z); // Смещаем мир относительно камеры

            Matrix4f matrix = matrices.peek().getPositionMatrix();

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player) continue;

                Vec3d lerpedPos = player.getLerpedPos(tickDelta);
                Box box = player.getBoundingBox().offset(lerpedPos.subtract(player.getPos()));

                // 1. РИСУЕМ 3D БОКС
                if (AutoRunMod.espBox) {
                    drawBox(buffer, matrix, box, 1.0f, 0.0f, 0.0f, 0.8f); // Красный бокс
                }

                // 2. РИСУЕМ ТРАССЕР (Линию от камеры к игроку)
                if (AutoRunMod.espTracer) {
                    Vec3d start = new Vec3d(0, 0, 0); // Начало координат камеры (после смещения)
                    Vec3d end = box.getCenter();
                    buffer.vertex(matrix, (float)start.x, (float)start.y, (float)start.z).color(0, 1, 0, 1.0f); // Зеленая линия
                    buffer.vertex(matrix, (float)end.x, (float)end.y, (float)end.z).color(0, 1, 0, 1.0f);
                }
            }
            
            matrices.pop();
            
            // Завершаем и рисуем
            BufferRenderer.drawWithGlobalProgram(buffer.end());
            
            // Возвращаем настройки обратно
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_BLEND);
        });
    }

    private static void drawBox(BufferBuilder buffer, Matrix4f matrix, Box box, float r, float g, float b, float a) {
        float minX = (float) box.minX, minY = (float) box.minY, minZ = (float) box.minZ;
        float maxX = (float) box.maxX, maxY = (float) box.maxY, maxZ = (float) box.maxZ;

        // Нижняя грань
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);

        // Верхняя грань
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);

        // Вертикальные линии
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
    }
                      }
