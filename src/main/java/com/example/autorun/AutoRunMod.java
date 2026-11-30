package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AutoRunMod implements ClientModInitializer {
    public static final String MOD_ID = "autorun";

    // --- Твои старые настройки ---
    public static boolean autoRunEnabled = false;

    // --- НОВЫЕ ПЕРЕМЕННЫЕ, КОТОРЫЕ ТРЕБУЕТ КОМПИЛЯТОР ---
    public static boolean isAirListEnabled = false;
    public static boolean isChinaHatEnabled = false;
    public static float aimBotRange = 4.5f; // Радиус аимбота
    public static float aimBotSpeed = 1.0f; // Скорость аимбота
    public static boolean isWatermarkEnabled = false;

    private static KeyBinding openGuiKey;
    private static boolean keysPressedByMod = false;

    @Override
    public void onInitializeClient() {
        // Включаем ESP
        EspRenderer.register(); 
        
        // Если ИИ создал отдельные классы для HUD или косметики, их тоже нужно включить здесь.
        // Например: WatermarkRenderer.register();

        // Регистрация клавиши (Right Shift)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.autorun"
        ));

        // Логика Автобега
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new AutoRunScreen());
            }
            if (client.player == null) return;
            if (client.currentScreen != null) {
                releaseMovementKeys(client);
                return;
            }
            if (autoRunEnabled) {
                client.options.forwardKey.setPressed(true);
                client.options.sprintKey.setPressed(true);
                keysPressedByMod = true;
            } else if (keysPressedByMod) {
                releaseMovementKeys(client);
                keysPressedByMod = false;
            }
        });
    }

    private static void releaseMovementKeys(MinecraftClient client) {
        if (client.options != null) {
            client.options.forwardKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
        }
        keysPressedByMod = false;
    }
}
