package com.moonwatch.slendytubbies.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.moonwatch.slendytubbies.SlendyTubbies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Registra un SoundEvent por cada linea de voz listada en voice_events.json. */
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, SlendyTubbies.MODID);
    private static final Map<String, Supplier<SoundEvent>> MAP = new HashMap<>();

    static {
        try (InputStream in = ModSounds.class.getResourceAsStream("/assets/slendytubbies/voice_events.json")) {
            if (in != null) {
                for (JsonElement e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray()) {
                    String name = e.getAsString();
                    MAP.put(name, SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, name))));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** @return el evento o null si no existe. */
    public static SoundEvent get(String name) {
        Supplier<SoundEvent> s = MAP.get(name);
        return s == null ? null : s.get();
    }
}
