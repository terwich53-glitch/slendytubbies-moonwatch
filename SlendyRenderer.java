package com.moonwatch.slendytubbies.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.client.model.SlendyModel;
import com.moonwatch.slendytubbies.entity.SlendyEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SlendyRenderer extends MobRenderer<SlendyEntity, SlendyModel<SlendyEntity>> {
    private final String name;

    public SlendyRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation layer, String name) {
        super(ctx, new SlendyModel<>(ctx.bakeLayer(layer)), 0.6f);
        this.name = name;
        addLayer(new SlendyGlowLayer(this, e -> path(e, "_glow")));
    }

    private ResourceLocation path(SlendyEntity e, String suffix) {
        String n = (e.isPhase2() && name.equals("slendy_po")) ? "slendy_po_phase2" : name;
        return ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "textures/entity/" + n + suffix + ".png");
    }

    @Override public ResourceLocation getTextureLocation(SlendyEntity e) { return path(e, ""); }

    @Override
    protected void scale(SlendyEntity e, PoseStack ps, float partialTick) {
        float s = e.isPhase2() ? 1.2f : 1.0f;
        ps.scale(s, s, s);
    }
}
