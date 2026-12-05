package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EspRenderer implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (!AutoRunMod.isEspEnabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        // Простой 2D ESP на экране (рисует квадратики поверх игроков)
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isInvisible()) continue;
            
            Vec3d pos = player.getPos();
            Vec3d screenPos = project2D(pos, context);
            if (screenPos != null) {
                int x = (int) screenPos.x;
                int y = (int) screenPos.y;
                int width = 20;
                int height = 40;
                
                // Рисуем красную рамку
                context.drawBorder(x - width/2, y - height/2, width, height, 0xFFFF0000);
            }
        }
    }

    // Простая проекция 3D в 2D (без сложной математики, чтобы не сломать GL4ES)
    private Vec3d project2D(Vec3d pos, DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return null;
        
        // Проверка, находится ли игрок в поле зрения
        double dx = pos.x - mc.player.getX();
        double dy = pos.y - mc.player.getY();
        double dz = pos.z - mc.player.getZ();
        double dist = Math.sqrt(dx*dx + dy*dy + dz*dz);
        
        if (dist > 50) return null; // Не рисуем далеких
        
        double angle = Math.atan2(dz, dx) - Math.toRadians(mc.player.getYaw()) - Math.PI/2;
        double screenX = Math.cos(angle) * dist * 20;
        double screenY = Math.sin(angle) * dist * 20;
        
        // Возвращаем координаты для отрисовки
        return new Vec3d(mc.getWindow().getScaledWidth()/2 + screenX, mc.getWindow().getScaledHeight()/2 + screenY, 0);
    }
}
