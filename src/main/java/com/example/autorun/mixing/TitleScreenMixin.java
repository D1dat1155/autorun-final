package com.example.autorun.mixin;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    // Даем доступ к защищенным методам родительского класса Screen
    @Shadow
    protected abstract <T extends Element & net.minecraft.client.gui.Drawable & net.minecraft.client.gui.Selectable> T addDrawableChild(T drawableElement);

    @Shadow
    protected abstract void clearChildren();

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        this.clearChildren(); // Теперь доступно через @Shadow

        // Пример добавления кнопки (замени на свои кнопки)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("AutoRun Mod"), button -> {
            // Действие при нажатии
        }).dimensions(this.width / 2 - 100, this.height / 4 + 120, 200, 20).build());
    }
}
