package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import org.lwjgl.glfw.GLFW;

public class AutoRunMod implements ClientModInitializer {
    
    // --- ГЛОБАЛЬНЫЕ НАСТРОЙКИ (СОСТОЯНИЯ КНОПОК) ---
    
    // Основные
    public static boolean isWatermarkEnabled = true;
    public static boolean autoRunEnabled = false;
    public static boolean isSprintEnabled = false;
    public static boolean isFlyEnabled = false;
    
    // ESP
    public static boolean isEspEnabled = false;
    public static boolean espBox = true;
    public static boolean espTracer = true;

    // Визуалы и Приколы
    public static boolean isChinaHatEnabled = false;
    public static boolean isParticlesEnabled = false;
    public static boolean triggerJumpscare = false; // Флаг для запуска прыжка страха

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // 1. Включаем ватермарку
        HudRenderCallback.EVENT.register(new Watermark());

        // 2. Включаем ESP (отрисовка боксов и линий)
        EspRenderer.register();

        // 3. Включаем Косметику (Шляпа)
        CosmeticRenderer.register();

        // 4. Кнопка открытия меню (Right Shift)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.autorun.general"
        ));

        // 5. Главный тик-слушатель (срабатывает каждый тик игры - 20 раз в секунду)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Открытие меню
            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

            // Если игрок загружен в мир
            if (client.player != null) {
                
                // --- ЛОГИКА СПРИНТА (TOGGLE SPRINT) ---
                if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                    client.player.setSprinting(true); 
                }

                // --- ЛОГИКА ПОЛЕТА (FLY) ---
                if (isFlyEnabled) {
                    client.player.getAbilities().allowFlying = true;
                    client.player.getAbilities().flying = true;
                } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                    client.player.getAbilities().allowFlying = false;
                    client.player.getAbilities().flying = false;
                }
                
                // --- ЛОГИКА ЧАСТИЦ ---
                if (isParticlesEnabled && client.world != null) {
                    for (int i = 0; i < 2; i++) { // 2 частицы за тик
                        double offsetX = (client.player.getRandom().nextDouble() - 0.5) * 1.5;
                        double offsetZ = (client.player.getRandom().nextDouble() - 0.5) * 1.5;
                        
                        // Спавним частицы "End Rod" вокруг игрока
                        client.world.addParticle(ParticleTypes.END_ROD, 
                            client.player.getX() + offsetX, 
                            client.player.getY() + 0.2, 
                            client.player.getZ() + offsetZ, 
                            0, 0.1, 0);
                    }
                }

                // --- ЛОГИКА JUMPSCARE ---
                if (triggerJumpscare && client.currentScreen == null) {
                    // Открываем экран загрузки (черный экран)
                    client.setScreen(new DownloadingTerrainScreen());
                    
                    // Через 1 секунду (1000 мс) закрываем его
                    new java.util.Timer().schedule(
                        new java.util.TimerTask() {
                            @Override
                            public void run() {
                                client.execute(() -> {
                                    if (client.currentScreen instanceof DownloadingTerrainScreen) {
                                        client.setScreen(null);
                                    }
                                });
                            }
                        },
                        1000 
                    );
                    triggerJumpscare = false; // Сбрасываем флаг
                }
            }
        });
    }
}
