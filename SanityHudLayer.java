package com.moonwatch.slendytubbies.client.hud;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.config.SlendyConfig;
import com.moonwatch.slendytubbies.registry.ModAttachments;
import com.moonwatch.slendytubbies.sanity.SanityThreshold;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Icono de ojo (pixel-art por codigo, sin texturas) + viñeta segun el nivel de insomnio. */
public class SanityHudLayer implements LayeredDraw.Layer {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "sanity_hud");

    @Override
    public void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        float sanity = mc.player.getData(ModAttachments.SANITY);
        SanityThreshold t = SanityThreshold.of(sanity);
        int w = g.guiWidth(), h = g.guiHeight();

        if (SlendyConfig.CLIENT.sanityVignette.get() && t != SanityThreshold.STABLE) {
            float strength = Mth.clamp((70f - sanity) / 70f, 0f, 1f);
            int a = (int) (strength * 150);
            int edge = (a << 24), none = 0;
            int size = (int) (Math.min(w, h) * (0.15f + 0.25f * strength));
            g.fillGradient(0, 0, w, size, edge, none);
            g.fillGradient(0, h - size, w, h, none, edge);
        }

        if (!SlendyConfig.CLIENT.showSanityHud.get() || t == SanityThreshold.STABLE) return;

        long time = mc.level != null ? mc.level.getGameTime() : 0;
        boolean visible = switch (t) {
            case TIRED -> (time / 20) % 2 == 0;      // parpadeo lento
            case INSOMNIA -> (time / 10) % 2 == 0;   // parpadeo medio
            default -> true;                         // critico / colapso: fijo
        };
        if (!visible) return;

        int color = switch (t) {
            case TIRED -> 0xFFE0C060;
            case INSOMNIA -> 0xFFE08030;
            default -> 0xFFE02020;
        };

        int x = w / 2 - 91, y = h - 56; // sobre la barra de vida
        drawEye(g, x, y, color);
        g.drawString(mc.font, String.valueOf((int) sanity), x + 14, y + 1, color, true);
    }

    private static void drawEye(GuiGraphics g, int x, int y, int c) {
        g.fill(x + 2, y,     x + 10, y + 1, c);
        g.fill(x + 1, y + 1, x + 11, y + 2, c);
        g.fill(x,     y + 2, x + 12, y + 5, c);
        g.fill(x + 1, y + 5, x + 11, y + 6, c);
        g.fill(x + 2, y + 6, x + 10, y + 7, c);
        g.fill(x + 5, y + 1, x + 7,  y + 6, 0xFF000000); // pupila
    }

    @EventBusSubscriber(modid = SlendyTubbies.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void onRegisterLayers(RegisterGuiLayersEvent e) {
            e.registerAboveAll(ID, new SanityHudLayer());
            e.registerAboveAll(com.moonwatch.slendytubbies.client.screamer.ScreamerRenderer.ID,
                    new com.moonwatch.slendytubbies.client.screamer.ScreamerRenderer());
        }
    }
}
