package fr.mvh.blocks.conduits;

import fr.mvh.blocks.CustomConduitBlock;
import fr.mvh.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ShulkerConduitBlock extends CustomConduitBlock {
    public ShulkerConduitBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new ShulkerConduitBlockEntity(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, ModBlocks.SHULKER_CONDUIT_BLOCK_ENTITY, level.isClientSide ? ShulkerConduitBlockEntity::clientTick : ShulkerConduitBlockEntity::serverTick);
    }
}
