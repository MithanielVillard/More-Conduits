package fr.mvh.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fr.mvh.effects.ModMobEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean onGroundInjection(boolean original){
        Player player = (Player) (Object) this;
        return player.hasEffect(ModMobEffects.CONDUIT_FLIGHT) && player.getEffect(ModMobEffects.CONDUIT_FLIGHT).getAmplifier() >= 1;
    }

}