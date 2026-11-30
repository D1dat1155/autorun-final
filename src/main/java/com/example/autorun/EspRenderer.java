package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EspRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register((context) -> {
            if (!AutoRunMod.autoRunEnabled) return; // Используем твой флаг для включения/выключения

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();

            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof PlayerEntity) || entity == client.player) continue;

                // Получаем рамку хитбокса игрока
                Box box = entity.getBoundingBox().offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);

                // Рисуем заполненную коробку через стены
                VertexConsumerProvider consumers = context.consumers();
                if (consumers != null) {
                    VertexConsumer vertexConsumer = consumers.getBuffer(RenderLayer.getDebugFilledBox());
                    WorldRenderer.drawBox(matrices, vertexConsumer, box, 1.0f, 0.0f, 0.0f, 0.5f); // Красный, прозрачность 0.5
                }
            }
        });
    }
}
