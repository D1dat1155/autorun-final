package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {

    // Список наших вкладок
    private enum Tab { RENDER, PLAYER, MISC, COMFORT, MOVEMENT }
    private Tab currentTab = Tab.RENDER; // По умолчанию открыт Render

    public AutoRunScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        // --- КНОПКИ В ЛЕВОЙ ПАНЕЛИ (ВКЛАДКИ) ---
        // Мы создаем их как настоящие кнопки, но без стандартного фона.
        // Чтобы они выглядели как текст, мы зададим им прозрачный фон и нужный размер.
        
        addTabButton("Render", Tab.RENDER, x + 5, y + 35);
        addTabButton("Player", Tab.PLAYER, x + 5, y + 60);
        addTabButton("Misc", Tab.MISC, x + 5, y + 85);
        addTabButton("Comfort", Tab.COMFORT, x + 5, y + 110);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 135);

        // Кнопка закрытия (X)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§6X"), button -> this.close())
                .dimensions(x + 365, y + 10, 25, 20).build());

        // --- КОНТЕНТ ПРАВОЙ ПАНЕЛИ (зависит от выбранной вкладки) ---
        // Эти элементы будут пересоздаваться при смене вкладки
        if (currentTab == Tab.RENDER) {
            // Переключатель Watermark
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aON" : "§cOFF"), button -> {
                AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled;
                button.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aON" : "§cOFF"));
            }).dimensions(x + 340, y + 35, 40, 20).build());

            // Ползунки
            this.addDrawableChild(new SliderWidget(x + 300, y + 120, 80, 20, Text.literal("Бинд: 80%"), 0.8) {
                @Override protected void updateMessage() { this.setMessage(Text.literal("Бинд: " + (int)(this.value * 100) + "%")); }
                @Override protected void applyValue() {}
            });
            this.addDrawableChild(new SliderWidget(x + 300, y + 145, 80, 20, Text.literal("Округ: 50%"), 0.5) {
                @Override protected void updateMessage() { this.setMessage(Text.literal("Округ: " + (int)(this.value * 100) + "%")); }
                @Override protected void applyValue() {}
            });
        } 
        else if (currentTab == Tab.PLAYER) {
            // Пример для вкладки Player: кнопка авто-бега
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.autoRunEnabled ? "§aAutoRun: ON" : "§cAutoRun: OFF"), button -> {
                AutoRunMod.autoRunEnabled = !AutoRunMod.autoRunEnabled;
                button.setMessage(Text.literal(AutoRunMod.autoRunEnabled ? "§aAutoRun: ON" : "§cAutoRun: OFF"));
            }).dimensions(x + 300, y + 80, 120, 20).build());
        }
        // Для Misc, Comfort, Movement можно добавить свои элементы позже
    }

    // Вспомогательный метод для создания кнопки-вкладки
    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> {
            this.currentTab = tab;      // 1. Меняем активную вкладку
            this.clearAndInit();        // 2. Пересоздаем экран (перерисовываем контент)
        }).dimensions(x, y, 70, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Отключаем размытие, как ты и просил
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int menuWidth = 400;
        int menuHeight = 260;
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        // 2. Основной фон меню
        context.fill(x, y, x + menuWidth, y + menuHeight, 0xFF1A1A1A); 
        context.drawBorder(x, y, menuWidth, menuHeight, 0xFF888888); 

        // 3. Левая панель
        context.fill(x, y, x + 80, y + menuHeight, 0xFF252525);
        context.drawBorder(x, y, 80, menuHeight, 0xFF555555);

        // Заголовок Gravity
        context.drawTextWithShadow(this.textRenderer, Text.literal("§6Gravity"), x + 10, y + 10, 0xFFFFFFFF);

        // 4. Правая панель (Контент)
        // Заголовок в зависимости от вкладки
        String title = switch (currentTab) {
            case RENDER -> "Render / HUD";
            case PLAYER -> "Player Settings";
            case MISC -> "Misc Settings";
            case COMFORT -> "Comfort Settings";
            case MOVEMENT -> "Movement Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 90, y + 15, 0xFFFFFFFF);
        
        // Разделительная линия
        context.fill(x + 90, y + 30, x + 380, y + 31, 0xFF444444);

        // 5. Отрисовка контента (текст)
        if (currentTab == Tab.RENDER) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Watermark"), x + 90, y + 40, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Отображение"), x + 90, y + 70, 0xFF888888);
            int settingY = y + 90;
            context.drawTextWithShadow(this.textRenderer, Text.literal("FPS"), x + 90, settingY, 0xFFDDDDDD); settingY += 25;
            context.drawTextWithShadow(this.textRenderer, Text.literal("Пинг"), x + 90, settingY, 0xFFDDDDDD); settingY += 25;
            context.drawTextWithShadow(this.textRenderer, Text.literal("Часы"), x + 90, settingY, 0xFFDDDDDD);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Сила бинда"), x + 90, y + 125, 0xFFDDDDDD);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Округление"), x + 90, y + 150, 0xFFDDDDDD);
        } else if (currentTab == Tab.PLAYER) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("AutoRun"), x + 90, y + 50, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Управление авто-бегом"), x + 90, y + 65, 0xFF888888);
        }
        // Для остальных вкладок можно добавить текст позже

        // 6. Нижний колонтитул
        context.drawTextWithShadow(this.textRenderer, Text.literal("Fabric 1.21.1"), x + 10, y + menuHeight - 15, 0xFF666666);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Right Shift / Esc"), x + 280, y + menuHeight - 15, 0xFF666666);

        // 7. Отрисовка всех кнопок и ползунков (включая вкладки)
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
