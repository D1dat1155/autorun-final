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

    // --- ПЕРЕМЕННЫЕ ДЛЯ ТВОИХ МОДУЛЕЙ ---
    public static boolean autoRunEnabled = false;
    public static boolean isEspEnabled = false;
    public static boolean isAimBotEnabled = false;
    public static boolean isWatermarkEnabled = false;
    public static boolean isAirListEnabled = false;
    public static boolean isChinaHatEnabled = false;
    
    public static float aimBotRange = 4.5f; 
    public static float aimBotSpeed = 1.0f; 

    private static KeyBinding openGuiKey;
    private static boolean keysPressedByMod = false;

    @Override
    public void onInitializeClient() {
        // Твой ESP
        EspRenderer.register(); 

        // Кнопка открытия меню (Right Shift)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.autorun"
        ));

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
