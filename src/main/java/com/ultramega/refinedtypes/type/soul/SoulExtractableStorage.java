package com.ultramega.refinedtypes.type.soul;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.ExtractableStorage;

import static com.ultramega.refinedtypes.type.soul.SoulUtil.toSoulAction;

public class SoulExtractableStorage implements ExtractableStorage {
    private final SoulCapabilityCache capabilityCache;

    public SoulExtractableStorage(final SoulCapabilityCache capabilityCache) {
        this.capabilityCache = capabilityCache;
    }

    public long getAmount(final ResourceKey resource) {
        return resource instanceof SoulResource ? this.capabilityCache.getAmount() : 0;
    }

    @Override
    public long extract(final ResourceKey resource, final long amount, final Action action, final Actor actor) {
        if (!(resource instanceof SoulResource) || amount <= 0) {
            return 0;
        }
        return this.capabilityCache.getCapability()
            .map(handler -> handler.drain((int) Math.min(Integer.MAX_VALUE, amount), toSoulAction(action)))
            .orElse(0);
    }
}
