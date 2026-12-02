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
    protected abstract void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress);

    // Эта точка внедрения срабатывает сразу после того, как игра применит стандартное смещение предмета.
    // ordinal = 2 означает, что мы перехватываем именно второй вызов applyEquipOffset в методе renderFirstPersonItem.
    @Inject(
        method = "renderFirstPersonItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
            ordinal = 2,
            shift = At.Shift.AFTER
        )
    )
    private void onRenderItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        
        // Работаем только для главной руки и если выбран режим, отличный от стандартного
        if (hand == Hand.MAIN_HAND && AutoRunMod.swingMode != 0) {
            
            // Если взмах не активен, ничего не делаем
            if (swingProgress <= 0.0F) {
                return;
            }

            // Применяем нашу кастомную анимацию
            switch (AutoRunMod.swingMode) {
                case 1 -> { // Режим "Сбоку" (Sideways)
                    // Более выраженное смещение вбок и поворот
                    float f = MathHelper.sin(swingProgress * swingProgress * (float)Math.PI);
                    matrices.translate(0.2F, -0.1F, f * 0.4F);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(70.0F * swingProgress));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(30.0F * swingProgress));
                }
                case 2 -> { // Режим "Сверху" (Overhead)
                    // Поднятие вверх и рубящий удар
                    float f = MathHelper.sin(swingProgress * swingProgress * (float)Math.PI);
                    matrices.translate(0.0F, f * 0.3F, 0.0F);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F * swingProgress));
                }
                case 3 -> { // Режим "Вращение" (Spin)
                    // Полный оборот вокруг оси X
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(360.0F * swingProgress));
                }
                default -> { /* Ничего не делаем */ }
            }
        }
    }
}
