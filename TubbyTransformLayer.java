package com.moonwatch.slendytubbies.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.client.model.SlendyModel;
import com.moonwatch.slendytubbies.client.model.TubbyModel;
import com.moonwatch.slendytubbies.entity.TubbyEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** En la segunda mitad de la transformacion el Tubby deja de dibujarse y esta capa dibuja su version Slendy deformandose. */
public class TubbyTransformLayer extends RenderLayer<TubbyEntity, TubbyModel<TubbyEntity>> {
    private final SlendyModel<TubbyEntity> model;
    private final ResourceLocation tex, glow;

    public TubbyTransformLayer(RenderLayerParent<TubbyEntity, TubbyModel<TubbyEntity>> parent, SlendyModel<TubbyEntity> model, String slendyName) {
        super(parent);
        this.model = model;
        this.tex = ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "textures/entity/" + slendyName + ".png");
        this.glow = ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "textures/entity/" + slendyName + "_glow.png");
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, TubbyEntity e, float limbSwing, float limbSwingAmount,
                       float partialTicks, float age, float netHeadYaw, float headPitch) {
        if (e.transformProgress(age - (float) Math.floor(age)) < 0.5f) return;
        model.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
        model.renderToBuffer(ps, buf.getBuffer(RenderType.entityCutoutNoCull(tex)), light, OverlayTexture.NO_OVERLAY, -1);
        model.renderToBuffer(ps, buf.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
    }
}
