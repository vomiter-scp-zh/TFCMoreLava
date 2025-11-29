package com.vomiter.morelavatfc.mixin;

import com.vomiter.morelavatfc.core.ModFluids;
import com.vomiter.morelavatfc.core.RockHelpers;
import com.vomiter.morelavatfc.core.worldgen.LavaChunkFlag;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.world.ChunkNoiseFiller;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkNoiseFiller.class)
public class ChunkNoiseFiller_LavaRedirectMixin {

    @Final
    @Shadow
    private ProtoChunk chunk;

    @Redirect(
            method = "fillColumn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private BlockState replaceLavaIfNeeded(
            LevelChunkSection section,
            int x,
            int y,
            int z,
            BlockState originalState,
            boolean isMoving
    ) {
        if (!(chunk instanceof LavaChunkFlag flag)) {
            return section.setBlockState(x, y, z, originalState, isMoving);
        }

        if (!flag.moreLavaTFC$isCustomLavaChunk()) {
            return section.setBlockState(x, y, z, originalState, isMoving);
        }

        ModFluids.LavaType type = flag.moreLavaTFC$getNearestLavaType();
        if(type == null){
            Block block = originalState.getBlock();
            Rock rock = RockHelpers.RAW_BLOCK_TO_ROCK.get(block);
            if(rock != null){
                flag.moreLavaTFC$setNearestLavaType(RockHelpers.ROCK_CATEGORY_TO_LAVA_TYPE.get(rock.displayCategory()));
            }
            return section.setBlockState(x, y, z, originalState, isMoving);
        }


        FluidState fluid = originalState.getFluidState();
        if (!fluid.is(FluidTags.LAVA)) {
            return section.setBlockState(x, y, z, originalState, isMoving);
        }

        if (type == null) {
            // 沒有對應 lava type（例如 sample 是 null）就維持原版岩漿
            return section.setBlockState(x, y, z, originalState, isMoving);
        }

        BlockState customLava = ModFluids.LAVAS
                .get(type)
                .source()
                .get()
                .defaultFluidState()
                .createLegacyBlock();

        return section.setBlockState(x, y, z, customLava, isMoving);
    }

}
