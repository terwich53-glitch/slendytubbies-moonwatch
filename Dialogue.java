package com.moonwatch.slendytubbies.dialogue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Carga dialogue.json (generado por tools/gen_dialogue.py) desde el classpath, igual en cliente y servidor. */
public class Dialogue {
    private static Map<String, DialogueNode> nodes;

    public static synchronized DialogueNode get(String id) {
        if (nodes == null) load();
        return nodes.get(id);
    }

    private static void load() {
        nodes = new HashMap<>();
        try (InputStream in = Dialogue.class.getResourceAsStream("/assets/slendytubbies/dialogue.json")) {
            if (in == null) return;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : root.entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                List<DialogueNode.Choice> choices = new ArrayList<>();
                JsonArray arr = o.getAsJsonArray("choices");
                for (JsonElement c : arr) {
                    JsonObject co = c.getAsJsonObject();
                    choices.add(new DialogueNode.Choice(co.get("key").getAsString(), co.get("next").getAsString(), co.get("action").getAsString()));
                }
                nodes.put(e.getKey(), new DialogueNode(e.getKey(), o.get("speaker").getAsString(), choices, o.has("chars") ? o.get("chars").getAsInt() : 60));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
