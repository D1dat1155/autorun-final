package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen; // Импорт экрана
import org.lwjgl.glfw.GLFW;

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
    public static boolean triggerJumpscare = false;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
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

            if (client.player != null) {
                if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                    client.player.setSprinting(true);
                }

                if (isFlyEnabled) {
                    client.player.getAbilities().allowFlying = true;
                    client.player.getAbilities().flying = true;
                } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                    client.player.getAbilities().allowFlying = false;
                    client.player.getAbilities().flying = false;
                }

                if (isParticlesEnabled && client.world != null) {
                    for (int i = 0; i < 2; i++) {
                        double offsetX = (client.player.getRandom().nextDouble() - 0.5) * 1.5;
                        double offsetZ = (client.player.getRandom().nextDouble() - 0.5) * 1.5;
                        client.world.addParticle(ParticleTypes.END_ROD,
                            client.player.getX() + offsetX,
                            client.player.getY() + 0.2,
                            client.player.getZ() + offsetZ,
                            0, 0.1, 0);
                    }
                }

                // ИСПРАВЛЕНО: передаем обязательные аргументы в конструктор
                if (triggerJumpscare && client.currentScreen == null) {
                    client.setScreen(new DownloadingTerrainScreen(
                        () -> true, // BooleanSupplier (всегда true)
                        DownloadingTerrainScreen.WorldEntryReason.OTHER // Причина входа
                    ));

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
                    triggerJumpscare = false;
                }
            }
        });
    }
}
