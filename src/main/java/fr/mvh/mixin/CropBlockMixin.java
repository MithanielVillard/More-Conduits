package fr.mvh.mixin;

import fr.mvh.blocks.conduits.LightConduitBlockEntity;
import fr.mvh.utils.LightManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin {

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    public void randomTickInjection(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource, CallbackInfo ci) {
        if (serverLevel.isClientSide()) return;
        Optional<BlockPos> conduitPos = LightManager.isLitWithPos(serverLevel, blockPos, serverLevel.getChunkAt(blockPos).getPos());
        if (conduitPos.isPresent()) {

            CropBlock crop = (CropBlock) (Object) this;
            int amplifier = ((LightConduitBlockEntity)serverLevel.getBlockEntity(conduitPos.get())).getBoneMealAmplifier();

            int i = crop.getAge(blockState) + amplifier;
            i = Math.min(i, crop.getMaxAge());

            serverLevel.setBlock(blockPos, crop.getStateForAge(i), 2);
            serverLevel.levelEvent(1505, blockPos, 0);
            ci.cancel();
        }
    }
}
