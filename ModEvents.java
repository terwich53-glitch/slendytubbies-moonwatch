package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.entity.SlendyEntity;
import com.moonwatch.slendytubbies.entity.TubbyEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import java.util.List;

@EventBusSubscriber(modid = SlendyTubbies.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.TINKY_WINKY.get(), TubbyEntity.attrs(false).build());
        e.put(ModEntities.DIPSY.get(), TubbyEntity.attrs(false).build());
        e.put(ModEntities.LAA_LAA.get(), TubbyEntity.attrs(false).build());
        e.put(ModEntities.PO.get(), TubbyEntity.attrs(false).build());
        e.put(ModEntities.WHITE_TUBBIE.get(), TubbyEntity.attrs(true).build());
        e.put(ModEntities.SLENDY_TINKY.get(), SlendyEntity.attrs(40, 7, 0.22).build());
        e.put(ModEntities.SLENDY_DIPSY.get(), SlendyEntity.attrs(60, 6, 0.20).build());
        e.put(ModEntities.SLENDY_LAA_LAA.get(), SlendyEntity.attrs(30, 5, 0.32).build());
        e.put(ModEntities.SLENDY_PO.get(), SlendyEntity.attrs(120, 9, 0.26).build());
    }

    @SubscribeEvent
    public static void spawns(RegisterSpawnPlacementsEvent e) {
        for (var t : List.of(ModEntities.TINKY_WINKY, ModEntities.DIPSY, ModEntities.LAA_LAA, ModEntities.PO, ModEntities.WHITE_TUBBIE))
            e.register(t.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        for (var t : List.of(ModEntities.SLENDY_TINKY, ModEntities.SLENDY_DIPSY, ModEntities.SLENDY_LAA_LAA, ModEntities.SLENDY_PO))
            e.register(t.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
    }
}
