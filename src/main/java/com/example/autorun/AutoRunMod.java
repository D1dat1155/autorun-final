package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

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
    
    // Частицы
    public static boolean isParticlesEnabled = false;
    public static int particleCount = 5;     // Количество
    public static int particleRadius = 10;   // Радиус в блоках
    
    // Джампскер
    public static boolean isJumpscareEnabled = false;
    public static boolean triggerJumpscare = false;

    private static KeyBinding openGuiKey;
    private static final Random random = new Random();

    @Override
    public void onInitializeClient() {
        // Инициализация кастомных частиц
        CustomParticles.register();
        CustomParticleFactory.register();

        HudRenderCallback.EVENT.register(new Watermark());
        EspRenderer.register();
        CosmeticRenderer.register();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.autorun.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

            if (client.player != null && client.world != null) {
                
                // Спринт
                if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                    client.player.setSprinting(true);
                }

                // Полёт
                if (isFlyEnabled) {
                    client.player.getAbilities().allowFlying = true;
                    client.player.getAbilities().flying = true;
                } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                    client.player.getAbilities().allowFlying = false;
                    client.player.getAbilities().flying = false;
                }

                // --- ЧАСТИЦЫ В МИРЕ ---
                if (isParticlesEnabled) {
                    for (int i = 0; i < particleCount; i++) {
                        // Спавним частицы в радиусе от игрока
                        double offsetX = (random.nextDouble() - 0.5) * 2 * particleRadius;
                        double offsetY = (random.nextDouble() - 0.5) * 2 * particleRadius;
                        double offsetZ = (random.nextDouble() - 0.5) * 2 * particleRadius;
                        
                        client.world.addParticle(CustomParticles.SPARKLE_PARTICLE,
                            client.player.getX() + offsetX,
                            client.player.getY() + offsetY,
                            client.player.getZ() + offsetZ,
                            0, 0.05, 0); // Легкое парение вверх
                    }
                }

                // --- ДЖАМПСКЕР ---
                if (isJumpscareEnabled && triggerJumpscare && client.currentScreen == null) {
                    client.setScreen(new DownloadingTerrainScreen(
                        () -> true, 
                        DownloadingTerrainScreen.WorldEntryReason.OTHER
                    ));
                    triggerJumpscare = false; // Сбрасываем триггер

                    // Автоматическое закрытие через 1 секунду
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
                }
            }
        });
    }
}
