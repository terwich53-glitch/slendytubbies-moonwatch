package com.moonwatch.slendytubbies.item;

import com.moonwatch.slendytubbies.sanity.SanityHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Comida que modifica la cordura al consumirla (positivo cura, negativo la baja). */
public class CustardItem extends Item {
    private final float sanityDelta;

    public CustardItem(Properties props, float sanityDelta) { super(props); this.sanityDelta = sanityDelta; }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp) SanityHelper.add(sp, sanityDelta);
        return super.finishUsingItem(stack, level, entity);
    }
}
