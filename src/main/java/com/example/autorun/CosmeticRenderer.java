package com.example.autorun;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader; // Это ключевой импорт
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class CosmeticRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register((context) -> {
            if (!AutoRunMod.isChinaHatEnabled) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickDelta(); 

            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player && client.options.getPerspective().isFirstPerson()) {
                    continue;
                }

                double x = MathHelper.lerp(tickDelta, player.prevX, player.getX()) - cameraPos.x;
                double y = MathHelper.lerp(tickDelta, player.prevY, player.getY()) - cameraPos.y + player.getHeight() + 0.05;
                double z = MathHelper.lerp(tickDelta, player.prevZ, player.getZ()) - cameraPos.z;

                matrices.push();
                matrices.translate(x, y, z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getBodyYaw()));

                drawHat(matrices);

                matrices.pop();
            }
        });
    }

    private static void drawHat(MatrixStack matrices) {
        float r = 0.6f, g = 0.2f, b = 1.0f, a = 0.8f;
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        int segments = 12;
        float height = 0.6f;
        float radius = 0.4f;

        // 1. Рисуем конус (треугольники)
        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2 * Math.PI * i / segments);
            float angle2 = (float) (2 * Math.PI * (i + 1) / segments);

            float x1 = (float) (Math.cos(angle1) * radius);
            float z1 = (float) (Math.sin(angle1) * radius);
            float x2 = (float) (Math.cos(angle2) * radius);
            float z2 = (float) (Math.sin(angle2) * radius);

            buffer.vertex(matrix, 0, height, 0).color(r, g, b, a);
            buffer.vertex(matrix, x1, 0, z1).color(r, g, b, a);
            buffer.vertex(matrix, x2, 0, z2).color(r, g, b, a);
        }

        // 2. Рисуем поля (плоское кольцо)
        float fieldRadius = 0.55f;
        float fieldHeight = -0.02f;

        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2 * Math.PI * i / segments);
            float angle2 = (float) (2 * Math.PI * (i + 1) / segments);

            float x1 = (float) (Math.cos(angle1) * fieldRadius);
            float z1 = (float) (Math.sin(angle1) * fieldRadius);
            float x2 = (float) (Math.cos(angle2) * fieldRadius);
            float z2 = (float) (Math.sin(angle2) * fieldRadius);
            
            float innerX1 = (float) (Math.cos(angle1) * radius);
            float innerZ1 = (float) (Math.sin(angle1) * radius);
            float innerX2 = (float) (Math.cos(angle2) * radius);
            float innerZ2 = (float) (Math.sin(angle2) * radius);

            buffer.vertex(matrix, x1, fieldHeight, z1).color(r, g, b, a);
            buffer.vertex(matrix, innerX1, fieldHeight, innerZ1).color(r, g, b, a);
            buffer.vertex(matrix, x2, fieldHeight, z2).color(r, g, b, a);
            
            buffer.vertex(matrix, x2, fieldHeight, z2).color(r, g, b, a);
            buffer.vertex(matrix, innerX1, fieldHeight, innerZ1).color(r, g, b, a);
            buffer.vertex(matrix, innerX2, fieldHeight, innerZ2).color(r, g, b, a);
        }

        // Отрисовка буфера
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferUploader.drawWithShader(buffer.buildOrThrow()); 
    }
}
