package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private boolean watermarkEnabled = true; // Состояние нашей кнопки

    public AutoRunScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        // 1. Кнопка закрытия (X)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("X"), button -> this.close())
                .dimensions(x + 370, y + 10, 20, 20).build());

        // 2. РАБОЧАЯ кнопка для Watermark (вместо нарисованного квадратика)
        this.addDrawableChild(ButtonWidget.builder(Text.literal(watermarkEnabled ? "ON" : "OFF"), button -> {
            watermarkEnabled = !watermarkEnabled; // Меняем состояние
            button.setMessage(Text.literal(watermarkEnabled ? "ON" : "OFF")); // Меняем текст на кнопке
            
            // Здесь в будущем можно добавить код, который реально скрывает ватермарку
        }).dimensions(x + 340, y + 35, 40, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x60000000); 

        int menuWidth = 400;
        int menuHeight = 260;
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        // Отрисовка фонов (как было)
        context.fill(x, y, x + menuWidth, y + menuHeight, 0xE5101010);
        context.fill(x, y, x + 80, y + menuHeight, 0xE5151515);
        context.fill(x + 80, y, x + 81, y + menuHeight, 0xFF333333);

        // Текст в сайдбаре
        int textY = y + 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("g gravity"), x + 10, textY, 0xFFFFAA00); textY += 30;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Comfort"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Movement"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Render"), x + 10, textY, 0xFFFFFFFF); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Misc"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Player"), x + 10, textY, 0xFFAAAAAA);

        // Заголовки контента
        context.drawTextWithShadow(this.textRenderer, Text.literal("Render / HUD"), x + 90, y + 15, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Watermark"), x + 90, y + 40, 0xFFCCCCCC);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Отображение"), x + 90, y + 70, 0xFF888888);
        
        // Пункты настроек
        int settingY = y + 90;
        context.drawTextWithShadow(this.textRenderer, Text.literal("FPS"), x + 90, settingY, 0xFFFFFFFF);
        settingY += 25;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Пинг"), x + 90, settingY, 0xFFFFFFFF);
        settingY += 25;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Часы"), x + 90, settingY, 0xFFFFFFFF);

        // Нижний колонтитул
        context.drawTextWithShadow(this.textRenderer, Text.literal("Fabric 1.21.1"), x + 10, y + menuHeight - 15, 0xFF555555);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Right Shift / Esc — закрыть"), x + 250, y + menuHeight - 15, 0xFF555555);

        // Вызов родительского метода для отрисовки РАБОЧИХ кнопок (наш крестик и переключатель ON/OFF)
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
