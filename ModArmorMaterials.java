package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.SlendyTubbies;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, SlendyTubbies.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DIPSY_HAT = ARMOR_MATERIALS.register("dipsy_hat",
            () -> new ArmorMaterial(
                    Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), m -> {
                        m.put(ArmorItem.Type.BOOTS, 0); m.put(ArmorItem.Type.LEGGINGS, 0);
                        m.put(ArmorItem.Type.CHESTPLATE, 0); m.put(ArmorItem.Type.HELMET, 1);
                        m.put(ArmorItem.Type.BODY, 0);
                    }),
                    15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.WHITE_WOOL),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "dipsy_hat"))),
                    0f, 0f));
}
