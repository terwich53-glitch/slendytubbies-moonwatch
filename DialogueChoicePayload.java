package com.moonwatch.slendytubbies.dialogue;

import com.moonwatch.slendytubbies.SlendyTubbies;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: opcion elegida (indice) en el nodo actual. */
public record DialogueChoicePayload(int index) implements CustomPacketPayload {
    public static final Type<DialogueChoicePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "dialogue_choice"));
    public static final StreamCodec<ByteBuf, DialogueChoicePayload> CODEC =
            ByteBufCodecs.VAR_INT.map(DialogueChoicePayload::new, DialogueChoicePayload::index);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(DialogueChoicePayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) DialogueManager.choose(sp, msg.index());
        });
    }
}
