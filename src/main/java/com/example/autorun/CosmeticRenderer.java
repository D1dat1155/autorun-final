package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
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

            // Получаем провайдер вершин из контекста — это правильный способ для Fabric
            VertexConsumerProvider consumers = context.consumers();
            if (consumers == null) return;

            for (PlayerEntity player : client.world.getPlayers()) {
                // Шляпа видна всем, включая тебя в режиме от 3-го лица
                if (player == client.player && client.options.getPerspective().isFirstPerson()) {
                    continue;
                }

                double x = MathHelper.lerp(tickDelta, player.prevX, player.getX()) - cameraPos.x;
                double y = MathHelper.lerp(tickDelta, player.prevY, player.getY()) - cameraPos.y + player.getHeight() + 0.05;
                double z = MathHelper.lerp(tickDelta, player.prevZ, player.getZ()) - cameraPos.z;

                matrices.push();
                matrices.translate(x, y, z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getBodyYaw()));

                // Рисуем шляпу, передавая ей провайдер вершин
                drawHat(matrices, consumers);

                matrices.pop();
            }
        });
    }

    private static void drawHat(MatrixStack matrices, VertexConsumerProvider consumers) {
        // Цвет шляпы (Фиолетовый, как на скрине)
        float r = 0.6f, g = 0.2f, b = 1.0f, a = 0.8f;
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        // Используем RenderLayer, который поддерживает цветные вершины
        VertexConsumer consumer = consumers.getBuffer(RenderLayer.getDebugFilledBox());

        int segments = 12; // Количество сегментов
        float height = 0.6f; // Высота конуса
        float radius = 0.4f;  // Радиус основания

        // 1. Рисуем конус (треугольники)
        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2 * Math.PI * i / segments);
            float angle2 = (float) (2 * Math.PI * (i + 1) / segments);

            float x1 = (float) (Math.cos(angle1) * radius);
            float z1 = (float) (Math.sin(angle1) * radius);
            float x2 = (float) (Math.cos(angle2) * radius);
            float z2 = (float) (Math.sin(angle2) * radius);

            // Вершина конуса (верхушка)
            consumer.vertex(matrix, 0, height, 0).color(r, g, b, a);
            // Точка на основании
            consumer.vertex(matrix, x1, 0, z1).color(r, g, b, a);
            // Следующая точка на основании
            consumer.vertex(matrix, x2, 0, z2).color(r, g, b, a);
        }

        // 2. Рисуем поля (плоское кольцо)
        float fieldRadius = 0.55f; // Радиус полей
        float fieldHeight = -0.02f; // Чуть ниже конуса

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

            // Внешняя точка
            consumer.vertex(matrix, x1, fieldHeight, z1).color(r, g, b, a);
            // Внутренняя точка
            consumer.vertex(matrix, innerX1, fieldHeight, innerZ1).color(r, g, b, a);
            // Следующая внешняя точка
            consumer.vertex(matrix, x2, fieldHeight, z2).color(r, g, b, a);

            // Второй треугольник для кольца
            consumer.vertex(matrix, x2, fieldHeight, z2).color(r, g, b, a);
            consumer.vertex(matrix, innerX1, fieldHeight, innerZ1).color(r, g, b, a);
            consumer.vertex(matrix, innerX2, fieldHeight, innerZ2).color(r, g, b, a);
        }
    }
}
