package com.moonwatch.slendytubbies.client.dialogue;

import com.moonwatch.slendytubbies.dialogue.Dialogue;
import com.moonwatch.slendytubbies.dialogue.DialogueChoicePayload;
import com.moonwatch.slendytubbies.dialogue.DialogueNode;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Pantalla de conversacion: nombre, texto que se escribe solo y botones de respuesta. */
public class DialogueScreen extends Screen {
    private static final long MS_PER_CHAR = 22;
    private DialogueNode node;
    private String full = "";
    private long start;
    private final List<Button> buttons = new ArrayList<>();
    private int boxY, boxW, boxX;

    public DialogueScreen(String nodeId) {
        super(Component.empty());
        this.node = Dialogue.get(nodeId);
        loadText(nodeId);
    }

    public void setNode(String nodeId) {
        this.node = Dialogue.get(nodeId);
        loadText(nodeId);
        if (minecraft != null) rebuildWidgets();
    }

    private void loadText(String nodeId) {
        full = Component.translatable("dlg." + nodeId).getString();
        start = Util.getMillis();
    }

    @Override
    protected void init() {
        buttons.clear();
        if (node == null) return;
        boxW = Math.min(width - 40, 380);
        boxX = (width - boxW) / 2;
        int n = node.choices().size();
        int choicesTop = height - 14 - n * 24;
        boxY = choicesTop - 82;
        for (int i = 0; i < n; i++) {
            final int idx = i;
            Button b = Button.builder(Component.translatable("dlg.choice." + node.choices().get(i).key()),
                    btn -> choose(idx)).bounds(boxX, choicesTop + i * 24, boxW, 20).build();
            b.visible = false;
            buttons.add(b);
            addRenderableWidget(b);
        }
    }

    private void choose(int index) {
        buttons.forEach(b -> b.active = false);
        PacketDistributor.sendToServer(new DialogueChoicePayload(index));
    }

    private int shown() { return Math.min(full.length(), (int) ((Util.getMillis() - start) / MS_PER_CHAR)); }

    @Override
    public void tick() {
        if (shown() >= full.length()) buttons.forEach(b -> b.visible = true);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, boxY - 20, width, height, 0x00000000, 0xB0000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        if (node == null) return;
        g.fill(boxX - 6, boxY, boxX + boxW + 6, boxY + 76, 0xD0101018);
        g.renderOutline(boxX - 6, boxY, boxW + 12, 76, 0xFF6A5ACD);
        g.drawString(font, Component.translatable("slendytubbies.speaker." + node.speaker()), boxX, boxY + 6, color(node.speaker()), true);
        List<FormattedCharSequence> lines = font.split(Component.literal(full.substring(0, shown())), boxW);
        for (int i = 0; i < lines.size() && i < 5; i++) g.drawString(font, lines.get(i), boxX, boxY + 20 + i * 11, 0xFFFFFF, false);
    }

    private static int color(String speaker) {
        return switch (speaker) {
            case "tinky" -> 0xFFB070FF;
            case "dipsy" -> 0xFF60FF60;
            case "laalaa" -> 0xFFFFE040;
            case "po" -> 0xFFFF5050;
            case "announcer" -> 0xFF70D0FF;
            default -> 0xFFFFFFFF;
        };
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        start = Util.getMillis() - full.length() * MS_PER_CHAR; // saltar la animacion de escritura
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
