package fr.mvh.blocks;

import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

public abstract class CustomConduitBlockEntityBase extends BlockEntity {
    private static final int BLOCK_REFRESH_RATE = 2;
    private static final int EFFECT_DURATION = 13;
    private static final float ROTATION_SPEED = -0.0375F;
    private static final int MIN_ACTIVE_SIZE = 16;

    private boolean playerInRangeLastStatus;
    protected final List<BlockPos> effectBlocks = Lists.newArrayList();
    protected final HashMap<Block, Integer> effectBlocksType = new HashMap<>();
    protected float activeRotation;
    protected boolean isActive;
    protected boolean isPlayerInRange;

    public boolean isEyeActive;
    public int tickCount;

    public CustomConduitBlockEntityBase(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, CustomConduitBlockEntityBase conduitBlockEntity) {
        conduitBlockEntity.tickCount++;
        long l = level.getGameTime();
        List<BlockPos> list = conduitBlockEntity.effectBlocks;

        //Every 40 ticks check the shape
        if (l % 40L == 0L) {
            boolean bl = updateShape(level, blockPos, list,conduitBlockEntity.effectBlocksType, conduitBlockEntity);
            if (bl != conduitBlockEntity.isActive) {
                SoundEvent soundEvent = bl ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE;
                level.playSound((Player)null, blockPos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            conduitBlockEntity.isActive = bl;
            if (bl) conduitBlockEntity.computeEffectRange(level, blockPos, list);
        }
    }

    public static void clientTick(Level level, BlockPos blockPos, BlockState blockState, CustomConduitBlockEntityBase conduitBlockEntity) {
        conduitBlockEntity.tickCount++;
        long l = level.getGameTime();
        List<BlockPos> list = conduitBlockEntity.effectBlocks;
        if (l % 40L == 0L) {
            conduitBlockEntity.isActive = updateShape(level, blockPos, list, conduitBlockEntity.effectBlocksType, conduitBlockEntity);
        }

        conduitBlockEntity.animationTick(level, blockPos, list, conduitBlockEntity.tickCount);
        if (conduitBlockEntity.isActive()) {
            conduitBlockEntity.activeRotation++;
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        super.getUpdateTag();
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("isPlayerInRange", isPlayerInRange);
        return tag;
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.isPlayerInRange = compoundTag.getBoolean("isPlayerInRange");
    }

    public abstract Set<Block> getValidBlocks();
    public abstract Set<Block> getSpecialBlocks();
    public abstract Block getValidConduitPlacement();

    protected ParticleOptions getActivatedParticles() {
        return ParticleTypes.NAUTILUS;
    }
    public int rangePerLevel() { return 16; }
    public int blockPerLevel() { return 7; }

    public void animationTick(Level level, BlockPos blockPos, List<BlockPos> list, int tickCount) {
        RandomSource randomSource = level.random;
        double d = Mth.sin((tickCount + 35) * 0.1F) / 2.0F + 0.5F;
        d = (d * d + d) * 0.3F;
        Vec3 vec3 = new Vec3(blockPos.getX() + 0.5, blockPos.getY() + 1.5 + d, blockPos.getZ() + 0.5);

        for (BlockPos blockPos2 : list) {
            if (randomSource.nextInt(50) == 0) {
                BlockPos blockPos3 = blockPos2.subtract(blockPos);
                float f = -0.5F + randomSource.nextFloat() + blockPos3.getX();
                float g = -2.0F + randomSource.nextFloat() + blockPos3.getY();
                float h = -0.5F + randomSource.nextFloat() + blockPos3.getZ();
                level.addParticle(getActivatedParticles(), vec3.x, vec3.y, vec3.z, f, g, h);
            }
        }
    }

    protected static boolean updateShape(Level level, BlockPos blockPos, List<BlockPos> conduitList, HashMap<Block, Integer> conduitListType, CustomConduitBlockEntityBase conduitEntity) {
        conduitList.clear();
        conduitListType.clear();

        //
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    BlockPos blockPos2 = blockPos.offset(i, j, k);
                    Block b = level.getBlockState(blockPos2).getBlock();
                    if (!b.equals(conduitEntity.getValidConduitPlacement()) && blockPos2 != blockPos)
                    {
                        return false;
                    }
                }
            }
        }

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                for (int k = -2; k <= 2; k++) {
                    int l = Math.abs(i);
                    int m = Math.abs(j);
                    int n = Math.abs(k);
                    if ((l > 1 || m > 1 || n > 1) && (i == 0 && (m == 2 || n == 2) || j == 0 && (l == 2 || n == 2) || k == 0 && (l == 2 || m == 2))) {
                        BlockPos blockPos3 = blockPos.offset(i, j, k);
                        BlockState blockState = level.getBlockState(blockPos3);

                        Block b = blockState.getBlock();
                        if (conduitEntity.getValidBlocks().contains(b) || conduitEntity.getSpecialBlocks().contains(b)){
                            conduitList.add(blockPos3);
                            int amount = conduitListType.getOrDefault(b, 0);
                            conduitListType.put(b, amount + 1);
                        }
                    }
                }
            }
        }

        return conduitList.size() >= 16;
    }

    protected void applyEffects(Level level, Player player, List<BlockPos> blockList) {}

    protected void computeEffectRange(Level level, BlockPos blockPos, List<BlockPos> list) {
        int i = list.size();
        int j = i / blockPerLevel() * rangePerLevel();
        int k = blockPos.getX();
        int l = blockPos.getY();
        int m = blockPos.getZ();
        AABB aABB = new AABB(k, l, m, k + 1, l + 1, m + 1).inflate(j).expandTowards(0.0, level.getHeight(), 0.0);
        List<Player> list2 = level.getEntitiesOfClass(Player.class, aABB);
        isPlayerInRange = false;
        if (!list2.isEmpty()) {
            for (Player player : list2) {
                if (blockPos.closerThan(player.blockPosition(), j)) {
                    applyEffects(level, player, list);
                    isPlayerInRange = true;
                }
            }
        }
        if (isPlayerInRange != playerInRangeLastStatus)
        {
            playerInRangeLastStatus = isPlayerInRange;
            setChanged();
            level.sendBlockUpdated(blockPos, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public float getActiveRotation(float f) {
        return (this.activeRotation + f) * -0.0375F;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isPlayerInRange() {
        return isPlayerInRange;
    }

    public List<BlockPos> getEffectBlocks() {
        return effectBlocks;
    }

    public int getRange() {
        return effectBlocks.size() / blockPerLevel() * rangePerLevel();
    }
}
