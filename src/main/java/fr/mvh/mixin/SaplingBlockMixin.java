package fr.mvh.mixin;

import fr.mvh.blocks.conduits.LightConduitBlockEntity;
import fr.mvh.utils.LightManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(SaplingBlock.class)
public abstract class SaplingBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    public void randomTickInjection(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource, CallbackInfo ci) {
        Optional<BlockPos> conduitPos = LightManager.isLitWithPos(serverLevel, blockPos, serverLevel.getChunkAt(blockPos).getPos());
        if (conduitPos.isPresent()) {

            int amplifier = ((LightConduitBlockEntity)serverLevel.getBlockEntity(conduitPos.get())).getBoneMealAmplifier();
            for (int i = 0; i < amplifier; i++) {
                SaplingBlock saplingBlock = (SaplingBlock) blockState.getBlock();
                serverLevel.levelEvent(1505, blockPos, 0);
                saplingBlock.performBonemeal(serverLevel, randomSource, blockPos, blockState);
            }
            ci.cancel();
        }
    }
}
