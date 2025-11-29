package com.vomiter.morelavatfc.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class LavaLikeBlock extends LiquidBlock {
    public LavaLikeBlock(Supplier<? extends ForgeFlowingFluid> fluid, Properties props) {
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
