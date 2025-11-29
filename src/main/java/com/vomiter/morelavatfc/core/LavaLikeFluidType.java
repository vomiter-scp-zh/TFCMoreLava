package com.vomiter.morelavatfc.core;

import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

public class LavaLikeFluidType extends FluidType {
    private final ResourceLocation still;
    private final ResourceLocation flowing;
    private final Integer tintColor;

    public LavaLikeFluidType(Properties properties,
                             ResourceLocation still,
                             ResourceLocation flowing,
                             Integer tintColor) {
        super(properties);
        this.still = still;
        this.flowing = flowing;
        this.tintColor = tintColor;
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return still;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return flowing;
            }

            @Override
            public int getTintColor() {
                return tintColor != null ? tintColor : 0xFFFFFFFF;
            }
        });
    }
}
