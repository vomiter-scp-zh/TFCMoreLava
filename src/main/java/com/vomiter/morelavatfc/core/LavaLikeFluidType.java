package com.vomiter.morelavatfc.core;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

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

    public ResourceLocation stillTexture() {
        return still;
    }

    public ResourceLocation flowingTexture() {
        return flowing;
    }

    public int tintColor() {
        return tintColor != null ? tintColor : 0xFFFFFFFF;
    }

    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        for (ModFluids.LavaLikeFluidEntry entry : ModFluids.LAVAS.values()) {
            LavaLikeFluidType type = (LavaLikeFluidType) entry.type().get();

            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public @NotNull ResourceLocation getStillTexture() {
                    return type.stillTexture();
                }

                @Override
                public @NotNull ResourceLocation getFlowingTexture() {
                    return type.flowingTexture();
                }

                @Override
                public int getTintColor() {
                    return type.tintColor();
                }
            }, type);
        }
    }
}
