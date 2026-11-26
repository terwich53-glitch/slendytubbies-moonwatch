package com.moonwatch.slendytubbies.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.moonwatch.slendytubbies.client.model.SlendyModel;
import com.moonwatch.slendytubbies.entity.SlendyEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/** Ojos, pantalla y grietas que brillan en la oscuridad (a brillo maximo, como los ojos de las aranas). */
public class SlendyGlowLayer extends RenderLayer<SlendyEntity, SlendyModel<SlendyEntity>> {
    private final Function<SlendyEntity, ResourceLocation> glow;

    public SlendyGlowLayer(RenderLayerParent<SlendyEntity, SlendyModel<SlendyEntity>> parent,
                           Function<SlendyEntity, ResourceLocation> glow) {
        super(parent);
        this.glow = glow;
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, SlendyEntity e, float limbSwing,
                       float limbSwingAmount, float partialTicks, float age, float netHeadYaw, float headPitch) {
        VertexConsumer vc = buf.getBuffer(RenderType.eyes(glow.apply(e)));
        getParentModel().renderToBuffer(ps, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
    }
}
