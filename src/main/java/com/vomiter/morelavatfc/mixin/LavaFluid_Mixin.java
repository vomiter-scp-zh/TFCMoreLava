package com.vomiter.morelavatfc.mixin;

import com.vomiter.morelavatfc.core.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LavaFluid.class)
public class LavaFluid_Mixin {

    @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
    private void mixWithFelsic(LevelAccessor level, BlockPos targetPos,
                               BlockState targetState, Direction direction,
                               FluidState thisState, CallbackInfo ci){
        FluidState other = level.getFluidState(targetPos);
        if (!other.is(FluidTags.LAVA)) return;
        ModFluids.LavaType otherType = ModFluids.getLavaTypeFromFluid(other.getType());
        if(otherType == null) return;
        if(otherType.equals(ModFluids.LavaType.FELSIC)){
            BlockState replacement = Fluids.LAVA.defaultFluidState().createLegacyBlock();
            int blockLevel = targetState.getValue(LiquidBlock.LEVEL);
            replacement = replacement.setValue(LiquidBlock.LEVEL, blockLevel);
            level.setBlock(targetPos, replacement, 3);
            ci.cancel();
        }
    }
}
