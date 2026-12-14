package com.ultramega.refinedtypes;

import com.ultramega.refinedtypes.autocrafting.SoulExternalPatternSinkStrategy;
import com.ultramega.refinedtypes.compat.jei.EssentiaJEIRecipeModIngredientConverter;
import com.ultramega.refinedtypes.compat.jei.JEIRecipeModIngredientConverter;
import com.ultramega.refinedtypes.exporter.EnergyExporterTransferStrategyFactory;
import com.ultramega.refinedtypes.exporter.EssentiaExporterTransferStrategyFactory;
import com.ultramega.refinedtypes.exporter.SoulExporterTransferStrategyFactory;
import com.ultramega.refinedtypes.externalstorage.EnergyPlatformExternalStorageProviderFactory;
import com.ultramega.refinedtypes.externalstorage.EssentiaPlatformExternalStorageProviderFactory;
import com.ultramega.refinedtypes.externalstorage.SoulPlatformExternalStorageProviderFactory;
import com.ultramega.refinedtypes.grid.strategy.energy.EnergyGridExtractionStrategy;
import com.ultramega.refinedtypes.grid.strategy.energy.EnergyGridInsertionStrategy;
import com.ultramega.refinedtypes.grid.strategy.essentia.EssentiaGridExtractionStrategy;
import com.ultramega.refinedtypes.grid.strategy.essentia.EssentiaGridInsertionStrategy;
import com.ultramega.refinedtypes.grid.view.energy.EnergyGridResourceType;
import com.ultramega.refinedtypes.grid.view.essentia.EssentiaGridResourceType;
import com.ultramega.refinedtypes.grid.view.soul.SoulGridResourceType;
import com.ultramega.refinedtypes.importer.EnergyImporterTransferStrategyFactory;
import com.ultramega.refinedtypes.importer.EssentiaImporterTransferStrategyFactory;
import com.ultramega.refinedtypes.importer.SoulImporterTransferStrategyFactory;
import com.ultramega.refinedtypes.networkenergizer.NetworkEnergizerBlock;
import com.ultramega.refinedtypes.networkenergizer.NetworkEnergizerBlockEntity;
import com.ultramega.refinedtypes.networkenergizer.NetworkEnergizerContainerMenu;
import com.ultramega.refinedtypes.networkenergizer.NetworkEnergizerData;
import com.ultramega.refinedtypes.packet.s2c.NetworkEnergizerEnergyInfoPacket;
import com.ultramega.refinedtypes.registry.BlockEntities;
import com.ultramega.refinedtypes.registry.Blocks;
import com.ultramega.refinedtypes.registry.Items;
import com.ultramega.refinedtypes.registry.Menus;
import com.ultramega.refinedtypes.registry.Types;
import com.ultramega.refinedtypes.storage.energy.EnergyStorageBlockBlockItem;
import com.ultramega.refinedtypes.storage.energy.EnergyStorageBlockProvider;
import com.ultramega.refinedtypes.storage.energy.EnergyStorageDiskItem;
import com.ultramega.refinedtypes.storage.energy.EnergyStorageVariant;
import com.ultramega.refinedtypes.storage.energy.ResourceContainerEnergyHandlerAdapter;
import com.ultramega.refinedtypes.storage.essentia.EssentiaStorageBlockBlockItem;
import com.ultramega.refinedtypes.storage.essentia.EssentiaStorageBlockProvider;
import com.ultramega.refinedtypes.storage.essentia.EssentiaStorageDiskItem;
import com.ultramega.refinedtypes.storage.essentia.EssentiaStorageVariant;
import com.ultramega.refinedtypes.storage.soul.SoulStorageBlockBlockItem;
import com.ultramega.refinedtypes.storage.soul.SoulStorageBlockProvider;
import com.ultramega.refinedtypes.storage.soul.SoulStorageDiskItem;
import com.ultramega.refinedtypes.storage.soul.SoulStorageVariant;
import com.ultramega.refinedtypes.storagemonitor.EnergyStorageMonitorInsertionStrategy;
import com.ultramega.refinedtypes.type.energy.EnergyResourceContainerInsertStrategy;
import com.ultramega.refinedtypes.type.energy.EnergyResourceFactory;
import com.ultramega.refinedtypes.type.energy.EnergyResourceType;
import com.ultramega.refinedtypes.type.essentia.EssentiaResourceFactory;
import com.ultramega.refinedtypes.type.essentia.EssentiaResourceType;
import com.ultramega.refinedtypes.type.soul.SoulResource;
import com.ultramega.refinedtypes.type.soul.SoulResourceFactory;
import com.ultramega.refinedtypes.type.soul.SoulResourceType;
import com.ultramega.refinedtypes.type.soul.SoulUtil;

