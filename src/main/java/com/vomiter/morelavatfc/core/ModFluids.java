package com.vomiter.morelavatfc.core;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.RockDisplayCategory;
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
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidInteractionRegistry;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import static com.vomiter.morelavatfc.MoreLavaTFC.MOD_ID;

public final class ModFluids {
    public enum LavaType{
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
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, MOD_ID);

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    private ModFluids() {}

    public static void register(IEventBus modBus) {
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    public static Map<LavaType, LavaLikeFluidEntry>  LAVAS = new EnumMap<>(LavaType.class);
    static {
        for (LavaType type : LavaType.values()) {
            LAVAS.put(type, registerLavaLikeFluid(type.name().toLowerCase(Locale.ROOT) + "_lava"));
        }
    }
    public static void onCommonSetup(FMLCommonSetupEvent event){
        event.enqueueWork(() -> LAVAS.forEach((type, lava) -> FluidInteractionRegistry.addInteraction(
                lava.type.get(),
                makeWaterInteraction(type, ForgeMod.WATER_TYPE.get())
        )));
    }
    private static FluidInteractionRegistry.InteractionInformation makeWaterInteraction(LavaType lavaType, FluidType waterType) {
        FluidInteractionRegistry.HasFluidInteraction predicate =
                (level, currentPos, relativePos, currentState) ->
                        level.getFluidState(relativePos).getFluidType() == waterType;

        // interaction：決定把 currentPos 這格 lava 變成什麼
        FluidInteractionRegistry.FluidInteraction interaction =
                (level, currentPos, relativePos, currentState) -> {
                    RandomSource random = level.getRandom();
                    BlockState toPlace;

                    if (currentState.isSource()) {
                        // 岩漿源 + 水 → 黑曜石
                        toPlace = Blocks.OBSIDIAN.defaultBlockState();
                    } else {
                        // 原本是 Cobblestone 的情境 → 改成 EXTRUSIVE
                        RockDisplayCategory cat = RockHelpers.LavaRockMapping.extrusiveCategory(lavaType);
                        Rock rock = RockHelpers.getRandomRock(cat, random);
                        if (rock == null) return; // 找不到就放棄

                        toPlace = TFCBlocks.ROCK_BLOCKS.get(rock).get(Rock.BlockType.HARDENED).get().defaultBlockState();
                    }

                    BlockState finalState = ForgeEventFactory.fireFluidPlaceBlockEvent(
                            level, currentPos, currentPos, toPlace
                    );
                    if (!finalState.isAir()) {
                        level.setBlockAndUpdate(currentPos, finalState);
                        level.levelEvent(1501, currentPos, 0); // 嗶嗤聲
                    }
                };

        return new FluidInteractionRegistry.InteractionInformation(predicate, interaction);
    }

    // ------------------------------------------------------------
    // 一個 fluid family：type + source + flowing + block + bucket
    // ------------------------------------------------------------
    public record LavaLikeFluidEntry(
            RegistryObject<FluidType> type,
            RegistryObject<LavaLikeFluid.Source> source,
            RegistryObject<LavaLikeFluid.Flowing> flowing,
            RegistryObject<LiquidBlock> block,
            RegistryObject<Item> bucket
    ) {}

    public static LavaLikeFluidEntry registerLavaLikeFluid(
            String name
    ) {
        ResourceLocation still   = new ResourceLocation("minecraft", "block/lava_still");
        ResourceLocation flowing = new ResourceLocation("minecraft", "block/lava_flow");
        FluidType.Properties typeProps = FluidType.Properties.create()
                .temperature(1300)
                .viscosity(6000)
                .density(3000)
                .lightLevel(15)
                .canHydrate(false);

        Map<LavaType, Integer> tintMap = Map.of(
                LavaType.FELSIC, 0xAA0000,
                LavaType.INTERMEDIATE, 0x888888,
                LavaType.MAFIC, 0x999900
        );

        RegistryObject<FluidType> typeRO = FLUID_TYPES.register(name, () ->
                new LavaLikeFluidType(typeProps, still, flowing, null)
        );

        final RegistryObject<LavaLikeFluid.Source>[] sourceRef  = new RegistryObject[1];
        final RegistryObject<LavaLikeFluid.Flowing>[] flowRef   = new RegistryObject[1];
        final RegistryObject<LiquidBlock>[]              blockRef   = new RegistryObject[1];
        final RegistryObject<Item>[]                     bucketRef  = new RegistryObject[1];

        ForgeFlowingFluid.Properties props =
                new ForgeFlowingFluid.Properties(
                        typeRO,
                        () -> sourceRef[0].get(),   // source fluid supplier
                        () -> flowRef[0].get()      // flowing fluid supplier
                )
                        .explosionResistance(100.0F)
                        .tickRate(30)
                        .slopeFindDistance(4)          // 流動擴散範圍
                        .levelDecreasePerBlock(2);     // 每延伸一格降低多少 level

        // Source fluid
        RegistryObject<LavaLikeFluid.Source> sourceRO =
                FLUIDS.register(name, () -> new LavaLikeFluid.Source(props));
        sourceRef[0] = sourceRO;

        // Flowing fluid
        RegistryObject<LavaLikeFluid.Flowing> flowingRO =
                FLUIDS.register(name + "_flowing", () -> new LavaLikeFluid.Flowing(props));
        flowRef[0] = flowingRO;

        // 對應的方塊（LiquidBlock）
        RegistryObject<LiquidBlock> blockRO =
                BLOCKS.register("fluid/" + name, () ->
                        new LavaLikeBlock(
                                () -> sourceRef[0].get(),
                                BlockBehaviour.Properties.of()
                                        .noCollission()
                                        .strength(100.0F)
                                        .noLootTable()
                                        .lightLevel(state -> 15)
                                        .replaceable()
                        )
                );
        blockRef[0] = blockRO;

        // 對應的桶子
        RegistryObject<Item> bucketRO =
                ITEMS.register("bucket/" + name, () ->
                        new BucketItem(
                                () -> sourceRef[0].get(),
                                new Item.Properties()
                                        .craftRemainder(Items.BUCKET)
                                        .stacksTo(1)
                        )
                );
        bucketRef[0] = bucketRO;

        // 把 block / bucket 綁回 props（順序無所謂，都是 lazy）
        props.block(() -> blockRef[0].get());
        props.bucket(() -> bucketRef[0].get());

        return new LavaLikeFluidEntry(typeRO, sourceRO, flowingRO, blockRO, bucketRO);
    }
}
