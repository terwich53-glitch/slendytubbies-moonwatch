package com.moonwatch.slendytubbies.client.dialogue;

import net.minecraft.client.Minecraft;

public class ClientDialogue {
    public static void open(String nodeId) {
        Minecraft mc = Minecraft.getInstance();
        if (nodeId.isEmpty()) {
            if (mc.screen instanceof DialogueScreen) mc.setScreen(null);
            return;
        }
        if (mc.screen instanceof DialogueScreen ds) ds.setNode(nodeId);
        else mc.setScreen(new DialogueScreen(nodeId));
    }
}
