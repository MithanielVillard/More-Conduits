package fr.mvh.blocks.conduits;

import fr.mvh.MoreConduits;
import fr.mvh.render.ConduitRendererMaterials;
import fr.mvh.render.CustomConduitRendererBase;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;

public class ShulkerConduitRenderer extends CustomConduitRendererBase {

    public static final Material SHELL_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, MoreConduits.id("entity/shulker_conduit/base"));
    public static final Material ACTIVE_SHELL_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, MoreConduits.id("entity/shulker_conduit/cage"));
    public static final Material WIND_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, MoreConduits.id("entity/shulker_conduit/wind"));
    public static final Material VERTICAL_WIND_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, MoreConduits.id("entity/shulker_conduit/wind_vertical"));
    public static final Material OPEN_EYE_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, MoreConduits.id("entity/shulker_conduit/open_eye"));
    public static final Material CLOSED_EYE_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, MoreConduits.id("entity/shulker_conduit/closed_eye"));

    public ShulkerConduitRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new ConduitRendererMaterials(
                SHELL_TEXTURE,
                ACTIVE_SHELL_TEXTURE,
                WIND_TEXTURE,
                VERTICAL_WIND_TEXTURE,
                OPEN_EYE_TEXTURE,
                CLOSED_EYE_TEXTURE
        ));
    }
}
