package com.moonwatch.slendytubbies.entity;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.registry.ModEntities;
import com.moonwatch.slendytubbies.registry.ModSounds;
import com.moonwatch.slendytubbies.sanity.SanityHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Slendytubbies hostiles. Cada tipo tiene su patron; Slendy Po es jefe con segunda fase. */
public class SlendyEntity extends Monster {
    public enum Kind { TINKY, DIPSY, LAALAA, PO }

    private static final EntityDataAccessor<Boolean> PHASE2 =
            SynchedEntityData.defineId(SlendyEntity.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.literal("Slendy Po"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private int teleportCooldown = 60;
    private int lastTargetId = -1;

    public SlendyEntity(EntityType<? extends SlendyEntity> type, Level level) { super(type, level); }

    public Kind kind() {
        var t = getType();
        if (t == ModEntities.SLENDY_DIPSY.get()) return Kind.DIPSY;
        if (t == ModEntities.SLENDY_LAA_LAA.get()) return Kind.LAALAA;
        if (t == ModEntities.SLENDY_PO.get()) return Kind.PO;
        return Kind.TINKY;
    }

    public static AttributeSupplier.Builder attrs(double hp, double dmg, double speed) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, hp)
                .add(Attributes.ATTACK_DAMAGE, dmg)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE2, false);
    }

    public boolean isPhase2() { return entityData.get(PHASE2); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10f));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, TubbyEntity.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        Kind k = kind();
        LivingEntity t = getTarget();

        // voz de "te encontre" al fijar un objetivo nuevo
        int tid = t == null ? -1 : t.getId();
        if (tid != lastTargetId) {
            if (tid != -1) voiceAt("aggro");
            lastTargetId = tid;
        }
        // Slendy Po: burlas con voz y chat
        if (k == Kind.PO && t != null && tickCount % 400 == 0 && random.nextInt(2) == 0) {
            int i = 1 + random.nextInt(4);
            voiceAt("taunt" + i);
            for (ServerPlayer sp : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(24)))
                sp.sendSystemMessage(net.minecraft.network.chat.Component.translatable("slendytubbies.taunt.po." + i));
        }

        if (k == Kind.LAALAA && t != null && --teleportCooldown <= 0) {
            double d = distanceTo(t);
            if (d > 6 && d < 24) {
                double a = random.nextDouble() * Math.PI * 2;
                if (randomTeleport(t.getX() + Math.cos(a) * 3, t.getY(), t.getZ() + Math.sin(a) * 3, true))
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1f, 0.6f);
            }
            teleportCooldown = 80 + random.nextInt(60);
        }

        if (k == Kind.PO) {
            bossEvent.setProgress(getHealth() / getMaxHealth());
            if (!isPhase2() && getHealth() < getMaxHealth() * 0.4f) enterPhase2();
            if (isPhase2() && tickCount % 60 == 0) {
                for (ServerPlayer sp : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(12)))
                    SanityHelper.add(sp, -6f);
            }
        }
    }

    private void enterPhase2() {
        entityData.set(PHASE2, true);
        getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "po_phase2_speed"), 0.08, AttributeModifier.Operation.ADD_VALUE));
        getAttribute(Attributes.ATTACK_DAMAGE).addOrReplacePermanentModifier(new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "po_phase2_damage"), 4.0, AttributeModifier.Operation.ADD_VALUE));
        heal(20f);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2f, 0.6f);
        bossEvent.setColor(BossEvent.BossBarColor.RED);
        voiceAt("phase2");
        for (ServerPlayer sp : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(32)))
            sp.sendSystemMessage(net.minecraft.network.chat.Component.translatable("slendytubbies.taunt.po.phase2"));
    }

    public String speaker() {
        return switch (kind()) { case DIPSY -> "s_dipsy"; case LAALAA -> "s_laalaa"; case PO -> "s_po"; default -> "s_tinky"; };
    }

    private SoundEvent voice(String kind) { return ModSounds.get("voice." + speaker() + "." + kind); }

    private void voiceAt(String kind) {
        SoundEvent s = voice(kind);
        if (s != null) level().playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, 1.5f, 1f);
    }

    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (kind() == Kind.PO) bossEvent.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossEvent.removePlayer(p); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putBoolean("Phase2", isPhase2()); }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PHASE2, tag.getBoolean("Phase2"));
        if (isPhase2()) bossEvent.setColor(BossEvent.BossBarColor.RED);
    }

    @Override protected SoundEvent getAmbientSound() { return voice("idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return voice("hurt"); }
    @Override protected SoundEvent getDeathSound() { return voice("death"); }
}
