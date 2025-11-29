package com.vomiter.morelavatfc.core.worldgen;

import com.vomiter.morelavatfc.core.ModFluids;

public interface LavaChunkFlag {

    boolean moreLavaTFC$isCustomLavaChunk();
    void moreLavaTFC$setCustomLavaChunk(boolean value);

    void moreLavaTFC$setNearestLavaType(ModFluids.LavaType type);
    ModFluids.LavaType moreLavaTFC$getNearestLavaType();
}
