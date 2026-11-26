package com.moonwatch.slendytubbies.item;

import com.moonwatch.slendytubbies.entity.TubbyEntity;
import com.moonwatch.slendytubbies.registry.ModSounds;
import com.moonwatch.slendytubbies.sanity.SanityManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Motosierra: golpe normal (durabilidad 250, dano 7) o "modo motor" manteniendo clic derecho:
 * ruge y corta todo lo que tengas delante (mas dano a Slendytubbies). Gasta 1 de durabilidad cada 0.8 s.
 * Nunca danya a los Teletubbies amigables.
 */
public class ChainsawItem extends SwordItem {
    public ChainsawItem(Properties props) {
        super(Tiers.IRON, props.attributes(SwordItem.createAttributes(Tiers.IRON, 4, -1.6f)));
    }

    private static void sfx(Level level, LivingEntity at, String kind, SoundEvent fallback, float pitch) {
        SoundEvent s = ModSounds.get("voice.chainsaw." + kind);
        level.playSound(null, at.getX(), at.getY(), at.getZ(), s != null ? s : fallback, SoundSource.PLAYERS, 1.0f, pitch);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        sfx(attacker.level(), target, "hit", SoundEvents.GRINDSTONE_USE, 0.7f);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide) return;
        int used = 72000 - remaining;
        if (used % 6 == 0) sfx(level, user, "rev", SoundEvents.GRINDSTONE_USE, 0.5f);
        if (used % 4 == 0 && level instanceof ServerLevel sl) {      // humo del escape y astillas de la cadena
            Vec3 look = user.getLookAngle();
            sl.sendParticles(ParticleTypes.SMOKE, user.getX() + look.x * 1.1, user.getEyeY() - 0.45 + look.y * 1.1, user.getZ() + look.z * 1.1, 2, 0.06, 0.06, 0.06, 0.01);
        }
        if (used % 10 == 5 && user instanceof Player p) cut(level, p);
        if (used % 16 == 15) stack.hurtAndBreak(1, user, EquipmentSlot.MAINHAND);
    }

    private void cut(Level level, Player p) {
        Vec3 look = p.getLookAngle();
        AABB box = p.getBoundingBox().expandTowards(look.scale(2.6)).inflate(0.6, 0.4, 0.6);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != p && e.isAlive() && !(e instanceof TubbyEntity))) {
            float dmg = t.getType().is(SanityManager.SLENDYTUBBIES) ? 5.5f : 3.0f;
            if (t.hurt(level.damageSources().playerAttack(p), dmg)) {
                sfx(level, t, "hit", SoundEvents.PLAYER_ATTACK_STRONG, 0.8f);
                if (level instanceof ServerLevel sl)
                    sl.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6, t.getZ(), 6, 0.3, 0.3, 0.3, 0.2);
            }
        }
    }
}
