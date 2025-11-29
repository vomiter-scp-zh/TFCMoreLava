package com.vomiter.morelavatfc.mixin;

import com.vomiter.morelavatfc.MoreLavaTFC;
import com.vomiter.morelavatfc.core.ModFluids;
import com.vomiter.morelavatfc.core.RockHelpers;
import com.vomiter.morelavatfc.core.worldgen.LavaChunkDecider;
import com.vomiter.morelavatfc.core.worldgen.LavaChunkFlag;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.dries007.tfc.world.chunkdata.ChunkData;
import net.dries007.tfc.world.chunkdata.ChunkDataProvider;
import net.dries007.tfc.world.chunkdata.RockData;
import net.dries007.tfc.world.region.Units;
import net.dries007.tfc.world.settings.RockSettings;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

@Mixin(TFCChunkGenerator.class)
public abstract class TFCChunkGenerator_LavaDecisionMixin {

    @Shadow
    private long noiseSamplerSeed;

    @Inject(
            method = "fillFromNoise",
            at = @At("TAIL")
    )
    private void decideLavaForChunk(
            Executor mainExecutor,
            Blender oldTerrainBlender,
            RandomState rawState,
            StructureManager structureFeatureManager,
            ChunkAccess chunk,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir
    ) {
        if (!(chunk instanceof LavaChunkFlag flag)) {
            return;
        }

        ChunkPos pos = chunk.getPos();

        boolean useCustom = LavaChunkDecider.isCustomLavaChunk(
                noiseSamplerSeed,
                pos,
                1
        );
        flag.moreLavaTFC$setCustomLavaChunk(useCustom);

    }
}
