package com.ultramega.refinedtypes.autocrafting;

import com.ultramega.refinedtypes.type.soul.SoulCapabilityCache;
import com.ultramega.refinedtypes.type.soul.SoulResource;

import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink.Result;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.neoforge.api.ResourceHandlerExternalPatternSinkStrategy;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class SoulExternalPatternSinkStrategy extends SnapshotJournal<Integer> implements ResourceHandlerExternalPatternSinkStrategy {
    private final SoulCapabilityCache cache;
    private int pending;

    public SoulExternalPatternSinkStrategy(final ServerLevel level, final BlockPos pos, final Direction direction) {
        this.cache = new SoulCapabilityCache(level, pos, direction);
    }

    @Override
    public Result insert(final Transaction tx, final ResourceAmount resourceAmount) {
        if (!(resourceAmount.resource() instanceof SoulResource)) {
            return Result.SKIPPED;
        }
        final ISoulHandler handler = this.cache.getCapability().orElse(null);
        if (handler == null || resourceAmount.amount() > Integer.MAX_VALUE - this.pending) {
            return Result.REJECTED;
        }
        // ISoulHandler has no rollback. Reserve all soul inputs until the entire pattern commits.
        final int total = this.pending + (int) resourceAmount.amount();
        if (handler.fill(total, ISoulHandler.Action.SIMULATE) != total) {
            return Result.REJECTED;
        }
        this.updateSnapshots(tx);
        this.pending = total;
        return Result.ACCEPTED;
    }

    @Override
    public boolean isEmpty() {
        return this.pending == 0 && this.cache.getAmount() == 0;
    }

    @Override
    protected Integer createSnapshot() {
        return this.pending;
    }

    @Override
    protected void revertToSnapshot(final Integer snapshot) {
        this.pending = snapshot;
    }

    @Override
    protected void onRootCommit(final Integer originalState) {
        final int amount = this.pending;
        this.pending = 0;
        this.cache.getCapability().ifPresent(handler -> handler.fill(amount, ISoulHandler.Action.EXECUTE));
    }
}
