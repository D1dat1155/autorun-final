package com.example.autorun.mixin;

import com.example.autorun.AutoRunMod;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Shadow
    protected abstract void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress);

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V", shift = At.Shift.AFTER))
    private void onRenderItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (hand == Hand.MAIN_HAND && AutoRunMod.swingMode != 0) {
            // Получаем прогресс взмаха напрямую из игрока
            float progress = player.getHandSwingProgress(tickDelta);
            
            // Если взмах не активен, не трогаем матрицу
            if (progress <= 0.0F) return;

            // Применяем ванильное смещение (чтобы предмет не висел в воздухе)
            Arm arm = player.getMainArm();
            this.applyEquipOffset(matrices, arm, equipProgress);

            // Применяем нашу кастомную анимацию в зависимости от режима
            switch (AutoRunMod.swingMode) {
                case 1 -> { // Режим "Сбоку" (Sideways)
                    // Более выраженное смещение вбок и поворот
                    float f = MathHelper.sin(progress * progress * (float)Math.PI);
                    matrices.translate(0.15F, -0.05F, f * 0.3F);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(65.0F * progress));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25.0F * progress));
                }
                case 2 -> { // Режим "Сверху" (Overhead)
                    // Поднятие вверх и поворот по X
                    float f = MathHelper.sin(progress * progress * (float)Math.PI);
                    matrices.translate(0.0F, f * 0.2F, 0.0F);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70.0F * progress));
                }
                case 3 -> { // Режим "Вращение" (Spin)
                    // Полный оборот вокруг оси X
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(360.0F * progress));
                }
                default -> { /* Ничего не делаем, если режим 0 (Default) */ }
            }
        }
    }
}
