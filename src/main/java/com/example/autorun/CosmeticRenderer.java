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
            
            // ИСПРАВЛЕНО: правильный метод для получения tickDelta в 1.21.1
            float tickDelta = context.tickCounter().getTickDelta(true);

            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            // ИСПРАВЛЕНО: Identifier.of для 1.21.1
            VertexConsumer consumer = immediate.getBuffer(RenderLayer.getEntitySolid(Identifier.of("minecraft", "textures/block/gold_block.png")));

            matrices.push();
            matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || player.isInvisible()) continue;
                
                Vec3d pos = player.getLerpedPos(tickDelta);
                
                matrices.push();
                matrices.translate(pos.x, pos.y + player.getHeight() + 0.2, pos.z);
                // Вращение шляпы вместе с головой игрока
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getYaw(tickDelta)));
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                
                // Отрисовка основания шляпы
                consumer.vertex(matrix, -0.4f, 0, -0.4f).color(255, 255, 0, 255).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0.4f, 0, -0.4f).color(255, 255, 0, 255).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0.4f, 0, 0.4f).color(255, 255, 0, 255).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, -0.4f, 0, 0.4f).color(255, 255, 0, 255).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                
                // Отрисовка верхушки (конуса)
                consumer.vertex(matrix, -0.4f, 0, -0.4f).color(255, 200, 0, 255).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0.4f, 0, -0.4f).color(255, 200, 0, 255).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                consumer.vertex(matrix, 0, 0.6f, 0).color(255, 255, 100, 255).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                
                matrices.pop();
            }
            matrices.pop();
            immediate.draw();
        });
    }
}
