package com.moonwatch.slendytubbies.block;

import com.moonwatch.slendytubbies.sanity.SanityManager;
import com.moonwatch.slendytubbies.story.StoryManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Escanea 40 bloques: marca (Glowing) a los Slendytubbies y cuenta para la historia. */
public class SecurityCameraBlock extends Block {
    public SecurityCameraBlock(Properties props) { super(props); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            var found = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(40, 20, 40),
                    e -> e.getType().is(SanityManager.SLENDYTUBBIES));
            found.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false)));
            sp.displayClientMessage(Component.translatable("slendytubbies.camera.scan", found.size()), true);
            StoryManager.onCameraUsed(sp, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
