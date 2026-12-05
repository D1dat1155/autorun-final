package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;

public class MaceAura {
    private static int oldSlot = -1;
    private static boolean usedWindCharge = false;
    private static int delay = 0;

    public static void tick(MinecraftClient mc) {
        if (!AutoRunMod.isMaceAuraEnabled || mc.player == null || mc.world == null) return;

        // Ищем цель
        Entity target = null;
        double closest = AutoRunMod.maceRange;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity && e != mc.player && !e.isInvisible()) {
                double dist = mc.player.distanceTo(e);
                if (dist < closest) {
                    closest = dist;
                    target = e;
                }
            }
        }

        if (target == null) {
            usedWindCharge = false;
            return;
        }

        // 1. Если мы на земле и не использовали заряд — бросаем его под себя
        if (mc.player.isOnGround() && !usedWindCharge) {
            int windChargeSlot = findItemSlot(mc, Items.WIND_CHARGE);
            if (windChargeSlot != -1) {
                // Запоминаем слот
                if (oldSlot == -1) oldSlot = mc.player.getInventory().selectedSlot;
                // Переключаемся на заряд
                mc.player.getInventory().selectedSlot = windChargeSlot;
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(windChargeSlot));

                // Смотрим вниз и используем
                float targetPitch = 90.0f;
                mc.player.setPitch(targetPitch); // Клиентский визуал
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(mc.player.getYaw(), targetPitch, mc.player.isOnGround()));
                
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.swingHand(Hand.MAIN_HAND);
                
                usedWindCharge = true;
                delay = 5; // Небольшая задержка перед ударом
            }
        }

        // 2. Если мы в воздухе и падаем (математика Mace)
        if (!mc.player.isOnGround() && mc.player.getVelocity().y < 0) {
            // Проверяем высоту падения (в 1.21 Mace требует fallDistance > 1.5 для бонусного урона)
            if (mc.player.fallDistance > 1.5) {
                if (delay > 0) {
                    delay--;
                } else {
                    // Возвращаем слот обратно, если нужно
                    if (oldSlot != -1) {
                        mc.player.getInventory().selectedSlot = oldSlot;
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                    }

                    // Вычисляем углы
                    double dx = target.getX() - mc.player.getX();
                    double dy = (target.getY() + target.getEyeHeight(target.getPose())) - mc.player.getEyeY();
                    double dz = target.getZ() - mc.player.getZ();
                    double dist = Math.sqrt(dx*dx + dz*dz);
                    float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
                    float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

                    // Отправляем пакет (Silent Aim)
                    mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(targetYaw, targetPitch, false));

                    // Бьем
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    
                    usedWindCharge = false;
                    oldSlot = -1;
                }
            }
        }
    }

    private static int findItemSlot(MinecraftClient mc, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) return i;
        }
        return -1;
    }
}
