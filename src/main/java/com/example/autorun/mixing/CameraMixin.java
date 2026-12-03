package com.example.autorun.mixin;

import com.example.autorun.AutoRunMod;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    // Даем миксину доступ к защищенным методам камеры
    @Shadow
    protected abstract void setPos(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    // Внедряемся в конце метода update, чтобы переопределить позицию камеры
    @Inject(method = "update", at = @At("TAIL"))
    private void onUpdate(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        
        // Работаем только если Scaffold включен и выбран режим камеры
        if (!AutoRunMod.isScaffoldEnabled) return;

        if (AutoRunMod.scaffoldCameraMode == 1) { // Режим "Third Person"
            // Отдаляем камеру назад и немного вверх для лучшего обзора
            this.setPos(focusedEntity.getX(), focusedEntity.getY() + 1.2, focusedEntity.getZ() - 4.5);
        } else if (AutoRunMod.scaffoldCameraMode == 2) { // Режим "Orbit"
            // Вращаем камеру вокруг игрока по кругу
            double angle = Math.toRadians(System.currentTimeMillis() / 15.0);
            this.setPos(
                focusedEntity.getX() + Math.cos(angle) * 4.5, 
                focusedEntity.getY() + 2.0, 
                focusedEntity.getZ() + Math.sin(angle) * 4.5
            );
            // Смотрим на игрока
            this.setRotation((float) Math.toDegrees(angle) + 180, 20);
        }
    }
}
