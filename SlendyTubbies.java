package com.moonwatch.slendytubbies;

import com.moonwatch.slendytubbies.config.SlendyConfig;
import com.moonwatch.slendytubbies.registry.*;
import com.moonwatch.slendytubbies.registry.ModPayloads;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(SlendyTubbies.MODID)
public class SlendyTubbies {
    public static final String MODID = "slendytubbies";

    public SlendyTubbies(IEventBus modBus, ModContainer container) {
        ModAttachments.ATTACHMENTS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        modBus.addListener(ModPayloads::register);

        container.registerConfig(ModConfig.Type.CLIENT, SlendyConfig.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.COMMON, SlendyConfig.COMMON_SPEC);
    }
}
