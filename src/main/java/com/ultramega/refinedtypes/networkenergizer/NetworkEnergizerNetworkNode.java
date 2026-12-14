package com.ultramega.refinedtypes.networkenergizer;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.energy.EnergyProvider;
import com.refinedmods.refinedstorage.api.network.impl.node.AbstractNetworkNode;
import com.refinedmods.refinedstorage.api.network.impl.node.AbstractStorageContainerNetworkNode;
import com.refinedmods.refinedstorage.api.network.impl.node.storage.StorageNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.GraphNetworkComponent;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.Storage;

import static com.ultramega.refinedtypes.type.energy.EnergyResource.ENERGY_RESOURCE;

public class NetworkEnergizerNetworkNode extends AbstractNetworkNode implements EnergyProvider {
    public static boolean canSelfStart(final StorageNetworkNode node,
                                       final AbstractStorageContainerNetworkNode.Provider provider,
                                       final long energyUsage) {
        final Network network = node.getNetwork();
        if (network == null || node.getStorageConfiguration().getAccessMode().isInsertOnly()) {
            return false;
        }

        final EnergyNetworkComponent energy = network.getComponent(EnergyNetworkComponent.class);
        long remaining = energyUsage - energy.getStored();
        if (remaining <= 0 || energy.getCapacity() == 0) {
            return false;
        }

        // Inactive drives have resolved their disks but haven't exposed them to network storage yet.
        for (int i = 0; i < node.getSize(); ++i) {
            final Storage storage = provider.resolve(i).orElse(null);
            if (storage == null) {
                continue;
            }
            remaining -= storage.extract(ENERGY_RESOURCE, remaining, Action.SIMULATE, Actor.EMPTY);
            if (remaining == 0) {
                return network.getComponent(GraphNetworkComponent.class).getContainers().stream()
                    .anyMatch(container -> container.getNode() instanceof NetworkEnergizerNetworkNode energizer && energizer.isActive());
            }
        }
        return false;
    }

    @Override
    public long getStored() {
        if (!this.isActive() || this.network == null) {
            return 0;
        }

        // Read the network's resource index so a drive can pay for its first tick as soon as it activates.
        return this.network.getComponent(StorageNetworkComponent.class).get(ENERGY_RESOURCE);
    }

    @Override
    public long getCapacity() {
        return this.isActive() ? Long.MAX_VALUE : 0;
    }

    @Override
    public long extract(final long amount) {
        if (amount <= 0 || !this.isActive() || this.network == null) {
            return 0;
        }

        return this.network.getComponent(StorageNetworkComponent.class)
            .extract(ENERGY_RESOURCE, amount, Action.EXECUTE, Actor.EMPTY);
    }

    @Override
    public long getEnergyUsage() {
        return 1L;
    }
}
