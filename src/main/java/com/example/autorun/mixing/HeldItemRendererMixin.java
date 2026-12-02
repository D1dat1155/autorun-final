package com.example.autorun.mixin;

import com.example.autorun.AutoRunMod;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    // 1. ПОЛНОСТЬЮ ОТКЛЮЧАЕМ ВАНИЛЬНЫЙ ВЗМАХ, ЕСЛИ ВКЛЮЧЕН НАШ РЕЖИМ
    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void onApplySwingOffset(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (AutoRunMod.swingMode != 0) {
            ci.cancel(); // Отменяем стандартную анимацию
        }
    }

    // 2. ПРИМЕНЯЕМ НАШУ КАСТОМНУЮ АНИМАЦИЮ ПЕРЕД ОТРИСОВКОЙ ПРЕДМЕТА
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void onRenderItem(LivingEntity entity, ItemStack item, ModelTransformationMode renderMode, boolean leftHanded, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        
        // Проверяем, что это отрисовка от первого лица и включен кастомный режим
        if (AutoRunMod.swingMode != 0 && entity instanceof AbstractClientPlayerEntity player && 
            (renderMode == ModelTransformationMode.FIRST_PERSON_RIGHT_HAND || renderMode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND)) {
            
            // Получаем прогресс взмаха (от 0.0 до 1.0)
            float swingProgress = player.getHandSwingProgress(1.0f);
            
            if (swingProgress > 0.0f) {
                switch (AutoRunMod.swingMode) {
                    case 1 -> { // --- РЕЖИМ "БОК" (Sideways) ---
                        // Кладем меч на бок и бьем на себя
                        matrices.translate(0.3f, -0.1f, 0.0f); // Смещаем вправо
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0f)); // Поворачиваем боком
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90.0f * swingProgress)); // Взмах на себя
                    }
                    case 2 -> { // --- РЕЖИМ "СВЕРХУ" (Overhead) ---
                        // Заносим над головой и рубим вниз
                        matrices.translate(0.0f, 0.2f, 0.0f); // Поднимаем вверх
                        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0f * swingProgress)); // Рубим вниз
                    }
                    case 3 -> { // --- РЕЖИМ "СПИН" (Spin) ---
                        // Вращаем меч вокруг своей оси во время удара
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(360.0f * swingProgress)); 
                    }
                }
            }
        }
    }
}
