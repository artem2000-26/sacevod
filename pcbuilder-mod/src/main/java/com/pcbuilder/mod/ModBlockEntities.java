package com.pcbuilder.mod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PcBuilderMod.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeviceBlockEntity>> DEVICE =
            BLOCK_ENTITIES.register("device", () -> BlockEntityType.Builder.of(
                    DeviceBlockEntity::new,
                    ModBlocks.MONITOR.get(),
                    ModBlocks.PC_BLOCK.get(),
                    ModBlocks.ROUTER.get(),
                    ModBlocks.NETWORK_PANEL.get()
            ).build(null));
}
