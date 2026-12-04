package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class EspRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!AutoRunMod.isEspEnabled) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickCounter().getTickDelta(true);
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer consumer = immediate.getBuffer(RenderLayer.getLines());

            try {
                matrices.push();
                matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (player == mc.player || player.isInvisible()) continue;
                    Vec3d lerpedPos = player.getLerpedPos(tickDelta);
                    Box box = player.getBoundingBox().offset(lerpedPos.subtract(player.getPos()));

                    if (AutoRunMod.espBox) {
                        // Обычный 3D бокс (без ломания глубины, просто линии)
                        WorldRenderer.drawBox(matrices, consumer, box, 1.0f, 0.0f, 0.0f, 1.0f);
                    }
                }
                immediate.drawCurrentLayer();
            } catch (Exception e) {
                // Игнорируем ошибку
            } finally {
                matrices.pop(); // Закрываем матрицу, чтобы мир не пропал
            }
        });
    }
}
