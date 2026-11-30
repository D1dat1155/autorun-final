package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AutoRunMod implements ClientModInitializer {
    
    // Глобальные настройки (состояния кнопок в меню)
    public static boolean isWatermarkEnabled = true;
    public static boolean autoRunEnabled = false;
    public static boolean isSprintEnabled = false;
    public static boolean isFlyEnabled = false;
    
    // Настройки ESP
    public static boolean isEspEnabled = false;
    public static boolean espBox = true;
    public static boolean espTracer = true;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // 1. Включаем ватермарку
        HudRenderCallback.EVENT.register(new Watermark());

        // 2. Включаем ESP (отрисовка боксов и линий)
        EspRenderer.register();

        // 3. Кнопка открытия меню (Right Shift)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.autorun.general"
        ));

        // 4. Главный тик-слушатель (срабатывает каждый тик игры)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Открытие меню
            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

            // Если игрок загружен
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
                
                // --- ЛОГИКА АВТО-БЕГА (Если ты её используешь) ---
                if (autoRunEnabled && client.options.forwardKey.isPressed()) {
                    // Тут может быть твоя логика для авто-бега, если она отличается
                }
            }
        });
    }
}
