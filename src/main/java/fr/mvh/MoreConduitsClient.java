package fr.mvh;

import fr.mvh.blocks.ModBlocks;
import fr.mvh.blocks.conduits.LightConduitBlockEntity;
import fr.mvh.blocks.conduits.LightConduitRenderer;
import fr.mvh.blocks.conduits.ShulkerConduitBlockEntity;
import fr.mvh.blocks.conduits.ShulkerConduitRenderer;
import fr.mvh.particles.ModParticles;
import fr.mvh.utils.LightManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EnchantmentTableParticle;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

public class MoreConduitsClient implements ClientModInitializer {

    private final ShulkerConduitBlockEntity SHULKER_CONDUIT_BE  = new ShulkerConduitBlockEntity(BlockPos.ZERO, Blocks.CONDUIT.defaultBlockState());
    private final LightConduitBlockEntity LIGHT_CONDUIT_BE  = new LightConduitBlockEntity(BlockPos.ZERO, Blocks.CONDUIT.defaultBlockState());

    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlocks.SHULKER_CONDUIT_BLOCK_ENTITY, ShulkerConduitRenderer::new);
        BlockEntityRenderers.register(ModBlocks.LIGHT_CONDUIT_BLOCK_ENTITY, LightConduitRenderer::new);

        //particles registration
        ParticleFactoryRegistry.getInstance().register(ModParticles.SHULKER_CONDUIT_PARTICLE, EnchantmentTableParticle.NautilusProvider::new);

        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register(((blockEntity, world) -> {
            if (blockEntity instanceof LightConduitBlockEntity be) {
                LightManager.addSource(world, be.getBlockPos());
            }
        }));

        ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register(((blockEntity, world) -> {
            if (blockEntity instanceof LightConduitBlockEntity be) {
                LightManager.removeSource(world, be.getBlockPos());
            }
        }));

        BuiltinItemRendererRegistry.INSTANCE.register(ModBlocks.SHULKER_CONDUIT_BLOCK, ((stack, matrices, vertexConsumers, light, overlay) -> {
            BlockEntityRenderer<ShulkerConduitBlockEntity> renderer = Minecraft.getInstance()
                    .getBlockEntityRenderDispatcher()
                    .getRenderer(SHULKER_CONDUIT_BE);

            matrices.pushPose();
            renderer.render( SHULKER_CONDUIT_BE, 0.0F, matrices, vertexConsumers, light, overlay);
            matrices.popPose();
        }));

        BuiltinItemRendererRegistry.INSTANCE.register(ModBlocks.LIGHT_CONDUIT_BLOCK, ((stack, matrices, vertexConsumers, light, overlay) -> {
            BlockEntityRenderer<LightConduitBlockEntity> renderer = Minecraft.getInstance()
                    .getBlockEntityRenderDispatcher()
                    .getRenderer(LIGHT_CONDUIT_BE);

            matrices.pushPose();
            renderer.render(LIGHT_CONDUIT_BE, 0.0F, matrices, vertexConsumers, light, overlay);
            matrices.popPose();
        }));
    }
}
