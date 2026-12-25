package com.pcbuilder.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ClientEvents {
    private static final int RADIUS = 8;

    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.WORKBENCH.get(), WorkbenchScreen::new);
        event.register(ModMenus.BROWSER.get(), BrowserScreen::new);
    }

    // Пока игрок держит кабель, мигают точки на задних сторонах подходящих устройств
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (mc.level.getGameTime() % 10 >= 5) return;

        ItemStack main = mc.player.getMainHandItem();
        ItemStack off = mc.player.getOffhandItem();
        boolean dmi = main.is(ModItems.DMI_CABLE.get()) || off.is(ModItems.DMI_CABLE.get());
        boolean eth = main.getItem() instanceof EthernetCableItem || off.getItem() instanceof EthernetCableItem;
        if (!dmi && !eth) return;

        ParticleOptions particle = (eth && !dmi) ? ParticleTypes.CRIT : ParticleTypes.END_ROD;
        BlockPos center = mc.player.blockPosition();
        BlockPos min = center.offset(-RADIUS, -RADIUS / 2, -RADIUS);
        BlockPos max = center.offset(RADIUS, RADIUS / 2, RADIUS);
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            BlockState s = mc.level.getBlockState(p);
            boolean target = (dmi && (s.is(ModBlocks.MONITOR.get()) || s.is(ModBlocks.PC_BLOCK.get())))
                    || (eth && EthernetCableItem.isDevice(s));
            if (!target) continue;

            Direction back = s.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
            double x = p.getX() + 0.5 + back.getStepX() * 0.5;
            double y = p.getY() + 0.5;
            double z = p.getZ() + 0.5 + back.getStepZ() * 0.5;
            mc.level.addParticle(particle, x, y, z, 0, 0.01, 0);
        }
    }
}
