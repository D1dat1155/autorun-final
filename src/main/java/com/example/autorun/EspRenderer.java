package com.example.autorun;

import com.mojang.blaze3d.systems.RenderSystem;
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
            float tickDelta = context.tickCounter().getTickDelta(true);
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer consumer = immediate.getBuffer(RenderLayer.getLines());

            RenderSystem.disableDepthTest(); // СКВОЗЬ СТЕНЫ
            matrices.push();
            matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || player.isInvisible()) continue;
                Vec3d pos = player.getLerpedPos(tickDelta);
                Box box = player.getBoundingBox().offset(pos.subtract(player.getPos()));

                if (AutoRunMod.espBox) {
                    WorldRenderer.drawBox(matrices, consumer, box, 1.0f, 0.0f, 0.0f, 1.0f);
                }

                if (AutoRunMod.espSkeleton) {
                    drawSkeleton(matrices, consumer, player, pos, tickDelta);
                }
            }
            matrices.pop();
            immediate.drawCurrentLayer();
            RenderSystem.enableDepthTest();
        });
    }

    private static void drawSkeleton(MatrixStack matrices, VertexConsumer consumer, PlayerEntity player, Vec3d pos, float tickDelta) {
        float yaw = player.getYaw(tickDelta) * 0.017453292F;
        
        double headY = pos.y + player.getHeight() - 0.1;
        double shoulderY = pos.y + player.getHeight() * 0.75;
        double hipY = pos.y + player.getHeight() * 0.5;
        double legY = pos.y;

        Vec3d head = new Vec3d(pos.x, headY, pos.z);
        Vec3d shoulders = new Vec3d(pos.x, shoulderY, pos.z);
        Vec3d hips = new Vec3d(pos.x, hipY, pos.z);
        Vec3d leftLeg = new Vec3d(pos.x - Math.sin(yaw) * 0.15, legY, pos.z + Math.cos(yaw) * 0.15);
        Vec3d rightLeg = new Vec3d(pos.x + Math.sin(yaw) * 0.15, legY, pos.z - Math.cos(yaw) * 0.15);
        Vec3d leftArm = new Vec3d(pos.x - Math.cos(yaw) * 0.25, shoulderY, pos.z - Math.sin(yaw) * 0.25);
        Vec3d rightArm = new Vec3d(pos.x + Math.cos(yaw) * 0.25, shoulderY, pos.z + Math.sin(yaw) * 0.25);

        int color = 0xFF00FFFF;
        line(matrices, consumer, head, shoulders, color);
        line(matrices, consumer, shoulders, hips, color);
        line(matrices, consumer, shoulders, leftArm, color);
        line(matrices, consumer, shoulders, rightArm, color);
        line(matrices, consumer, hips, leftLeg, color);
        line(matrices, consumer, hips, rightLeg, color);
    }

    private static void line(MatrixStack matrices, VertexConsumer consumer, Vec3d start, Vec3d end, int color) {
        consumer.vertex(matrices.peek().getPositionMatrix(), (float)start.x, (float)start.y, (float)start.z).color(color).normal(1, 0, 0);
        consumer.vertex(matrices.peek().getPositionMatrix(), (float)end.x, (float)end.y, (float)end.z).color(color).normal(1, 0, 0);
    }
}
