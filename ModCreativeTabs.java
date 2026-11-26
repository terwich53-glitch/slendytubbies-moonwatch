package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.SlendyTubbies;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SlendyTubbies.MODID);

    public static final net.neoforged.neoforge.registries.DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.slendytubbies"))
                    .icon(() -> new ItemStack(ModItems.CHAINSAW.get()))
                    .displayItems((params, out) -> ModItems.ITEMS.getEntries().forEach(h -> out.accept(h.get())))
                    .build());
}
