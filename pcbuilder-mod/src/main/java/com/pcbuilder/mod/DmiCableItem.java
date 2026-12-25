package com.pcbuilder.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DmiCableItem extends Item {
    private static final String MONITOR = "monitor";
    private static final String PC = "pc";

    public DmiCableItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = context.getItemInHand();

        boolean isMonitor = state.is(ModBlocks.MONITOR.get());
        boolean isPc = state.is(ModBlocks.PC_BLOCK.get());
        if (!isMonitor && !isPc) return InteractionResult.PASS;

        // Кабель вставляется только в заднюю сторону
        Direction back = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        if (context.getClickedFace() != back) {
            say(player, "Вставьте кабель в заднюю часть");
            return InteractionResult.SUCCESS;
        }

        CompoundTag tag = read(stack);
        if (isMonitor) {
            tag = new CompoundTag();
            tag.putLong(MONITOR, pos.asLong());
            write(stack, tag);
            say(player, "Кабель вставлен в монитор. Теперь второй конец в заднюю часть системного блока");
        } else {
            if (!tag.contains(MONITOR)) {
                say(player, "Сначала вставьте кабель в заднюю часть монитора");
                return InteractionResult.SUCCESS;
            }
            tag.putLong(PC, pos.asLong());
            write(stack, tag);
            say(player, "Монитор подключён к системному блоку");
        }
        return InteractionResult.SUCCESS;
    }

    private static void say(Player player, String text) {
        if (player != null) {
            player.displayClientMessage(Component.literal(text), true);
        }
    }

    private static CompoundTag read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    private static void write(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
