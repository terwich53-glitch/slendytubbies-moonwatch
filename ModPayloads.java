package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.sanity.network.SanitySyncPayload;
import com.moonwatch.slendytubbies.sanity.network.ScreamerPayload;
import com.moonwatch.slendytubbies.dialogue.DialogueChoicePayload;
import com.moonwatch.slendytubbies.dialogue.OpenDialoguePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.moonwatch.slendytubbies.dialogue.DialogueChoicePayload;
import com.moonwatch.slendytubbies.dialogue.OpenDialoguePayload;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPayloads {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToClient(SanitySyncPayload.TYPE, SanitySyncPayload.CODEC, SanitySyncPayload::handle);
        r.playToClient(ScreamerPayload.TYPE, ScreamerPayload.CODEC, ScreamerPayload::handle);
        r.playToClient(OpenDialoguePayload.TYPE, OpenDialoguePayload.CODEC, OpenDialoguePayload::handle);
        r.playToServer(DialogueChoicePayload.TYPE, DialogueChoicePayload.CODEC, DialogueChoicePayload::handle);
    }
}
