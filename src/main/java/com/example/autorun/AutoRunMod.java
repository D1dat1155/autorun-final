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
    
    public static boolean isWatermarkEnabled = true, isSprintEnabled = false, isFlyEnabled = false;
    public static boolean isEspEnabled = false, espBox = true, espSkeleton = true, espTracer = false;
    public static boolean isChinaHatEnabled = false, isParticlesEnabled = false, isTrailsEnabled = false;
    public static boolean isJumpCirclesEnabled = false, isAirListEnabled = false;
    public static boolean isAimBotEnabled = false, isFreelookEnabled = false;
    public static boolean isScaffoldEnabled = false, isAutoTotemEnabled = false, isKillAuraEnabled = false;
    
    // --- ПЕРЕМЕННЫЕ ДЛЯ MACE AURA ---
    public static boolean isMaceAuraEnabled = false;
    public static float maceRange = 3.5f;

    public static boolean isTargetHudEnabled = true; 
    public static boolean isJumpParticlesEnabled = false;
    public static float aimBotRange = 5.0f, aimBotSpeed = 0.5f;
    public static int swingMode = 0; 

    public static float hatScale = 1.0f, hatX = 0.0f, hatY = 0.0f, hatZ = 0.0f, hatDroop = 0.0f;
    public static float totemHp = 3.0f; 
    public static float jumpCircleSize = 1.5f;
    
    public static float killAuraRange = 3.0f;
    public static int killAuraCPS = 10;

    public static int scaffoldCameraMode = 0; 
    public static LivingEntity targetEntity = null;
    public static int targetTimer = 0; 
    public static int hudX = 100, hudY = 100;
    
    public static float menuRed = 0.1f, menuGreen = 0.1f, menuBlue = 0.15f, menuOpacity = 0.85f; 
    public static float menuScale = 0.8f; 
    
    private static KeyBinding openGuiKey;
    private static final Random random = new Random();
    private static int killAuraDelay = 0;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(new Watermark());
        HudRenderCallback.EVENT.register(new AirListRenderer());
        HudRenderCallback.EVENT.register(new TargetHUD()); 
        HudRenderCallback.EVENT.register(new EspRenderer()); 
        CosmeticRenderer.register();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.autorun.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return; 
            
            while (openGuiKey.wasPressed()) client.setScreen(new AutoRunScreen());

            // Target HUD Logic
            if (targetEntity != null) {
                if (targetEntity.isDead() || targetEntity.getHealth() <= 0 || client.player.distanceTo(targetEntity) > 20) {
                    targetTimer--;
                } else {
                    targetTimer = 40; 
                }
            } else {
                targetTimer--;
            }
            if (targetTimer <= 0) targetEntity = null;

            if (isTargetHudEnabled) {
                if (client.crosshairTarget instanceof EntityHitResult hitResult) {
                    Entity entity = hitResult.getEntity();
                    if (entity instanceof LivingEntity && entity != client.player) {
                        targetEntity = (LivingEntity) entity;
                        targetTimer = 40;
                    }
                }
            }

            // Modules
            if (isSprintEnabled && client.options.forwardKey.isPressed() && !client.player.isSneaking()) client.player.setSprinting(true);
            if (isFlyEnabled) {
                client.player.getAbilities().allowFlying = true;
                client.player.getAbilities().flying = true;
            } else if (!client.player.isCreative() && !client.player.isSpectator()) {
                client.player.getAbilities().allowFlying = false;
                client.player.getAbilities().flying = false;
            }
            
            if (isParticlesEnabled) {
                for (int i = 0; i < 5; i++) {
                    double ox = (random.nextDouble() - 0.5) * 50; 
                    double oy = (random.nextDouble() - 0.5) * 20;
                    double oz = (random.nextDouble() - 0.5) * 50;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD, client.player.getX() + ox, client.player.getY() + oy, client.player.getZ() + oz, 0, 0.05, 0);
                }
            }
            if (isTrailsEnabled && client.player.getVelocity().horizontalLengthSquared() > 0.01) {
                client.world.addParticle(net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME, client.player.getX(), client.player.getY() + 0.2, client.player.getZ(), 0, 0, 0);
            }
            if (isJumpCirclesEnabled && !client.player.isOnGround() && client.player.getVelocity().y > 0) {
                for (int i = 0; i < 15; i++) {
                    double angle = Math.toRadians(i * 24);
                    double x = Math.cos(angle) * jumpCircleSize;
                    double z = Math.sin(angle) * jumpCircleSize;
                    client.world.addParticle(net.minecraft.particle.ParticleTypes.END_ROD, client.player.getX() + x, client.player.getY(), client.player.getZ() + z, 0, 0, 0);
                }
            }

            if (isAimBotEnabled) AimBot.tick(client);
            if (isScaffoldEnabled) ScaffoldModule.tick(client);
            if (isAutoTotemEnabled) AutoTotem.tick(client);
            
            // --- ВЫЗОВ MACE AURA ---
            if (isMaceAuraEnabled) MaceAura.tick(client);

            // --- ВЫЗОВ KILL AURA ---
            if (isKillAuraEnabled) {
                KillAura.tick(client); 
                if (killAuraDelay > 0) {
                    killAuraDelay--;
                } else {
                    Entity target = KillAura.getTarget(client, killAuraRange);
                    if (target != null) {
                        KillAura.attack(client, target); 
                        killAuraDelay = 20 / killAuraCPS; 
                    }
                }
            }
        });
    }
}
