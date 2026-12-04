package fr.mvh.blocks;

import fr.mvh.MoreConduits;
import fr.mvh.blocks.conduits.LightConduitBlock;
import fr.mvh.blocks.conduits.LightConduitBlockEntity;
import fr.mvh.blocks.conduits.ShulkerConduitBlock;
import fr.mvh.blocks.conduits.ShulkerConduitBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {

    public static final Block SHULKER_CONDUIT_BLOCK = register("shulker_conduit", new ShulkerConduitBlock(
            BlockBehaviour.Properties.copy(Blocks.CONDUIT)));

    public static final Block LIGHT_CONDUIT_BLOCK = register("light_conduit", new LightConduitBlock(
            BlockBehaviour.Properties.copy(Blocks.CONDUIT)));

    public static final BlockEntityType<ShulkerConduitBlockEntity> SHULKER_CONDUIT_BLOCK_ENTITY =
            register("shulker_conduit", ShulkerConduitBlockEntity::new, SHULKER_CONDUIT_BLOCK);

    public static final BlockEntityType<LightConduitBlockEntity> LIGHT_CONDUIT_BLOCK_ENTITY =
            register("light_conduit", LightConduitBlockEntity::new, LIGHT_CONDUIT_BLOCK);

    public static void initialize() {}

    public static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, MoreConduits.id(name), block);
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(
            String name,
            FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
            Block... blocks
    ) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MoreConduits.id(name), FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
    }

}
