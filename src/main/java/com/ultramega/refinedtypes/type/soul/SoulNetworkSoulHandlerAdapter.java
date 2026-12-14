package com.ultramega.refinedtypes.type.soul;

import com.buuz135.industrialforegoingsouls.block.tile.NetworkBlockEntity;
import com.buuz135.industrialforegoingsouls.block_network.SoulNetwork;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import net.minecraft.world.level.Level;

record SoulNetworkSoulHandlerAdapter(Level level, NetworkBlockEntity<?> blockEntity) implements ISoulHandler {
    @Override
    public int getSoulTanks() {
        return 1;
    }

    @Override
    public int getSoulInTank(final int tank) {
        final SoulNetwork network = this.blockEntity.getNetwork();
        return tank == 0 && network != null ? network.getSoulAmount() : 0;
    }

    @Override
    public int getTankCapacity(final int tank) {
        final SoulNetwork network = this.blockEntity.getNetwork();
        return tank == 0 && network != null ? network.getMaxSouls() : 0;
    }

    @Override
    public int fill(final int amount, final Action action) {
        final SoulNetwork network = this.blockEntity.getNetwork();
        if (amount <= 0 || network == null) {
            return 0;
        }
        final int accepted = Math.clamp(network.getMaxSouls() - network.getSoulAmount(), 0, amount);
        return action.execute() && accepted > 0 ? network.addSouls(this.level, accepted) : accepted;
    }

    @Override
    public int drain(final int maxDrain, final Action action) {
        final SoulNetwork network = this.blockEntity.getNetwork();
        if (maxDrain <= 0 || network == null) {
            return 0;
        }
        final int drained = Math.min(network.getSoulAmount(), maxDrain);
        return action.execute() && drained > 0 ? network.drainSouls(this.level, drained) : drained;
    }
}
