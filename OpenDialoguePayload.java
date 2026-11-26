package com.moonwatch.slendytubbies.dialogue;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.client.dialogue.ClientDialogue;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: abre/actualiza la pantalla de dialogo (nodeId vacio = cerrar). */
public record OpenDialoguePayload(String nodeId, int entityId) implements CustomPacketPayload {
    public static final Type<OpenDialoguePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "open_dialogue"));
    public static final StreamCodec<ByteBuf, OpenDialoguePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, OpenDialoguePayload::nodeId,
            ByteBufCodecs.VAR_INT, OpenDialoguePayload::entityId,
            OpenDialoguePayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(OpenDialoguePayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientDialogue.open(msg.nodeId()));
    }
}
