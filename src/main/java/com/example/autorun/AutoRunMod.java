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

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // 1. Включаем ватермарку
        HudRenderCallback.EVENT.register(new Watermark());

        // 2. Кнопка открытия меню (Right Shift)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.autorun.general"
        ));

        // 3. Слушатель нажатий
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Открытие меню
            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

            // --- ЛОГИКА СПРИНТА (TOGGLE SPRINT) ---
            if (client.player != null) {
                if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                    client.player.setSprinting(true); // Принудительно включаем бег
                }
            }
        });
    }
}
