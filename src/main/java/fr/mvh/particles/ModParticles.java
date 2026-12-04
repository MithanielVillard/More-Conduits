package fr.mvh.particles;

import fr.mvh.MoreConduits;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles {
    public static final SimpleParticleType SHULKER_CONDUIT_PARTICLE = register("shulker_conduit_particle");

    public static void initialize() {}

    public static SimpleParticleType register(String path) {
        SimpleParticleType type = FabricParticleTypes.simple();
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, MoreConduits.id(path), type);
        return type;
    }
}
