package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
// Импорт из Modern UI для скругленных прямоугольников
import io.github.blocamlimb.modernui.graphics.ExtendedGuiGraphics;

public class AutoRunScreen extends Screen {

    private enum Tab { RENDER, PLAYER, MISC, ESP, AIRLIST, VISUALS, JOKES, SETTINGS }
    private Tab currentTab = Tab.RENDER;

    private float openProgress = 0.0f;
    public static float menuScale = 1.0f;
    public static int blurRadius = 7;
    public static boolean isRussian = true;

    public AutoRunScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        // Левая панель с вкладками
        addTabButton("Render", Tab.RENDER, x + 5, y + 30);
        addTabButton("Player", Tab.PLAYER, x + 5, y + 55);
        addTabButton("Misc", Tab.MISC, x + 5, y + 80);
        addTabButton("ESP", Tab.ESP, x + 5, y + 105);
        addTabButton("AirList", Tab.AIRLIST, x + 5, y + 130);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 155);
        addTabButton("Jokes", Tab.JOKES, x + 5, y + 180);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 205);

        // Кнопка закрытия
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§6X"), button -> this.close())
                .dimensions(x + 365, y + 10, 25, 20).build());

        // Содержимое вкладок
        if (currentTab == Tab.SETTINGS) {
            // Ползунок размытия
            this.addDrawableChild(new SliderWidget(x + 100, y + 60, 200, 20, Text.literal("Blur Radius: " + blurRadius), blurRadius / 18.0) {
                @Override protected void updateMessage() {
                    blurRadius = (int)(this.value * 18);
                    this.setMessage(Text.literal("Blur Radius: " + blurRadius));
                }
                @Override protected void applyValue() {}
            });

            // Ползунок масштаба
            this.addDrawableChild(new SliderWidget(x + 100, y + 100, 200, 20, Text.literal("Menu Scale: " + (int)(menuScale * 100) + "%"), menuScale) {
                @Override protected void updateMessage() {
                    menuScale = (float) this.value;
                    this.setMessage(Text.literal("Menu Scale: " + (int)(menuScale * 100) + "%"));
                }
                @Override protected void applyValue() {}
            });

            // Переключатель языка
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Language: " + (isRussian ? "RU" : "EN")), button -> {
                isRussian = !isRussian;
                button.setMessage(Text.literal("Language: " + (isRussian ? "RU" : "EN")));
            }).dimensions(x + 100, y + 140, 200, 20).build());
        }
        else if (currentTab == Tab.AIRLIST) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"), button -> {
                AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled;
                button.setMessage(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"));
            }).dimensions(x + 90, y + 60, 120, 20).build());
        }
        // ... (Остальные вкладки, такие как Render, Player, Misc, ESP, Visuals, Jokes остаются по аналогии)
    }

    // Вспомогательный метод для создания скругленной кнопки
    private void addRoundedButton(String text, int x, int y, int width, int height, ButtonWidget.PressAction action) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(text), action)
                .dimensions(x, y, width, height).build());
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> {
            this.currentTab = tab;
            this.clearAndInit();
        }).dimensions(x, y, 70, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Отключаем ванильное размытие, так как у нас есть свой ползунок
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Рендер фона с анимацией
        int bgAlpha = (int)(openProgress * 0x80);
        context.fill(0, 0, this.width, this.height, (bgAlpha << 24) | 0x000000);

        int menuWidth = (int)(400 * menuScale);
        int menuHeight = (int)(260 * menuScale);
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        // Фон меню (стеклянный)
        context.fillGradient(x, y, x + menuWidth, y + menuHeight, 0xE5101010, 0xE5080808);

        // Отрисовка скругленных элементов
        ExtendedGuiGraphics gui = new ExtendedGuiGraphics(context);
        int borderRadius = 8;

        // Левая панель
        gui.fillRoundedRect(x, y, 80, menuHeight, borderRadius, 0xE5151515);
        
        // Заголовок
        context.drawTextWithShadow(this.textRenderer, Text.literal("§6Ware Client"), x + 10, y + 10, 0xFFFFFFFF);

        // Контент вкладки
        String title = switch (currentTab) {
            case RENDER -> "Render / HUD";
            case SETTINGS -> "Settings";
            case AIRLIST -> "AirList";
            default -> "Module";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 90, y + 15, 0xFFFFFFFF);

        // Пример отрисовки текста для вкладки Settings
        if (currentTab == Tab.SETTINGS) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Blur Settings"), x + 90, y + 40, 0xFFAAAAAA);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Menu Scale"), x + 90, y + 80, 0xFFAAAAAA);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Language"), x + 90, y + 120, 0xFFAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
