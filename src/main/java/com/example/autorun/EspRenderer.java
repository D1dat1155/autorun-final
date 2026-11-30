package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EspRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!AutoRunMod.isEspEnabled) return;
            
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            // ИСПРАВЛЕНО: используем tickCounter() для получения tickDelta
            float tickDelta = context.tickCounter().getTickDelta(true);

            // Получаем буфер для отрисовки линий (без глубины, чтобы видеть сквозь стены)
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer consumer = immediate.getBuffer(RenderLayer.getLines());

            matrices.push();
            matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z); // Смещаем мир относительно камеры

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || player.isInvisible()) continue;

                // Плавная позиция игрока
                Vec3d lerpedPos = player.getLerpedPos(tickDelta);
                Box box = player.getBoundingBox().offset(lerpedPos.subtract(player.getPos()));

                // 1. РИСУЕМ 3D БОКС
                if (AutoRunMod.espBox) {
                    WorldRenderer.drawBox(matrices, consumer, box, 1.0f, 0.0f, 0.0f, 0.8f); // Красный
                }

                // 2. РИСУЕМ ТРАССЕР (Линию от камеры к игроку)
                if (AutoRunMod.espTracer) {
                    Vec3d start = new Vec3d(0, 0, 0); // Центр камеры
                    Vec3d end = box.getCenter();
                    
                    // Рисуем линию (Зеленую)
                    consumer.vertex(matrices.peek().getPositionMatrix(), (float)start.x, (float)start.y, (float)start.z).color(0, 1, 0, 1.0f).normal(1, 0, 0);
                    consumer.vertex(matrices.peek().getPositionMatrix(), (float)end.x, (float)end.y, (float)end.z).color(0, 1, 0, 1.0f).normal(1, 0, 0);
                }
            }
            
            matrices.pop();
            
            // Завершаем отрисовку
            immediate.drawCurrentLayer();
        });
    }
}
