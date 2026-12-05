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
            
            try {
                RenderSystem.enableBlend(); // Включаем прозрачность
                VertexConsumer consumer = immediate.getBuffer(RenderLayer.getEntityTranslucent(Identifier.of("minecraft", "textures/block/purple_concrete.png")));
                matrices.push();
                matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (player.isInvisible()) continue;
                    Vec3d pos = player.getLerpedPos(tickDelta);
                    
                    matrices.push();
                    matrices.translate(pos.x + AutoRunMod.hatX, pos.y + player.getHeight() + 0.1 + AutoRunMod.hatY, pos.z + AutoRunMod.hatZ);
                    
                    float scaleX = AutoRunMod.hatScale + AutoRunMod.hatDroop;
                    float scaleY = AutoRunMod.hatScale - AutoRunMod.hatDroop;
                    float scaleZ = AutoRunMod.hatScale + AutoRunMod.hatDroop;
                    matrices.scale(scaleX, scaleY, scaleZ);
                    
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getYaw(tickDelta)));
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    
                    int r = 160, g = 32, b = 240, a = 150;
                    float radius = 0.5f;
                    float height = 1.0f;
                    int segments = 32; // 32 сегмента для гладкости
                    
                    for (int i = 0; i < segments; i++) {
                        float angle1 = (float)(i * 2 * Math.PI / segments);
                        float angle2 = (float)((i + 1) * 2 * Math.PI / segments);
                        float x1 = (float)Math.cos(angle1) * radius;
                        float z1 = (float)Math.sin(angle1) * radius;
                        float x2 = (float)Math.cos(angle2) * radius;
                        float z2 = (float)Math.sin(angle2) * radius;
                        
                        consumer.vertex(matrix, x1, 0, z1).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                        consumer.vertex(matrix, x2, 0, z2).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                        consumer.vertex(matrix, 0, height, 0).color(r, g, b, a).texture(0.5f, 0).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0, 1, 0);
                    }
                    matrices.pop();
                }
                immediate.draw();
            } catch (Exception e) {
                // Игнорируем
            } finally {
                matrices.pop();
                // ГЛАВНОЕ: возвращаем состояния, чтобы не было черных текстур
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                RenderSystem.enableDepthTest();
            }
        });
    }
}
