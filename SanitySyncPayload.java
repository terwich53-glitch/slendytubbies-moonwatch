package com.moonwatch.slendytubbies.sanity.network;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SanitySyncPayload(float value) implements CustomPacketPayload {
    public static final Type<SanitySyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "sanity_sync"));
    public static final StreamCodec<ByteBuf, SanitySyncPayload> CODEC =
            ByteBufCodecs.FLOAT.map(SanitySyncPayload::new, SanitySyncPayload::value);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(SanitySyncPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ctx.player().setData(ModAttachments.SANITY, msg.value()));
    }
}
