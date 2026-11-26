package com.moonwatch.slendytubbies.client.render;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.client.model.SlendyModel;
import com.moonwatch.slendytubbies.client.model.TubbyModel;
import com.moonwatch.slendytubbies.entity.TubbyEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TubbyRenderer extends MobRenderer<TubbyEntity, TubbyModel<TubbyEntity>> {
    private final ResourceLocation texture;

    /** slendyLayer/slendyName pueden ser null (White Tubbie es inmune a la transformacion). */
    public TubbyRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation layer, String texName,
                         ModelLayerLocation slendyLayer, String slendyName) {
        super(ctx, new TubbyModel<>(ctx.bakeLayer(layer)), 0.5f);
        this.texture = ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "textures/entity/" + texName + ".png");
        if (slendyLayer != null) addLayer(new TubbyTransformLayer(this, new SlendyModel<>(ctx.bakeLayer(slendyLayer)), slendyName));
    }

    @Override public ResourceLocation getTextureLocation(TubbyEntity e) { return texture; }
}
