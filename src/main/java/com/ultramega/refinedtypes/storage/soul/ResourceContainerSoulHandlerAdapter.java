package com.ultramega.refinedtypes.storage.soul;

import com.ultramega.refinedtypes.type.soul.SoulResource;

import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.common.iface.ExportedResourcesContainer;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;

import static com.ultramega.refinedtypes.type.soul.SoulResource.SOUL_RESOURCE;
import static com.ultramega.refinedtypes.type.soul.SoulUtil.fromSoulAction;

public record ResourceContainerSoulHandlerAdapter(ExportedResourcesContainer container) implements ISoulHandler {
    @Override
    public int fill(final int amount, final Action action) {
        if (amount <= 0) {
            return 0;
        }
        // Pipes try filling before draining. An interface requesting souls must act as a source.
        for (int i = 0; i < this.container.size(); ++i) {
            if (this.container.getRequestedResource(i) instanceof SoulResource) {
                return 0;
            }
        }
        return (int) this.container.insert(SOUL_RESOURCE, amount, fromSoulAction(action));
    }

    @Override
    public int drain(final int maxDrain, final Action action) {
        return maxDrain > 0 ? (int) this.container.extract(SOUL_RESOURCE, maxDrain, fromSoulAction(action)) : 0;
    }

    @Override
    public int getSoulTanks() {
        return this.container.size();
    }

    @Override
    public int getSoulInTank(final int tank) {
        return this.container.getResource(tank) instanceof SoulResource ? (int) this.container.getAmount(tank) : 0;
    }

    @Override
    public int getTankCapacity(final int tank) {
        final ResourceKey resource = this.container.getResource(tank);
        return resource == null || resource instanceof SoulResource ? (int) this.container.getMaxAmount(SOUL_RESOURCE) : 0;
    }
}
