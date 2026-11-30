package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.Random;

public class AutoRunMod implements ClientModInitializer {
    
    // Глобальные переменные
    public static boolean isWatermarkEnabled = true;
    public static boolean isSprintEnabled = false;
    public static boolean autoRunEnabled = false;
    public static boolean isFlyEnabled = false;
    
    public static boolean isEspEnabled = false;
    public static boolean espBox = true;
    public static boolean espTracer = true;
    
    public static boolean isChinaHatEnabled = false;
    public static boolean isParticlesEnabled = false;
    public static boolean triggerJumpscare = false;
    
    public static int particleCount = 5;
    public static int particleRadius = 10;

    private static KeyBinding openGuiKey;
    private static final Random random = new Random();

    @Override
    public void onInitializeClient() {
        // Регистрация рендеров
        HudRenderCallback.EVENT.register(new Watermark());
        EspRenderer.register();
        CosmeticRenderer.register();

        // Кнопка открытия меню (Английская R)
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.autorun.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

            // --- СПРИНТ ---
            if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                client.player.setSprinting(true);
            }

            // --- ПОЛЕТ ---
            if (isFlyEnabled) {
                client.player.getAbilities().allowFlying = true;
                client.player.getAbilities().flying = true;
            } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                client.player.getAbilities().allowFlying = false;
                client.player.getAbilities().flying = false;
            }
            
            // --- ЧАСТИЦЫ ---
            if (isParticlesEnabled && client.world != null) {
                for (int i = 0; i < particleCount; i++) {
                    double offsetX = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double offsetY = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double offsetZ = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD,
                        client.player.getX() + offsetX, client.player.getY() + offsetY, client.player.getZ() + offsetZ, 0, 0.05, 0);
                }
            }

            // --- ДЖАМПСКЕР ---
            if (triggerJumpscare && client.currentScreen == null) {
                client.setScreen(new JumpscareScreen());
                triggerJumpscare = false; // Сбрасываем
            }
        });
    }
}
