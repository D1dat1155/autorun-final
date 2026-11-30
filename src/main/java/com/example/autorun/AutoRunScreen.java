package com.example.autorun;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class AutoRunScreen extends Screen {

    private enum Tab { RENDER, PLAYER, MISC, ESP, VISUALS, JOKES, COMFORT, MOVEMENT }
    private Tab currentTab = Tab.RENDER;

    private float openProgress = 0.0f; 
    private float menuOpacity = 0.85f; 

    public AutoRunScreen() {
        super(Text.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 400) / 2;
        int y = (this.height - 260) / 2;

        addTabButton("Render", Tab.RENDER, x + 5, y + 30);
        addTabButton("Player", Tab.PLAYER, x + 5, y + 55);
        addTabButton("Misc", Tab.MISC, x + 5, y + 80);
        addTabButton("ESP", Tab.ESP, x + 5, y + 105);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 130);
        addTabButton("Jokes", Tab.JOKES, x + 5, y + 155);
        addTabButton("Comfort", Tab.COMFORT, x + 5, y + 180);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 205);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§6X"), button -> this.close())
                .dimensions(x + 365, y + 10, 25, 20).build());

        this.addDrawableChild(new SliderWidget(x + 290, y + 230, 90, 20, Text.literal("Прозрачность"), menuOpacity) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Прозрачность: " + (int)(this.value * 100) + "%"));
            }
            @Override
            protected void applyValue() {
                menuOpacity = (float) this.value; 
            }
        });

        if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), button -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled;
                button.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }).dimensions(x + 90, y + 70, 140, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), button -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled;
                button.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }).dimensions(x + 90, y + 100, 140, 20).build());

            // Ползунок количества частиц
            this.addDrawableChild(new SliderWidget(x + 90, y + 130, 140, 20, Text.literal("Кол-во: " + AutoRunMod.particleCount), (double)AutoRunMod.particleCount / 20.0) {
                @Override
                protected void updateMessage() {
                    AutoRunMod.particleCount = (int)(this.value * 20);
                    this.setMessage(Text.literal("Кол-во: " + AutoRunMod.particleCount));
                }
                @Override
                protected void applyValue() {}
            });

            // Ползунок радиуса
            this.addDrawableChild(new SliderWidget(x + 90, y + 160, 140, 20, Text.literal("Радиус: " + AutoRunMod.particleRadius), (double)AutoRunMod.particleRadius / 30.0) {
                @Override
                protected void updateMessage() {
                    AutoRunMod.particleRadius = (int)(this.value * 30);
                    this.setMessage(Text.literal("Радиус: " + AutoRunMod.particleRadius));
                }
                @Override
                protected void applyValue() {}
            });
        }
        else if (currentTab == Tab.JOKES) {
            // Переключатель джампскера
            this.addDrawableChild(ButtonWidget.builder(Text.literal(AutoRunMod.isJumpscareEnabled ? "§aJumpscare: ON" : "§cJumpscare: OFF"), button -> {
                AutoRunMod.isJumpscareEnabled = !AutoRunMod.isJumpscareEnabled;
                button.setMessage(Text.literal(AutoRunMod.isJumpscareEnabled ? "§aJumpscare: ON" : "§cJumpscare: OFF"));
            }).dimensions(x + 90, y + 60, 140, 20).build());

            // Кнопка триггера
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§cTRIGGER JUMPSCARE"), button -> {
                if (AutoRunMod.isJumpscareEnabled) {
                    AutoRunMod.triggerJumpscare = true;
                }
            }).dimensions(x + 90, y + 100, 140, 20).build());
        }
        // ... (остальные вкладки без изменений, добавь их сюда)
    }

    // Остальные методы (addTabButton, tick, renderBackground, render) оставь как в прошлом коде, но добавь отрисовку текста для новых элементов.
}
