package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class CosmeticRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!AutoRunMod.isChinaHatEnabled) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickCounter().getTickDelta(true);
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            
            // Используем полупрозрачный слой
            VertexConsumer consumer = immediate.getBuffer(RenderLayer.getEntityTranslucent(Identifier.of("minecraft", "textures/block/purple_concrete.png")));

            matrices.push();
            matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || player.isInvisible()) continue;
                Vec3d pos = player.getLerpedPos(tickDelta);
                
                matrices.push();
                matrices.translate(pos.x, pos.y + player.getHeight() + 0.1, pos.z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getYaw(tickDelta)));
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                
                // Фиолетовый цвет: R=160, G=32, B=240, Alpha=150 (полупрозрачный)
                int r = 160, g = 32, b = 240, a = 150;

                // Основание (больше размер)
                consumer.vertex(matrix, -0.6f, 0, -0.6f).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0.6f, 0, -0.6f).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0.6f, 0, 0.6f).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, -0.6f, 0, 0.6f).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                
                // Верхушка (выше)
                consumer.vertex(matrix, -0.6f, 0, -0.6f).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0.6f, 0, -0.6f).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0, 1.0f, 0).color(r, g, b, a).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                
                matrices.pop();
            }
            matrices.pop();
            immediate.draw();
        });
    }
}
