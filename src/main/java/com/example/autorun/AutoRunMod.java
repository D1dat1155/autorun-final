package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AutoRunMod implements ClientModInitializer {

    // --- НАСТРОЙКИ ---
    public static boolean isWatermarkEnabled = true;
    public static boolean autoRunEnabled = false;
    public static boolean isSprintEnabled = false;
    public static boolean isFlyEnabled = false;
    public static boolean isEspEnabled = false;
    public static boolean espBox = true;
    public static boolean espTracer = true;
    public static boolean isChinaHatEnabled = false;
    public static boolean isParticlesEnabled = false;
    public static boolean isJumpscareEnabled = false;
    public static boolean triggerJumpscare = false;
    
    // Новый модуль
    public static boolean isAirListEnabled = false;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // Регистрация рендереров
        HudRenderCallback.EVENT.register(new Watermark());
        HudRenderCallback.EVENT.register(new AirListRenderer()); // <--- Новый рендерер
        EspRenderer.register();
        CosmeticRenderer.register();

        // ... (Остальной код без изменений: бинды, тик-события, логика спринта, полета и т.д.)
    }
}
