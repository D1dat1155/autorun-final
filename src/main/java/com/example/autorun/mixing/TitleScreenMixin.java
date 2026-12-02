package com.example.autorun.mixin;

import com.example.autorun.AutoRunScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        TitleScreen screen = (TitleScreen) (Object) this;
        screen.clearChildren();

        int y = screen.height / 4 + 48;
        int x = screen.width / 2 - 100;

        screen.addDrawableChild(new AutoRunScreen.RoundedButton(x, y, 200, 20, Text.literal("Одиночная игра"), b -> MinecraftClient.getInstance().setScreen(new SelectWorldScreen(screen))));
        screen.addDrawableChild(new AutoRunScreen.RoundedButton(x, y + 24, 200, 20, Text.literal("Сетевая игра"), b -> MinecraftClient.getInstance().setScreen(new MultiplayerScreen(screen))));
        screen.addDrawableChild(new AutoRunScreen.RoundedButton(x, y + 48, 200, 20, Text.literal("Настройки..."), b -> MinecraftClient.getInstance().setScreen(new OptionsScreen(screen, MinecraftClient.getInstance().options))));
        screen.addDrawableChild(new AutoRunScreen.RoundedButton(x, y + 72, 200, 20, Text.literal("Выйти из игры"), b -> MinecraftClient.getInstance().scheduleStop()));
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void renderBg(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TitleScreen screen = (TitleScreen) (Object) this;
        // Красивый темный фон (можешь заменить на картинку позже)
        context.fill(0, 0, screen.width, screen.height, 0xFF151515); 
    }
}
