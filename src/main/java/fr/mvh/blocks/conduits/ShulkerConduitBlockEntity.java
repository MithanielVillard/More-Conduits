package fr.mvh.blocks.conduits;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketsApi;
import fr.mvh.blocks.CustomConduitBlockEntityBase;
import fr.mvh.blocks.ModBlocks;
import fr.mvh.effects.ModMobEffects;
import fr.mvh.items.ModItems;
import fr.mvh.items.ShulkerAcumulatorItem;
import fr.mvh.particles.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Tuple;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ShulkerConduitBlockEntity extends CustomConduitBlockEntityBase {

    public static final Set<Block> VALID_BLOCKS = Set.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR, Blocks.END_STONE, Blocks.END_STONE_BRICKS, Blocks.END_ROD);

    public ShulkerConduitBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlocks.SHULKER_CONDUIT_BLOCK_ENTITY, blockPos, blockState);
    }//

    @Override
    public Set<Block> getValidBlocks() {
        return VALID_BLOCKS;
    }

    @Override
    public Set<Block> getSpecialBlocks() {
        return Set.of();
    }

    @Override
    public Block getValidConduitPlacement() {
        return Blocks.AIR;
    }

    @Override
    protected ParticleOptions getActivatedParticles() {
        return ModParticles.SHULKER_CONDUIT_PARTICLE;
    }

    @Override
    public void animationTick(Level level, BlockPos blockPos, List<BlockPos> list, int tickCount) {
        super.animationTick(level, blockPos, list, tickCount);
        this.isEyeActive = this.isPlayerInRange;
    }

    @Override
    protected void applyEffects(Level level, Player player, List<BlockPos> blockList) {
        super.applyEffects(level, player, blockList);

        if (!player.level().isClientSide() && player instanceof ServerPlayer sp)
        {
            chargeAccumulator(player);

            //if the conduit is fully encaged, negate airborne penalty with level 2 effect
            int amplifier = blockList.size() >= 42 ? 1 : 0;
            if (player.hasEffect(ModMobEffects.CONDUIT_FLIGHT))
            {
                MobEffectInstance effectInstance = player.getEffect(ModMobEffects.CONDUIT_FLIGHT);
                effectInstance.update(new MobEffectInstance(ModMobEffects.CONDUIT_FLIGHT, 260, amplifier, true, true));
                sp.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effectInstance));
                return;
            }
            player.addEffect(new MobEffectInstance(ModMobEffects.CONDUIT_FLIGHT, 260, amplifier, true, true));

        }
    }

    private void chargeAccumulator(Player player) {
        List<ItemStack> playerItems = new ArrayList<>(player.getInventory().items);
        Optional<TrinketComponent> comp = TrinketsApi.getTrinketComponent(player);
        if (comp.isPresent()) {
            for (Tuple<SlotReference, ItemStack> tuple : comp.get().getAllEquipped()) {
                playerItems.add(tuple.getB());
            }
        }

        for (ItemStack stack : playerItems) {
            if (stack.is(ModItems.SHULKER_ACCUMULATOR_ITEM) && ShulkerAcumulatorItem.getPower(stack) < ShulkerAcumulatorItem.getMaxPower()) {
                ShulkerAcumulatorItem.charge(stack);
                return;
            }
        }
    }
}
