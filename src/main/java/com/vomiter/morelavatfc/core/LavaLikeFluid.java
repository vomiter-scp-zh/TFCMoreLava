package com.vomiter.morelavatfc.core;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import org.jetbrains.annotations.NotNull;

public abstract class LavaLikeFluid extends ForgeFlowingFluid {
    protected LavaLikeFluid(Properties props) {
        super(props);
    }


    @Override
    protected boolean canSpreadTo(@NotNull BlockGetter level,
                                  @NotNull BlockPos fromPos, @NotNull BlockState fromState,
                                  @NotNull Direction dir,
                                  @NotNull BlockPos toPos, @NotNull BlockState toState,
                                  FluidState toFluid, @NotNull Fluid fluid) {
        boolean isVanilla = toFluid.is(Fluids.LAVA) || toFluid.is(Fluids.FLOWING_LAVA);
        ModFluids.LavaType type = ModFluids.getLavaTypeFromFluid(this);
        ModFluids.LavaType otherType = ModFluids.getLavaTypeFromFluid(toFluid.getType());
        boolean shouldOverride = (type == ModFluids.LavaType.FELSIC && ModFluids.LavaType.INTERMEDIATE == otherType)
                ||(type == ModFluids.LavaType.INTERMEDIATE && ModFluids.LavaType.MAFIC == otherType)
                ||(type == ModFluids.LavaType.MAFIC && isVanilla);

        if (shouldOverride) {
            return true;
        }
        return super.canSpreadTo(level, fromPos, fromState, dir, toPos, toState, toFluid, fluid);
    }



    @Override
    protected void spreadTo(@NotNull LevelAccessor level, @NotNull BlockPos targetPos,
                            @NotNull BlockState targetState, @NotNull Direction direction,
                            @NotNull FluidState thisState) {
        ModFluids.LavaType type = ModFluids.getLavaTypeFromFluid(this);
        if (type != null) {
            FluidState other = level.getFluidState(targetPos);

            // 水 → 硬化岩石
            if (other.is(FluidTags.WATER) && targetState.getBlock() instanceof LiquidBlock) {
                var rockType = RockHelpers.LavaRockMapping.intrusiveCategory(type);
                var rock = RockHelpers.getRandomRock(rockType, level.getRandom());
                BlockState toPlace = TFCBlocks.ROCK_BLOCKS.get(rock)
                        .get(Rock.BlockType.HARDENED).get()
                        .defaultBlockState();
                BlockState finalState = ForgeEventFactory.fireFluidPlaceBlockEvent(level, targetPos, targetPos, toPlace);
                if (!finalState.isAir()) {
                    level.setBlock(targetPos, finalState, 3);
                    level.levelEvent(1501, targetPos, 0);
                    return;
                }
            }


            else if (other.is(FluidTags.LAVA)) {
                boolean isVanilla = other.is(Fluids.LAVA) || other.is(Fluids.FLOWING_LAVA);
                ModFluids.LavaType otherType = ModFluids.getLavaTypeFromFluid(other.getType());
                boolean shouldOverride = (type == ModFluids.LavaType.FELSIC && ModFluids.LavaType.INTERMEDIATE == otherType)
                        ||(type == ModFluids.LavaType.INTERMEDIATE && ModFluids.LavaType.MAFIC == otherType)
                        ||(type == ModFluids.LavaType.MAFIC && isVanilla);

                if (isVanilla || shouldOverride) {
                    BlockState replacement = ModFluids.LAVAS.get(type)
                            .block()
                            .get()
                            .defaultBlockState();

                    if (targetState.hasProperty(LiquidBlock.LEVEL)) {
                        int blockLevel = targetState.getValue(LiquidBlock.LEVEL);
                        replacement = replacement.setValue(LiquidBlock.LEVEL, blockLevel);
                    }

                    level.setBlock(targetPos, replacement, 3);
                    return;
                }

            }


        }

        super.spreadTo(level, targetPos, targetState, direction, thisState);
    }

    public static class Source extends LavaLikeFluid {
        public Source(Properties props) {
            super(props);
        }

