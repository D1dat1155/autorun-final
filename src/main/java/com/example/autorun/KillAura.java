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

    // Этот метод вызывается КАЖДЫЙ ТИК для плавного поворота головы (3-е лицо)
    public static void tick(MinecraftClient mc) {
        if (!AutoRunMod.isKillAuraEnabled || mc.player == null) return;
        Entity target = getTarget(mc, AutoRunMod.killAuraRange);
        if (target == null) return;

        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
        double dz = target.getZ() - mc.player.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);

        // Плавно поворачиваем ГОЛОВУ и ТЕЛО (камера от 1-го лица не трогается)
        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getHeadYaw());
        float maxSpeed = 15.0f; // Скорость поворота (градусов за тик)
        float yawChange = MathHelper.clamp(yawDiff, -maxSpeed, maxSpeed);

        mc.player.setHeadYaw(mc.player.getHeadYaw() + yawChange);
        mc.player.setBodyYaw(mc.player.getBodyYaw() + (yawChange * 0.5f)); // Тело следует за головой
    }

    // Этот метод вызывается только при УДАРЕ
    public static void attack(MinecraftClient mc, Entity target) {
        if (mc.player == null || mc.interactionManager == null) return;

        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
        double dz = target.getZ() - mc.player.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

        // 1. Запоминаем твой текущий поворот камеры (спиной)
        float oldYaw = mc.player.getYaw();
        float oldPitch = mc.player.getPitch();

        // 2. Подменяем углы на цель (только для клиента, чтобы удар прошел)
        mc.player.setYaw(targetYaw);
        mc.player.setPitch(targetPitch);

        // 3. Отправляем пакет серверу (без этого анти-чит сервера отменит удар)
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(targetYaw, targetPitch, mc.player.isOnGround()));

        // 4. БЬЕМ
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);

        // 5. МГНОВЕННО возвращаем камеру на место (чтобы не было тп)
        mc.player.setYaw(oldYaw);
        mc.player.setPitch(oldPitch);
    }
}
