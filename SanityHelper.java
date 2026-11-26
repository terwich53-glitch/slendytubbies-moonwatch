package com.moonwatch.slendytubbies.sanity;

import com.moonwatch.slendytubbies.registry.ModAttachments;
import com.moonwatch.slendytubbies.sanity.network.SanitySyncPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/** API publica de cordura: usala desde items, entidades, bloques y la historia. */
public class SanityHelper {
    public static float get(Player p) { return p.getData(ModAttachments.SANITY); }

    public static void set(ServerPlayer p, float value) {
        p.setData(ModAttachments.SANITY, Mth.clamp(value, 0f, 100f));
        sync(p);
    }

    public static void add(ServerPlayer p, float amount) {
        float old = get(p);
        float now = Mth.clamp(old + amount, 0f, 100f);
        if (now == old) return;
        p.setData(ModAttachments.SANITY, now);
        sync(p);
    }

    public static void sync(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new SanitySyncPayload(get(p)));
    }
}
