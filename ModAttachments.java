package com.moonwatch.slendytubbies.registry;

import com.mojang.serialization.Codec;
import com.moonwatch.slendytubbies.SlendyTubbies;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SlendyTubbies.MODID);

    /** Cordura del jugador: 0 (colapso) a 100 (estable). */
    public static final Supplier<AttachmentType<Float>> SANITY = ATTACHMENTS.register("sanity",
            () -> AttachmentType.builder(() -> 100.0f)
                    .serialize(Codec.floatRange(0f, 100f))
                    .copyOnDeath()
                    .build());

    /** Progreso del Modo Historia. */
    public static final Supplier<AttachmentType<com.moonwatch.slendytubbies.story.StoryData>> STORY = ATTACHMENTS.register("story",
            () -> AttachmentType.builder(() -> com.moonwatch.slendytubbies.story.StoryData.DEFAULT)
                    .serialize(com.moonwatch.slendytubbies.story.StoryData.CODEC)
                    .copyOnDeath()
                    .build());
}
