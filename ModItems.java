package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.item.ChainsawItem;
import com.moonwatch.slendytubbies.item.CustardItem;
import com.moonwatch.slendytubbies.item.StoryNoteItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SlendyTubbies.MODID);

    public static final DeferredItem<ChainsawItem> CHAINSAW =
            ITEMS.register("chainsaw", () -> new ChainsawItem(new Item.Properties()));
    public static final DeferredItem<ArmorItem> DIPSY_HAT = ITEMS.register("dipsy_hat",
            () -> new ArmorItem(ModArmorMaterials.DIPSY_HAT, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(10))));

    public static final DeferredItem<CustardItem> TUBBY_CUSTARD = ITEMS.register("tubby_custard",
            () -> new CustardItem(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(6).saturationModifier(0.6f).build()), 10f));
    public static final DeferredItem<CustardItem> INFECTED_CUSTARD = ITEMS.register("infected_custard",
            () -> new CustardItem(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(4).saturationModifier(0.3f).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.POISON, 160, 1), 1.0f).build()), -20f));
    public static final DeferredItem<CustardItem> TUBBY_TOAST = ITEMS.register("tubby_toast",
            () -> new CustardItem(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(5).saturationModifier(0.5f).build()), 15f));
    public static final DeferredItem<StoryNoteItem> STORY_NOTE =
            ITEMS.register("story_note", () -> new StoryNoteItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<BlockItem> CUSTARD_MACHINE = ITEMS.register("custard_machine",
            () -> new BlockItem(ModBlocks.CUSTARD_MACHINE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> SECURITY_CAMERA = ITEMS.register("security_camera",
            () -> new BlockItem(ModBlocks.SECURITY_CAMERA.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> ANNOUNCER_BLOCK = ITEMS.register("announcer_block",
            () -> new BlockItem(ModBlocks.ANNOUNCER_BLOCK.get(), new Item.Properties()));

    private static DeferredItem<DeferredSpawnEggItem> egg(String n, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> t, int c1, int c2) {
        return ITEMS.register(n + "_spawn_egg", () -> new DeferredSpawnEggItem(t, c1, c2, new Item.Properties()));
    }
    public static final DeferredItem<DeferredSpawnEggItem> EGG_TINKY = egg("tinky_winky", ModEntities.TINKY_WINKY, 0x7B2FBE, 0xE8C9A0);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_DIPSY = egg("dipsy", ModEntities.DIPSY, 0x4EE63A, 0xE8C9A0);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_LAALAA = egg("laa_laa", ModEntities.LAA_LAA, 0xF2C500, 0xE8C9A0);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_PO = egg("po", ModEntities.PO, 0xE02020, 0xE8C9A0);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_WHITE = egg("white_tubbie", ModEntities.WHITE_TUBBIE, 0xEDEDED, 0x101010);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_S_TINKY = egg("slendy_tinky", ModEntities.SLENDY_TINKY, 0x3B2352, 0x8E8E9A);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_S_DIPSY = egg("slendy_dipsy", ModEntities.SLENDY_DIPSY, 0x2A4A2A, 0x8E8E9A);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_S_LAALAA = egg("slendy_laa_laa", ModEntities.SLENDY_LAA_LAA, 0x5A5120, 0x8E8E9A);
    public static final DeferredItem<DeferredSpawnEggItem> EGG_S_PO = egg("slendy_po", ModEntities.SLENDY_PO, 0x4A1414, 0x8E8E9A);
}
