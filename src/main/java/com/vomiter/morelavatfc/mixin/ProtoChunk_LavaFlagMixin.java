package com.vomiter.morelavatfc.mixin;

import com.vomiter.morelavatfc.core.ModFluids;
import com.vomiter.morelavatfc.core.worldgen.LavaChunkFlag;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.function.Supplier;

@Mixin(ProtoChunk.class)
public class ProtoChunk_LavaFlagMixin implements LavaChunkFlag {

    @Unique
    private boolean moreLavaTFC$customLavaChunk = false;

    @Unique
    private ModFluids.LavaType moreLavaTFC$lava;

    @Override
    public boolean moreLavaTFC$isCustomLavaChunk() {
        return moreLavaTFC$customLavaChunk;
    }

    @Override
    public void moreLavaTFC$setCustomLavaChunk(boolean value) {
        moreLavaTFC$customLavaChunk = value;
    }

    @Override
    public void moreLavaTFC$setNearestLavaType(ModFluids.LavaType type) {
        moreLavaTFC$lava = type;
    }


    @Override
    public ModFluids.LavaType moreLavaTFC$getNearestLavaType() {
        return moreLavaTFC$lava;
    }
}
