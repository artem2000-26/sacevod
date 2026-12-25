package com.pcbuilder.mod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

// Сетевой щиток ставится только на железный блок, под которым нет травы или земли
public class NetworkPanelBlock extends FacingBlock {
    public static final MapCodec<NetworkPanelBlock> CODEC = simpleCodec(NetworkPanelBlock::new);

    public NetworkPanelBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.below();
        if (!level.getBlockState(support).is(Blocks.IRON_BLOCK)) return false;
        BlockState under = level.getBlockState(support.below());
        return !(under.is(Blocks.GRASS_BLOCK) || under.is(Blocks.DIRT) || under.is(Blocks.COARSE_DIRT)
                || under.is(Blocks.PODZOL) || under.is(Blocks.ROOTED_DIRT) || under.is(Blocks.MUD)
                || under.is(Blocks.MYCELIUM));
    }
}
