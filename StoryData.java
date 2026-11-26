package com.moonwatch.slendytubbies.story;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Progreso del Modo Historia (persistente). act: 0 sin empezar, 1-4 actos, 5 completada. */
public record StoryData(int act, int notes, int cameras, int tamed, int kills, int flags) {
    public static final StoryData DEFAULT = new StoryData(0, 0, 0, 0, 0, 0);

    public static final Codec<StoryData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("act", 0).forGetter(StoryData::act),
            Codec.INT.optionalFieldOf("notes", 0).forGetter(StoryData::notes),
            Codec.INT.optionalFieldOf("cameras", 0).forGetter(StoryData::cameras),
            Codec.INT.optionalFieldOf("tamed", 0).forGetter(StoryData::tamed),
            Codec.INT.optionalFieldOf("kills", 0).forGetter(StoryData::kills),
            Codec.INT.optionalFieldOf("flags", 0).forGetter(StoryData::flags)
    ).apply(i, StoryData::new));

    public StoryData withNotes(int v) { return new StoryData(act, v, cameras, tamed, kills, flags); }
    public StoryData withCameras(int v) { return new StoryData(act, notes, v, tamed, kills, flags); }
    public StoryData withTamed(int v) { return new StoryData(act, notes, cameras, v, kills, flags); }
    public StoryData withKills(int v) { return new StoryData(act, notes, cameras, tamed, v, flags); }
    public StoryData withFlags(int v) { return new StoryData(act, notes, cameras, tamed, kills, v); }
}
