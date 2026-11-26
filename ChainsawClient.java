package com.moonwatch.slendytubbies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.registry.ModItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Animacion de la motosierra: modelo con cadena en movimiento mientras ruge + vibracion de la mano en primera persona. */
@EventBusSubscriber(modid = SlendyTubbies.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ChainsawClient {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> ItemProperties.register(ModItems.CHAINSAW.get(),
                ResourceLocation.fromNamespaceAndPath(SlendyTubbies.MODID, "revving"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1f : 0f));
    }

    @SubscribeEvent
    public static void extensions(RegisterClientExtensionsEvent e) {
        e.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack ps, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                if (player.isUsingItem() && player.getUseItem() == stack) {
                    float t = player.tickCount + partialTick;
                    ps.translate(Mth.sin(t * 3.7f) * 0.006f, Mth.sin(t * 5.3f) * 0.006f, Mth.sin(t * 4.1f) * 0.004f);
                }
                return false;   // false = se aplica ademas la posicion normal en la mano
            }
        }, ModItems.CHAINSAW.get());
    }
}
