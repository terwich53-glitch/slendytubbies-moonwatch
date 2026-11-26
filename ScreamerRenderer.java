package com.moonwatch.slendytubbies.client.screamer;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.config.SlendyConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Screamer a pantalla completa. Placeholder sin texturas: rostro cuadrado estilo voxel.
 * Para usar tu propia imagen, reemplaza drawFace() por g.blit(...) con tu textura.
 */
public class ScreamerRenderer implements LayeredDraw.Layer {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "screamer");

    private static final int FULL_MS = 600, REDUCED_MS = 250;
    private static long start = -1;
    private static boolean reduced;

    public static void trigger() {
        var mode = SlendyConfig.CLIENT.screamerMode.get();
        if (mode == SlendyConfig.ScreamerMode.OFF) return;
        reduced = mode == SlendyConfig.ScreamerMode.REDUCED;
        start = System.currentTimeMillis();

        var mc = Minecraft.getInstance();
        if (mc.player != null)
            mc.player.playSound(SoundEvents.ENDERMAN_SCREAM, reduced ? 0.3f : 1.0f, reduced ? 1.0f : 0.6f);
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker dt) {
        if (start < 0) return;
        int duration = reduced ? REDUCED_MS : FULL_MS;
        long elapsed = System.currentTimeMillis() - start;
        if (elapsed > duration) { start = -1; return; }

        float fade = 1f - (float) elapsed / duration;
        int w = g.guiWidth(), h = g.guiHeight();

        if (reduced) { // solo flash rojo suave
            g.fill(0, 0, w, h, ((int) (fade * 90) << 24) | 0x00A00000);
            return;
        }

        boolean flicker = (elapsed / 50) % 2 == 0;
        g.fill(0, 0, w, h, (flicker ? 0xFF000000 : 0xFF300000));
        drawFace(g, w, h, flicker);
    }

    private static void drawFace(GuiGraphics g, int w, int h, boolean flicker) {
        int s = Math.min(w, h) / 2;
        int cx = w / 2, cy = h / 2;
        int skin = flicker ? 0xFFE8D0B0 : 0xFFFFFFFF;
        g.fill(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2, skin);
        int eye = s / 6;
        g.fill(cx - s / 3, cy - s / 6, cx - s / 3 + eye, cy - s / 6 + eye * 2, 0xFF000000);
        g.fill(cx + s / 3 - eye, cy - s / 6, cx + s / 3, cy - s / 6 + eye * 2, 0xFF000000);
        g.fill(cx - s / 4, cy + s / 8, cx + s / 4, cy + s / 3, 0xFF500000); // boca abierta
    }
}
