package com.pcbuilder.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public final class Network {
    private Network() {}

    // Все устройства, соединённые сетевыми кабелями с начальным
    public static Set<BlockPos> component(Level level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos cur = queue.poll();
            DeviceBlockEntity dev = DeviceBlockEntity.at(level, cur);
            if (dev == null) continue;
            for (Long l : dev.links()) {
                BlockPos next = BlockPos.of(l);
                if (seen.contains(next)) continue;
                if (!EthernetCableItem.isDevice(level.getBlockState(next))) continue;
                seen.add(next);
                queue.add(next);
            }
        }
        return seen;
    }

    // Интернет есть, если ПК соединён с роутером, а роутер со щитком
    public static boolean hasInternet(Level level, BlockPos pc) {
        boolean router = false;
        boolean panel = false;
        for (BlockPos p : component(level, pc)) {
            BlockState s = level.getBlockState(p);
            if (s.is(ModBlocks.ROUTER.get())) router = true;
            if (s.is(ModBlocks.NETWORK_PANEL.get())) panel = true;
        }
        return router && panel;
    }

    // Состояние монитора: подключён ли к ПК, включён ли ПК, есть ли сеть
    public static int monitorStatus(Level level, BlockPos monitor) {
        DeviceBlockEntity dev = DeviceBlockEntity.at(level, monitor);
        if (dev == null || !dev.hasDmi()) return BrowserMenu.NO_MONITOR;
        BlockPos pc = dev.dmiPos();
        BlockState s = level.getBlockState(pc);
        if (!s.is(ModBlocks.PC_BLOCK.get())) return BrowserMenu.NO_MONITOR;
        if (!s.getValue(PcBlock.POWERED)) return BrowserMenu.PC_OFF;
        return hasInternet(level, pc) ? BrowserMenu.ONLINE : BrowserMenu.NO_NETWORK;
    }
}