import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.AbstractNetworkNodeContainerBlockEntity;
import com.refinedmods.refinedstorage.common.content.BlockEntityProvider;
import com.refinedmods.refinedstorage.common.content.BlockEntityTypeFactory;
import com.refinedmods.refinedstorage.common.content.BlockProperties;
import com.refinedmods.refinedstorage.common.content.ExtendedMenuTypeFactory;
import com.refinedmods.refinedstorage.common.support.SimpleItem;
import com.refinedmods.refinedstorage.common.support.packet.PacketHandler;
import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;

import java.util.Arrays;
import java.util.HashSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import static com.ultramega.refinedtypes.RefinedTypesUtil.MOD_ID;
import static com.ultramega.refinedtypes.RefinedTypesUtil.createRefinedTypesIdentifier;
import static com.ultramega.refinedtypes.RefinedTypesUtil.isArsNouveauLoaded;
import static com.ultramega.refinedtypes.RefinedTypesUtil.isIndustrialForegoingSoulsLoaded;
import static com.ultramega.refinedtypes.RefinedTypesUtil.isThaumaturgeLoaded;

@Mod(MOD_ID)
public final class ModInitializer {
    public static final Identifier ENERGY_ID = createRefinedTypesIdentifier("energy");
    public static final Identifier ESSENTIA_ID = createRefinedTypesIdentifier("essentia");
//    private static final Identifier SOURCE_ID = createRefinedTypesIdentifier("source");
    public static final Identifier SOUL_ID = createRefinedTypesIdentifier("soul");

    private static final Config CONFIG = new Config();

    public ModInitializer(final IEventBus eventBus, final ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, CONFIG.getSpec());
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            eventBus.addListener(ClientModInitializer::onClientSetup);
            eventBus.addListener(ClientModInitializer::onRegisterMenuScreens);
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
        eventBus.addListener(this::setup);
        eventBus.addListener(this::registerRegistries);
        eventBus.addListener(this::registerCreativeModeTab);
        eventBus.addListener(this::registerCapabilities);
        eventBus.addListener(this::registerPackets);

        Types.TYPES.register(eventBus);

        final DeferredRegister<Item> itemRegistry = DeferredRegister.create(
            BuiltInRegistries.ITEM,
            MOD_ID
        );
        registerItems(itemRegistry);
        itemRegistry.register(eventBus);

        final DeferredRegister<Block> blockRegistry = DeferredRegister.create(
            BuiltInRegistries.BLOCK,
            MOD_ID
        );
        registerBlocks(blockRegistry);
        blockRegistry.register(eventBus);

        final DeferredRegister<BlockEntityType<?>> blockEntityRegistry = DeferredRegister.create(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            MOD_ID
        );
        registerBlockEntities(blockEntityRegistry, new BlockEntityTypeFactory() {
            @Override
            public <T extends BlockEntity> BlockEntityType<T> create(final BlockEntityProvider<T> factory,
                                                                     final Block... allowedBlocks) {
                return new BlockEntityType<>(factory::create, new HashSet<>(Arrays.asList(allowedBlocks)));
            }
        });
        blockEntityRegistry.register(eventBus);

