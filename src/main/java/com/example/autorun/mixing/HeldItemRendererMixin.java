package com.example.autorun.mixin;

import com.example.autorun.AutoRunMod;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    // Отключаем ванильный взмах, если включен кастомный (ordinal = 2 это swingProgress)
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float modifySwingProgress(float swingProgress) {
        if (AutoRunMod.swingMode != 0) {
            return 0.0f; 
        }
        return swingProgress;
    }

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (hand == Hand.MAIN_HAND && AutoRunMod.swingMode != 0) {
            float progress = player.getHandSwingProgress(tickDelta);
            matrices.push(); // Начинаем нашу трансформацию

            if (AutoRunMod.swingMode == 1) { 
                // Режим 1: Сбоку (Sideways)
                float f = MathHelper.sin(progress * progress * (float)Math.PI);
                matrices.translate(0.0F, 0.0F, f * 0.1F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0f * progress));
            } 
            else if (AutoRunMod.swingMode == 2) { 
                // Режим 2: Сверху (Overhead)
                float f = MathHelper.sin(progress * progress * (float)Math.PI);
                matrices.translate(0.0F, f * -0.2F, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-45.0f * progress));
            } 
            else if (AutoRunMod.swingMode == 3) { 
                // Режим 3: Вращение (Rotation)
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(progress * 360f));
            }
        }
    }

    // Закрываем матрицу в конце
    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void onRenderItemReturn(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (hand == Hand.MAIN_HAND && AutoRunMod.swingMode != 0) {
            matrices.pop();
        }
    }
}
