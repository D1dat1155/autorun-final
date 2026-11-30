package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    public AutoRunScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        // Кнопка закрытия (X) - оранжевая для контраста
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§6X"), button -> this.close())
                .dimensions(x + 365, y + 10, 25, 20).build());

        // Переключатель Watermark
        this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aON" : "§cOFF"), button -> {
            AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled;
            button.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aON" : "§cOFF"));
        }).dimensions(x + 340, y + 35, 40, 20).build());

        // Ползунок "Сила бинда"
        this.addDrawableChild(new SliderWidget(x + 300, y + 120, 80, 20, Text.literal("Бинд: 80%"), 0.8) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Бинд: " + (int)(this.value * 100) + "%"));
            }
            @Override
            protected void applyValue() {}
        });

        // Ползунок "Округление"
        this.addDrawableChild(new SliderWidget(x + 300, y + 145, 80, 20, Text.literal("Округ: 50%"), 0.5) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Округ: " + (int)(this.value * 100) + "%"));
            }
            @Override
            protected void applyValue() {}
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Затемняем игровой мир (этот слой можно оставить полупрозрачным)
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int menuWidth = 400;
        int menuHeight = 260;
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        // --- ГЛАВНОЕ ИСПРАВЛЕНИЕ: ЧЕТКИЙ ФОН ---
        // Вместо полупрозрачного (0xE5...) используем полностью непрозрачный цвет (0xFF...)
        // Это заставит рендерер отрисовать плотный прямоугольник без "мыла".
        context.fill(x, y, x + menuWidth, y + menuHeight, 0xFF1A1A1A); 

        // --- ЧЕТКАЯ ОБВОДКА ВСЕГО МЕНЮ ---
        // Рисуем рамку, чтобы границы меню были видны даже на размытом фоне
        context.drawBorder(x, y, menuWidth, menuHeight, 0xFF888888); // Светло-серая рамка

        // --- ЛЕВАЯ ПАНЕЛЬ (Сайдбар) ---
        context.fill(x, y, x + 80, y + menuHeight, 0xFF252525);
        // Обводка левой панели
        context.drawBorder(x, y, 80, menuHeight, 0xFF555555);

        // Текст в сайдбаре (без изменений)
        int textY = y + 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("§6Gravity"), x + 10, textY, 0xFFFFFFFF); textY += 30;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Comfort"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Movement"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Render"), x + 10, textY, 0xFFFFFFFF); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Misc"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Player"), x + 10, textY, 0xFFAAAAAA);

        // --- ПРАВАЯ ЧАСТЬ (Контент) ---
        // Заголовок
        context.drawTextWithShadow(this.textRenderer, Text.literal("Render / HUD"), x + 90, y + 15, 0xFFFFFFFF);
        
        // Разделительная линия
        context.fill(x + 90, y + 30, x + 380, y + 31, 0xFF444444); 

        // Настройки
        context.drawTextWithShadow(this.textRenderer, Text.literal("Watermark"), x + 90, y + 40, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Отображение"), x + 90, y + 70, 0xFF888888);
        
        int settingY = y + 90;
        context.drawTextWithShadow(this.textRenderer, Text.literal("FPS"), x + 90, settingY, 0xFFDDDDDD);
        settingY += 25;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Пинг"), x + 90, settingY, 0xFFDDDDDD);
        settingY += 25;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Часы"), x + 90, settingY, 0xFFDDDDDD);

        // Подписи к ползункам
        context.drawTextWithShadow(this.textRenderer, Text.literal("Сила бинда"), x + 90, y + 125, 0xFFDDDDDD);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Округление"), x + 90, y + 150, 0xFFDDDDDD);

        // Нижний колонтитул
        context.drawTextWithShadow(this.textRenderer, Text.literal("Fabric 1.21.1"), x + 10, y + menuHeight - 15, 0xFF666666);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Right Shift / Esc"), x + 280, y + menuHeight - 15, 0xFF666666);

        // Отрисовка кнопок и ползунков (вызывается в конце)
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
