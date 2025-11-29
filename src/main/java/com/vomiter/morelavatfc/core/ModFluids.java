package com.vomiter.morelavatfc.core;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.RockDisplayCategory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import static com.vomiter.morelavatfc.MoreLavaTFC.MOD_ID;

public final class ModFluids {
    public enum LavaType {
        FELSIC,
        INTERMEDIATE,
        MAFIC
    }

    @Nullable
    public static LavaType getLavaTypeFromFluid(Fluid fluid) {
        for (Map.Entry<LavaType, LavaLikeFluidEntry> entry : LAVAS.entrySet()) {
            LavaLikeFluidEntry lava = entry.getValue();
            if (fluid == lava.source().get() || fluid == lava.flowing().get()) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, MOD_ID);

    private ModFluids() {}

    public static void register(IEventBus modBus) {
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    public static final Map<LavaType, LavaLikeFluidEntry> LAVAS = new EnumMap<>(LavaType.class);

    static {
        for (LavaType type : LavaType.values()) {
            LAVAS.put(type, registerLavaLikeFluid(type.name().toLowerCase(Locale.ROOT) + "_lava"));
        }
    }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> LAVAS.forEach((type, lava) ->
                FluidInteractionRegistry.addInteraction(
                        lava.type().get(),
                        makeWaterInteraction(type, NeoForgeMod.WATER_TYPE.value())
                )
        ));
    }

    private static FluidInteractionRegistry.InteractionInformation makeWaterInteraction(LavaType lavaType, FluidType waterType) {
        FluidInteractionRegistry.HasFluidInteraction predicate =
                (level, currentPos, relativePos, currentState) ->
                        level.getFluidState(relativePos).getFluidType() == waterType;

        FluidInteractionRegistry.FluidInteraction interaction =
                (level, currentPos, relativePos, currentState) -> {
                    RandomSource random = level.getRandom();
                    BlockState toPlace;

                    if (currentState.isSource()) {
                        // 源岩漿 + 水 → 黑曜石
                        toPlace = Blocks.OBSIDIAN.defaultBlockState();
                    } else {
                        // 流動岩漿 + 水 → TFC 的「硬化熔岩」(EXTRUSIVE 類)
                        RockDisplayCategory cat = RockHelpers.LavaRockMapping.extrusiveCategory(lavaType);
                        Rock rock = RockHelpers.getRandomRock(cat, random);
                        if (rock == null) return;

                        toPlace = TFCBlocks.ROCK_BLOCKS
                                .get(rock)
                                .get(Rock.BlockType.HARDENED)
                                .get()
                                .defaultBlockState();
                    }

                    BlockState finalState = EventHooks.fireFluidPlaceBlockEvent(
                            level, currentPos, currentPos, toPlace
                    );
                    if (!finalState.isAir()) {
                        level.setBlockAndUpdate(currentPos, finalState);
                        level.levelEvent(1501, currentPos, 0); // 岩漿嗶嗤聲
                    }
                };

        return new FluidInteractionRegistry.InteractionInformation(predicate, interaction);
    }

    // ------------------------------------------------------------
    // 一個 fluid family：type + source + flowing + block + bucket
    // ------------------------------------------------------------
    public record LavaLikeFluidEntry(
            DeferredHolder<FluidType, FluidType> type,
            DeferredHolder<Fluid, LavaLikeFluid.Source> source,
            DeferredHolder<Fluid, LavaLikeFluid.Flowing> flowing,
            DeferredHolder<Block, LiquidBlock> block,
            DeferredHolder<Item, Item> bucket
    ) {}

    public static LavaLikeFluidEntry registerLavaLikeFluid(String name) {
        ResourceLocation still   = ResourceLocation.fromNamespaceAndPath("minecraft", "block/lava_still");
        ResourceLocation flowing = ResourceLocation.fromNamespaceAndPath("minecraft", "block/lava_flow");

        FluidType.Properties typeProps = FluidType.Properties.create()
                .temperature(1300)
                .viscosity(6000)
                .density(3000)
                .lightLevel(15)
                .canHydrate(false);

        DeferredHolder<FluidType, FluidType> typeRO =
                FLUID_TYPES.register(name, () -> new LavaLikeFluidType(typeProps, still, flowing, null));

        final DeferredHolder<Fluid, LavaLikeFluid.Source>[]   sourceRef = new DeferredHolder[1];
        final DeferredHolder<Fluid, LavaLikeFluid.Flowing>[]  flowRef   = new DeferredHolder[1];
        final DeferredHolder<Block, LiquidBlock>[]            blockRef  = new DeferredHolder[1];
        final DeferredHolder<Item, Item>[]                    bucketRef = new DeferredHolder[1];

        java.util.function.Supplier<Fluid> sourceSup = () -> sourceRef[0].get();
        java.util.function.Supplier<Fluid> flowSup   = () -> flowRef[0].get();

        BaseFlowingFluid.Properties props =
                new BaseFlowingFluid.Properties(
                        typeRO,
                        sourceSup,
                        flowSup
                )
                        .explosionResistance(100.0F)
                        .tickRate(30)
                        .slopeFindDistance(4)
                        .levelDecreasePerBlock(2);

        // Source fluid
        DeferredHolder<Fluid, LavaLikeFluid.Source> sourceRO =
                FLUIDS.register(name, () -> new LavaLikeFluid.Source(props));
        sourceRef[0] = sourceRO;

        // Flowing fluid
        DeferredHolder<Fluid, LavaLikeFluid.Flowing> flowingRO =
                FLUIDS.register(name + "_flowing", () -> new LavaLikeFluid.Flowing(props));
        flowRef[0] = flowingRO;

        // Block
        DeferredHolder<Block, LiquidBlock> blockRO =
                BLOCKS.register("fluid/" + name, () ->
                        new LavaLikeBlock(
                                sourceRef[0].get(),
                                BlockBehaviour.Properties.of()
                                        .noCollission()
                                        .strength(100.0F)
                                        .noLootTable()
                                        .lightLevel(state -> 15)
                                        .replaceable()
                        )
                );
        blockRef[0] = blockRO;

        // Bucket
        DeferredHolder<Item, Item> bucketRO =
                ITEMS.register("bucket/" + name, () ->
                        new BucketItem(
                                sourceRef[0].get(),
                                new Item.Properties()
                                        .craftRemainder(Items.BUCKET)
                                        .stacksTo(1)
                        )
                );
        bucketRef[0] = bucketRO;

        props.block(() -> blockRef[0].get());
        props.bucket(() -> bucketRef[0].get());

        return new LavaLikeFluidEntry(typeRO, sourceRO, flowingRO, blockRO, bucketRO);
    }
}
