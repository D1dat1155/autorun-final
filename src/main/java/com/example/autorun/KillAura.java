package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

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
        
        if (silent) {
            // Вычисляем углы
            double dx = target.getX() - mc.player.getX();
            double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
            double dz = target.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx*dx + dz*dz);
            
            float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
            float pitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
            
            // Отправляем пакет серверу (Silent Aim)
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround()));
            // Возвращаем камеру обратно, чтобы ты не видел поворота
            mc.player.setYaw(mc.player.getYaw());
            mc.player.setPitch(mc.player.getPitch());
        }
        
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
