package com.moonwatch.slendytubbies.block;

import com.moonwatch.slendytubbies.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Maquina: azucar -> huevo -> balde de leche -> clic con la mano vacia = 2 Tubby Custard. */
public class CustardMachineBlock extends Block {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);

    public CustardMachineBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(STAGE); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        int s = state.getValue(STAGE);
        boolean ok = (s == 0 && stack.is(Items.SUGAR)) || (s == 1 && stack.is(Items.EGG)) || (s == 2 && stack.is(Items.MILK_BUCKET));
        if (!ok) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(STAGE, s + 1), 3);
            if (s == 2 && !player.getAbilities().instabuild) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            else if (!player.getAbilities().instabuild) stack.shrink(1);
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1f, 1f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int s = state.getValue(STAGE);
        if (!level.isClientSide) {
            if (s == 3) {
                level.addFreshEntity(new ItemEntity(level, pos.getX() + .5, pos.getY() + 1.1, pos.getZ() + .5,
                        new ItemStack(ModItems.TUBBY_CUSTARD.get(), 2)));
                level.setBlock(pos, state.setValue(STAGE, 0), 3);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1f, 1f);
            } else {
                player.displayClientMessage(Component.translatable("slendytubbies.machine.hint." + s), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