        @Override
        public boolean isSource(@NotNull FluidState state) {
            return true;
        }

        @Override
        public int getAmount(@NotNull FluidState state) {
            return 8;
        }
    }

    public static class Flowing extends LavaLikeFluid {
        public Flowing(Properties props) {
            super(props);
        }

        @Override
        public boolean isSource(@NotNull FluidState state) {
            return false;
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.@NotNull Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
    }


    // from vanilla lava
    public void animateTick(Level p_230567_, BlockPos p_230568_, FluidState p_230569_, RandomSource p_230570_) {
        BlockPos blockpos = p_230568_.above();
        if (p_230567_.getBlockState(blockpos).isAir() && !p_230567_.getBlockState(blockpos).isSolidRender(p_230567_, blockpos)) {
            if (p_230570_.nextInt(100) == 0) {
                double d0 = (double)p_230568_.getX() + p_230570_.nextDouble();
                double d1 = (double)p_230568_.getY() + 1.0D;
                double d2 = (double)p_230568_.getZ() + p_230570_.nextDouble();
                p_230567_.addParticle(ParticleTypes.LAVA, d0, d1, d2, 0.0D, 0.0D, 0.0D);
                p_230567_.playLocalSound(d0, d1, d2, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2F + p_230570_.nextFloat() * 0.2F, 0.9F + p_230570_.nextFloat() * 0.15F, false);
            }

            if (p_230570_.nextInt(200) == 0) {
                p_230567_.playLocalSound((double)p_230568_.getX(), (double)p_230568_.getY(), (double)p_230568_.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.2F + p_230570_.nextFloat() * 0.2F, 0.9F + p_230570_.nextFloat() * 0.15F, false);
            }
        }

    }

    protected boolean isRandomlyTicking() {
        return true;
    }

    public void randomTick(Level p_230572_, BlockPos p_230573_, FluidState p_230574_, RandomSource p_230575_) {
        if (p_230572_.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
            int i = p_230575_.nextInt(3);
            if (i > 0) {
                BlockPos blockpos = p_230573_;

                for(int j = 0; j < i; ++j) {
                    blockpos = blockpos.offset(p_230575_.nextInt(3) - 1, 1, p_230575_.nextInt(3) - 1);
                    if (!p_230572_.isLoaded(blockpos)) {
                        return;
                    }

                    BlockState blockstate = p_230572_.getBlockState(blockpos);
                    if (blockstate.isAir()) {
                        if (this.hasFlammableNeighbours(p_230572_, blockpos)) {
                            p_230572_.setBlockAndUpdate(blockpos, net.minecraftforge.event.ForgeEventFactory.fireFluidPlaceBlockEvent(p_230572_, blockpos, p_230573_, Blocks.FIRE.defaultBlockState()));
                            return;
                        }
                    } else if (blockstate.blocksMotion()) {
                        return;
                    }
                }
            } else {
                for(int k = 0; k < 3; ++k) {
                    BlockPos blockpos1 = p_230573_.offset(p_230575_.nextInt(3) - 1, 0, p_230575_.nextInt(3) - 1);
                    if (!p_230572_.isLoaded(blockpos1)) {
                        return;
                    }

                    if (p_230572_.isEmptyBlock(blockpos1.above()) && this.isFlammable(p_230572_, blockpos1, Direction.UP)) {
                        p_230572_.setBlockAndUpdate(blockpos1.above(), net.minecraftforge.event.ForgeEventFactory.fireFluidPlaceBlockEvent(p_230572_, blockpos1.above(), p_230573_, Blocks.FIRE.defaultBlockState()));
                    }
                }
            }

        }
    }

    private boolean hasFlammableNeighbours(LevelReader p_76228_, BlockPos p_76229_) {
        for(Direction direction : Direction.values()) {
            if (this.isFlammable(p_76228_, p_76229_.relative(direction), direction.getOpposite())) {
                return true;
            }
        }

        return false;
    }

    private boolean isFlammable(LevelReader level, BlockPos pos, Direction face) {
        return (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight() || level.hasChunkAt(pos)) && level.getBlockState(pos).isFlammable(level, pos, face);
    }


}
