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

        // Вычисляем нужные углы до цели
        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
        double dz = target.getZ() - mc.player.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);
        
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

        // 1. SILENT AIM (Отправляем пакет на сервер, чтобы урон прошел)
        // Твоя камера от первого лица остается там, куда ты смотришь (спиной к врагу)
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(targetYaw, targetPitch, mc.player.isOnGround()));

        // 2. ВИЗУАЛЬНЫЙ ПОВОРОТ ГОЛОВЫ (Для 3-го лица)
        // Вычисляем разницу между текущим поворотом головы и нужным
        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getHeadYaw());
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());

        // Ограничиваем скорость поворота (чтобы голова не дёргалась, а плавно ехала)
        float maxRotationSpeed = 15.0f; 
        
        // Плавно поворачиваем шею (голову)
        float yawChange = MathHelper.clamp(yawDiff, -maxRotationSpeed, maxRotationSpeed);
        mc.player.setHeadYaw(mc.player.getHeadYaw() + yawChange);

        // Плавно поворачиваем тело (чтобы оно не отставало от головы)
        mc.player.setBodyYaw(mc.player.getBodyYaw() + (yawChange * 0.5f));
        
        // 3. БЬЕМ
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
            }
