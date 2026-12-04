package fr.mvh.effects;

import fr.mvh.MoreConduits;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ModMobEffects {

    public static final MobEffect CONDUIT_FLIGHT = register("conduit_flight", new ConduitFlightMobEffect(MobEffectCategory.BENEFICIAL, 8954814));

    public static void initialize() {}

    public static <T extends MobEffect> T register(String path, T effect) {
        return Registry.register(BuiltInRegistries.MOB_EFFECT, MoreConduits.id(path), effect);
    }
}
