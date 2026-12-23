package com.pcbuilder.mod;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PcBuilderMod.MODID);

    public static final DeferredBlock<WorkbenchBlock> WORKBENCH = BLOCKS.registerBlock(
            "workbench",
            WorkbenchBlock::new,
            BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL).requiresCorrectToolForDrops()
    );
}
