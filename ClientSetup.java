package com.moonwatch.slendytubbies.client;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.client.model.SlendyModel;
import com.moonwatch.slendytubbies.client.model.TubbyModel;
import com.moonwatch.slendytubbies.client.render.SlendyRenderer;
import com.moonwatch.slendytubbies.client.model.TubbyModel.Antenna;
import com.moonwatch.slendytubbies.client.render.TubbyRenderer;
import com.moonwatch.slendytubbies.registry.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = SlendyTubbies.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static ModelLayerLocation layer(String n) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, n), "main");
    }
    private static ResourceLocation tex(String n) {
        return ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "textures/entity/" + n + ".png");
    }

    static final ModelLayerLocation L_TINKY = layer("tubby_triangle"), L_DIPSY = layer("tubby_straight"),
            L_LAALAA = layer("tubby_curly"), L_PO = layer("tubby_ring"), L_NONE = layer("tubby_none"),
            L_S_TINKY = layer("slendy_tinky"), L_S_DIPSY = layer("slendy_dipsy"),
            L_S_LAALAA = layer("slendy_laalaa"), L_S_PO = layer("slendy_po");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(L_TINKY, () -> TubbyModel.create(Antenna.TRIANGLE));
        e.registerLayerDefinition(L_DIPSY, () -> TubbyModel.create(Antenna.STRAIGHT));
        e.registerLayerDefinition(L_LAALAA, () -> TubbyModel.create(Antenna.CURLY));
        e.registerLayerDefinition(L_PO, () -> TubbyModel.create(Antenna.RING));
        e.registerLayerDefinition(L_NONE, () -> TubbyModel.create(Antenna.HEXAGON, true));
        e.registerLayerDefinition(L_S_TINKY, () -> SlendyModel.create(SlendyModel.Variant.TINKY));
        e.registerLayerDefinition(L_S_DIPSY, () -> SlendyModel.create(SlendyModel.Variant.DIPSY));
        e.registerLayerDefinition(L_S_LAALAA, () -> SlendyModel.create(SlendyModel.Variant.LAALAA));
        e.registerLayerDefinition(L_S_PO, () -> SlendyModel.create(SlendyModel.Variant.PO));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.TINKY_WINKY.get(), c -> new TubbyRenderer(c, L_TINKY, "tinky_winky", L_S_TINKY, "slendy_tinky"));
        e.registerEntityRenderer(ModEntities.DIPSY.get(), c -> new TubbyRenderer(c, L_DIPSY, "dipsy", L_S_DIPSY, "slendy_dipsy"));
        e.registerEntityRenderer(ModEntities.LAA_LAA.get(), c -> new TubbyRenderer(c, L_LAALAA, "laa_laa", L_S_LAALAA, "slendy_laa_laa"));
        e.registerEntityRenderer(ModEntities.PO.get(), c -> new TubbyRenderer(c, L_PO, "po", L_S_PO, "slendy_po"));
        e.registerEntityRenderer(ModEntities.WHITE_TUBBIE.get(), c -> new TubbyRenderer(c, L_NONE, "white_tubbie", null, null));

        e.registerEntityRenderer(ModEntities.SLENDY_TINKY.get(), c -> new SlendyRenderer(c, L_S_TINKY, "slendy_tinky"));
        e.registerEntityRenderer(ModEntities.SLENDY_DIPSY.get(), c -> new SlendyRenderer(c, L_S_DIPSY, "slendy_dipsy"));
        e.registerEntityRenderer(ModEntities.SLENDY_LAA_LAA.get(), c -> new SlendyRenderer(c, L_S_LAALAA, "slendy_laa_laa"));
        e.registerEntityRenderer(ModEntities.SLENDY_PO.get(), c -> new SlendyRenderer(c, L_S_PO, "slendy_po"));
    }
}
