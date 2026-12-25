package com.pcbuilder.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ClientEvents {
    private static final int RADIUS = 8;

    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.WORKBENCH.get(), WorkbenchScreen::new);
    }

    // Пока игрок держит DMI-кабель, мигают точки на задних сторонах мониторов и системных блоков
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        boolean holding = mc.player.getMainHandItem().is(ModItems.DMI_CABLE.get())
                || mc.player.getOffhandItem().is(ModItems.DMI_CABLE.get());
        if (!holding) return;
        if (mc.level.getGameTime() % 10 >= 5) return;

        BlockPos center = mc.player.blockPosition();
        BlockPos min = center.offset(-RADIUS, -RADIUS / 2, -RADIUS);
        BlockPos max = center.offset(RADIUS, RADIUS / 2, RADIUS);
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            BlockState s = mc.level.getBlockState(p);
            if (!s.is(ModBlocks.MONITOR.get()) && !s.is(ModBlocks.PC_BLOCK.get())) continue;

            Direction back = s.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
            double x = p.getX() + 0.5 + back.getStepX() * 0.5;
            double y = p.getY() + 0.5;
            double z = p.getZ() + 0.5 + back.getStepZ() * 0.5;
            mc.level.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0.01, 0);
        }
    }
}
