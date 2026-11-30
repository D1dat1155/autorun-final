package com.example.autorun;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import java.util.Optional;

public class EspRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!AutoRunMod.isEspEnabled) return;

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null) return;

            MatrixStack matrices = context.matrixStack();
            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickCounter().getTickDelta(true);

            // Получаем буфер для отрисовки линий
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer consumer = immediate.getBuffer(RenderLayer.getLines());

            matrices.push();
            matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || player.isInvisible()) continue;

                Vec3d lerpedPos = player.getLerpedPos(tickDelta);
                Box box = player.getBoundingBox().offset(lerpedPos.subtract(player.getPos()));

                // 3D Бокс
                if (AutoRunMod.espBox) {
                    WorldRenderer.drawBox(matrices, consumer, box, 1.0f, 0.0f, 0.0f, 0.8f);
                }

                // Трассеры
                if (AutoRunMod.espTracer) {
                    Vec3d start = new Vec3d(0, 0, 0);
                    Vec3d end = box.getCenter();
                    consumer.vertex(matrices.peek().getPositionMatrix(), (float)start.x, (float)start.y, (float)start.z).color(0, 1, 0, 1.0f).normal(1, 0, 0);
                    consumer.vertex(matrices.peek().getPositionMatrix(), (float)end.x, (float)end.y, (float)end.z).color(0, 1, 0, 1.0f).normal(1, 0, 0);
                }
            }

            matrices.pop();
            immediate.drawCurrentLayer();

            // ВАЖНО: Сброс состояния глубины после отрисовки
            RenderSystem.enableDepthTest();
        });
    }
}
