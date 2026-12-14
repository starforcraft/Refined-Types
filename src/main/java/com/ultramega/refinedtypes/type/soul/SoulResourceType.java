package com.ultramega.refinedtypes.type.soul;

import com.ultramega.refinedtypes.registry.Types;
import com.ultramega.refinedtypes.storage.ImprovedResourceStorageType;

import com.refinedmods.refinedstorage.api.network.impl.node.grid.GridOperationsImpl;
import com.refinedmods.refinedstorage.api.network.node.grid.GridOperations;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.root.RootStorage;
import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceType;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import static com.ultramega.refinedtypes.ModInitializer.SOUL_ID;
import static com.ultramega.refinedtypes.type.soul.SoulResource.SOUL_RESOURCE;

public enum SoulResourceType implements ResourceType {
    INSTANCE;

    public static final long DEFAULT_TRANSFER_AMOUNT = 1L;
    public static final MapCodec<SoulResource> MAP_CODEC = RecordCodecBuilder.mapCodec(ins -> ins.group(
        Types.CODEC.fieldOf(SOUL_ID.getPath()).forGetter(SoulResource::type)
    ).apply(ins, SoulResource::new));
    public static final Codec<SoulResource> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulResource> STREAM_CODEC = StreamCodec.composite(
        Types.STREAM_CODEC, SoulResource::type,
        SoulResource::new
    );
    public static final Codec<ResourceKey> NATIVE_CODEC = CODEC.xmap(
        soulResource -> soulResource,
        resourceKey -> {
            if (resourceKey instanceof SoulResource soulResource) {
                return soulResource;
            }
            throw new IllegalArgumentException("Expected SoulResource");
        }
    );
    public static final ImprovedResourceStorageType STORAGE_TYPE = new ImprovedResourceStorageType(
        NATIVE_CODEC,
        SoulResource.class::isInstance,
        SOUL_RESOURCE,
        DEFAULT_TRANSFER_AMOUNT,
        64L
    );

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MapCodec<PlatformResourceKey> getMapCodec() {
        return (MapCodec) MAP_CODEC;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public StreamCodec<RegistryFriendlyByteBuf, PlatformResourceKey> getStreamCodec() {
        return (StreamCodec) STREAM_CODEC;
    }

    @Override
    public long normalizeAmount(final double amount) {
        return (long) (amount);
    }

    @Override
    public double getDisplayAmount(final long amount) {
        return amount;
    }

    @Override
    public long getInterfaceExportLimit() {
        return 64L;
    }

    @Override
    public GridOperations createGridOperations(final RootStorage rootStorage, final Actor actor) {
        return new GridOperationsImpl(rootStorage, actor, resource -> Long.MAX_VALUE, DEFAULT_TRANSFER_AMOUNT);
    }
}
