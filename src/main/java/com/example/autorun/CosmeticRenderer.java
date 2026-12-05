package com.example.autorun;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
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
            
            try {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                VertexConsumer consumer = immediate.getBuffer(RenderLayer.getEntityTranslucent(Identifier.of("minecraft", "textures/block/purple_concrete.png")));
                
                matrices.push();
                matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (player.isInvisible()) continue;
                    Vec3d pos = player.getLerpedPos(tickDelta);
                    
                    matrices.push();
                    // Позиция шляпы ровно над головой
                    matrices.translate(pos.x, pos.y + player.getHeight() + 0.2 + AutoRunMod.hatY, pos.z);
                    
                    // Масштаб
                    matrices.scale(AutoRunMod.hatScale, AutoRunMod.hatScale, AutoRunMod.hatScale);
                    
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    
                    int r = 160, g = 32, b = 240, a = 180; // Фиолетовый
                    float radius = 0.5f;
                    float height = 0.8f;
                    int segments = 16;
                    
                    // Верхушка (0, height, 0)
                    consumer.vertex(matrix, 0, height, 0).color(r, g, b, a).texture(0.5f, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                    
                    // Основание
                    for (int i = 0; i <= segments; i++) {
                        float angle = (float)(i * 2 * Math.PI / segments);
                        float x = (float)Math.cos(angle) * radius;
                        float z = (float)Math.sin(angle) * radius;
                        consumer.vertex(matrix, x, 0, z).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                    }
                    
                    matrices.pop();
                }
                immediate.draw();
            } catch (Exception e) {
                // Игнорируем
            } finally {
                matrices.pop();
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                RenderSystem.enableDepthTest();
            }
        });
    }
}
