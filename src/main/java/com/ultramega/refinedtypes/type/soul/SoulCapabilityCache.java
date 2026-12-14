package com.ultramega.refinedtypes.type.soul;

import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;

import java.util.Collections;
import java.util.Iterator;
import java.util.Optional;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jspecify.annotations.Nullable;

import static com.ultramega.refinedtypes.type.soul.SoulResource.SOUL_RESOURCE;

public class SoulCapabilityCache {
    private final BlockCapabilityCache<ISoulHandler, @Nullable Direction> cache;
    private final BlockCapabilityCache<ISoulHandler, @Nullable Direction> networkCache;

    public SoulCapabilityCache(final ServerLevel level, final BlockPos pos, final Direction direction) {
        this.cache = BlockCapabilityCache.create(SoulCapabilities.BLOCK, level, pos, direction);
        this.networkCache = BlockCapabilityCache.create(SoulUtil.NETWORK, level, pos, direction);
    }

    public Optional<ISoulHandler> getCapability() {
        return Optional.ofNullable(this.cache.getCapability())
            .or(() -> Optional.ofNullable(this.networkCache.getCapability()));
    }

    public long getAmount() {
        final ISoulHandler handler = this.getCapability().orElse(null);
        if (handler == null) {
            return 0;
        }
        long amount = 0;
        for (int i = 0; i < handler.getSoulTanks(); ++i) {
            amount += handler.getSoulInTank(i);
        }
        return amount;
    }

    public Iterator<ResourceAmount> createAmountIterator() {
        final long amount = this.getAmount();
        return amount > 0
            ? Collections.singleton(new ResourceAmount(SOUL_RESOURCE, amount)).iterator()
            : Collections.emptyIterator();
    }

    public Iterator<ResourceKey> createIterator() {
        return this.getAmount() > 0
            ? Collections.<ResourceKey>singleton(SOUL_RESOURCE).iterator()
            : Collections.emptyIterator();
    }
}
