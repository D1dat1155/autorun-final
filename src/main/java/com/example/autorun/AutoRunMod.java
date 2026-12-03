package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import java.util.Random;

public class AutoRunMod implements ClientModInitializer {
    
    // --- МОДУЛИ ---
    public static boolean isWatermarkEnabled = true, isSprintEnabled = false, isFlyEnabled = false;
    public static boolean isEspEnabled = false, espBox = true, espSkeleton = true;
    public static boolean isChinaHatEnabled = false, isParticlesEnabled = false, triggerJumpscare = false;
    public static boolean isAirListEnabled = false, isAimBotEnabled = false, isXRayEnabled = false;
    
    // --- SCAFFOLD ---
    public static boolean isScaffoldEnabled = false;
    public static int scaffoldCameraMode = 0; // 0 - обычный, 1 - от 3 лица, 2 - орбита

    // --- TARGET HUD ---
    public static boolean isTargetHudEnabled = false;
    public static LivingEntity targetEntity = null;
    public static int hudX = 100, hudY = 100;

    // --- SWING ANIMATIONS ---
    public static int swingMode = 0; // 0 - Обычный, 1 - Сбоку, 2 - Сверху, 3 - Вращение

    // --- НАСТРОЙКИ ---
    public static float aimBotRange = 5.0f, aimBotSpeed = 0.5f; 
    public static float menuRed = 0.53f, menuGreen = 0.0f, menuBlue = 1.0f, menuOpacity = 0.6f; 
    public static int particleCount = 5, particleRadius = 10;

    private static KeyBinding openGuiKey;
    private static final Random random = new Random();

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(new Watermark());
        HudRenderCallback.EVENT.register(new AirListRenderer());
        HudRenderCallback.EVENT.register(new TargetHUD()); 
        EspRenderer.register();
        CosmeticRenderer.register();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.autorun.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            
            while (openGuiKey.wasPressed()) client.setScreen(new AutoRunScreen());

            // Логика поиска цели для HUD
            if (isTargetHudEnabled) {
                if (client.crosshairTarget instanceof EntityHitResult hitResult) {
                    Entity entity = hitResult.getEntity();
                    if (entity instanceof LivingEntity && entity != client.player) {
                        targetEntity = (LivingEntity) entity; 
                    }
                }
            } else {
                targetEntity = null;
            }

            // Модули
            if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) client.player.setSprinting(true);
            if (isFlyEnabled) {
                client.player.getAbilities().allowFlying = true;
                client.player.getAbilities().flying = true;
            } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                client.player.getAbilities().allowFlying = false;
                client.player.getAbilities().flying = false;
            }
            if (isParticlesEnabled && client.world != null) {
                for (int i = 0; i < particleCount; i++) {
                    double ox = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double oy = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double oz = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD,
                        client.player.getX() + ox, client.player.getY() + oy, client.player.getZ() + oz, 0, 0.05, 0);
                }
            }
            if (triggerJumpscare && client.currentScreen == null) {
                client.setScreen(new JumpscareScreen());
                triggerJumpscare = false;
            }
            if (isAimBotEnabled) AimBot.tick(client);
            
            // ВЫЗОВ SCAFFOLD
            if (isScaffoldEnabled) {
                ScaffoldModule.tick(client);
            }
        });
    }
}