        final DeferredRegister<MenuType<?>> menuRegistry = DeferredRegister.create(
            BuiltInRegistries.MENU,
            MOD_ID
        );
        final ExtendedMenuTypeFactory extendedMenuTypeFactory = new ExtendedMenuTypeFactory() {
            @Override
            public <T extends AbstractContainerMenu, D> MenuType<T> create(final MenuSupplier<T, D> supplier,
                                                                           final StreamCodec<RegistryFriendlyByteBuf, D>
                                                                               streamCodec) {
                return IMenuTypeExtension.create((syncId, inventory, buf) -> {
                    final D data = streamCodec.decode(buf);
                    return supplier.create(syncId, inventory, data);
                });
            }
        };
        registerMenus(menuRegistry, extendedMenuTypeFactory);
        menuRegistry.register(eventBus);
    }

    private static void registerBlocks(final DeferredRegister<Block> registry) {
        Blocks.setNetworkEnergizer(registry.register(ContentIdentification.NETWORK_ENERGIZER, NetworkEnergizerBlock::new));

        for (final EnergyStorageVariant variant : EnergyStorageVariant.values()) {
            Blocks.setEnergyStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(),
                () -> RefinedStorageApi.INSTANCE.createStorageBlock(BlockProperties.stone(variant.getStorageBlockId()),
                    new EnergyStorageBlockProvider(variant))));
        }
        if (isThaumaturgeLoaded()) {
            for (final EssentiaStorageVariant variant : EssentiaStorageVariant.values()) {
                Blocks.setEssentiaStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(),
                    () -> RefinedStorageApi.INSTANCE.createStorageBlock(BlockProperties.stone(variant.getStorageBlockId()),
                        new EssentiaStorageBlockProvider(variant))));
            }
        }
        if (isArsNouveauLoaded()) {
//            for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                Blocks.setSourceStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(),
//                    () -> RefinedStorageApi.INSTANCE.createStorageBlock(BlockConstants.PROPERTIES,
//                        new SourceStorageBlockProvider(variant))));
//            }
        }
        if (isIndustrialForegoingSoulsLoaded()) {
            for (final SoulStorageVariant variant : SoulStorageVariant.values()) {
                Blocks.setSoulStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(),
                    () -> RefinedStorageApi.INSTANCE.createStorageBlock(BlockProperties.stone(variant.getStorageBlockId()),
                        new SoulStorageBlockProvider(variant))));
            }
        }
    }

    private static void registerItems(final DeferredRegister<Item> registry) {
        registry.register(ContentIdentification.NETWORK_ENERGIZER, () -> Blocks.getNetworkEnergizer().createBlockItem());

        for (final EnergyStorageVariant variant : EnergyStorageVariant.values()) {
            if (variant != EnergyStorageVariant.CREATIVE) {
                Items.setEnergyStoragePart(variant, registry.register(variant.getStoragePartId().getPath(),
                    () -> new SimpleItem(variant.getStoragePartId())));
            }
            Items.setEnergyStorageDisk(variant, registry.register(variant.getStorageDiskId().getPath(), () -> new EnergyStorageDiskItem(
                variant.getStorageDiskId(),
                RefinedStorageApi.INSTANCE.getStorageContainerItemHelper(),
                variant)));
            Items.setEnergyStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(), () -> new EnergyStorageBlockBlockItem(
                variant.getStorageBlockId(),
                Blocks.getEnergyStorageBlock(variant),
                variant)));
        }
        if (isThaumaturgeLoaded()) {
            for (final EssentiaStorageVariant variant : EssentiaStorageVariant.values()) {
                if (variant != EssentiaStorageVariant.CREATIVE) {
                    Items.setEssentiaStoragePart(variant, registry.register(variant.getStoragePartId().getPath(),
                        () -> new SimpleItem(variant.getStoragePartId())));
                }
                Items.setEssentiaStorageDisk(variant, registry.register(variant.getStorageDiskId().getPath(), () -> new EssentiaStorageDiskItem(
                    variant.getStorageDiskId(),
                    RefinedStorageApi.INSTANCE.getStorageContainerItemHelper(),
                    variant)));
                Items.setEssentiaStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(), () -> new EssentiaStorageBlockBlockItem(
                    variant.getStorageBlockId(),
                    Blocks.getEssentiaStorageBlock(variant),
                    variant)));
            }
        }
        if (isArsNouveauLoaded()) {
//            for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                if (variant != SourceStorageVariant.CREATIVE) {
//                    Items.setSourceStoragePart(variant, registry.register(variant.getStoragePartId().getPath(), SimpleItem::new));
//                }
//                Items.setSourceStorageDisk(variant, registry.register(variant.getStorageDiskId().getPath(), () -> new SourceStorageDiskItem(
//                    RefinedStorageApi.INSTANCE.getStorageContainerItemHelper(), variant)));
//                Items.setSourceStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(), () -> new SourceStorageBlockBlockItem(
//                    Blocks.getSourceStorageBlock(variant),
//                    variant)));
//            }
        }
        if (isIndustrialForegoingSoulsLoaded()) {
            for (final SoulStorageVariant variant : SoulStorageVariant.values()) {
                if (variant != SoulStorageVariant.CREATIVE) {
                    Items.setSoulStoragePart(variant, registry.register(variant.getStoragePartId().getPath(),
                        () -> new SimpleItem(variant.getStoragePartId())));
                }
                Items.setSoulStorageDisk(variant, registry.register(variant.getStorageDiskId().getPath(), () -> new SoulStorageDiskItem(
                    variant.getStorageDiskId(),
                    RefinedStorageApi.INSTANCE.getStorageContainerItemHelper(),
                    variant)));
                Items.setSoulStorageBlock(variant, registry.register(variant.getStorageBlockId().getPath(), () -> new SoulStorageBlockBlockItem(
                    variant.getStorageBlockId(),
                    Blocks.getSoulStorageBlock(variant),
                    variant)));
            }
        }
    }

    private static void registerBlockEntities(final DeferredRegister<BlockEntityType<?>> registry, final BlockEntityTypeFactory typeFactory) {
        BlockEntities.setNetworkEnergizer(registry.register(
            ContentIdentification.NETWORK_ENERGIZER,
            () -> typeFactory.create(
                NetworkEnergizerBlockEntity::new,
                Blocks.getNetworkEnergizer()
            )
        ));

        for (final EnergyStorageVariant variant : EnergyStorageVariant.values()) {
            BlockEntities.setEnergyStorageBlock(variant,
                registry.register(variant.getStorageBlockId().getPath(),
                    () -> typeFactory.create(
                        (pos, state) -> RefinedStorageApi.INSTANCE.createStorageBlockEntity(
                            pos, state, new EnergyStorageBlockProvider(variant)
                        ),
                        Blocks.getEnergyStorageBlock(variant)
                    ))
            );
        }
        if (isThaumaturgeLoaded()) {
            for (final EssentiaStorageVariant variant : EssentiaStorageVariant.values()) {
                BlockEntities.setEssentiaStorageBlock(variant,
                    registry.register(variant.getStorageBlockId().getPath(),
                        () -> typeFactory.create(
                            (pos, state) -> RefinedStorageApi.INSTANCE.createStorageBlockEntity(
                                pos, state, new EssentiaStorageBlockProvider(variant)
                            ),
                            Blocks.getEssentiaStorageBlock(variant)
                        ))
                );
            }
        }
        if (isArsNouveauLoaded()) {
//            for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                BlockEntities.setSourceStorageBlock(variant,
//                    registry.register(variant.getStorageBlockId().getPath(), () -> new BlockEntityType<>(
//                        (pos, state) -> RefinedStorageApi.INSTANCE.createStorageBlockEntity(pos, state,
//                            new SourceStorageBlockProvider(variant)),
//                        Set.of(Blocks.getSourceStorageBlock(variant)),
//                        null
//                    ))
//                );
//            }
        }
        if (isIndustrialForegoingSoulsLoaded()) {
            for (final SoulStorageVariant variant : SoulStorageVariant.values()) {
                BlockEntities.setSoulStorageBlock(variant,
                    registry.register(variant.getStorageBlockId().getPath(),
                        () -> typeFactory.create(
                            (pos, state) -> RefinedStorageApi.INSTANCE.createStorageBlockEntity(
                                pos, state, new SoulStorageBlockProvider(variant)
                            ),
                            Blocks.getSoulStorageBlock(variant)
                        ))
                );
            }
        }
    }

    private static void registerMenus(final DeferredRegister<MenuType<?>> registry,
                                      final ExtendedMenuTypeFactory extendedMenuTypeFactory) {
        Menus.setNetworkEnergizer(registry.register(
            ContentIdentification.NETWORK_ENERGIZER,
            () -> extendedMenuTypeFactory.create(NetworkEnergizerContainerMenu::new, NetworkEnergizerData.STREAM_CODEC)
        ));

        Menus.setEnergyStorage(registry.register(
            "energy_storage_block",
            () -> extendedMenuTypeFactory.create((syncId, playerInventory, data) ->
                RefinedStorageApi.INSTANCE.createStorageBlockContainerMenu(syncId, playerInventory.player, data,
                    EnergyResourceFactory.INSTANCE, Menus.getEnergyStorage()), RefinedStorageApi.INSTANCE.getStorageBlockDataStreamCodec())));
        if (isThaumaturgeLoaded()) {
            Menus.setEssentiaStorage(registry.register(
                "essentia_storage_block",
                () -> extendedMenuTypeFactory.create((syncId, playerInventory, data) ->
                    RefinedStorageApi.INSTANCE.createStorageBlockContainerMenu(syncId, playerInventory.player, data,
                        EssentiaResourceFactory.INSTANCE, Menus.getEssentiaStorage()), RefinedStorageApi.INSTANCE.getStorageBlockDataStreamCodec())));
        }
        if (isArsNouveauLoaded()) {
//            Menus.setSourceStorage(registry.register(
//                "source_storage_block",
//                () -> extendedMenuTypeFactory.create((syncId, playerInventory, data) ->
//                    RefinedStorageApi.INSTANCE.createStorageBlockContainerMenu(syncId, playerInventory.player, data,
//                        SourceResourceFactory.INSTANCE, Menus.getSourceStorage()), RefinedStorageApi.INSTANCE.getStorageBlockDataStreamCodec())));
        }
        if (isIndustrialForegoingSoulsLoaded()) {
            Menus.setSoulStorage(registry.register(
                "soul_storage_block",
                () -> extendedMenuTypeFactory.create((syncId, playerInventory, data) ->
                    RefinedStorageApi.INSTANCE.createStorageBlockContainerMenu(syncId, playerInventory.player, data,
                        SoulResourceFactory.INSTANCE, Menus.getSoulStorage()), RefinedStorageApi.INSTANCE.getStorageBlockDataStreamCodec())));
        }
    }

    private void setup(final FMLCommonSetupEvent e) {
        RefinedStorageApi.INSTANCE.getResourceTypeRegistry().register(ENERGY_ID, EnergyResourceType.INSTANCE);
        RefinedStorageApi.INSTANCE.getAlternativeResourceFactories().add(EnergyResourceFactory.INSTANCE);
        RefinedStorageApi.INSTANCE.getStorageTypeRegistry().register(ENERGY_ID, EnergyResourceType.STORAGE_TYPE);
        RefinedStorageApi.INSTANCE.getGridResourceTypeRegistry().register(ENERGY_ID, EnergyGridResourceType.INSTANCE);
        RefinedStorageApi.INSTANCE.addGridInsertionStrategyFactory(EnergyGridInsertionStrategy::new);
        RefinedStorageApi.INSTANCE.addGridExtractionStrategyFactory(EnergyGridExtractionStrategy::new);
        RefinedStorageApi.INSTANCE.addStorageMonitorInsertionStrategy(new EnergyStorageMonitorInsertionStrategy());
        RefinedStorageApi.INSTANCE.addResourceContainerInsertStrategy(new EnergyResourceContainerInsertStrategy());
        RefinedStorageApi.INSTANCE.getImporterTransferStrategyRegistry().register(ENERGY_ID, new EnergyImporterTransferStrategyFactory());
        RefinedStorageApi.INSTANCE.getExporterTransferStrategyRegistry().register(ENERGY_ID, new EnergyExporterTransferStrategyFactory());
        RefinedStorageApi.INSTANCE.addExternalStorageProviderFactory(new EnergyPlatformExternalStorageProviderFactory());

        if (isThaumaturgeLoaded()) {
            RefinedStorageApi.INSTANCE.getResourceTypeRegistry().register(ESSENTIA_ID, EssentiaResourceType.INSTANCE);
            RefinedStorageApi.INSTANCE.getAlternativeResourceFactories().add(EssentiaResourceFactory.INSTANCE);
            RefinedStorageApi.INSTANCE.getStorageTypeRegistry().register(ESSENTIA_ID, EssentiaResourceType.STORAGE_TYPE);
            RefinedStorageApi.INSTANCE.getGridResourceTypeRegistry().register(ESSENTIA_ID, EssentiaGridResourceType.INSTANCE);
            RefinedStorageApi.INSTANCE.addGridInsertionStrategyFactory(EssentiaGridInsertionStrategy::new);
            RefinedStorageApi.INSTANCE.addGridExtractionStrategyFactory(EssentiaGridExtractionStrategy::new);
            RefinedStorageApi.INSTANCE.getImporterTransferStrategyRegistry().register(ESSENTIA_ID, new EssentiaImporterTransferStrategyFactory());
            RefinedStorageApi.INSTANCE.getExporterTransferStrategyRegistry().register(ESSENTIA_ID, new EssentiaExporterTransferStrategyFactory());
            RefinedStorageApi.INSTANCE.addExternalStorageProviderFactory(new EssentiaPlatformExternalStorageProviderFactory());
        }

        if (isArsNouveauLoaded()) {
//            RefinedStorageApi.INSTANCE.getResourceTypeRegistry().register(SOURCE_ID, SourceResourceType.INSTANCE);
//            RefinedStorageApi.INSTANCE.getAlternativeResourceFactories().add(SourceResourceFactory.INSTANCE);
//            RefinedStorageApi.INSTANCE.getStorageTypeRegistry().register(SOURCE_ID, SourceResourceType.STORAGE_TYPE);
//            RefinedStorageApi.INSTANCE.addGridResourceRepositoryMapper(SourceResource.class, new TypeGridResourceFactory());
//            RefinedStorageApi.INSTANCE.getImporterTransferStrategyRegistry().register(SOURCE_ID, new SourceImporterTransferStrategyFactory());
//            RefinedStorageApi.INSTANCE.getExporterTransferStrategyRegistry().register(SOURCE_ID, new SourceExporterTransferStrategyFactory());
//            RefinedStorageApi.INSTANCE.addExternalStorageProviderFactory(new SourcePlatformExternalStorageProviderFactory());
//            RefinedStorageApi.INSTANCE.addPatternProviderExternalPatternSinkFactory(new SourcePatternProviderExternalPatternSinkFactory());
        }

        if (isIndustrialForegoingSoulsLoaded()) {
            RefinedStorageApi.INSTANCE.getResourceTypeRegistry().register(SOUL_ID, SoulResourceType.INSTANCE);
            RefinedStorageApi.INSTANCE.getAlternativeResourceFactories().add(SoulResourceFactory.INSTANCE);
            RefinedStorageApi.INSTANCE.getStorageTypeRegistry().register(SOUL_ID, SoulResourceType.STORAGE_TYPE);
            RefinedStorageApi.INSTANCE.getGridResourceTypeRegistry().register(SOUL_ID, SoulGridResourceType.INSTANCE);
            RefinedStorageApi.INSTANCE.getImporterTransferStrategyRegistry().register(SOUL_ID, new SoulImporterTransferStrategyFactory());
            RefinedStorageApi.INSTANCE.getExporterTransferStrategyRegistry().register(SOUL_ID, new SoulExporterTransferStrategyFactory());
            RefinedStorageApi.INSTANCE.addExternalStorageProviderFactory(new SoulPlatformExternalStorageProviderFactory());
            RefinedStorageNeoForgeApi.INSTANCE.addResourceHandlerExternalPatternSinkStrategyFactory(
                SoulResource.class, SoulExternalPatternSinkStrategy::new
            );
        }

        if (ModList.get().isLoaded("emi")) {
//            RefinedStorageApi.INSTANCE.addIngredientConverter(new EmiEnergyResourceModIngredientConverter());
        } else if (ModList.get().isLoaded("jei")) {
            RefinedStorageApi.INSTANCE.addIngredientConverter(new JEIRecipeModIngredientConverter());
            if (isThaumaturgeLoaded()) {
                RefinedStorageApi.INSTANCE.addIngredientConverter(new EssentiaJEIRecipeModIngredientConverter());
            }
        }
    }

    private void registerRegistries(final NewRegistryEvent event) {
        event.register(Types.TYPE_REGISTRY);
    }

    private void registerCreativeModeTab(final RegisterEvent e) {
        e.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(
            RefinedTypesUtil.CREATIVE_MODE_TAB,
            CreativeModeTab.builder()
                .title(RefinedTypesUtil.MOD)
                .icon(() -> Items.getEnergyStoragePart(EnergyStorageVariant.K_64).getDefaultInstance())
                .displayItems((params, output) -> {
                    output.accept(Blocks.getNetworkEnergizer());

                    for (final EnergyStorageVariant variant : EnergyStorageVariant.values()) {
                        if (variant != EnergyStorageVariant.CREATIVE) {
                            output.accept(Items.getEnergyStoragePart(variant));
                        }
                        output.accept(Items.getEnergyStorageDisk(variant));
                        output.accept(Items.getEnergyStorageBlock(variant));
                    }
                    if (isThaumaturgeLoaded()) {
                        for (final EssentiaStorageVariant variant : EssentiaStorageVariant.values()) {
                            if (variant != EssentiaStorageVariant.CREATIVE) {
                                output.accept(Items.getEssentiaStoragePart(variant));
                            }
                            output.accept(Items.getEssentiaStorageDisk(variant));
                            output.accept(Items.getEssentiaStorageBlock(variant));
                        }
                    }
                    if (isArsNouveauLoaded()) {
//                        for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                            if (variant == SourceStorageVariant.CREATIVE) {
//                                continue;
//                            }
//                            output.accept(Items.getSourceStoragePart(variant));
//                        }
//                        for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                            output.accept(Items.getSourceStorageDisk(variant));
//                        }
//                        for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                            output.accept(Items.getSourceStorageBlock(variant));
//                        }
                    }
                    if (isIndustrialForegoingSoulsLoaded()) {
                        for (final SoulStorageVariant variant : SoulStorageVariant.values()) {
                            if (variant != SoulStorageVariant.CREATIVE) {
                                output.accept(Items.getSoulStoragePart(variant));
                            }
                            output.accept(Items.getSoulStorageDisk(variant));
                            output.accept(Items.getSoulStorageBlock(variant));
                        }
                    }
                })
                .build()
        ));
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        this.registerNetworkNodeContainerProvider(event, BlockEntities.getNetworkEnergizer());
        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            com.refinedmods.refinedstorage.common.content.BlockEntities.INSTANCE.getInterface(),
            (be, side) -> new ResourceContainerEnergyHandlerAdapter(be.getExportedResources())
        );
        for (final EnergyStorageVariant variant : EnergyStorageVariant.values()) {
            this.registerNetworkNodeContainerProvider(event, BlockEntities.getEnergyStorageBlock(variant));
        }
        if (isThaumaturgeLoaded()) {
            for (final EssentiaStorageVariant variant : EssentiaStorageVariant.values()) {
                this.registerNetworkNodeContainerProvider(event, BlockEntities.getEssentiaStorageBlock(variant));
            }
        }
        if (isArsNouveauLoaded()) {
//            SourceUtil.registerCapability(event);
//            for (final SourceStorageVariant variant : SourceStorageVariant.values()) {
//                this.registerNetworkNodeContainerProvider(event, BlockEntities.getSourceStorageBlock(variant));
//            }
        }
        if (isIndustrialForegoingSoulsLoaded()) {
            SoulUtil.registerCapability(event);
            for (final SoulStorageVariant variant : SoulStorageVariant.values()) {
                this.registerNetworkNodeContainerProvider(event, BlockEntities.getSoulStorageBlock(variant));
            }
        }
    }

    private void registerNetworkNodeContainerProvider(final RegisterCapabilitiesEvent event,
                                                      final BlockEntityType<? extends AbstractNetworkNodeContainerBlockEntity<?>> type) {
        event.registerBlockEntity(
            RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
            type,
            (be, side) -> be.getContainerProvider()
        );
    }

    private void registerPackets(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MOD_ID);
        registerServerToClientPackets(registrar);
    }

    private static void registerServerToClientPackets(final PayloadRegistrar registrar) {
        registrar.playToClient(
            NetworkEnergizerEnergyInfoPacket.PACKET_TYPE,
            NetworkEnergizerEnergyInfoPacket.STREAM_CODEC,
            wrapHandler(NetworkEnergizerEnergyInfoPacket::handle)
        );
    }

    private static <T extends CustomPacketPayload> IPayloadHandler<T> wrapHandler(final PacketHandler<T> handler) {
        return (packet, ctx) -> handler.handle(packet, ctx::player);
    }

    public static Config getConfig() {
        return CONFIG;
    }
}
