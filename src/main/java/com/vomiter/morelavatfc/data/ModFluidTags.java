package com.vomiter.morelavatfc.data;

import com.vomiter.morelavatfc.MoreLavaTFC;
import com.vomiter.morelavatfc.core.ModFluids;
import net.dries007.tfc.common.TFCTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModFluidTags extends FluidTagsProvider {
    public ModFluidTags(PackOutput p_255941_, CompletableFuture<HolderLookup.Provider> p_256600_, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        super(p_255941_, p_256600_, modId, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider p_256366_) {
        ModFluids.LAVAS.values().forEach(lava -> {
            tag(FluidTags.LAVA).add(lava.flowing().get(), lava.source().get());
            tag(TFCTags.Fluids.USABLE_IN_BLUE_STEEL_BUCKET).add(lava.flowing().get(), lava.source().get());
            tag(TFCTags.Fluids.USABLE_IN_RED_STEEL_BUCKET).add(lava.flowing().get(), lava.source().get());
        });
    }

    public static void onGatherData(GatherDataEvent event){
        DataGenerator generator = event.getGenerator();
        var tp = new ModFluidTags(generator.getPackOutput(), event.getLookupProvider(), MoreLavaTFC.MOD_ID, event.getExistingFileHelper());
        generator.addProvider(event.includeServer(), tp);
    }

}
