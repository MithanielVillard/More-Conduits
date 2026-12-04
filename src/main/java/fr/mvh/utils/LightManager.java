package fr.mvh.utils;

import fr.mvh.blocks.conduits.LightConduitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class LightManager {
    private static final HashMap<Level, Set<BlockPos>> lightPosMap = new HashMap<>();

    public static void addSource(Level level, BlockPos sourcePos) {
        if (!lightPosMap.containsKey(level)) {
            lightPosMap.put(level, new HashSet<>());
        }

        lightPosMap.get(level).add(sourcePos);
    }

    public static void removeSource(Level level, BlockPos sourcePos) {
        if (lightPosMap.containsKey(level)){
            lightPosMap.get(level).remove(sourcePos);
        }
    }

    public static boolean isLit(Level level, BlockPos pos, ChunkPos chunkPos) {
        if (lightPosMap.containsKey(level)) {
            for (BlockPos conduitsPos : lightPosMap.get(level)) {
                if (level.getBlockEntity(conduitsPos) instanceof LightConduitBlockEntity conduitBlock){
                    int range = conduitBlock.getEffectBlocks().size() / conduitBlock.blockPerLevel() * conduitBlock.rangePerLevel();
                    return conduitsPos.closerThan(pos, range) && conduitBlock.isActive();
                }
            }
        }
        return false;
    }

    public static Optional<BlockPos> isLitWithPos(Level level, BlockPos pos, ChunkPos chunkPos) {
        if (lightPosMap.containsKey(level)) {
            for (BlockPos conduitsPos : lightPosMap.get(level)) {
                if (level.getBlockEntity(conduitsPos) instanceof LightConduitBlockEntity conduitBlock){
                    int range = conduitBlock.getEffectBlocks().size() / conduitBlock.blockPerLevel() * conduitBlock.rangePerLevel();
                    if (conduitsPos.closerThan(pos, range) && conduitBlock.isActive()) {
                        return Optional.of(conduitsPos);
                    }
                }
            }
        }
        return Optional.empty();
    }
}
