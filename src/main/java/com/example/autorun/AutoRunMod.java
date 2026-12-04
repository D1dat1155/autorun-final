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
    
    // Модули
    public static boolean isWatermarkEnabled = true, isSprintEnabled = false, isFlyEnabled = false;
    public static boolean isEspEnabled = false, espBox = true, espSkeleton = true, espTracer = true;
    public static boolean isChinaHatEnabled = false, isParticlesEnabled = false, isTrailsEnabled = false;
    public static boolean isJumpCirclesEnabled = false, isAirListEnabled = false;
    public static boolean isAimBotEnabled = false, isXRayEnabled = false, isFreelookEnabled = false;
    public static boolean isScaffoldEnabled = false, isAutoTotemEnabled = false;
    public static boolean isJumpParticlesEnabled = false; 

    // Настройки (вынесены в Settings)
    public static float hatScale = 1.0f;
    public static float hatX = 0.0f, hatY = 0.0f, hatZ = 0.0f;
    public static float totemHp = 3.0f; 
    public static float jumpCircleSize = 1.5f; // <-- Размер джамп-кругов

    public static int scaffoldCameraMode = 0; 
    public static boolean isTargetHudEnabled = false;
    public static LivingEntity targetEntity = null;
    public static int hudX = 100, hudY = 100;
    public static int swingMode = 0;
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
            if (client.player == null || client.world == null) return; 
            
            while (openGuiKey.wasPressed()) client.setScreen(new AutoRunScreen());

            if (isTargetHudEnabled) {
                if (client.crosshairTarget instanceof EntityHitResult hitResult) {
                    Entity entity = hitResult.getEntity();
                    if (entity instanceof LivingEntity && entity != client.player) targetEntity = (LivingEntity) entity; 
                }
            } else targetEntity = null;

            if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) client.player.setSprinting(true);
            if (isFlyEnabled) {
                client.player.getAbilities().allowFlying = true;
                client.player.getAbilities().flying = true;
            } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                client.player.getAbilities().allowFlying = false;
                client.player.getAbilities().flying = false;
            }
            
            if (isParticlesEnabled) {
                for (int i = 0; i < particleCount; i++) {
                    double ox = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double oy = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    double oz = (random.nextDouble() - 0.5) * 2 * particleRadius;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD,
                        client.player.getX() + ox, client.player.getY() + oy, client.player.getZ() + oz, 0, 0.05, 0);
                }
            }
            
            if (isTrailsEnabled && client.player.getVelocity().horizontalLengthSquared() > 0.01) {
                client.world.addParticle(net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME,
                        client.player.getX(), client.player.getY() + 0.2, client.player.getZ(), 0, 0, 0);
            }

            // JUMP CIRCLES (с настройкой размера)
            if (isJumpCirclesEnabled && !client.player.isOnGround() && client.player.getVelocity().y > 0) {
                for (int i = 0; i < 15; i++) {
                    double angle = Math.toRadians(i * 24);
                    double x = Math.cos(angle) * jumpCircleSize;
                    double z = Math.sin(angle) * jumpCircleSize;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD,
                            client.player.getX() + x, client.player.getY(), client.player.getZ() + z, 0, 0, 0);
                }
            }

            if (isJumpParticlesEnabled && client.player.isOnGround() && client.options.jumpKey.isPressed()) {
                for (int i = 0; i < 10; i++) {
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.TOTEM_OF_UNDYING,
                        client.player.getX(), client.player.getY(), client.player.getZ(),
                        (random.nextDouble() - 0.5) * 0.5, random.nextDouble() * 0.5, (random.nextDouble() - 0.5) * 0.5);
                }
            }

            if (isAimBotEnabled) AimBot.tick(client);
            if (isScaffoldEnabled) ScaffoldModule.tick(client);
            if (isAutoTotemEnabled) AutoTotem.tick(client);
        });
    }
}
