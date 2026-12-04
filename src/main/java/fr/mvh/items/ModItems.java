package fr.mvh.items;

import fr.mvh.MoreConduits;
import fr.mvh.blocks.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ModItems {
    public static Item SHULKER_CONDUIT_BLOCK_ITEM = register("shulker_conduit", new BlockItem(ModBlocks.SHULKER_CONDUIT_BLOCK, new Item.Properties()));
    public static Item LIGHT_CONDUIT_BLOCK_ITEM = register("light_conduit", new BlockItem(ModBlocks.LIGHT_CONDUIT_BLOCK, new Item.Properties()));

    public static Item SHULKER_ACCUMULATOR_ITEM = register("shulker_accumulator", new ShulkerAcumulatorItem(new Item.Properties().stacksTo(1)));
    public static Item HEART_OF_THE_END_ITEM = register("heart_of_the_end", new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static Item GLOWING_SHELL_ITEM = register("glowing_nautilus_shell", new Item(new Item.Properties()));

    public static void initialize() {}

    public static <T extends Item> T register(String path, T item) {
        return Registry.register(BuiltInRegistries.ITEM, MoreConduits.id(path), item);
    }
}
