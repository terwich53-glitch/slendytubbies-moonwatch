package com.moonwatch.slendytubbies.dialogue;

import com.moonwatch.slendytubbies.entity.TubbyEntity;
import com.moonwatch.slendytubbies.registry.ModSounds;
import com.moonwatch.slendytubbies.sanity.SanityHelper;
import com.moonwatch.slendytubbies.story.StoryManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Logica de dialogos en el servidor: sesiones, acciones, voces y avance de nodos. */
public class DialogueManager {
    private record Session(String nodeId, int entityId, BlockPos pos) {}

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final Map<UUID, Long> CALM_COOLDOWN = new HashMap<>();

    public static void openTubby(ServerPlayer sp, TubbyEntity t) {
        show(sp, t.speaker() + (t.isTame() ? ".tame" : ".hello"), t.getId(), null);
    }

    public static void openAnnouncer(ServerPlayer sp, BlockPos pos) {
        show(sp, "announcer.act" + Mth.clamp(StoryManager.get(sp).act(), 0, 5), -1, pos);
    }

    /** Voz "doblada" solo para este jugador (no posicional, para que se entienda siempre). */
    public static void playVoice(ServerPlayer sp, String id) {
        SoundEvent s = ModSounds.get("voice." + id);
        if (s != null) sp.playNotifySound(s, SoundSource.VOICE, 1f, 1f);
    }

    private static void show(ServerPlayer sp, String id, int entityId, BlockPos pos) {
        DialogueNode n = Dialogue.get(id);
        if (n == null) { close(sp); return; }
        SESSIONS.put(sp.getUUID(), new Session(id, entityId, pos));
        if (entityId >= 0 && sp.level().getEntity(entityId) instanceof TubbyEntity t) t.talk(Math.min(320, 12 + (int) (n.chars() * 1.5f)));
        playVoice(sp, id);
        PacketDistributor.sendToPlayer(sp, new OpenDialoguePayload(id, entityId));
    }

    public static void close(ServerPlayer sp) {
        Session old = SESSIONS.remove(sp.getUUID());
        if (old != null && old.entityId() >= 0 && sp.level().getEntity(old.entityId()) instanceof TubbyEntity t) t.talk(0);
        PacketDistributor.sendToPlayer(sp, new OpenDialoguePayload("", -1));
    }

    public static void choose(ServerPlayer sp, int index) {
        Session s = SESSIONS.get(sp.getUUID());
        if (s == null) return;
        DialogueNode node = Dialogue.get(s.nodeId());
        if (node == null || index < 0 || index >= node.choices().size()) { close(sp); return; }

        Entity e = s.entityId() >= 0 ? sp.level().getEntity(s.entityId()) : null;
        if (s.entityId() >= 0 && (e == null || !e.isAlive() || e.distanceTo(sp) > 8)) { close(sp); return; }
        if (s.pos() != null && sp.blockPosition().distSqr(s.pos()) > 64) { close(sp); return; }

        var choice = node.choices().get(index);
        String next = choice.next();
        int act = StoryManager.get(sp).act();

        switch (choice.action()) {
            case "HINT" -> sp.sendSystemMessage(Component.translatable("slendytubbies.hint.act" + Mth.clamp(act, 0, 5)));
            case "CALM" -> {
                long now = sp.level().getGameTime();
                if (now < CALM_COOLDOWN.getOrDefault(sp.getUUID(), 0L)) next = next + "_no";
                else { SanityHelper.add(sp, 8f); CALM_COOLDOWN.put(sp.getUUID(), now + 6000L); }
            }
            case "SIT" -> {
                if (e instanceof TubbyEntity t && t.isOwnedBy(sp)) {
                    t.setOrderedToSit(!t.isOrderedToSit());
                    t.getNavigation().stop();
                }
            }
            default -> {}
        }

        if (next.equals("@act")) next = node.speaker() + ".act" + Mth.clamp(act, 1, 5);
        else if (next.equals("@menu")) {
            next = node.speaker().equals("announcer")
                    ? "announcer.act" + Mth.clamp(act, 0, 5)
                    : node.speaker() + ((e instanceof TubbyEntity t && t.isTame()) ? ".tame" : ".hello");
        }
        if (next.isEmpty()) close(sp); else show(sp, next, s.entityId(), s.pos());
    }
}
