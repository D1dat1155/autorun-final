package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;
import java.util.Random;

public class AutoRunMod implements ClientModInitializer {
    
    public static boolean isWatermarkEnabled = true;
    public static boolean autoRunEnabled = false;
    public static boolean isSprintEnabled = false;
    public static boolean isFlyEnabled = false;
    public static boolean isEspEnabled = false;
    public static boolean espBox = true;
    public static boolean espTracer = true;
    public static boolean isChinaHatEnabled = false;
    public static boolean isParticlesEnabled = false;
    public static int particleCount = 5;
    public static int particleRadius = 10;
    public static boolean isJumpscareEnabled = false;
    public static boolean triggerJumpscare = false;
    public static boolean isAirListEnabled = false;

    private static KeyBinding openGuiKey;
    private static final Random random = new Random();

    @Override
    public void onInitializeClient() {
        System.out.println("[AutoRun] Мод инициализируется!");
        
        // Регистрация визуала
        HudRenderCallback.EVENT.register(new Watermark());
        HudRenderCallback.EVENT.register(new AirListRenderer());
        EspRenderer.register();
        CosmeticRenderer.register();

        // Кнопка меню - R
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.autorun.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return; // Ждем загрузки мира

            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

            if (client.world != null) {
                // Спринт
                if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                    client.player.setSprinting(true);
                }
                // Полет
                if (isFlyEnabled) {
                    client.player.getAbilities().allowFlying = true;
                    client.player.getAbilities().flying = true;
                } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                    client.player.getAbilities().allowFlying = false;
                    client.player.getAbilities().flying = false;
                }
                // Частицы (Ванильные End Rod, чтобы не было ошибок сборки)
                if (isParticlesEnabled) {
                    for (int i = 0; i < particleCount; i++) {
                        double offsetX = (random.nextDouble() - 0.5) * 2 * particleRadius;
                        double offsetY = (random.nextDouble() - 0.5) * 2 * particleRadius;
                        double offsetZ = (random.nextDouble() - 0.5) * 2 * particleRadius;
                        client.world.addParticle(ParticleTypes.END_ROD,
                            client.player.getX() + offsetX, client.player.getY() + offsetY, client.player.getZ() + offsetZ,
                            0, 0.05, 0);
                    }
                }
                // Джампскер
                if (isJumpscareEnabled && triggerJumpscare && client.currentScreen == null) {
                    client.setScreen(new DownloadingTerrainScreen(() -> true, DownloadingTerrainScreen.WorldEntryReason.OTHER));
                    triggerJumpscare = false;
                    new java.util.Timer().schedule(new java.util.TimerTask() {
                        @Override public void run() {
                            client.execute(() -> {
                                if (client.currentScreen instanceof DownloadingTerrainScreen) client.setScreen(null);
                            });
                        }
                    }, 1000);
                }
            }
        });
    }
}
