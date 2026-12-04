package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AutoRunScreen extends Screen {
    private enum Tab { COMBAT, MOVEMENT, VISUALS, TARGETS, MISC, SETTINGS }
    private Tab currentTab = Tab.COMBAT;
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
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"), b -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; b.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"), b -> {
                AutoRunMod.isAimBotEnabled = !AutoRunMod.isAimBotEnabled; b.setMessage(Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 120, 150, 20, Text.literal(AutoRunMod.isAutoTotemEnabled ? "§aAutoTotem: ON" : "§cAutoTotem: OFF"), b -> {
                AutoRunMod.isAutoTotemEnabled = !AutoRunMod.isAutoTotemEnabled; b.setMessage(Text.literal(AutoRunMod.isAutoTotemEnabled ? "§aAutoTotem: ON" : "§cAutoTotem: OFF"));
            }));
        } 
        else if (currentTab == Tab.MOVEMENT) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"), b -> {
                AutoRunMod.isFlyEnabled = !AutoRunMod.isFlyEnabled; b.setMessage(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isFreelookEnabled ? "§aFreelook: ON" : "§cFreelook: OFF"), b -> {
                AutoRunMod.isFreelookEnabled = !AutoRunMod.isFreelookEnabled; b.setMessage(Text.literal(AutoRunMod.isFreelookEnabled ? "§aFreelook: ON" : "§cFreelook: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 120, 150, 20, Text.literal(AutoRunMod.isScaffoldEnabled ? "§aScaffold: ON" : "§cScaffold: OFF"), b -> {
                AutoRunMod.isScaffoldEnabled = !AutoRunMod.isScaffoldEnabled; b.setMessage(Text.literal(AutoRunMod.isScaffoldEnabled ? "§aScaffold: ON" : "§cScaffold: OFF"));
            }));
        }
        else if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), b -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled; b.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), b -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 120, 150, 20, Text.literal(AutoRunMod.isTrailsEnabled ? "§aTrails: ON" : "§cTrails: OFF"), b -> {
                AutoRunMod.isTrailsEnabled = !AutoRunMod.isTrailsEnabled; b.setMessage(Text.literal(AutoRunMod.isTrailsEnabled ? "§aTrails: ON" : "§cTrails: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 150, 150, 20, Text.literal(AutoRunMod.isTargetHudEnabled ? "§aTarget HUD: ON" : "§cTarget HUD: OFF"), b -> {
                AutoRunMod.isTargetHudEnabled = !AutoRunMod.isTargetHudEnabled; b.setMessage(Text.literal(AutoRunMod.isTargetHudEnabled ? "§aTarget HUD: ON" : "§cTarget HUD: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 180, 150, 20, Text.literal(AutoRunMod.isJumpCirclesEnabled ? "§aJump Circles: ON" : "§cJump Circles: OFF"), b -> {
                AutoRunMod.isJumpCirclesEnabled = !AutoRunMod.isJumpCirclesEnabled; b.setMessage(Text.literal(AutoRunMod.isJumpCirclesEnabled ? "§aJump Circles: ON" : "§cJump Circles: OFF"));
            }));
        }
        else if (currentTab == Tab.TARGETS) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"), b -> {
                AutoRunMod.isEspEnabled = !AutoRunMod.isEspEnabled; b.setMessage(Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.espBox ? "§a3D Box: ON" : "§c3D Box: OFF"), b -> {
                AutoRunMod.espBox = !AutoRunMod.espBox; b.setMessage(Text.literal(AutoRunMod.espBox ? "§a3D Box: ON" : "§c3D Box: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 120, 150, 20, Text.literal(AutoRunMod.espSkeleton ? "§aSkeleton: ON" : "§cSkeleton: OFF"), b -> {
                AutoRunMod.espSkeleton = !AutoRunMod.espSkeleton; b.setMessage(Text.literal(AutoRunMod.espSkeleton ? "§aSkeleton: ON" : "§cSkeleton: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 150, 150, 20, Text.literal(AutoRunMod.espTracer ? "§aTracer: ON" : "§cTracer: OFF"), b -> {
                AutoRunMod.espTracer = !AutoRunMod.espTracer; b.setMessage(Text.literal(AutoRunMod.espTracer ? "§aTracer: ON" : "§cTracer: OFF"));
            }));
        }
        else if (currentTab == Tab.MISC) {
            this.addDrawableChild(new RoundedButton(x + 120, y + 60, 150, 20, Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"), b -> {
                AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled; b.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 90, 150, 20, Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"), b -> {
                AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled; b.setMessage(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 120, 150, 20, Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"), b -> {
                AutoRunMod.isXRayEnabled = !AutoRunMod.isXRayEnabled; b.setMessage(Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"));
            }));
            this.addDrawableChild(new RoundedButton(x + 120, y + 150, 150, 20, Text.literal(AutoRunMod.isJumpParticlesEnabled ? "§aJump Particles: ON" : "§cJump Particles: OFF"), b -> {
                AutoRunMod.isJumpParticlesEnabled = !AutoRunMod.isJumpParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isJumpParticlesEnabled ? "§aJump Particles: ON" : "§cJump Particles: OFF"));
            }));
        }
        else if (currentTab == Tab.SETTINGS) {
            // НАСТРОЙКИ ВСЕХ МОДУЛЕЙ ЗДЕСЬ
            this.addDrawableChild(new SliderWidget(x + 120, y + 50, 200, 20, Text.literal("Прозрачность меню: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Прозрачность меню: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                @Override protected void applyValue() {}
            });
            
            this.addDrawableChild(new SliderWidget(x + 120, y + 80, 200, 20, Text.literal("Totem HP: " + (int)AutoRunMod.totemHp), AutoRunMod.totemHp / 20.0) {
                @Override protected void updateMessage() { AutoRunMod.totemHp = (float)(this.value * 20.0); this.setMessage(Text.literal("Totem HP: " + (int)AutoRunMod.totemHp)); }
                @Override protected void applyValue() {}
            });
            
            this.addDrawableChild(new SliderWidget(x + 120, y + 110, 200, 20, Text.literal("Hat Scale: " + String.format("%.1f", AutoRunMod.hatScale)), AutoRunMod.hatScale / 2.0) {
                @Override protected void updateMessage() { AutoRunMod.hatScale = (float)(this.value * 2.0); this.setMessage(Text.literal("Hat Scale: " + String.format("%.1f", AutoRunMod.hatScale))); }
                @Override protected void applyValue() {}
            });
            
            this.addDrawableChild(new SliderWidget(x + 120, y + 140, 200, 20, Text.literal("Hat Y: " + String.format("%.1f", AutoRunMod.hatY)), (AutoRunMod.hatY + 1.0) / 2.0) {
                @Override protected void updateMessage() { AutoRunMod.hatY = (float)(this.value * 2.0 - 1.0); this.setMessage(Text.literal("Hat Y: " + String.format("%.1f", AutoRunMod.hatY))); }
                @Override protected void applyValue() {}
            });
            
            this.addDrawableChild(new SliderWidget(x + 120, y + 170, 200, 20, Text.literal("Jump Circle Size: " + String.format("%.1f", AutoRunMod.jumpCircleSize)), AutoRunMod.jumpCircleSize / 5.0) {
                @Override protected void updateMessage() { AutoRunMod.jumpCircleSize = (float)(this.value * 5.0); this.setMessage(Text.literal("Jump Circle Size: " + String.format("%.1f", AutoRunMod.jumpCircleSize))); }
                @Override protected void applyValue() {}
            });
            
            this.addDrawableChild(new RoundedButton(x + 120, y + 200, 200, 20, Text.literal("Цвет меню..."), b -> { this.showColorPicker = !this.showColorPicker; }));
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(new RoundedButton(x, y, 90, 20, Text.literal(name), b -> { this.currentTab = tab; this.showColorPicker = false; this.clearAndInit(); }));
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

        if (currentTab == Tab.SETTINGS) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Перетащи карточку HUD:"), x + 120, y + 235, 0xFFAAAAAA);
            // Убрал превью HUD из сеттинга, чтобы не мешало слайдерам. Оно есть в отдельном коде TargetHUD
        }

        if (showColorPicker) {
            int px = x + 120, py = y + 140; // Выдвигаем палитру выше, чтобы влезла
            drawRoundedRect(context, px, py, 200, 90, 0xFF151515);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Выберите цвет:"), px + 10, py + 10, 0xFFFFFFFF);
            context.fill(px + 10, py + 30, px + 30, py + 50, 0xFFFF0000); 
            context.fill(px + 40, py + 30, px + 60, py + 50, 0xFF00FF00); 
            context.fill(px + 70, py + 30, px + 90, py + 50, 0xFF0000FF); 
            context.fill(px + 100, py + 30, px + 120, py + 50, 0xFF8800FF); 
            context.fill(px + 130, py + 30, px + 150, py + 50, 0xFFFFFFFF); 
            context.fill(px + 160, py + 30, px + 180, py + 50, 0xFF1A1A1A); 
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (currentTab == Tab.SETTINGS && button == 0) {
            // Перетаскивание HUD (упрощенное)
            if (mouseX >= AutoRunMod.hudX && mouseX <= AutoRunMod.hudX + 140 && mouseY >= AutoRunMod.hudY && mouseY <= AutoRunMod.hudY + 45) {
                isDraggingHud = true;
                return true;
            }
        }
        if (showColorPicker && button == 0) {
            int x = (this.width - 450) / 2, y = (this.height - 280) / 2;
            int px = x + 120, py = y + 140;
            if (mouseX >= px + 10 && mouseX <= px + 30 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 0.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 40 && mouseX <= px + 60 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 0.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 70 && mouseX <= px + 90 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.0f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 100 && mouseX <= px + 120 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.53f; AutoRunMod.menuGreen = 0.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 130 && mouseX <= px + 150 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 1.0f; AutoRunMod.menuGreen = 1.0f; AutoRunMod.menuBlue = 1.0f; showColorPicker = false; return true; }
            if (mouseX >= px + 160 && mouseX <= px + 180 && mouseY >= py + 30 && mouseY <= py + 50) { AutoRunMod.menuRed = 0.1f; AutoRunMod.menuGreen = 0.1f; AutoRunMod.menuBlue = 0.1f; showColorPicker = false; return true; }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingHud) {
            AutoRunMod.hudX = (int) mouseX - 70; 
            AutoRunMod.hudY = (int) mouseY - 22; 
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        isDraggingHud = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
                         }
