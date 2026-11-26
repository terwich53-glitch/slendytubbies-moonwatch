package com.moonwatch.slendytubbies.entity;

import com.moonwatch.slendytubbies.dialogue.DialogueManager;
import com.moonwatch.slendytubbies.registry.ModEntities;
import com.moonwatch.slendytubbies.registry.ModSounds;
import com.moonwatch.slendytubbies.registry.ModItems;
import com.moonwatch.slendytubbies.story.StoryManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Teletubbies amigables. White Tubbie (fighter) se queda a pelear; los demas huyen de los Slendytubbies. */
public class TubbyEntity extends TamableAnimal {
    /** Duracion de la transformacion en Slendytubby (4 s). */
    public static final int TRANSFORM_TICKS = 80;
    private static final EntityDataAccessor<Boolean> SCARED = SynchedEntityData.defineId(TubbyEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TALK = SynchedEntityData.defineId(TubbyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TRANSFORM = SynchedEntityData.defineId(TubbyEntity.class, EntityDataSerializers.INT);

    public TubbyEntity(EntityType<? extends TubbyEntity> type, Level level) { super(type, level); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SCARED, false);
        b.define(TALK, 0);
        b.define(TRANSFORM, 0);
    }

    // ------------------------------------------------------------ estados para las animaciones
    public boolean isScared() { return entityData.get(SCARED); }
    public boolean isTalking() { return entityData.get(TALK) > 0; }
    public void talk(int ticks) { entityData.set(TALK, Math.max(0, ticks)); }
    public boolean isTransforming() { return entityData.get(TRANSFORM) > 0; }

    /** 0 = normal ... 0.5 = deformado al maximo ... 1 = ya es Slendytubby. */
    public float transformProgress(float partialTick) {
        int left = entityData.get(TRANSFORM);
        if (left <= 0) return 0f;
        return Mth.clamp((TRANSFORM_TICKS - left + partialTick) / TRANSFORM_TICKS, 0f, 1f);
    }

    /** Empieza la transformacion. White Tubbie es inmune (es el aliado). */
    public boolean infect() {
        if (isFighter() || isTransforming() || level().isClientSide) return false;
        entityData.set(TRANSFORM, TRANSFORM_TICKS);
        setOrderedToSit(false);
        navigation.stop();
        SoundEvent s = voice("scared");
        if (s != null) level().playSound(null, getX(), getY(), getZ(), s, SoundSource.NEUTRAL, 1.5f, 0.8f);
        if (getOwner() instanceof ServerPlayer owner) owner.sendSystemMessage(Component.translatable("slendytubbies.infected", getDisplayName()));
        return true;
    }

    private EntityType<SlendyEntity> slendyType() {
        return switch (speaker()) {
            case "dipsy" -> ModEntities.SLENDY_DIPSY.get();
            case "laalaa" -> ModEntities.SLENDY_LAA_LAA.get();
            case "po" -> ModEntities.SLENDY_PO.get();
            default -> ModEntities.SLENDY_TINKY.get();
        };
    }

    private void tickTransform(int left) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (left % 4 == 0) sl.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.0, getZ(), 4, 0.3, 0.6, 0.3, 0.02);
        if (left == TRANSFORM_TICKS / 2) {      // el momento en que se rompe la forma original
            sl.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 1.0, getZ(), 30, 0.4, 0.8, 0.4, 0.08);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.6f, 0.5f);
        }
        if (left == 0) {
            SlendyEntity s = slendyType().create(sl);
            if (s != null) {
                s.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
                s.setYHeadRot(getYHeadRot());
                s.setPersistenceRequired();
                sl.addFreshEntity(s);
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0, getZ(), 20, 0.4, 0.8, 0.4, 0.05);
            }
            discard();
        }
    }

    @Override protected boolean isImmobile() { return super.isImmobile() || isTransforming(); }
    @Override public boolean isInvulnerableTo(DamageSource source) { return super.isInvulnerableTo(source) || isTransforming(); }

    public boolean isFighter() { return getType() == ModEntities.WHITE_TUBBIE.get(); }

    public static AttributeSupplier.Builder attrs(boolean fighter) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, fighter ? 50 : 24)
                .add(Attributes.MOVEMENT_SPEED, fighter ? 0.28 : 0.25)
                .add(Attributes.ATTACK_DAMAGE, fighter ? 7 : 1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        if (isFighter()) goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
        else goalSelector.addGoal(3, new AvoidEntityGoal<>(this, SlendyEntity.class, 14f, 1.1, 1.5));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.0, 8f, 2f));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        if (isFighter()) {
            targetSelector.addGoal(3, new HurtByTargetGoal(this));
            targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, SlendyEntity.class, true));
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        if (!isTame() && st.is(ModItems.TUBBY_TOAST.get())) {
            if (!level().isClientSide) {
                if (!player.getAbilities().instabuild) st.shrink(1);
                if (random.nextInt(3) == 0) {
                    tame(player);
                    navigation.stop();
                    setTarget(null);
                    setOrderedToSit(true);
                    level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame() && isOwnedBy(player) && st.is(ModItems.TUBBY_CUSTARD.get()) && getHealth() < getMaxHealth()) {
            if (!level().isClientSide) {
                heal(8f);
                if (!player.getAbilities().instabuild) st.shrink(1);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (st.is(ModItems.INFECTED_CUSTARD.get()) && !isFighter() && !isTransforming()) {
            if (!level().isClientSide) {
                if (!player.getAbilities().instabuild) st.shrink(1);
                infect();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        // Agachado + clic: sentar/levantar rapido (solo dueno). Clic normal: conversar.
        if (isTame() && isOwnedBy(player) && player.isShiftKeyDown()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                jumping = false;
                navigation.stop();
                setTarget(null);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide && player instanceof ServerPlayer sp) DialogueManager.openTubby(sp, this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    // ------------------------------------------------------------ voces
    public String speaker() {
        var t = getType();
        if (t == ModEntities.TINKY_WINKY.get()) return "tinky";
        if (t == ModEntities.DIPSY.get()) return "dipsy";
        if (t == ModEntities.LAA_LAA.get()) return "laalaa";
        if (t == ModEntities.PO.get()) return "po";
        return "white";
    }

    private SoundEvent voice(String kind) { return ModSounds.get("voice." + speaker() + "." + kind); }

    @Override protected SoundEvent getAmbientSound() { return voice("idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return voice("hurt"); }
    @Override protected SoundEvent getDeathSound() { return voice("death"); }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        int talk = entityData.get(TALK);
        if (talk > 0) entityData.set(TALK, talk - 1);

        if (!isFighter() && tickCount % 5 == 0) {
            boolean near = !level().getEntitiesOfClass(SlendyEntity.class, getBoundingBox().inflate(14)).isEmpty();
            if (near != isScared()) entityData.set(SCARED, near);
        }
        if (!isFighter() && isScared() && tickCount % 100 == 0) {
            SoundEvent sc = voice("scared");
            if (sc != null) level().playSound(null, getX(), getY(), getZ(), sc, SoundSource.NEUTRAL, 1f, 1f);
        }
        int tr = entityData.get(TRANSFORM);
        if (tr > 0) {
            entityData.set(TRANSFORM, tr - 1);
            tickTransform(tr - 1);
        }
    }

    @Override
    public void tame(Player player) {
        super.tame(player);
        SoundEvent happy = voice("happy");
        if (happy != null) level().playSound(null, getX(), getY(), getZ(), happy, SoundSource.NEUTRAL, 1f, 1f);
        if (player instanceof ServerPlayer sp) StoryManager.onTame(sp);
    }

    @Override public boolean isFood(ItemStack stack) { return false; }

    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }
}
