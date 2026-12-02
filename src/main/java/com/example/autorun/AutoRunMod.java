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

    // --- Основные настройки ---
    public static boolean autoRunEnabled = false;
    public static boolean isSprintEnabled = false;
    public static boolean isAimBotEnabled = false;
    public static boolean isFlyEnabled = false;
    public static boolean isChinaHatEnabled = false;
    public static boolean isParticlesEnabled = false;
    public static boolean isEspEnabled = false;
    public static boolean espBox = false;
    public static boolean espSkeleton = false;
    public static boolean isWatermarkEnabled = false;
    public static boolean isAirListEnabled = false;
    public static boolean isCubeCraftBypassEnabled = false;
    public static boolean triggerJumpscare = false;

    // --- Настройки X-Ray (Выбор руд) ---
    public static boolean isXRayEnabled = false;
    public static boolean xrayDiamond = true;
    public static boolean xrayIron = false;
    public static boolean xrayGold = false;
    public static boolean xrayAncientDebris = false;

    // --- Настройки меню ---
    public static float menuOpacity = 0.8f;
    public static float menuRed = 0.1f;
    public static float menuGreen = 0.1f;
    public static float menuBlue = 0.1f;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        EspRenderer.register(); 
        CosmeticRenderer.register();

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
            if (autoRunEnabled || isSprintEnabled) {
                client.options.forwardKey.setPressed(true);
                client.options.sprintKey.setPressed(true);
            } else {
                releaseMovementKeys(client);
            }
        });
    }

    private static void releaseMovementKeys(MinecraftClient client) {
        if (client.options != null) {
            if (!client.options.forwardKey.isPressed() && !client.options.sprintKey.isPressed()) return;
            client.options.forwardKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
        }
    }
}
