package com.example.autorun;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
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
        int width = 140;
        int height = 45;

        // 1. Рисуем закругленный темный фон
        drawRoundedRect(context, x, y, width, height, 0x90000000);

        // 2. Рисуем голову игрока (или моба)
        if (target instanceof PlayerEntity player) {
            Identifier skin = mc.getSkinProvider().getSkinTextures(player.getGameProfile()).texture();
            // UV координаты лица: x=8, y=8, размер 8x8 из текстуры 64x64
            context.drawTexture(skin, x + 5, y + 6, 8, 8, 32, 32, 64, 64);
        } else {
            // Заглушка для мобов (серый квадрат)
            context.fill(x + 5, y + 6, x + 37, y + 38, 0xFF555555);
        }

        // 3. Имя цели
        String name = target.getName().getString();
        if (name.length() > 12) name = name.substring(0, 12) + "...";
        context.drawTextWithShadow(mc.textRenderer, Text.literal(name), x + 42, y + 6, 0xFFFFFFFF);

        // 4. Здоровье (текст с сердечком)
        float maxHealth = target.getMaxHealth();
        float health = target.getHealth();
        float healthPercent = Math.max(0, Math.min(1, health / maxHealth));
        
        String hpText = "§c❤ " + (int)Math.ceil(health);
        context.drawTextWithShadow(mc.textRenderer, Text.literal(hpText), x + 42, y + 20, 0xFFFFFFFF);

        // 5. Полоска здоровья
        int barWidth = 90;
        int barHeight = 6;
        int barX = x + 42;
        int barY = y + 32;

        // Фон полоски (темно-красный)
        context.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF550000);
        
        // Заполнение (градиент от цвета в зависимости от ХП)
        int color = healthPercent > 0.5f ? 0xFF55FF55 : (healthPercent > 0.2f ? 0xFFFFFF55 : 0xFFFF5555);
        context.fill(barX, barY, barX + (int)(barWidth * healthPercent), barY + barHeight, color);

        // 6. Дистанция до цели (справа снизу)
        int dist = (int) mc.player.distanceTo(target);
        context.drawTextWithShadow(mc.textRenderer, Text.literal(dist + "m"), x + 125, y + 31, 0xFFAAAAAA);
    }

    // Метод для отрисовки закругленных прямоугольников
    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {
        int r = 4; // Радиус скругления
        context.fill(x + r, y, x + width - r, y + height, color);
        context.fill(x, y + r, x + r, y + height - r, color);
        context.fill(x + width - r, y + r, x + width, y + height - r, color);
        for (int i = 0; i < r; i++) {
            int offset = r - i;
            context.fill(x + r - i, y + r - offset, x + r, y + r - offset + 1, color);
            context.fill(x + width - r, y + r - offset, x + width - r + i, y + r - offset + 1, color);
            context.fill(x + r - i, y + height - r + offset - 1, x + r, y + height - r + offset, color);
            context.fill(x + width - r, y + height - r + offset - 1, x + width - r + i, y + height - r + offset, color);
        }
    }
}
