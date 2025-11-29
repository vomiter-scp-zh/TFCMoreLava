package com.vomiter.morelavatfc.mixin;

import com.vomiter.morelavatfc.core.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluid_LavaMixin extends Fluid {

    @Inject(method = "canSpreadTo", at = @At("RETURN"), cancellable = true)
    private void spreadToOurLava(@NotNull BlockGetter level,
                                 @NotNull BlockPos fromPos, @NotNull BlockState fromState,
                                 @NotNull Direction dir,
                                 @NotNull BlockPos toPos, @NotNull BlockState toState,
                                 FluidState toFluid, @NotNull Fluid fluid, CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValue()) return;
        if(!this.isSame(Fluids.LAVA)) return;
        ModFluids.LavaType otherType = ModFluids.getLavaTypeFromFluid(toFluid.getType());
        if(otherType == null) return;
        if(otherType.equals(ModFluids.LavaType.FELSIC)) cir.setReturnValue(true);
    }


}
