package com.moonwatch.slendytubbies.sanity.network;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.client.screamer.ScreamerRenderer;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** El servidor pide un screamer; el cliente decide como mostrarlo segun su config. */
public record ScreamerPayload() implements CustomPacketPayload {
    public static final Type<ScreamerPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "screamer"));
    public static final StreamCodec<ByteBuf, ScreamerPayload> CODEC = StreamCodec.unit(new ScreamerPayload());

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(ScreamerPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(ScreamerRenderer::trigger);
    }
}
