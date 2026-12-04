package com.example.autorun;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem {
    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null) return;
        
        // Если ХП больше заданного, ничего не делаем
        if (mc.player.getHealth() > AutoRunMod.totemHp) return;
        
        // Если тотем уже в левой руке, не трогаем
        if (mc.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) return;

        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                int slot = i < 9 ? i + 36 : i;
                // SWAP: slot -> слот 40 (левая рука)
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slot, 40, SlotActionType.SWAP, mc.player);
                break;
            }
        }
    }
}
