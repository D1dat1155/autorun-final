package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;

public class KillAura {
    public static Entity getTarget(MinecraftClient mc, float range) {
        Entity target = null;
        double closest = range;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity && e != mc.player && !e.isInvisible()) {
                double dist = mc.player.distanceTo(e);
                if (dist < closest) {
                    closest = dist;
                    target = e;
                }
            }
        }
        return target;
    }

    public static void attack(MinecraftClient mc, Entity target) {
        if (mc.player == null || mc.interactionManager == null) return;

        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
        double dz = target.getZ() - mc.player.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);
        
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

        // 1. Отправляем пакет на сервер (Silent Aim)
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(targetYaw, targetPitch, mc.player.isOnGround()));

        // 2. Плавно поворачиваем голову для отображения (3-е лицо)
        // Обновляем prevYaw и prevPitch для правильной интерполяции
        mc.player.prevYaw = mc.player.getYaw();
        mc.player.prevPitch = mc.player.getPitch();
        mc.player.prevHeadYaw = mc.player.getHeadYaw();
        
        float maxRotationSpeed = 20.0f; // градусов за тик
        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getHeadYaw());
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());
        
        if (Math.abs(yawDiff) > maxRotationSpeed) yawDiff = Math.signum(yawDiff) * maxRotationSpeed;
        if (Math.abs(pitchDiff) > maxRotationSpeed) pitchDiff = Math.signum(pitchDiff) * maxRotationSpeed;

        mc.player.setHeadYaw(mc.player.getHeadYaw() + yawDiff);
        mc.player.setPitch(mc.player.getPitch() + pitchDiff);
        
        // 3. Атакуем
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
