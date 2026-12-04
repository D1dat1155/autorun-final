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

    // --- Современная кнопка в стиле Nursultan ---
    public static class ModernButton extends ButtonWidget {
        public ModernButton(int x, int y, int width, int height, Text message, PressAction onPress) {
            super(x, y, width, height, message, onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
        }
        @Override protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            // Темный фон, при наведении становится чуть светлее
            int bgColor = this.isHovered() ? 0xFF2C2C3A : 0xFF1A1A24;
            
            // Рисуем кнопку
            drawRoundedRect(context, getX(), getY(), getWidth(), getHeight(), bgColor);
            
            // Неоновая полоска слева при наведении
            if (this.isHovered()) {
                context.fill(getX(), getY() + 4, getX() + 2, getY() + getHeight() - 4, 0xFFAA00FF);
            }
            
            MinecraftClient mc = MinecraftClient.getInstance();
            context.drawCenteredTextWithShadow(mc.textRenderer, getMessage(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, 0xFFFFFFFF);
        }
    }

    // --- Кнопка вкладки (Tabs) ---
    public static class TabButton extends ButtonWidget {
        private final boolean isSelected;
        public TabButton(int x, int y, int width, int height, Text message, PressAction onPress, boolean isSelected) {
            super(x, y, width, height, message, onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
            this.isSelected = isSelected;
        }
        @Override protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            if (isSelected) {
                drawRoundedRect(context, getX(), getY(), getWidth(), getHeight(), 0xFFAA00FF); // Фиолетовый
            } else if (this.isHovered()) {
                drawRoundedRect(context, getX(), getY(), getWidth(), getHeight(), 0x30FFFFFF); // Легкая подсветка
            }
            MinecraftClient mc = MinecraftClient.getInstance();
            int textColor = isSelected ? 0xFFFFFFFF : 0xFFAAAAAA;
            context.drawTextWithShadow(mc.textRenderer, getMessage(), getX() + 10, getY() + (getHeight() - 8) / 2, textColor);
        }
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - 500) / 2; // Меню стало чуть шире
        int y = (this.height - 300) / 2;

        // Добавляем вкладки с новым дизайном
        addTabButton("Combat", Tab.COMBAT, x + 10, y + 50);
        addTabButton("Movement", Tab.MOVEMENT, x + 10, y + 75);
        addTabButton("Visuals", Tab.VISUALS, x + 10, y + 100);
        addTabButton("Targets", Tab.TARGETS, x + 10, y + 125);
        addTabButton("Misc", Tab.MISC, x + 10, y + 150);
        addTabButton("Settings", Tab.SETTINGS, x + 10, y + 250);

        this.addDrawableChild(new ModernButton(x + 460, y + 10, 20, 20, Text.literal("§cX"), b -> this.close()));

        if (currentTab == Tab.COMBAT) {
            this.addDrawableChild(new ModernButton(x + 140, y + 60, 180, 20, Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"), b -> {
                AutoRunMod.isSprintEnabled = !AutoRunMod.isSprintEnabled; b.setMessage(Text.literal(AutoRunMod.isSprintEnabled ? "§aAuto Sprint: ON" : "§cAuto Sprint: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 90, 180, 20, Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"), b -> {
                AutoRunMod.isAimBotEnabled = !AutoRunMod.isAimBotEnabled; b.setMessage(Text.literal(AutoRunMod.isAimBotEnabled ? "§aAimBot: ON" : "§cAimBot: OFF"));
            }));
        } 
        else if (currentTab == Tab.MOVEMENT) {
            this.addDrawableChild(new ModernButton(x + 140, y + 60, 180, 20, Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"), b -> {
                AutoRunMod.isFlyEnabled = !AutoRunMod.isFlyEnabled; b.setMessage(Text.literal(AutoRunMod.isFlyEnabled ? "§aFly: ON" : "§cFly: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 90, 180, 20, Text.literal(AutoRunMod.isFreelookEnabled ? "§aFreelook: ON" : "§cFreelook: OFF"), b -> {
                AutoRunMod.isFreelookEnabled = !AutoRunMod.isFreelookEnabled; b.setMessage(Text.literal(AutoRunMod.isFreelookEnabled ? "§aFreelook: ON" : "§cFreelook: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 120, 180, 20, Text.literal(AutoRunMod.isScaffoldEnabled ? "§aScaffold: ON" : "§cScaffold: OFF"), b -> {
                AutoRunMod.isScaffoldEnabled = !AutoRunMod.isScaffoldEnabled; b.setMessage(Text.literal(AutoRunMod.isScaffoldEnabled ? "§aScaffold: ON" : "§cScaffold: OFF"));
            }));
        }
        else if (currentTab == Tab.VISUALS) {
            this.addDrawableChild(new ModernButton(x + 140, y + 60, 180, 20, Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"), b -> {
                AutoRunMod.isChinaHatEnabled = !AutoRunMod.isChinaHatEnabled; b.setMessage(Text.literal(AutoRunMod.isChinaHatEnabled ? "§aChina Hat: ON" : "§cChina Hat: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 90, 180, 20, Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"), b -> {
                AutoRunMod.isParticlesEnabled = !AutoRunMod.isParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isParticlesEnabled ? "§aParticles: ON" : "§cParticles: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 120, 180, 20, Text.literal(AutoRunMod.isTrailsEnabled ? "§aTrails: ON" : "§cTrails: OFF"), b -> {
                AutoRunMod.isTrailsEnabled = !AutoRunMod.isTrailsEnabled; b.setMessage(Text.literal(AutoRunMod.isTrailsEnabled ? "§aTrails: ON" : "§cTrails: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 150, 180, 20, Text.literal(AutoRunMod.isTargetHudEnabled ? "§aTarget HUD: ON" : "§cTarget HUD: OFF"), b -> {
                AutoRunMod.isTargetHudEnabled = !AutoRunMod.isTargetHudEnabled; b.setMessage(Text.literal(AutoRunMod.isTargetHudEnabled ? "§aTarget HUD: ON" : "§cTarget HUD: OFF"));
            }));
            
            String swingText = switch (AutoRunMod.swingMode) {
                case 1 -> "§eSwing: Sideways";
                case 2 -> "§eSwing: Overhead";
                case 3 -> "§eSwing: Spin";
                default -> "§aSwing: Default";
            };
            this.addDrawableChild(new ModernButton(x + 140, y + 180, 180, 20, Text.literal(swingText), b -> {
                AutoRunMod.swingMode++;
                if (AutoRunMod.swingMode > 3) AutoRunMod.swingMode = 0;
                String newText = switch (AutoRunMod.swingMode) {
                    case 1 -> "§eSwing: Sideways";
                    case 2 -> "§eSwing: Overhead";
                    case 3 -> "§eSwing: Spin";
                    default -> "§aSwing: Default";
                };
                b.setMessage(Text.literal(newText));
            }));
        }
        else if (currentTab == Tab.TARGETS) {
            this.addDrawableChild(new ModernButton(x + 140, y + 60, 180, 20, Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"), b -> {
                AutoRunMod.isEspEnabled = !AutoRunMod.isEspEnabled; b.setMessage(Text.literal(AutoRunMod.isEspEnabled ? "§aESP: ON" : "§cESP: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 90, 180, 20, Text.literal(AutoRunMod.espBox ? "§a3D Box: ON" : "§c3D Box: OFF"), b -> {
                AutoRunMod.espBox = !AutoRunMod.espBox; b.setMessage(Text.literal(AutoRunMod.espBox ? "§a3D Box: ON" : "§c3D Box: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 120, 180, 20, Text.literal(AutoRunMod.espSkeleton ? "§aSkeleton: ON" : "§cSkeleton: OFF"), b -> {
                AutoRunMod.espSkeleton = !AutoRunMod.espSkeleton; b.setMessage(Text.literal(AutoRunMod.espSkeleton ? "§aSkeleton: ON" : "§cSkeleton: OFF"));
            }));
        }
        else if (currentTab == Tab.MISC) {
            this.addDrawableChild(new ModernButton(x + 140, y + 60, 180, 20, Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"), b -> {
                AutoRunMod.isWatermarkEnabled = !AutoRunMod.isWatermarkEnabled; b.setMessage(Text.literal(AutoRunMod.isWatermarkEnabled ? "§aWatermark: ON" : "§cWatermark: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 90, 180, 20, Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"), b -> {
                AutoRunMod.isAirListEnabled = !AutoRunMod.isAirListEnabled; b.setMessage(Text.literal(AutoRunMod.isAirListEnabled ? "§aAirList: ON" : "§cAirList: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 120, 180, 20, Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"), b -> {
                AutoRunMod.isXRayEnabled = !AutoRunMod.isXRayEnabled; b.setMessage(Text.literal(AutoRunMod.isXRayEnabled ? "§aX-Ray: ON" : "§cX-Ray: OFF"));
            }));
            this.addDrawableChild(new ModernButton(x + 140, y + 150, 180, 20, Text.literal(AutoRunMod.isJumpParticlesEnabled ? "§aJump Particles: ON" : "§cJump Particles: OFF"), b -> {
                AutoRunMod.isJumpParticlesEnabled = !AutoRunMod.isJumpParticlesEnabled; b.setMessage(Text.literal(AutoRunMod.isJumpParticlesEnabled ? "§aJump Particles: ON" : "§cJump Particles: OFF"));
            }));
        }
        else if (currentTab == Tab.SETTINGS) {
            this.addDrawableChild(new SliderWidget(x + 140, y + 70, 200, 20, Text.literal("Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%"), AutoRunMod.menuOpacity) {
                @Override protected void updateMessage() { AutoRunMod.menuOpacity = (float)this.value; this.setMessage(Text.literal("Прозрачность: " + (int)(AutoRunMod.menuOpacity * 100) + "%")); }
                @Override protected void applyValue() {}
            });
            this.addDrawableChild(new ModernButton(x + 140, y + 110, 200, 20, Text.literal("Цвет меню..."), b -> { this.showColorPicker = !this.showColorPicker; }));
        }
    }

    private void addTabButton(String name, Tab tab, int x, int y) {
        this.addDrawableChild(new TabButton(x, y, 110, 20, Text.literal(name), b -> { 
            this.currentTab = tab; 
            this.showColorPicker = false; 
            this.clearAndInit(); 
        }, this.currentTab == tab));
    }

    // Утилита для рисования закругленных прямоугольников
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
        // 1. Затемняем мир (эффект открытого меню)
        context.fill(0, 0, this.width, this.height, 0xA0000000);

        int w = 500, h = 300;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        // 2. Имитация тени позади меню (создает глубину)
        drawRoundedRect(context, x - 2, y - 2, w + 4, h + 4, 0x40000000);

        // 3. Основной фон меню (Матовое стекло - почти непрозрачный темный цвет)
        int r = (int)(AutoRunMod.menuRed * 255), g = (int)(AutoRunMod.menuGreen * 255), b = (int)(AutoRunMod.menuBlue * 255), a = (int)(AutoRunMod.menuOpacity * 255);
        int mainBg = (a << 24) | (r << 16) | (g << 8) | b;
        drawRoundedRect(context, x, y, w, h, mainBg);

        // 4. Левая панель (сайдбар) - делаем чуть темнее
        drawRoundedRect(context, x, y, 130, h, 0xE60D0D12); // Темный графит

        // 5. Акцентная неоновая линия (как в Nursultan)
        context.fill(x + 130, y, x + w, y + 2, 0xFFAA00FF); // Фиолетовый

        // 6. Заголовок и разделители
        context.drawTextWithShadow(this.textRenderer, Text.literal("§l§6Gravity"), x + 20, y + 20, 0xFFFFFFFF);
        context.fill(x + 20, y + 35, x + 110, y + 36, 0xFFAA00FF); // Полоска под логотипом

        String title = switch (currentTab) {
            case COMBAT -> "Combat"; case MOVEMENT -> "Movement"; case VISUALS -> "Visuals"; case TARGETS -> "Targets"; case MISC -> "Misc"; case SETTINGS -> "Settings";
        };
        context.drawTextWithShadow(this.textRenderer, Text.literal("§l" + title), x + 140, y + 25, 0xFFFFFFFF);
        context.fill(x + 140, y + 40, x + w - 20, y + 41, 0xFF333333); // Линия под заголовком

        // 7. HUD в настройках
        if (currentTab == Tab.SETTINGS) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Перетащи карточку HUD:"), x + 140, y + 150, 0xFFAAAAAA);
            int hx = AutoRunMod.hudX;
            int hy = AutoRunMod.hudY;
            drawRoundedRect(context, hx, hy, 140, 45, 0xE6101015); // Стеклянная карточка
            context.fill(hx, hy, hx + 140, hy + 2, 0xFFAA00FF); // Неоновая полоска
            
            context.drawTextWithShadow(this.textRenderer, Text.literal("Target HUD"), hx + 42, hy + 6, 0xFFFFFFFF);
            context.fill(hx + 42, hy + 32, hx + 132, hy + 38, 0xFF2A0000); // Фон полоски ХП
            context.fill(hx + 42, hy + 32, hx + 87, hy + 38, 0xFFFF0000); // Полоска ХП
        }

        // 8. Палитра цветов
        if (showColorPicker) {
            int px = x + 140, py = y + 140;
            drawRoundedRect(context, px, py, 200, 90, 0xF015151A); // Темное окно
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
            if (mouseX >= AutoRunMod.hudX && mouseX <= AutoRunMod.hudX + 140 && mouseY >= AutoRunMod.hudY && mouseY <= AutoRunMod.hudY + 45) {
                isDraggingHud = true;
                return true;
            }
        }
        if (showColorPicker && button == 0) {
            int x = (this.width - 500) / 2, y = (this.height - 300) / 2;
            int px = x + 140, py = y + 140;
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
