package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AimBot {
    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        PlayerEntity target = null;
        double closest = Double.MAX_VALUE;

        // Ищем ближайшего игрока в радиусе
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || player.isInvisible()) continue;
            double dist = client.player.distanceTo(player);
            if (dist < AutoRunMod.aimBotRange && dist < closest) {
                closest = dist;
                target = player;
            }
        }

        if (target != null) {
            // Вычисляем нужные углы (yaw и pitch) для наведения на цель
            Vec3d targetPos = target.getPos().add(0, target.getEyeHeight(target.getPose()) * 0.8, 0); // Целимся в голову
            Vec3d playerPos = client.player.getEyePos();

            double dx = targetPos.x - playerPos.x;
            double dy = targetPos.y - playerPos.y;
            double dz = targetPos.z - playerPos.z;
            double distXZ = Math.sqrt(dx * dx + dz * dz);

            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
            float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, distXZ)));

            // Плавно поворачиваем камеру (интерполяция)
            float yawDiff = MathHelper.wrapDegrees(targetYaw - client.player.getYaw());
            float pitchDiff = MathHelper.wrapDegrees(targetPitch - client.player.getPitch());

            float speed = AutoRunMod.aimBotSpeed;
            client.player.setYaw(client.player.getYaw() + yawDiff * speed);
            client.player.setPitch(client.player.getPitch() + pitchDiff * speed);
        }
    }
}
