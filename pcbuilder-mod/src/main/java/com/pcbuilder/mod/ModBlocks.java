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

    public static final DeferredBlock<MonitorBlock> MONITOR = BLOCKS.registerBlock(
            "monitor",
            MonitorBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)
    );

    public static final DeferredBlock<PcBlock> PC_BLOCK = BLOCKS.registerBlock(
            "pc_block",
            PcBlock::new,
            BlockBehaviour.Properties.of().strength(3.0f).sound(SoundType.METAL)
    );

    public static final DeferredBlock<FacingBlock> ROUTER = BLOCKS.registerBlock(
            "router",
            FacingBlock::new,
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)
    );

    public static final DeferredBlock<NetworkPanelBlock> NETWORK_PANEL = BLOCKS.registerBlock(
            "network_panel",
            NetworkPanelBlock::new,
            BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL)
    );
}
