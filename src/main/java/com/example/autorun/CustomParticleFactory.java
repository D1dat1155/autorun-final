package com.example.autorun;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.EndRodParticle;

public class CustomParticleFactory {
    public static void register() {
        // Используем поведение частицы End Rod, но с нашей текстурой
        ParticleFactoryRegistry.getInstance().register(CustomParticles.SPARKLE_PARTICLE, EndRodParticle.Provider::new);
    }
}
