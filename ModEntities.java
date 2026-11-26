package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.entity.SlendyEntity;
import com.moonwatch.slendytubbies.entity.TubbyEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SlendyTubbies.MODID);

    private static DeferredHolder<EntityType<?>, EntityType<TubbyEntity>> tubby(String n) {
        return ENTITIES.register(n, () -> EntityType.Builder.<TubbyEntity>of(TubbyEntity::new, MobCategory.CREATURE)
                .sized(0.8f, 1.7f).clientTrackingRange(10).build(n));
    }
    private static DeferredHolder<EntityType<?>, EntityType<SlendyEntity>> slendy(String n) {
        return ENTITIES.register(n, () -> EntityType.Builder.<SlendyEntity>of(SlendyEntity::new, MobCategory.MONSTER)
                .sized(0.8f, 2.0f).clientTrackingRange(10).build(n));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<TubbyEntity>> TINKY_WINKY = tubby("tinky_winky");
    public static final DeferredHolder<EntityType<?>, EntityType<TubbyEntity>> DIPSY = tubby("dipsy");
    public static final DeferredHolder<EntityType<?>, EntityType<TubbyEntity>> LAA_LAA = tubby("laa_laa");
    public static final DeferredHolder<EntityType<?>, EntityType<TubbyEntity>> PO = tubby("po");
    public static final DeferredHolder<EntityType<?>, EntityType<TubbyEntity>> WHITE_TUBBIE = tubby("white_tubbie");

    public static final DeferredHolder<EntityType<?>, EntityType<SlendyEntity>> SLENDY_TINKY = slendy("slendy_tinky");
    public static final DeferredHolder<EntityType<?>, EntityType<SlendyEntity>> SLENDY_DIPSY = slendy("slendy_dipsy");
    public static final DeferredHolder<EntityType<?>, EntityType<SlendyEntity>> SLENDY_LAA_LAA = slendy("slendy_laa_laa");
    public static final DeferredHolder<EntityType<?>, EntityType<SlendyEntity>> SLENDY_PO = slendy("slendy_po");
}
