package com.moonwatch.slendytubbies.sanity;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.config.SlendyConfig;
import com.moonwatch.slendytubbies.sanity.network.ScreamerPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = SlendyTubbies.MODID)
public class SanityManager {
    /** Tag con los 4 Slendytubbies hostiles (se llena en el modulo de entidades). */
    public static final TagKey<EntityType<?>> SLENDYTUBBIES = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "slendytubbies"));

    private static final Map<UUID, Long> LAST_SCREAMER = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0) return;
        if (sp.isCreative() || sp.isSpectator()) return;

        var cfg = SlendyConfig.COMMON;
        int light = sp.level().getMaxLocalRawBrightness(sp.blockPosition());
        boolean seesSlendy = isLookingAtSlendy(sp);

        if (light <= 3) SanityHelper.add(sp, -cfg.darknessDrain.get().floatValue());
        if (seesSlendy) SanityHelper.add(sp, -cfg.lookDrain.get().floatValue());
        if (light >= 8 && !seesSlendy) SanityHelper.add(sp, cfg.safeRegen.get().floatValue());

        if (sp.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(com.moonwatch.slendytubbies.registry.ModItems.DIPSY_HAT.get()))
            SanityHelper.add(sp, 0.5f); // Sombrero de Dipsy: cordura pasiva

        applyEffects(sp, SanityHelper.get(sp));
    }

    @SubscribeEvent
    public static void onHurt(LivingDamageEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer sp
                && e.getSource().getEntity() != null
                && e.getSource().getEntity().getType().is(SLENDYTUBBIES)) {
            SanityHelper.add(sp, -SlendyConfig.COMMON.hitDrain.get().floatValue());
        }
    }

    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) SanityHelper.sync(sp);
    }
    @SubscribeEvent public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) SanityHelper.sync(sp);
    }
    @SubscribeEvent public static void onChangeDim(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) SanityHelper.sync(sp);
    }

    /** Hay un Slendytubby a menos de 24 bloques, dentro del cono de vision y con linea de vista. */
    public static boolean isLookingAtSlendy(ServerPlayer sp) {
        Vec3 look = sp.getLookAngle();
        var box = sp.getBoundingBox().inflate(24);
        for (Entity en : sp.level().getEntities(sp, box, x -> x.getType().is(SLENDYTUBBIES))) {
            Vec3 to = en.getEyePosition().subtract(sp.getEyePosition()).normalize();
            if (look.dot(to) > 0.6 && sp.hasLineOfSight(en)) return true;
        }
        return false;
    }

    public static void applyEffects(ServerPlayer sp, float sanity) {
        var rnd = sp.getRandom();
        switch (SanityThreshold.of(sanity)) {
            case INSOMNIA -> {
                if (rnd.nextFloat() < 0.10f)
                    sp.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.6f, 0.7f);
            }
            case CRITICAL -> {
                if (rnd.nextFloat() < 0.25f)
                    sp.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.9f, 0.5f);
                if (rnd.nextFloat() < 0.03f) tryScreamer(sp);
            }
            case COLLAPSE -> {
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
                sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, true, false));
                tryScreamer(sp); // garantizado, pero siempre respeta el cooldown
            }
            default -> {}
        }
    }

    /** Envia un screamer solo si paso el cooldown configurado. */
    public static boolean tryScreamer(ServerPlayer sp) {
        long now = sp.level().getGameTime();
        long cd = SlendyConfig.COMMON.screamerCooldownSeconds.get() * 20L;
        Long last = LAST_SCREAMER.get(sp.getUUID());
        if (last != null && now - last < cd) return false;
        forceScreamer(sp);
        return true;
    }

    /** Ignora el cooldown (comando de prueba, eventos de la historia). */
    public static void forceScreamer(ServerPlayer sp) {
        LAST_SCREAMER.put(sp.getUUID(), sp.level().getGameTime());
        PacketDistributor.sendToPlayer(sp, new ScreamerPayload());
    }
}
