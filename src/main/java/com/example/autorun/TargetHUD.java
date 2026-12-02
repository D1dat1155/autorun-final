package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;

public class TargetHUD implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (!AutoRunMod.isTargetHudEnabled) return;
        LivingEntity target = AutoRunMod.targetEntity;
        if (target == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int x = AutoRunMod.hudX;
        int y = AutoRunMod.hudY;
        int width = 120;
        int height = 40;

        // Фон карточки
        context.fill(x, y, x + width, y + height, 0x90000000);

        // Имя цели (обрезаем, если слишком длинное)
        String name = target.getName().getString();
        if (name.length() > 15) name = name.substring(0, 15) + "...";
        context.drawTextWithShadow(mc.textRenderer, Text.literal(name), x + 5, y + 5, 0xFFFFFFFF);

        // Полоска здоровья
        float maxHealth = target.getMaxHealth();
        float health = target.getHealth();
        float healthPercent = Math.max(0, Math.min(1, health / maxHealth)); // Ограничиваем от 0 до 1
        
        int barWidth = 110;
        int barHeight = 10;
        int barX = x + 5;
        int barY = y + 20;

        // Фон полоски (красный)
        context.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFFFF0000);
        
        // Заполнение (зеленый/желтый/красный в зависимости от ХП)
        int color = healthPercent > 0.5f ? 0xFF00FF00 : (healthPercent > 0.2f ? 0xFFFFFF00 : 0xFFFF0000);
        context.fill(barX, barY, barX + (int)(barWidth * healthPercent), barY + barHeight, color);

        // Текст здоровья (XX / YY)
        String healthText = (int)Math.ceil(health) + " / " + (int)maxHealth;
        context.drawTextWithShadow(mc.textRenderer, Text.literal(healthText), barX + 30, barY - 9, 0xFFFFFFFF);
    }
}
