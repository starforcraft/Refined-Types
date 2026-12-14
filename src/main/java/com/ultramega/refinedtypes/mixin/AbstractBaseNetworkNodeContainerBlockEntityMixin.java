package com.ultramega.refinedtypes.mixin;

import com.ultramega.refinedtypes.networkenergizer.NetworkEnergizerNetworkNode;

import com.refinedmods.refinedstorage.api.network.impl.node.AbstractNetworkNode;
import com.refinedmods.refinedstorage.api.network.impl.node.AbstractStorageContainerNetworkNode;
import com.refinedmods.refinedstorage.api.network.impl.node.storage.StorageNetworkNode;
import com.refinedmods.refinedstorage.common.storage.AbstractDiskContainerBlockEntity;
import com.refinedmods.refinedstorage.common.support.network.AbstractBaseNetworkNodeContainerBlockEntity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBaseNetworkNodeContainerBlockEntity.class)
public abstract class AbstractBaseNetworkNodeContainerBlockEntityMixin {
    @WrapOperation(method = "calculateActive", at = @At(value = "INVOKE",
        target = "Lcom/refinedmods/refinedstorage/api/network/impl/node/AbstractNetworkNode;getEnergyUsage()J"))
    private long refinedtypes$getActivationCost(final AbstractNetworkNode node, final Operation<Long> original) {
        if (node instanceof NetworkEnergizerNetworkNode) {
            return 0;
        }

        final long usage = original.call(node);
        if (usage <= 0 || node.isActive() || !(node instanceof StorageNetworkNode storageNode)) {
            return usage;
        }

        final Object source = (Object) this instanceof AbstractDiskContainerBlockEntity<?> drive
            ? drive.getDiskInventory()
            : this;
        return source instanceof AbstractStorageContainerNetworkNode.Provider provider
            && NetworkEnergizerNetworkNode.canSelfStart(storageNode, provider, usage) ? 0 : usage;
    }
}
