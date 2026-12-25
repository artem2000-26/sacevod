package com.pcbuilder.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.LinkedHashSet;
import java.util.Set;

// Хранит подключения устройства: сетевые кабели и кабель монитора к ПК
public class DeviceBlockEntity extends BlockEntity {
    public static final int MAX_LINKS = 8;

    private final Set<Long> links = new LinkedHashSet<>();
    private boolean hasDmi = false;
    private long dmi = 0L;

    public DeviceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEVICE.get(), pos, state);
    }

    public static DeviceBlockEntity at(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DeviceBlockEntity d ? d : null;
    }

    public Set<Long> links() {
        return links;
    }

    public boolean canLink(long other) {
        return links.contains(other) || links.size() < MAX_LINKS;
    }

    public void addLink(long other) {
        links.add(other);
        setChanged();
    }

    public boolean hasDmi() {
        return hasDmi;
    }

    public BlockPos dmiPos() {
        return BlockPos.of(dmi);
    }

    public void setDmi(long pc) {
        hasDmi = true;
        dmi = pc;
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("links", links.size());
        int i = 0;
        for (long l : links) {
            output.putLong("l" + i, l);
            i++;
        }
        output.putBoolean("hasDmi", hasDmi);
        output.putLong("dmi", dmi);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        links.clear();
        int n = input.getIntOr("links", 0);
        for (int i = 0; i < n; i++) {
            links.add(input.getLongOr("l" + i, 0L));
        }
        hasDmi = input.getBooleanOr("hasDmi", false);
        dmi = input.getLongOr("dmi", 0L);
    }
}
