package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, XRAY, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;
    private boolean showColorPicker = false;

    public AutoRunScreen() { super(Text.literal("")); }

    public static class RoundedButton extends ButtonWidget {
        public RoundedButton(int x, int y, int width, int height, Text message, PressAction onPress) {
            super(x, y, width, height, message, onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
        }
        @Override protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            // Белые кнопки с легкой прозрачностью (как в Ware)
            int bgColor = this.isHovered() ? 0xFFFFFFFF : 0xFFDDDDDD; 
            drawRoundedRect(context, getX(), getY(), getWidth(), getHeight(), bgColor);
            MinecraftClient mc = MinecraftClient.getInstance();
            context.drawCenteredTextWithShadow(mc.textRenderer, getMessage(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, 0xFF000000);
        }
        private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {
            int r = 4;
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

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 450) / 2;
        int y = (this.height - 280) / 2;

        addTabButton("Combat", Tab.COMBAT, x + 5, y + 40);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 65);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 90);
        addTabButton("X-Ray", Tab.XRAY, x + 5, y + 115); // Новая вкладка
        addTabButton("Targets", Tab.TARGETS, x + 5, y + 140);
        addTabButton("Misc", Tab.MISC, x + 5, y + 165);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 235);

        this.addDrawableChild(new RoundedButton(x + 420, y + 10, 20, 20, Text.literal("§cX"), b -> this.close()));

        // Combat
        if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"), b -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; b.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"), b -> {
                AutoRunMod.isAimBotEnabled = !AutoRunMod.isAimBotEnabled; b.setMessage(Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"));
            }));
        } 
        // Movement
        else if (currentTab == Tab.MOVEMENT) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"), b -> {
                AutoRunMod.isFlyEnabled = !AutoRunMod.isFlyEnabled; b.setMessage(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"));
            }));
        }
        // Visuals
        else if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), b -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled; b.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), b -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }));
        }
        // X-Ray Menu
        else if (currentTab == Tab.XRAY) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"), b -> {
                AutoRunMod.isXRayEnabled = !AutoRunMod.isXRayEnabled; b.setMessage(Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.xrayDiamond ? "§aАлмазы: ON" : "§cАлмазы: OFF"), b -> {
                AutoRunMod.xrayDiamond = !AutoRunMod.xrayDiamond; b.setMessage(Text.literal(AutoRunMod.xrayDiamond ? "§aАлмазы: ON" : "§cАлмазы: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 120, 150, 20, Text.literal(AutoRunMod.xrayIron ? "§aЖелезо: ON" : "§cЖелезо: OFF"), b -> {
                AutoRunMod.xrayIron = !AutoRunMod.xrayIron; b.setMessage(Text.literal(AutoRunMod.xrayIron ? "§aЖелезо: ON" : "§cЖелезо: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 150, 150, 20, Text.literal(AutoRunMod.xrayGold ? "§aЗолото: ON" : "§cЗолото: OFF"), b -> {
                AutoRunMod.xrayGold = !AutoRunMod.xrayGold; b.setMessage(Text.literal(AutoRunMod.xrayGold ? "§aЗолото: ON" : "§cЗолото: OFF"));
            }));
        }
        // Targets
        else if (currentTab == Tab.TARGETS) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"), b -> {
                AutoRunMod.isEspEnabled = !AutoRunMod.isEspEnabled; b.setMessage(Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"));
            }));
        }
        // Misc
        else if (currentTab == Tab.MISC) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"), b -> {
                AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled; b.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"));
            }));
        }
        // Settings
        else if (currentTab == Tab.SETTINGS) {
            this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                @Override protected void applyValue() {}
            });
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(new RoundedButton(x, y, 90, 20, Text.literal(name), b -> { this.currentTab = tab; this.clearAndInit(); }));
    }

    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {
        int r = 6;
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

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x80000000);
        
        int w = 450, h = 280;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // Стеклянный фон (полупрозрачный фиолетовый оттенок)
        int bgColor = 0x60101015; 
        drawRoundedRect(context, x, y, w, h, bgColor);
        
        // Левая панель (темнее)
        drawRoundedRect(context, x, y, 100, h, 0xE50A0A0A);

        // Верхняя фиолетовая полоска (как в Ware)
        context.fill(x + 100, y, x + w, y + 2, 0xFF8800FF);

        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6Gravity"), x + 15, y + 15, 0xFFFFFFFF);
        context.fill(x + 15, y + 30, x + 85, y + 31, 0xFF333333);

        String title = switch (currentTab) {
            case COMBAT -> "Combat"; case MOVEMENT -> "Movement"; case VISUALS -> "Visuals"; case XRAY -> "X-Ray"; case TARGETS -> "Targets"; case MISC -> "Misc"; case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 120, y + 25, 0xFFFFFFFF);
        context.fill(x + 120, y + 40, x + w - 20, y + 41, 0xFF333333);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
