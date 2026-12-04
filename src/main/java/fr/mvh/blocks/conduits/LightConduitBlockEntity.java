package fr.mvh.blocks.conduits;

import fr.mvh.blocks.CustomConduitBlockEntityBase;
import fr.mvh.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Set;

public class LightConduitBlockEntity extends CustomConduitBlockEntityBase {

    private static final Set<Block> VALID_BLOCKS = Set.of(Blocks.OCHRE_FROGLIGHT, Blocks.PEARLESCENT_FROGLIGHT, Blocks.VERDANT_FROGLIGHT, Blocks.REDSTONE_LAMP, Blocks.SHROOMLIGHT, Blocks.JACK_O_LANTERN);
    private static final Set<Block> SPECIAL_BLOCKS = Set.of(Blocks.BONE_BLOCK);

    private int boneMealAmplifier = 0;

    public LightConduitBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlocks.LIGHT_CONDUIT_BLOCK_ENTITY, blockPos, blockState);
    }

    @Override
    public Block getValidConduitPlacement() {
        return Blocks.AIR;
    }

    @Override
    public Set<Block> getValidBlocks() {
        return VALID_BLOCKS;
    }

    @Override
    public Set<Block> getSpecialBlocks() {
        return SPECIAL_BLOCKS;
    }

    @Override
    public void animationTick(Level level, BlockPos blockPos, List<BlockPos> list, int tickCount) {
        isEyeActive = list.size() >= 42;
    }

    protected void applyEffects(Level level, Player player, List<BlockPos> blockList) {
        super.applyEffects(level, player, blockList);

        if (!player.level().isClientSide()) {
            boneMealAmplifier = effectBlocksType.getOrDefault(Blocks.BONE_BLOCK, 0) / 6;

            if (blockList.size() < 42) return;

            int specialBlocks = effectBlocksType.get(Blocks.BONE_BLOCK);
            if (blockList.size() - specialBlocks < 6) return;

            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, true));
        }
    }

    public int getBoneMealAmplifier() {
        return boneMealAmplifier;
    }
}
