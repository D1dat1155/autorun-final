package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class AutoRunScreen extends Screen {

    private enum Tab { RENDER, PLAYER, MISC, COMFORT, MOVEMENT }
    private Tab currentTab = Tab.RENDER;

    // --- НАСТРОЙКИ МЕНЮ ---
    private float openProgress = 0.0f; // Для плавной анимации появления
    private float menuOpacity = 0.85f; // Базовая прозрачность (0.0 - 1.0)

    public AutoRunScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        // Вкладки слева
        addTabButton("Render", Tab.RENDER, x + 5, y + 35);
        addTabButton("Player", Tab.PLAYER, x + 5, y + 60);
        addTabButton("Misc", Tab.MISC, x + 5, y + 85);
        addTabButton("Comfort", Tab.COMFORT, x + 5, y + 110);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 135);

        // Кнопка закрытия (X)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§6X"), button -> this.close())
                .dimensions(x + 365, y + 10, 25, 20).build());

        // --- НАСТРОЙКИ МЕНЮ (Ползунок прозрачности) ---
        // Добавим его в самый низ, чтобы не мешал
        this.addDrawableChild(new SliderWidget(x + 300, y + 230, 80, 20, Text.literal("Прозрачность"), menuOpacity) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Прозрачность: " + (int)(this.value * 100) + "%"));
            }
            @Override
            protected void applyValue() {
                menuOpacity = (float) this.value; // Сохраняем значение
            }
        });

        // --- КОНТЕНТ В ЗАВИСИМОСТИ ОТ ВКЛАДКИ ---
        if (currentTab == Tab.RENDER) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aON" : "§cOFF"), button -> {
                AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled;
                button.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aON" : "§cOFF"));
            }).dimensions(x + 340, y + 35, 40, 20).build());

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
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.autoRunEnabled ? "§aAutoRun: ON" : "§cAutoRun: OFF"), button -> {
                AutoRunMod.autoRunEnabled = !AutoRunMod.autoRunEnabled;
                button.setMessage(Text.literal(AutoRunMod.autoRunEnabled ? "§aAutoRun: ON" : "§cAutoRun: OFF"));
            }).dimensions(x + 90, y + 80, 120, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isSprintEnabled ? "§aSprint: ON" : "§cSprint: OFF"), button -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled;
                button.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aSprint: ON" : "§cSprint: OFF"));
            }).dimensions(x + 90, y + 130, 120, 20).build());
        }
        else if (currentTab == Tab.MISC) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"), button -> {
                AutoRunMod.isFlyEnabled = !AutoRunMod.isFlyEnabled;
                button.setMessage(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"));
            }).dimensions(x + 90, y + 80, 120, 20).build());
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> {
            this.currentTab = tab;
            this.clearAndInit();
        }).dimensions(x, y, 70, 20).build());
    }

    @Override
    public void tick() {
        super.tick();
        // Плавная анимация появления (за 10 тиков)
        if (openProgress < 1.0f) {
            openProgress = MathHelper.clamp(openProgress + 0.1f, 0.0f, 1.0f);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Отключаем ванильное размытие, чтобы избежать багов на телефоне
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Затемнение фона игры (тоже с учетом анимации)
        int bgAlpha = (int)(openProgress * 0x80);
        context.fill(0, 0, this.width, this.height, (bgAlpha << 24) | 0x000000);

        int menuWidth = 400;
        int menuHeight = 260;
        int x = (this.width - menuWidth) / 2;
        int y = (this.height - menuHeight) / 2;

        // 2. Стеклянный фон меню (полупрозрачный с градиентом)
        int menuAlpha = (int)(menuOpacity * openProgress * 255);
        int topColor = (menuAlpha << 24) | 0x202020;
        int bottomColor = (menuAlpha << 24) | 0x101010;
        context.fillGradient(x, y, x + menuWidth, y + menuHeight, topColor, bottomColor);

        // 3. Тонкая светлая рамка (эффект стекла)
        int borderColor = ((int)(menuAlpha * 0.6f) << 24) | 0xAAAAAA;
        context.drawBorder(x, y, menuWidth, menuHeight, borderColor);

        // 4. Левая панель (чуть темнее и плотнее)
        int sidebarAlpha = (int)(0.9f * openProgress * 255);
        context.fill(x, y, x + 80, y + menuHeight, (sidebarAlpha << 24) | 0x151515);
        context.drawBorder(x, y, 80, menuHeight, borderColor);
        context.drawTextWithShadow(this.textRenderer, Text.literal("§6Gravity"), x + 10, y + 10, 0xFFFFFFFF);

        // 5. Заголовок и контент (с анимацией)
        int textAlpha = (int)(openProgress * 255);
        int white = (textAlpha << 24) | 0xFFFFFF;
        int gray = (textAlpha << 24) | 0xAAAAAA;

        String title = switch (currentTab) {
            case RENDER -> "Render / HUD";
            case PLAYER -> "Player Settings";
            case MISC -> "Misc Settings";
            case COMFORT -> "Comfort Settings";
            case MOVEMENT -> "Movement Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 90, y + 15, white);
        context.fill(x + 90, y + 30, x + 380, y + 31, gray);

        if (currentTab == Tab.RENDER) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Watermark"), x + 90, y + 40, white);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Отображение"), x + 90, y + 70, gray);
            int settingY = y + 90;
            context.drawTextWithShadow(this.textRenderer, Text.literal("FPS"), x + 90, settingY, white); settingY += 25;
            context.drawTextWithShadow(this.textRenderer, Text.literal("Пинг"), x + 90, settingY, white); settingY += 25;
            context.drawTextWithShadow(this.textRenderer, Text.literal("Часы"), x + 90, settingY, white);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Сила бинда"), x + 90, y + 125, white);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Округление"), x + 90, y + 150, white);
        } 
        else if (currentTab == Tab.PLAYER) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("AutoRun"), x + 90, y + 50, white);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Автоматическое движение вперед"), x + 90, y + 65, gray);
            
            context.drawTextWithShadow(this.textRenderer, Text.literal("Toggle Sprint"), x + 90, y + 100, white);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Бег без двойного нажатия"), x + 90, y + 115, gray);
        }
        else if (currentTab == Tab.MISC) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Fly"), x + 90, y + 50, white);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Свободный полёт по воздуху"), x + 90, y + 65, gray);
        }

        // 6. Подвал
        context.drawTextWithShadow(this.textRenderer, Text.literal("Fabric 1.21.1"), x + 10, y + menuHeight - 15, gray);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Right Shift / Esc"), x + 280, y + menuHeight - 15, gray);

        // 7. Отрисовка всех виджетов (кнопки и ползунки)
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
            }
