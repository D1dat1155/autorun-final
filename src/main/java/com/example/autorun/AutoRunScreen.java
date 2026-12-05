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
    private boolean showColorPicker = false;
    private boolean isDraggingHud = false;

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
        float s = AutoRunMod.menuScale;
        int w = (int)(450 * s);
        int h = (int)(280 * s);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // Вкладки слева
        addTabButton("Combat", Tab.COMBAT, x + 5, y + (int)(40 * s), (int)(90 * s), (int)(20 * s));
        addTabButton("Movement", Tab.MOVEMENT, x + 5, y + (int)(65 * s), (int)(90 * s), (int)(20 * s));
        addTabButton("Visuals", Tab.VISUALS, x + 5, y + (int)(90 * s), (int)(90 * s), (int)(20 * s));
        addTabButton("Targets", Tab.TARGETS, x + 5, y + (int)(115 * s), (int)(90 * s), (int)(20 * s));
        addTabButton("Misc", Tab.MISC, x + 5, y + (int)(140 * s), (int)(90 * s), (int)(20 * s));
        addTabButton("Settings", Tab.SETTINGS, x + 5, y + (int)(235 * s), (int)(90 * s), (int)(20 * s));

        this.addDrawableChild(new RoundedButton(x + (int)(420 * s), y + (int)(10 * s), (int)(20 * s), (int)(20 * s), Text.literal("§cX"), b -> this.close()));

        int btnX = x + (int)(120 * s);
        int btnW = (int)(150 * s);
        int btnH = (int)(20 * s);
        int step = (int)(25 * s); // Шаг между кнопками

        // --- ВКЛАДКА COMBAT ---
        if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s), btnW, btnH, Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"), b -> {
                AutoRunMod.isAimBotEnabled = !AutoRunMod.isAimBotEnabled; b.setMessage(Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step, btnW, btnH, Text.literal(AutoRunMod.isKillAuraEnabled ? "§aKillAura: ON" : "§cKillAura: OFF"), b -> {
                AutoRunMod.isKillAuraEnabled = !AutoRunMod.isKillAuraEnabled; b.setMessage(Text.literal(AutoRunMod.isKillAuraEnabled ? "§aKillAura: ON" : "§cKillAura: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 2, btnW, btnH, Text.literal(AutoRunMod.isAutoTotemEnabled ? "§aAutoTotem: ON" : "§cAutoTotem: OFF"), b -> {
                AutoRunMod.isAutoTotemEnabled = !AutoRunMod.isAutoTotemEnabled; b.setMessage(Text.literal(AutoRunMod.isAutoTotemEnabled ? "§aAutoTotem: ON" : "§cAutoTotem: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 3, btnW, btnH, Text.literal(AutoRunMod.isSprintEnabled ? "§aSprint: ON" : "§cSprint: OFF"), b -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; b.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aSprint: ON" : "§cSprint: OFF"));
            }));
        } 
        // --- ВКЛАДКА MOVEMENT ---
        else if (currentTab == Tab.MOVEMENT) {
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s), btnW, btnH, Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"), b -> {
                AutoRunMod.isFlyEnabled = !AutoRunMod.isFlyEnabled; b.setMessage(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step, btnW, btnH, Text.literal(AutoRunMod.isFreelookEnabled ? "§aFreelook: ON" : "§cFreelook: OFF"), b -> {
                AutoRunMod.isFreelookEnabled = !AutoRunMod.isFreelookEnabled; b.setMessage(Text.literal(AutoRunMod.isFreelookEnabled ? "§aFreelook: ON" : "§cFreelook: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 2, btnW, btnH, Text.literal(AutoRunMod.isScaffoldEnabled ? "§aScaffold: ON" : "§cScaffold: OFF"), b -> {
                AutoRunMod.isScaffoldEnabled = !AutoRunMod.isScaffoldEnabled; b.setMessage(Text.literal(AutoRunMod.isScaffoldEnabled ? "§aScaffold: ON" : "§cScaffold: OFF"));
            }));
        }
        // --- ВКЛАДКА VISUALS ---
        else if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s), btnW, btnH, Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), b -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled; b.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step, btnW, btnH, Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), b -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 2, btnW, btnH, Text.literal(AutoRunMod.isTrailsEnabled ? "§aTrails: ON" : "§cTrails: OFF"), b -> {
                AutoRunMod.isTrailsEnabled = !AutoRunMod.isTrailsEnabled; b.setMessage(Text.literal(AutoRunMod.isTrailsEnabled ? "§aTrails: ON" : "§cTrails: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 3, btnW, btnH, Text.literal(AutoRunMod.isJumpCirclesEnabled ? "§aJump Circles: ON" : "§cJump Circles: OFF"), b -> {
                AutoRunMod.isJumpCirclesEnabled = !AutoRunMod.isJumpCirclesEnabled; b.setMessage(Text.literal(AutoRunMod.isJumpCirclesEnabled ? "§aJump Circles: ON" : "§cJump Circles: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 4, btnW, btnH, Text.literal(AutoRunMod.isTargetHudEnabled ? "§aTarget HUD: ON" : "§cTarget HUD: OFF"), b -> {
                AutoRunMod.isTargetHudEnabled = !AutoRunMod.isTargetHudEnabled; b.setMessage(Text.literal(AutoRunMod.isTargetHudEnabled ? "§aTarget HUD: ON" : "§cTarget HUD: OFF"));
            }));
            
            String swingText = switch (AutoRunMod.swingMode) {
                case 1 -> "§eSwing: Sideways"; case 2 -> "§eSwing: Overhead"; case 3 -> "§eSwing: Spin"; default -> "§aSwing: Default";
            };
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 5, btnW, btnH, Text.literal(swingText), b -> {
                AutoRunMod.swingMode++;
                if (AutoRunMod.swingMode > 3) AutoRunMod.swingMode = 0;
                String newText = switch (AutoRunMod.swingMode) {
                    case 1 -> "§eSwing: Sideways"; case 2 -> "§eSwing: Overhead"; case 3 -> "§eSwing: Spin"; default -> "§aSwing: Default";
                };
                b.setMessage(Text.literal(newText));
            }));
        }
        // --- ВКЛАДКА TARGETS ---
        else if (currentTab == Tab.TARGETS) {
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s), btnW, btnH, Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"), b -> {
                AutoRunMod.isEspEnabled = !AutoRunMod.isEspEnabled; b.setMessage(Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step, btnW, btnH, Text.literal(AutoRunMod.espBox ? "§a3D Box: ON" : "§c3D Box: OFF"), b -> {
                AutoRunMod.espBox = !AutoRunMod.espBox; b.setMessage(Text.literal(AutoRunMod.espBox ? "§a3D Box: ON" : "§c3D Box: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 2, btnW, btnH, Text.literal(AutoRunMod.espSkeleton ? "§aSkeleton: ON" : "§cSkeleton: OFF"), b -> {
                AutoRunMod.espSkeleton = !AutoRunMod.espSkeleton; b.setMessage(Text.literal(AutoRunMod.espSkeleton ? "§aSkeleton: ON" : "§cSkeleton: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 3, btnW, btnH, Text.literal(AutoRunMod.espTracer ? "§aTracer: ON" : "§cTracer: OFF"), b -> {
                AutoRunMod.espTracer = !AutoRunMod.espTracer; b.setMessage(Text.literal(AutoRunMod.espTracer ? "§aTracer: ON" : "§cTracer: OFF"));
            }));
        }
        // --- ВКЛАДКА MISC ---
        else if (currentTab == Tab.MISC) {
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s), btnW, btnH, Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"), b -> {
                AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled; b.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step, btnW, btnH, Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"), b -> {
                AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled; b.setMessage(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 2, btnW, btnH, Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"), b -> {
                AutoRunMod.isXRayEnabled = !AutoRunMod.isXRayEnabled; b.setMessage(Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(60 * s) + step * 3, btnW, btnH, Text.literal(AutoRunMod.isJumpParticlesEnabled ? "§aJump Particles: ON" : "§cJump Particles: OFF"), b -> {
                AutoRunMod.isJumpParticlesEnabled = !AutoRunMod.isJumpParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isJumpParticlesEnabled ? "§aJump Particles: ON" : "§cJump Particles: OFF"));
            }));
        }
        // --- ВКЛАДКА SETTINGS ---
        else if (currentTab == Tab.SETTINGS) {
            // Под-вкладки 1, 2, 3, 4
            this.addDrawableChild(new RoundedButton(btnX, y + (int)(45 * s), (int)(30 * s), (int)(15 * s), Text.literal("1"), b -> { currentSub = SettingsSub.MAIN; this.clearAndInit(); }));
            this.addDrawableChild(new RoundedButton(btnX + (int)(35 * s), y + (int)(45 * s), (int)(30 * s), (int)(15 * s), Text.literal("2"), b -> { currentSub = SettingsSub.COLORS; this.clearAndInit(); }));
            this.addDrawableChild(new RoundedButton(btnX + (int)(70 * s), y + (int)(45 * s), (int)(30 * s), (int)(15 * s), Text.literal("3"), b -> { currentSub = SettingsSub.HAT; this.clearAndInit(); }));
            this.addDrawableChild(new RoundedButton(btnX + (int)(105 * s), y + (int)(45 * s), (int)(30 * s), (int)(15 * s), Text.literal("4"), b -> { currentSub = SettingsSub.KILLAURA; this.clearAndInit(); }));

            if (currentSub == SettingsSub.MAIN) {
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s), btnW, btnH, Text.literal("Totem HP: " + (int)AutoRunMod.totemHp), AutoRunMod.totemHp / 20.0) {
                    @Override protected void updateMessage() { AutoRunMod.totemHp = (float)(this.value * 20.0); this.setMessage(Text.literal("Totem HP: " + (int)AutoRunMod.totemHp)); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s) + step, btnW, btnH, Text.literal("Jump Circle: " + String.format("%.1f", AutoRunMod.jumpCircleSize)), AutoRunMod.jumpCircleSize / 5.0) {
                    @Override protected void updateMessage() { AutoRunMod.jumpCircleSize = (float)(this.value * 5.0); this.setMessage(Text.literal("Jump Circle: " + String.format("%.1f", AutoRunMod.jumpCircleSize))); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s) + step * 2, btnW, btnH, Text.literal("Menu Scale: " + String.format("%.1f", AutoRunMod.menuScale)), AutoRunMod.menuScale) {
                    @Override protected void updateMessage() { AutoRunMod.menuScale = (float)this.value; this.setMessage(Text.literal("Menu Scale: " + String.format("%.1f", AutoRunMod.menuScale))); }
                    @Override protected void applyValue() { AutoRunScreen.this.clearAndInit(); } // Перестраиваем меню при изменении
                });
            } else if (currentSub == SettingsSub.COLORS) {
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s), btnW, btnH, Text.literal("Opacity: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                    @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Opacity: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new RoundedButton(btnX, y + (int)(70 * s) + step, btnW, btnH, Text.literal("Set Color"), b -> { this.showColorPicker = !this.showColorPicker; }));
            } else if (currentSub == SettingsSub.HAT) {
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s), btnW, btnH, Text.literal("Scale: " + String.format("%.1f", AutoRunMod.hatScale)), AutoRunMod.hatScale / 2.0) {
                    @Override protected void updateMessage() { AutoRunMod.hatScale = (float)(this.value * 2.0); this.setMessage(Text.literal("Scale: " + String.format("%.1f", AutoRunMod.hatScale))); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s) + step, btnW, btnH, Text.literal("Droop: " + String.format("%.1f", AutoRunMod.hatDroop)), AutoRunMod.hatDroop) {
                    @Override protected void updateMessage() { AutoRunMod.hatDroop = (float)this.value; this.setMessage(Text.literal("Droop: " + String.format("%.1f", AutoRunMod.hatDroop))); }
                    @Override protected void applyValue() {}
                });
            } else if (currentSub == SettingsSub.KILLAURA) {
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s), btnW, btnH, Text.literal("Range: " + String.format("%.1f", AutoRunMod.killAuraRange)), AutoRunMod.killAuraRange / 6.0) {
                    @Override protected void updateMessage() { AutoRunMod.killAuraRange = (float)(this.value * 6.0); this.setMessage(Text.literal("Range: " + String.format("%.1f", AutoRunMod.killAuraRange))); }
                    @Override protected void applyValue() {}
                });
                this.addDrawableChild(new SliderWidget(btnX, y + (int)(70 * s) + step, btnW, btnH, Text.literal("CPS: " + AutoRunMod.killAuraCPS), AutoRunMod.killAuraCPS / 20.0) {
                    @Override protected void updateMessage() { AutoRunMod.killAuraCPS = (int)(this.value * 20.0); this.setMessage(Text.literal("CPS: " + AutoRunMod.killAuraCPS)); }
                    @Override protected void applyValue() {}
                });
            }
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y, int w, int h) {
        this.addDrawableChild(new RoundedButton(x, y, w, h, Text.literal(name), b -> { this.currentTab = tab; this.currentSub = SettingsSub.MAIN; this.clearAndInit(); }));
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float s = AutoRunMod.menuScale;
        int w = (int)(450 * s);
        int h = (int)(280 * s);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        context.fill(0, 0, this.width, this.height, 0x80000000);

        int r = (int)(AutoRunMod.menuRed * 255), g = (int)(AutoRunMod.menuGreen * 255), b = (int)(AutoRunMod.menuBlue * 255), a = (int)(AutoRunMod.menuOpacity * 255);
        int bgColor = (a << 24) | (r << 16) | (g << 8) | b;

        drawRoundedRect(context, x, y, w, h, bgColor);
        drawRoundedRect(context, x, y, (int)(100 * s), h, 0xE50A0A0A);

        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6Gravity"), x + (int)(15 * s), y + (int)(15 * s), 0xFFFFFFFF);
        context.fill(x + (int)(15 * s), y + (int)(30 * s), x + (int)(85 * s), y + (int)(31 * s), 0xFF333333);

        String title = switch (currentTab) {
            case COMBAT -> "Combat"; case MOVEMENT -> "Movement"; case VISUALS -> "Visuals"; case TARGETS -> "Targets"; case MISC -> "Misc"; case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal(title), x + (int)(120 * s), y + (int)(25 * s), 0xFFFFFFFF);
        context.fill(x + (int)(120 * s), y + (int)(40 * s), x + w - (int)(20 * s), y + (int)(41 * s), 0xFF333333);

        // Отрисовка палитры цветов
        if (showColorPicker) {
            int px = x + (int)(120 * s);
            int py = y + (int)(130 * s);
            int pw = (int)(200 * s);
            int ph = (int)(90 * s);

            drawRoundedRect(context, px, py, pw, ph, 0xFF151515);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Выберите цвет:"), px + 10, py + 10, 0xFFFFFFFF);
            
            context.fill(px + 10, py + 30, px + 30, py + 50, 0xFF151515); 
            context.fill(px + 40, py + 30, px + 60, py + 50, 0xFF8800FF); 
            context.fill(px + 70, py + 30, px + 90, py + 50, 0xFF0000FF); 
            context.fill(px + 100, py + 30, px + 120, py + 50, 0xFFFF0000); 
            context.fill(px + 130, py + 30, px + 150, py + 50, 0xFF00FF00); 
            context.fill(px + 160, py + 30, px + 180, py + 50, 0xFFFFFFFF); 
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (showColorPicker && button == 0) {
            float s = AutoRunMod.menuScale;
            int x = (this.width - (int)(450 * s)) / 2;
            int y = (this.height - (int)(280 * s)) / 2;
            int px = x + (int)(120 * s);
            int py = y + (int)(130 * s);

            if (mouseX >= px + 10 && mouseX <= px + 30 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.1f; AutoRunMod.menuGreen = 0.1f; AutoRunMod.menuBlue = 0.15f; showColorPicker = false; return true; }
            if (mouseX >= px + 40 && mouseX <= px + 60 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.53f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 70 && mouseX <= px + 90 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 100 && mouseX <= px + 120 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 0.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 130 && mouseX <= px + 150 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 0.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 160 && mouseX <= px + 180 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true; }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
                                                                                        }
