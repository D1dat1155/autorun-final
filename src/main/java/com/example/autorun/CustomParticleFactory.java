package com.example.autorun;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.EndRodParticle;

public class CustomParticleFactory {
    public static void register() {
        // В 1.21.1 используется Factory, а не Provider
        ParticleFactoryRegistry.getInstance().register(CustomParticles.SPARKLE_PARTICLE, EndRodParticle.Factory::new);
    }
}
