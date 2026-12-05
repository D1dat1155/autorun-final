package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EspRenderer implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (!AutoRunMod.isEspEnabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        float tickDelta = tickCounter.getTickDelta(true);
        float fov = mc.options.getFov().getValue();
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isInvisible()) continue;

            Vec3d targetPos = player.getLerpedPos(tickDelta).add(0, player.getHeight() / 2, 0);
            Vec3d camPos = mc.gameRenderer.getCamera().getPos();
            
            double dx = targetPos.x - camPos.x;
            double dy = targetPos.y - camPos.y;
            double dz = targetPos.z - camPos.z;
            double dist = Math.sqrt(dx*dx + dz*dz);

            // Углы до цели
            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
            float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

            // Разница с углами камеры
            float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.gameRenderer.getCamera().getYaw());
            float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.gameRenderer.getCamera().getPitch());

            // Если цель в поле зрения
            if (Math.abs(yawDiff) < fov / 2 + 20 && Math.abs(pitchDiff) < fov / 2 + 20) {
                float screenX = (screenWidth / 2f) + (yawDiff / (fov / 2f)) * (screenWidth / 2f);
                float screenY = (screenHeight / 2f) + (pitchDiff / (fov / 2f)) * (screenHeight / 2f);

                int x = (int) screenX;
                int y = (int) screenY;
                int w = 20;
                int h = 40;

                if (AutoRunMod.espBox) {
                    context.drawBorder(x - w/2, y - h/2, w, h, 0xFFFF0000);
                }
                
                if (AutoRunMod.espSkeleton) {
                    int color = 0xFF00FFFF;
                    int headY = y - h/2 + 5;
                    int chestY = y - h/2 + 15;
                    int hipsY = y + 5;
                    int legY = y + h/2;
                    
                    // Голова - Тело
                    context.fill(x, headY, x+1, chestY, color);
                    // Тело - Ноги
                    context.fill(x, chestY, x+1, hipsY, color);
                    // Руки
                    context.fill(x - 8, chestY, x + 8, chestY+1, color);
                    // Ноги
                    context.fill(x - 5, hipsY, x - 5, legY, color);
                    context.fill(x + 5, hipsY, x + 5, legY, color);
                }
            }
        }
    }
}
