package com.example.autorun;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutoRunMod implements ClientModInitializer {
    public static final String MOD_ID = "autorun";
    public static boolean autoRunEnabled = false;
    private static KeyBinding openGuiKey;
    private static boolean keysPressedByMod = false;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.register(Identifier.of(MOD_ID, "general"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autorun.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category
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
            if (autoRunEnabled) {
                client.options.forwardKey.setPressed(true);
                client.options.sprintKey.setPressed(true);
                keysPressedByMod = true;
            } else if (keysPressedByMod) {
                releaseMovementKeys(client);
                keysPressedByMod = false;
            }
        });
    }

    private static void releaseMovementKeys(MinecraftClient client) {
        if (client.options != null) {
            client.options.forwardKey.setPressed(false);
            client.options.sprintKey.setPressed(false);
        }
        keysPressedByMod = false;
    }
}
