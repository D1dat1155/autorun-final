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
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void onUpdate(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (!AutoRunMod.isScaffoldEnabled) return;

        // Если включен режим "Camera" в настройках Scaffold
        if (AutoRunMod.scaffoldCameraMode == 1) { // Third Person
            // Отдаляем камеру назад
            this.setPos(focusedEntity.getX(), focusedEntity.getY() + 1.0, focusedEntity.getZ() - 4.0);
        } else if (AutoRunMod.scaffoldCameraMode == 2) { // Orbit (вид со стороны)
            // Вращаем камеру вокруг игрока (пример)
            double angle = Math.toRadians(System.currentTimeMillis() / 10.0);
            this.setPos(focusedEntity.getX() + Math.cos(angle) * 4, focusedEntity.getY() + 2, focusedEntity.getZ() + Math.sin(angle) * 4);
            this.setRotation((float) Math.toDegrees(angle) + 180, 20);
        }
    }
}
