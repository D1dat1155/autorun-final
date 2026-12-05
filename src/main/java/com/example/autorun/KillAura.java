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

    public static void attack(MinecraftClient mc, Entity target, boolean silent) {
        if (mc.player == null || mc.interactionManager == null) return;

        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
        double dz = target.getZ() - mc.player.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);
        
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

        if (silent) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(targetYaw, targetPitch, mc.player.isOnGround()));
            
            // Плавный поворот головы с ограничением скорости
            float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getHeadYaw());
            float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());
            
            // Ограничение: 12 градусов за тик
            float maxYawChange = 12.0f;
            float maxPitchChange = 8.0f;
            
            if (yawDiff > maxYawChange) yawDiff = maxYawChange;
            if (yawDiff < -maxYawChange) yawDiff = -maxYawChange;
            if (pitchDiff > maxPitchChange) pitchDiff = maxPitchChange;
            if (pitchDiff < -maxPitchChange) pitchDiff = -maxPitchChange;
            
            mc.player.setHeadYaw(mc.player.getHeadYaw() + yawDiff);
            mc.player.setPitch(mc.player.getPitch() + pitchDiff);
        } else {
            mc.player.setYaw(targetYaw);
            mc.player.setPitch(targetPitch);
            mc.player.setHeadYaw(targetYaw);
        }
        
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
