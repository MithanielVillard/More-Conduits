package fr.mvh;

import fr.mvh.blocks.ModBlocks;
import fr.mvh.blocks.conduits.LightConduitBlockEntity;
import fr.mvh.effects.ModMobEffects;
import fr.mvh.items.ModItems;
import fr.mvh.items.ShulkerAcumulatorItem;
import fr.mvh.particles.ModParticles;
import fr.mvh.utils.LightManager;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoreConduits implements ModInitializer {
	public static final String MOD_ID = "more-conduits";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceKey<CreativeModeTab> CREATIVE_TAB_KEY = ResourceKey.create(
			Registries.CREATIVE_MODE_TAB,
			id("creative_tab")
	);
	public static CreativeModeTab SHULKER_CHARM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CREATIVE_TAB_KEY, FabricItemGroup.builder()
			.icon(() -> new ItemStack(ModItems.SHULKER_CONDUIT_BLOCK_ITEM))
			.title(Component.translatable("itemgroup.more-conduits"))
			.build());

	public static final ResourceKey<PoiType> LIGHT_CONDUIT_POI_KEY = ResourceKey.create(
			Registries.POINT_OF_INTEREST_TYPE,
			id("light_conduit_po"));

	@Override
	public void onInitialize() {
		ModBlocks.initialize();
		ModItems.initialize();
		ModMobEffects.initialize();
		ModParticles.initialize();

		PointOfInterestHelper.register(id("light_conduit_po"), 20, 1, ModBlocks.LIGHT_CONDUIT_BLOCK);

		ItemGroupEvents.modifyEntriesEvent(CREATIVE_TAB_KEY).register(itemGroup -> {
			itemGroup.accept(ModItems.SHULKER_CONDUIT_BLOCK_ITEM);
			itemGroup.accept(ModItems.LIGHT_CONDUIT_BLOCK_ITEM);
			itemGroup.accept(ModItems.HEART_OF_THE_END_ITEM);
			itemGroup.accept(ModItems.GLOWING_SHELL_ITEM);

			itemGroup.accept(ModItems.SHULKER_ACCUMULATOR_ITEM);
			ItemStack acc = new ItemStack(ModItems.SHULKER_ACCUMULATOR_ITEM);
			ShulkerAcumulatorItem.setPower(acc, ShulkerAcumulatorItem.getMaxPower());
			itemGroup.accept(acc);
		});

		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register(((blockEntity, world) -> {
			if (blockEntity instanceof LightConduitBlockEntity be) {
				LightManager.addSource(world, be.getBlockPos());
			}
		}));

		ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register(((blockEntity, world) -> {
			if (blockEntity instanceof LightConduitBlockEntity be) {
				LightManager.removeSource(world, be.getBlockPos());
			}
		}));
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
