package fr.mvh.render;

import net.minecraft.client.resources.model.Material;

public record ConduitRendererMaterials(Material shellTexture,
                                       Material activeShellTexture,
                                       Material windTexture,
                                       Material verticalWindTexture,
                                       Material openEyeTexture,
                                       Material closedEyeTexture) { }
