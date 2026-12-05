package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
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

        // Просто поворачиваем камеру на цель (плавно)
        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());
        
        // Ограничение скорости, чтобы не было тп
        float speed = 0.5f; 
        mc.player.setYaw(mc.player.getYaw() + yawDiff * speed);
        mc.player.setPitch(mc.player.getPitch() + pitchDiff * speed);
        mc.player.setHeadYaw(mc.player.getYaw()); // Голова смотрит туда же
        
        // Бьем
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
