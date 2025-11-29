package com.vomiter.morelavatfc.core.worldgen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;

public final class LavaChunkDecider {
    private LavaChunkDecider() {}

    public static boolean isCustomLavaChunk(long worldSeed, ChunkPos pos, float chance) {
        int seedInt = Long.hashCode(worldSeed);
        long hash = Mth.getSeed(pos.x, seedInt, pos.z);
        RandomSource random = RandomSource.create(hash);
        return random.nextFloat() < chance;
    }
}
