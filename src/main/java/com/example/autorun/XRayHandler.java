package com.example.autorun;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import java.util.HashSet;
import java.util.Set;

public class XRayHandler {
    // Список блоков, которые будут видны
    public static final Set<Block> VISIBLE_BLOCKS = new HashSet<>();
    public static boolean isXRayEnabled = false;

    static {
        // Добавляем руды и другие полезные блоки
        VISIBLE_BLOCKS.add(Blocks.DIAMOND_ORE);
        VISIBLE_BLOCKS.add(Blocks.DEEPSLATE_DIAMOND_ORE);
        VISIBLE_BLOCKS.add(Blocks.IRON_ORE);
        VISIBLE_BLOCKS.add(Blocks.DEEPSLATE_IRON_ORE);
        VISIBLE_BLOCKS.add(Blocks.GOLD_ORE);
        VISIBLE_BLOCKS.add(Blocks.DEEPSLATE_GOLD_ORE);
        VISIBLE_BLOCKS.add(Blocks.EMERALD_ORE);
        VISIBLE_BLOCKS.add(Blocks.DEEPSLATE_EMERALD_ORE);
        VISIBLE_BLOCKS.add(Blocks.ANCIENT_DEBRIS);
        // Можешь добавить свои блоки
    }

    public static boolean shouldHide(Block block) {
        if (!isXRayEnabled) return false;
        return !VISIBLE_BLOCKS.contains(block);
    }
}
