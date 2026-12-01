package com.example.autorun;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import net.minecraft.client.gl.ShaderProgram;
import java.util.function.Supplier;

public class CosmeticRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register((context) -> {
            if (!AutoRunMod.isChinaHatEnabled) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            // В 1.21.1 используем tickCounter().getGameTimeDeltaTicks()
            float tickDelta = context.tickCounter().getGameTimeDeltaTicks(); 

            for (PlayerEntity player : client.world.getPlayers()) {
                // Показываем шляпу всем, включая себя в режиме от 3-го лица
                if (player == client.player && client.options.getPerspective().isFirstPerson()) {
                    continue;
                }

                double x = MathHelper.lerp(tickDelta, player.prevX, player.getX()) - cameraPos.x;
                double y = MathHelper.lerp(tickDelta, player.prevY, player.getY()) - cameraPos.y + player.getHeight() + 0.05;
                double z = MathHelper.lerp(tickDelta, player.prevZ, player.getZ()) - cameraPos.z;

                matrices.push();
                matrices.translate(x, y, z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getBodyYaw()));

                // Рисуем шляпу
                drawHat(matrices, context.consumers());

                matrices.pop();
            }
        });
    }

    private static void drawHat(MatrixStack matrices, VertexConsumerProvider consumers) {
        // Цвет шляпы (Фиолетовый, как на скрине)
        float r = 0.6f, g = 0.2f, b = 1.0f, a = 0.8f;
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        // Используем Tessellator для рисования конуса и полей
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        int segments = 12; // Количество сегментов (чем больше, тем круглее)
        float height = 0.6f; // Высота конуса
        float radius = 0.4f; // Радиус основания

        // 1. Рисуем конус (треугольники)
        for (int i = 0; i < segments; i++) {
            float angle1 = (float) (2 * Math.PI * i / segments);
            float angle2 = (float) (2 * Math.PI * (i + 1) / segments);

            float x1 = (float) (Math.cos(angle1) * radius);
            float z1 = (float) (Math.sin(angle1) * radius);
            float x2 = (float) (Math.cos(angle2) * radius);
            float z2 = (float) (Math.sin(angle2) * radius);

            // Вершина конуса (верхушка)
            buffer.vertex(matrix, 0, height, 0).color(r, g, b, a);
            // Точка на основании
            buffer.vertex(matrix, x1, 0, z1).color(r, g, b, a);
            // Следующая точка на основании
            buffer.vertex(matrix, x2, 0, z2).color(r, g, b, a);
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
            buffer.vertex(matrix, x1, fieldHeight, z1).color(r, g, b, a);
            // Внутренняя точка
            buffer.vertex(matrix, innerX1, fieldHeight, innerZ1).color(r, g, b, a);
            // Следующая внешняя точка
            buffer.vertex(matrix, x2, fieldHeight, z2).color(r, g, b, a);
            
            // Добиваем второй треугольник для кольца
            buffer.vertex(matrix, x2, fieldHeight, z2).color(r, g, b, a);
            buffer.vertex(matrix, innerX1, fieldHeight, innerZ1).color(r, g, b, a);
            buffer.vertex(matrix, innerX2, fieldHeight, innerZ2).color(r, g, b, a);
        }

        // Отрисовка буфера
        RenderSystem.setShader(ShaderProgram::getPositionColorShader); // Устанавливаем шейдер
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F); // Сбрасываем цвет
        BufferUploader.drawWithShader(buffer.buildOrThrow()); // Загружаем и рисуем
    }
}
