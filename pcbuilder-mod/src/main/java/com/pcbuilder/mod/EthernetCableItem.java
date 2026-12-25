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

public class EthernetCableItem extends Item {
    private static final String FIRST = "first";
    // Максимальная дальность в блоках (1 блок = 1 метр)
    private final int reach;

    public EthernetCableItem(Item.Properties properties, int reach) {
        super(properties.stacksTo(1));
        this.reach = reach;
    }

    public static boolean isDevice(BlockState state) {
        return state.is(ModBlocks.PC_BLOCK.get()) || state.is(ModBlocks.ROUTER.get())
                || state.is(ModBlocks.NETWORK_PANEL.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!isDevice(state)) return InteractionResult.PASS;

        Direction back = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        if (context.getClickedFace() != back) {
            say(player, "Вставьте кабель в заднюю часть устройства");
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        CompoundTag tag = read(stack);
        if (!tag.contains(FIRST)) {
            tag.putLong(FIRST, pos.asLong());
            write(stack, tag);
            say(player, "Вставьте второй конец кабеля в другое устройство");
            return InteractionResult.SUCCESS;
        }

        BlockPos first = BlockPos.of(tag.getLongOr(FIRST, 0L));
        write(stack, new CompoundTag());

        if (first.equals(pos)) {
            say(player, "Выберите другое устройство");
            return InteractionResult.SUCCESS;
        }
        if (!isDevice(level.getBlockState(first))) {
            say(player, "Первое устройство пропало, начните заново");
            return InteractionResult.SUCCESS;
        }
        double dx = first.getX() - pos.getX();
        double dy = first.getY() - pos.getY();
        double dz = first.getZ() - pos.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance > reach) {
            say(player, "Кабель не дотягивается: его хватает на " + reach + " блоков");
            return InteractionResult.SUCCESS;
        }

        DeviceBlockEntity a = DeviceBlockEntity.at(level, first);
        DeviceBlockEntity b = DeviceBlockEntity.at(level, pos);
        if (a == null || b == null) {
            say(player, "Устройство не готово, попробуйте ещё раз");
            return InteractionResult.SUCCESS;
        }
        if (!a.canLink(pos.asLong()) || !b.canLink(first.asLong())) {
            say(player, "У устройства нет свободных портов");
            return InteractionResult.SUCCESS;
        }
        a.addLink(pos.asLong());
        b.addLink(first.asLong());
        say(player, "Сеть подключена");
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
