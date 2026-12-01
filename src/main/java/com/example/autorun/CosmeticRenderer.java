package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public class CosmeticRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register((context) -> {
            if (!AutoRunMod.isChinaHatEnabled) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null || context.consumers() == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickDelta();

            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player && client.options.getPerspective().isFirstPerson()) continue;

                double x = MathHelper.lerp(tickDelta, player.prevX, player.getX()) - cameraPos.x;
                double y = MathHelper.lerp(tickDelta, player.prevY, player.getY()) - cameraPos.y + player.getHeight() + 0.05;
                double z = MathHelper.lerp(tickDelta, player.prevZ, player.getZ()) - cameraPos.z;

                matrices.push();
                matrices.translate(x, y, z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getBodyYaw()));

                // Рисуем конус и поля
                drawHat(matrices, context.consumers());

                matrices.pop();
            }
        });
    }

    private static void drawHat(MatrixStack matrices, VertexConsumerProvider consumers) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        // Цвет шляпы (Фиолетовый, как на скрине)
        float r = 0.6f, g = 0.2f, b = 1.0f, a = 0.8f;

        // 1. Рисуем конус (треугольники)
        buffer.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        int segments = 12; // Количество сегментов (чем больше, тем круглее)
        float height = 0.6f; // Высота конуса
        float radius = 0.4f; // Радиус основания

        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2 * Math.PI * i / segments);
            float angle2 = (float) (2 * Math.PI * (i + 1) / segments);

            float x1 = (float) (Math.cos(angle1) * radius);
            float z1 = (float) (Math.sin(angle1) * radius);
            float x2 = (float) (Math.cos(angle2) * radius);
            float z2 = (float) (Math.sin(angle2) * radius);

            // Вершина конуса (верхушка)
            buffer.vertex(matrix, 0, height, 0).color(r, g, b, a).next();
            // Точка на основании
            buffer.vertex(matrix, x1, 0, z1).color(r, g, b, a).next();
            // Следующая точка на основании
            buffer.vertex(matrix, x2, 0, z2).color(r, g, b, a).next();
        }
        tessellator.draw();

        // 2. Рисуем поля (плоское кольцо)
        buffer.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        float fieldRadius = 0.55f; // Радиус полей
        float fieldHeight = -0.02f; // Чуть ниже конуса

        for (int i = 0; i <= segments; i++) {
            float angle = (float) (2 * Math.PI * i / segments);
            float x = (float) (Math.cos(angle) * fieldRadius);
            float z = (float) (Math.sin(angle) * fieldRadius);
            float innerX = (float) (Math.cos(angle) * radius);
            float innerZ = (float) (Math.sin(angle) * radius);

            // Внешняя точка
            buffer.vertex(matrix, x, fieldHeight, z).color(r, g, b, a).next();
            // Внутренняя точка
            buffer.vertex(matrix, innerX, fieldHeight, innerZ).color(r, g, b, a).next();
        }
        tessellator.draw();
    }
}
