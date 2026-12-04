package fr.mvh.mixin;

import fr.mvh.utils.LightManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockAndTintGetter.class)
public interface BlockAndTintGetterMixin {

    @Inject(at = @At("RETURN"), method = "getRawBrightness", cancellable = true)
    public default void getRawBrightnessInjection(BlockPos blockPos, int i, CallbackInfoReturnable<Integer> cir) {
        if (this instanceof Level level) {
            cir.setReturnValue(LightManager.isLit(level, blockPos, level.getChunkAt(blockPos).getPos()) ? 15 : cir.getReturnValueI());
        }
    }

}
