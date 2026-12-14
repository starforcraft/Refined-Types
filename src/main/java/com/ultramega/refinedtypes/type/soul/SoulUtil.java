package com.ultramega.refinedtypes.type.soul;

import com.ultramega.refinedtypes.storage.soul.ResourceContainerSoulHandlerAdapter;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.common.content.BlockEntities;

import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;
import com.buuz135.industrialforegoingsouls.block.tile.NetworkBlockEntity;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jspecify.annotations.Nullable;

import static com.ultramega.refinedtypes.RefinedTypesUtil.createRefinedTypesIdentifier;

public final class SoulUtil {
    // IF pipes poll the public soul capability every tick. Keep their network private to RS
    // so adjacent pipes never try to pump souls back into their own network.
    static final BlockCapability<ISoulHandler, @Nullable Direction> NETWORK = BlockCapability.createSided(
        createRefinedTypesIdentifier("soul_network"), ISoulHandler.class
    );

    private SoulUtil() {
    }

    public static void registerCapability(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            SoulCapabilities.BLOCK,
            BlockEntities.INSTANCE.getInterface(),
            (be, side) -> new ResourceContainerSoulHandlerAdapter(be.getExportedResources())
        );
        event.registerBlock(
            NETWORK,
            (level, pos, state, blockEntity, side) -> {
                if (blockEntity instanceof NetworkBlockEntity<?> networkBlockEntity) {
                    return new SoulNetworkSoulHandlerAdapter(level, networkBlockEntity);
                }
                return null;
            },
            IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get(),
            IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()
        );
    }

    public static ISoulHandler.Action toSoulAction(final Action action) {
        return switch (action) {
            case EXECUTE -> ISoulHandler.Action.EXECUTE;
            case SIMULATE -> ISoulHandler.Action.SIMULATE;
        };
    }

    public static Action fromSoulAction(final ISoulHandler.Action action) {
        return switch (action) {
            case EXECUTE -> Action.EXECUTE;
            case SIMULATE -> Action.SIMULATE;
        };
    }
}
