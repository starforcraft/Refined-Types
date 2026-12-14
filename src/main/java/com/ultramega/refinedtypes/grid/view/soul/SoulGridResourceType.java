package com.ultramega.refinedtypes.grid.view.soul;

import com.ultramega.refinedtypes.RefinedTypesUtil;
import com.ultramega.refinedtypes.grid.TypeGridResourceType;
import com.ultramega.refinedtypes.type.soul.SoulResource;
import com.ultramega.refinedtypes.type.soul.SoulResourceType;

import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.grid.view.GridResource;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

import static com.ultramega.refinedtypes.ModInitializer.SOUL_ID;
import static com.ultramega.refinedtypes.RefinedTypesUtil.createRefinedTypesIdentifier;
import static com.ultramega.refinedtypes.type.soul.SoulResource.SOUL_RESOURCE;

public class SoulGridResourceType extends TypeGridResourceType {
    public static final SoulGridResourceType INSTANCE = new SoulGridResourceType();

    static final MapCodec<GridResource> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(SoulResourceType.CODEC.fieldOf(SOUL_ID.getPath()).forGetter(g -> SOUL_RESOURCE))
            .apply(instance, soulResource -> RefinedStorageApi.INSTANCE.getGridResourceRepositoryMapper().apply(soulResource)));

    private static final MutableComponent TITLE = RefinedTypesUtil.createRefinedTypesTranslation(
        "misc",
        "resource_type.soul"
    );
    private static final Identifier SPRITE = createRefinedTypesIdentifier("soul_resource_type");

    private SoulGridResourceType() {
    }

    @Override
    public Class<? extends ResourceKey> getResourceType() {
        return SoulResource.class;
    }

    @Override
    public MapCodec<GridResource> getMapCodec() {
        return MAP_CODEC;
    }

    @Override
    public MutableComponent getTitle() {
        return TITLE;
    }

    @Override
    public Identifier getSprite() {
        return SPRITE;
    }
}
