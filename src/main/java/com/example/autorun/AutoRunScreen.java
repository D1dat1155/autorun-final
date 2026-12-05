package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private enum SettingsSub { MAIN, COLORS, HAT, KILLAURA }
    
    private Tab currentTab = Tab.COMBAT;
    private SettingsSub currentSub = SettingsSub.MAIN;

    public AutoRunScreen() { super(Text.literal("")); }

    public static class RoundedButton extends ButtonWidget {
        public RoundedButton(int x, int y, int width, int height, Text message, PressAction onPress) {
            super(x, y, width, height, message, onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
        }
        @Override protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            int bgColor = this.isHovered() ? 0xFFDDDDDD : 0xFFFFFFFF;
            drawRoundedRect(context, getX(), getY(), getWidth(), getHeight(), bgColor);
            MinecraftClient mc = MinecraftClient.getInstance();
            context.drawCenteredTextWithShadow(mc.textRenderer, getMessage(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, 0xFF000000);
        }
    }

    private static void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {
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

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 450) / 2;
        int y = (this.height - 280) / 2;

        addTabButton("Combat", Tab.COMBAT, x + 5, y + 40);
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + 65);
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + 90);
        addTabButton("Targets", Tab.TARGETS, x + 5, y + 115);
        addTabButton("Misc", Tab.MISC, x + 5, y + 140);
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + 235);

        this.addDrawableChild(new RoundedButton(x + 420, y + 10, 20, 20, Text.literal("§cX"), b -> this.close()));

        if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isKillAuraEnabled ? "§aKillAura: ON" : "§cKillAura: OFF"), b -> {
                AutoRunMod.isKillAuraEnabled = !AutoRunMod.isKillAuraEnabled; b.setMessage(Text.literal(AutoRunMod.isKillAuraEnabled ? "§aKillAura: ON" : "§cKillAura: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isAutoTotemEnabled ? "§aAutoTotem: ON" : "§cAutoTotem: OFF"), b -> {
                AutoRunMod.isAutoTotemEnabled = !AutoRunMod.isAutoTotemEnabled; b.setMessage(Text.literal(AutoRunMod.isAutoTotemEnabled ? "§aAutoTotem: ON" : "§cAutoTotem: OFF"));
            }));
        } 
        else if (currentTab == Tab.SETTINGS) {
            // Кнопки переключения под-вкладок
            this.addDrawableChild(new RoundedButton(x + 120, y + 45, 40, 15, Text.literal("1"), b -> { currentSub = SettingsSub.MAIN; this.clearAndInit(); }));
            this.addDrawableChild(new RoundedButton(x + 165, y + 45, 40, 15, Text.literal("2"), b -> { currentSub = SettingsSub.COLORS; this.clearAndInit(); }));
            this.addDrawableChild(new RoundedButton(x + 210, y + 45, 40, 15, Text.literal("3"), b -> { currentSub = SettingsSub.HAT; this.clearAndInit(); }));
            this.addDrawableChild(new RoundedButton(x + 255, y + 45, 40, 15, Text.literal("4"), b -> { currentSub = SettingsSub.KILLAURA; this.clearAndInit(); }));

            if (currentSub == SettingsSub.MAIN) {
                this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Totem HP: " + (int)AutoRunMod.totemHp), AutoRunMod.totemHp / 20.0) {
                    @Override protected void updateMessage() { AutoRunMod.totemHp = (float)(this.value * 20.0); this.setMessage(Text.literal("Totem HP: " + (int)AutoRunMod.totemHp)); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(x + 120, y + 100, 200, 20, Text.literal("Jump Circle Size: " + String.format("%.1f", AutoRunMod.jumpCircleSize)), AutoRunMod.jumpCircleSize / 5.0) {
                    @Override protected void updateMessage() { AutoRunMod.jumpCircleSize = (float)(this.value * 5.0); this.setMessage(Text.literal("Jump Circle Size: " + String.format("%.1f", AutoRunMod.jumpCircleSize))); }
                    @Override protected void applyValue() {}
                });
            } else if (currentSub == SettingsSub.COLORS) {
                this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Menu Opacity: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                    @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Menu Opacity: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new RoundedButton(x + 120, y + 100, 200, 20, Text.literal("Set Color"), b -> { AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 0.5f; }));
            } else if (currentSub == SettingsSub.HAT) {
                this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Hat Scale: " + String.format("%.1f", AutoRunMod.hatScale)), AutoRunMod.hatScale / 2.0) {
                    @Override protected void updateMessage() { AutoRunMod.hatScale = (float)(this.value * 2.0); this.setMessage(Text.literal("Hat Scale: " + String.format("%.1f", AutoRunMod.hatScale))); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(x + 120, y + 100, 200, 20, Text.literal("Hat Droop: " + String.format("%.1f", AutoRunMod.hatDroop)), AutoRunMod.hatDroop) {
                    @Override protected void updateMessage() { AutoRunMod.hatDroop = (float)this.value; this.setMessage(Text.literal("Hat Droop: " + String.format("%.1f", AutoRunMod.hatDroop))); }
                    @Override protected void applyValue() {}
                });
            } else if (currentSub == SettingsSub.KILLAURA) {
                this.addDrawableChild(new SliderWidget(x + 120, y + 70, 200, 20, Text.literal("Range: " + String.format("%.1f", AutoRunMod.killAuraRange)), AutoRunMod.killAuraRange / 6.0) {
                    @Override protected void updateMessage() { AutoRunMod.killAuraRange = (float)(this.value * 6.0); this.setMessage(Text.literal("Range: " + String.format("%.1f", AutoRunMod.killAuraRange))); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(x + 120, y + 100, 200, 20, Text.literal("CPS: " + AutoRunMod.killAuraCPS), AutoRunMod.killAuraCPS / 20.0) {
                    @Override protected void updateMessage() { AutoRunMod.killAuraCPS = (int)(this.value * 20.0); this.setMessage(Text.literal("CPS: " + AutoRunMod.killAuraCPS)); }
                    @Override protected void applyValue() {}
                });
            }
        }
        // ... (Остальные вкладки: Visuals, Targets, Misc добавь по аналогии из прошлых кодов)
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(new RoundedButton(x, y, 90, 20, Text.literal(name), b -> { this.currentTab = tab; this.currentSub = SettingsSub.MAIN; this.clearAndInit(); }));
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);
        int w = 450, h = 280;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        int r = (int)(AutoRunMod.menuRed * 255), g = (int)(AutoRunMod.menuGreen * 255), b = (int)(AutoRunMod.menuBlue * 255), a = (int)(AutoRunMod.menuOpacity * 255);
        int bgColor = (a << 24) | (r << 16) | (g << 8) | b;

        drawRoundedRect(context, x, y, w, h, bgColor);
        drawRoundedRect(context, x, y, 100, h, 0xE50A0A0A);

        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6Gravity"), x + 15, y + 15, 0xFFFFFFFF);
        context.fill(x + 15, y + 30, x + 85, y + 31, 0xFF333333);

        String title = switch (currentTab) {
            case COMBAT -> "Combat"; case MOVEMENT -> "Movement"; case VISUALS -> "Visuals"; case TARGETS -> "Targets"; case MISC -> "Misc"; case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + 120, y + 25, 0xFFFFFFFF);
        context.fill(x + 120, y + 40, x + w - 20, y + 41, 0xFF333333);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
                                                                                                          }
