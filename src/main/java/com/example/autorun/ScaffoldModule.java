package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public class ScaffoldModule {
    private static int originalSlot = -1;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        // 1. Проверяем, есть ли уже блок под ногами
        BlockPos below = new BlockPos((int)Math.floor(mc.player.getX()), (int)Math.floor(mc.player.getY()) - 1, (int)Math.floor(mc.player.getZ()));
        if (!mc.world.getBlockState(below).isReplaceable()) return;

        // 2. Ищем блок в хотбаре
        int blockSlot = findBlockSlot(mc);
        if (blockSlot == -1) return;

        // 3. Запоминаем текущий слот и переключаемся
        if (originalSlot == -1) originalSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = blockSlot;

        // 4. Наводимся на грань блока под ногами и ставим
        Vec3d hitVec = new Vec3d(below.getX() + 0.5, below.getY() + 1.0, below.getZ() + 0.5);
        BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, below, false);
        
        // Поворот камеры (серверный)
        float[] rot = getRotations(mc.player.getEyePos(), hitVec);
        mc.player.setYaw(rot[0]);
        mc.player.setPitch(rot[1]);

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
        mc.player.swingHand(Hand.MAIN_HAND);

        // 5. Возвращаем слот обратно
        mc.player.getInventory().selectedSlot = originalSlot;
        originalSlot = -1;
    }

    private static int findBlockSlot(MinecraftClient mc) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                return i;
            }
        }
        return -1;
    }

    private static float[] getRotations(Vec3d from, Vec3d to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
        return new float[]{yaw, pitch};
    }
  }
