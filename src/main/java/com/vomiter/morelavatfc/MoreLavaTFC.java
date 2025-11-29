package com.vomiter.morelavatfc;

import com.mojang.logging.LogUtils;
import com.vomiter.morelavatfc.core.ModFluids;
import com.vomiter.morelavatfc.data.ModFluidTags;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(MoreLavaTFC.MOD_ID)
public class MoreLavaTFC
{
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "morelavatfc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MoreLavaTFC(FMLJavaModLoadingContext context)
    {
        IEventBus modBus = context.getModEventBus();
        ModFluids.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(ModFluids::onCommonSetup);

        modBus.addListener(ModFluidTags::onGatherData);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

}
