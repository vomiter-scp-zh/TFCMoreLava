package com.vomiter.morelavatfc.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.jetbrains.annotations.NotNull;

public class LavaLikeBlock extends LiquidBlock {
    public LavaLikeBlock(BaseFlowingFluid fluid, Properties props) {
        super(fluid, props);
    }

    @Override
    public void entityInside(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
        if (!level.isClientSide) {
            entity.lavaHurt();
        }
        super.entityInside(state, level, pos, entity);
    }
}
