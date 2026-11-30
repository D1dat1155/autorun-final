package com.example.autorun;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class CustomParticles {
    // Регистрируем новый тип частицы
    public static final SimpleParticleType SPARKLE_PARTICLE = FabricParticleTypes.simple();

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of("autorun", "sparkle_particle"), SPARKLE_PARTICLE);
    }
}
