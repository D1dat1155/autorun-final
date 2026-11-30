package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CustomMenuScreen extends Screen {
    public CustomMenuScreen() {
        super(Text.literal("")); // Убираем стандартный заголовок
    }

    @Override
    protected void init() {
        super.init();
        // Кнопка закрытия (крестик) в правом верхнем углу меню
        this.addDrawableChild(ButtonWidget.builder(Text.literal("X"), button -> {
            this.close();
        }).dimensions((this.width / 2) + 190, (this.height / 2) - 130, 20, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Затемняем весь экран игры
        context.fill(0, 0, this.width, this.height, 0x60000000); 

        int menuWidth = 400;
        int menuHeight = 260;
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        // 2. Основной фон меню (темно-серый, почти черный)
        context.fill(x, y, x + menuWidth, y + menuHeight, 0xE5101010);

        // 3. Левая панель (Сайдбар)
        context.fill(x, y, x + 80, y + menuHeight, 0xE5151515);
        
        // 4. Линия-разделитель между сайдбаром и контентом
        context.fill(x + 80, y, x + 81, y + menuHeight, 0xFF333333);

        // 5. Текст в сайдбаре (Вкладки)
        int textY = y + 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("g gravity"), x + 10, textY, 0xFFFFAA00); textY += 30;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Comfort"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Movement"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Render"), x + 10, textY, 0xFFFFFFFF); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Misc"), x + 10, textY, 0xFFAAAAAA); textY += 20;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Player"), x + 10, textY, 0xFFAAAAAA);

        // 6. Заголовок контента (Render / HUD)
        context.drawTextWithShadow(this.textRenderer, Text.literal("Render / HUD"), x + 90, y + 15, 0xFFFFFFFF);
        
        // 7. Раздел "Watermark" с переключателем
        context.drawTextWithShadow(this.textRenderer, Text.literal("Watermark"), x + 90, y + 40, 0xFFCCCCCC);
        // Рисуем оранжевый переключатель (визуально)
        context.fill(x + 350, y + 38, x + 380, y + 48, 0xFFFF8800); 
        context.fill(x + 365, y + 38, x + 380, y + 48, 0xFFFFFFFF); 

        // 8. Текст "Отображение" (как на скрине)
        context.drawTextWithShadow(this.textRenderer, Text.literal("Отображение"), x + 90, y + 70, 0xFF888888);
        
        // 9. Пункты настроек (FPS, Пинг, Часы)
        int settingY = y + 90;
        context.drawTextWithShadow(this.textRenderer, Text.literal("FPS"), x + 90, settingY, 0xFFFFFFFF);
        context.fill(x + 350, settingY - 2, x + 380, settingY + 8, 0xFFFF8800); // Переключатель
        
        settingY += 25;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Пинг"), x + 90, settingY, 0xFFFFFFFF);
        context.fill(x + 350, settingY - 2, x + 380, settingY + 8, 0xFFFF8800); // Переключатель

        settingY += 25;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Часы"), x + 90, settingY, 0xFFFFFFFF);
        context.fill(x + 350, settingY - 2, x + 380, settingY + 8, 0xFFFF8800); // Переключатель

        // 10. Нижний колонтитул
        context.drawTextWithShadow(this.textRenderer, Text.literal("Fabric 1.21.1"), x + 10, y + menuHeight - 15, 0xFF555555);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Right Shift / Esc — закрыть"), x + 250, y + menuHeight - 15, 0xFF555555);

        // Вызов родительского метода для отрисовки кнопки "X"
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
            }
