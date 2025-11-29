package com.vomiter.morelavatfc.core;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.RockCategory;
import net.dries007.tfc.common.blocks.rock.RockDisplayCategory;
import net.dries007.tfc.world.settings.RockSettings;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.*;

public final class RockHelpers {
    private static final Map<RockDisplayCategory, List<Rock>> ROCKS_BY_CATEGORY = new EnumMap<>(RockDisplayCategory.class);

    static {
        for (Rock rock : Rock.values()) {
            ROCKS_BY_CATEGORY
                    .computeIfAbsent(rock.displayCategory(), k -> new ArrayList<>())
                    .add(rock);
        }
    }

    public static List<Rock> getRocks(RockDisplayCategory category) {
        return ROCKS_BY_CATEGORY.getOrDefault(category, List.of());
    }

    @Nullable
    public static Rock getRandomRock(RockDisplayCategory category, RandomSource random) {
        List<Rock> list = getRocks(category);
        if (list.isEmpty()) return null;
        return list.get(random.nextInt(list.size()));
    }

    public static final Map<RockDisplayCategory, ModFluids.LavaType> ROCK_CATEGORY_TO_LAVA_TYPE = new EnumMap<>(RockDisplayCategory.class);
    static {
        ROCK_CATEGORY_TO_LAVA_TYPE.put(RockDisplayCategory.MAFIC_IGNEOUS_EXTRUSIVE, ModFluids.LavaType.MAFIC);
        ROCK_CATEGORY_TO_LAVA_TYPE.put(RockDisplayCategory.MAFIC_IGNEOUS_INTRUSIVE, ModFluids.LavaType.MAFIC);
        ROCK_CATEGORY_TO_LAVA_TYPE.put(RockDisplayCategory.FELSIC_IGNEOUS_EXTRUSIVE, ModFluids.LavaType.FELSIC);
        ROCK_CATEGORY_TO_LAVA_TYPE.put(RockDisplayCategory.FELSIC_IGNEOUS_INTRUSIVE, ModFluids.LavaType.FELSIC);
        ROCK_CATEGORY_TO_LAVA_TYPE.put(RockDisplayCategory.INTERMEDIATE_IGNEOUS_EXTRUSIVE, ModFluids.LavaType.INTERMEDIATE);
        ROCK_CATEGORY_TO_LAVA_TYPE.put(RockDisplayCategory.INTERMEDIATE_IGNEOUS_INTRUSIVE, ModFluids.LavaType.INTERMEDIATE);
    }
    public static final Map<Block, Rock> RAW_BLOCK_TO_ROCK = new HashMap<>();

    static {
        for (Rock rock : Rock.VALUES) {
            Block raw = TFCBlocks.ROCK_BLOCKS.get(rock).get(Rock.BlockType.RAW).get();
            RAW_BLOCK_TO_ROCK.put(raw, rock);
        }
    }

    // display category -> lava type
    private static final Map<RockDisplayCategory, ModFluids.LavaType> CATEGORY_TO_LAVA =
            new java.util.EnumMap<>(RockDisplayCategory.class);

    static {
        putCategory(ModFluids.LavaType.FELSIC,
                RockDisplayCategory.FELSIC_IGNEOUS_INTRUSIVE,
                RockDisplayCategory.FELSIC_IGNEOUS_EXTRUSIVE
        );
        putCategory(ModFluids.LavaType.INTERMEDIATE,
                RockDisplayCategory.INTERMEDIATE_IGNEOUS_INTRUSIVE,
                RockDisplayCategory.INTERMEDIATE_IGNEOUS_EXTRUSIVE
        );
        putCategory(ModFluids.LavaType.MAFIC,
                RockDisplayCategory.MAFIC_IGNEOUS_INTRUSIVE,
                RockDisplayCategory.MAFIC_IGNEOUS_EXTRUSIVE
        );
        // 沉積 / 變質岩就不要放進 map，會得到 null 表示「不產生自訂岩漿」
    }

    @SafeVarargs
    private static void putCategory(ModFluids.LavaType type, RockDisplayCategory... categories) {
        for (RockDisplayCategory cat : categories) {
            CATEGORY_TO_LAVA.put(cat, type);
        }
    }

    /**
     * 給 Supplier 用的工具：
     *  - 從 RockSettings 找出對應 Rock
     *  - 排除沉積 / 變質
     *  - 用 displayCategory 查 map 找 lava type
     */
    public static ModFluids.LavaType lavaTypeFromRockSettings(RockSettings settings) {
        if (settings == null) {
            return null;
        }

        Block raw = (Block) settings.raw(); // 視實際型別調整，有時是 Supplier<Block>
        Rock rock = RAW_BLOCK_TO_ROCK.get(raw);
        if (rock == null) {
            return null;
        }

        if (rock.category() == RockCategory.SEDIMENTARY
                || rock.category() == RockCategory.METAMORPHIC) {
            return null;
        }

        return CATEGORY_TO_LAVA.get(rock.displayCategory());
    }

    public static final class LavaRockMapping {

        public static RockDisplayCategory intrusiveCategory(ModFluids.LavaType type) {
            return switch (type) {
                case FELSIC      -> RockDisplayCategory.FELSIC_IGNEOUS_INTRUSIVE;
                case INTERMEDIATE-> RockDisplayCategory.INTERMEDIATE_IGNEOUS_INTRUSIVE;
                case MAFIC       -> RockDisplayCategory.MAFIC_IGNEOUS_INTRUSIVE;
            };
        }

        public static RockDisplayCategory extrusiveCategory(ModFluids.LavaType type) {
            return switch (type) {
                case FELSIC      -> RockDisplayCategory.FELSIC_IGNEOUS_EXTRUSIVE;
                case INTERMEDIATE-> RockDisplayCategory.INTERMEDIATE_IGNEOUS_EXTRUSIVE;
                case MAFIC       -> RockDisplayCategory.MAFIC_IGNEOUS_EXTRUSIVE;
            };
        }
    }

}
