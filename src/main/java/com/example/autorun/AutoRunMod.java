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
    
    // Настройки модулей
    public static boolean isWatermarkEnabled = true, isSprintEnabled = false, autoRunEnabled = false, isFlyEnabled = false;
    public static boolean isEspEnabled = false, espBox = true, espTracer = true;
    public static boolean isChinaHatEnabled = false, isParticlesEnabled = false, triggerJumpscare = false;
    public static boolean isAirListEnabled = false;
    public static int particleCount = 5, particleRadius = 10;

    // --- НАСТРОЙКИ МЕНЮ (ЦВЕТ И ПРОЗРАЧНОСТЬ) ---
    public static float menuRed = 0.1f;     
    public static float menuGreen = 0.1f;   
    public static float menuBlue = 0.1f;    
    public static float menuOpacity = 0.85f; 

    // --- ВОЗВРАЩАЕМ ПЕРЕМЕННЫЕ ДЛЯ AIMBOT (чтобы не было ошибки) ---
    public static float aimBotRange = 5.0f; 
    public static float aimBotSpeed = 0.5f; 

    private static KeyBinding openGuiKey;
    private static final Random random = new Random();

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(new Watermark());
        HudRenderCallback.EVENT.register(new AirListRenderer());
        EspRenderer.register();
        CosmeticRenderer.register();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.autorun.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openGuiKey.wasPressed()) {
                client.setScreen(new AutoRunScreen());
            }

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
                for (int i = 0; i < particleCount; i++) {
                    double offsetX = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double offsetY = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double offsetZ = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD,
                        client.player.getX() + offsetX, client.player.getY() + offsetY, client.player.getZ() + offsetZ, 0, 0.05, 0);
                }
            }
            if (triggerJumpscare && client.currentScreen == null) {
                client.setScreen(new JumpscareScreen());
                triggerJumpscare = false;
            }
        });
    }
}
