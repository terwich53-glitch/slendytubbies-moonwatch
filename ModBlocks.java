package com.moonwatch.slendytubbies.registry;

import com.moonwatch.slendytubbies.SlendyTubbies;
import com.moonwatch.slendytubbies.block.AnnouncerBlock;
import com.moonwatch.slendytubbies.block.CustardMachineBlock;
import com.moonwatch.slendytubbies.block.SecurityCameraBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SlendyTubbies.MODID);

    private static BlockBehaviour.Properties metal() { return BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL); }

    public static final DeferredBlock<CustardMachineBlock> CUSTARD_MACHINE =
            BLOCKS.register("custard_machine", () -> new CustardMachineBlock(metal()));
    public static final DeferredBlock<SecurityCameraBlock> SECURITY_CAMERA =
            BLOCKS.register("security_camera", () -> new SecurityCameraBlock(metal()));
    public static final DeferredBlock<AnnouncerBlock> ANNOUNCER_BLOCK =
            BLOCKS.register("announcer_block", () -> new AnnouncerBlock(metal()));
}
