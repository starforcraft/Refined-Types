package com.ultramega.refinedtypes.grid.view.soul;

import com.ultramega.refinedtypes.grid.AbstractTypedGridResource;
import com.ultramega.refinedtypes.registry.Types;
import com.ultramega.refinedtypes.type.soul.SoulResource;

import com.refinedmods.refinedstorage.common.api.grid.view.GridResource;
import com.refinedmods.refinedstorage.common.api.grid.view.GridResourceAttributeKey;
import com.refinedmods.refinedstorage.common.api.grid.view.GridResourceType;

import java.util.Set;
import java.util.function.Function;

public class SoulGridResource extends AbstractTypedGridResource<SoulResource> {
    public SoulGridResource(final SoulResource resource,
                            final String name,
                            final Function<GridResourceAttributeKey, Set<String>> attributes) {
        super(resource, name, attributes, SoulResource.class, Types.SOUL.get(), 1);
    }

    @Override
    public boolean is(final GridResource other) {
        return other instanceof SoulGridResource soul && this.resource.equals(soul.resource);
    }

    @Override
    public GridResourceType getType() {
        return SoulGridResourceType.INSTANCE;
    }
}
